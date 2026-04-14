package com.yuemo.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yuemo.knowledge.entity.KnowledgeNode;
import com.yuemo.knowledge.entity.NodeContent;
import com.yuemo.knowledge.mapper.KnowledgeNodeMapper;
import com.yuemo.knowledge.mapper.NodeContentMapper;
import com.yuemo.knowledge.service.FileUploadService;
import com.yuemo.knowledge.service.NodeContentService;
import com.yuemo.knowledge.vo.Result;
import io.minio.MinioClient;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class NodeContentServiceImpl implements NodeContentService {

    private final NodeContentMapper contentMapper;
    private final MinioClient minioClient;
    private final FileUploadService fileUploadService;
    private final KnowledgeNodeMapper nodeMapper;

    @Override
    public Result<String> getContent(Long userId, Long nodeId) {
        Result<Void> checkResult = checkNodeOwnership(userId, nodeId);
        if (!checkResult.isSuccess()) {
            return Result.error(checkResult.getMessage());
        }

        LambdaQueryWrapper<NodeContent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeContent::getNodeId, nodeId)
                .eq(NodeContent::getDeleted, 0);
        NodeContent content = contentMapper.selectOne(wrapper);

        if (content == null) {
            return Result.success("");
        }
        return Result.success(content.getContent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> saveContent(Long userId, Long nodeId, String content) {
        log.info("收到保存内容请求：userId={}, nodeId={}, contentLength={}", userId, nodeId, content != null ? content.length() : 0);

        Result<Void> checkResult = checkNodeOwnership(userId, nodeId);
        if (!checkResult.isSuccess()) {
            return Result.error(checkResult.getMessage());
        }

        // 使用 synchronized 保证并发安全（针对同一个 nodeId）
        synchronized (this) {
            // 查询所有记录（包括已删除的）
            LambdaQueryWrapper<NodeContent> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(NodeContent::getNodeId, nodeId);
            List<NodeContent> existingList = contentMapper.selectList(wrapper);

            if (existingList != null && !existingList.isEmpty()) {
                // 找到未删除的记录
                NodeContent activeContent = existingList.stream()
                        .filter(c -> c.getDeleted() == 0)
                        .findFirst()
                        .orElse(null);

                if (activeContent != null) {
                    // 存在未删除记录，直接更新
                    activeContent.setContent(content);
                    contentMapper.updateById(activeContent);
                    log.info("更新节点内容：nodeId={}", nodeId);
                } else {
                    // 未删除记录不存在，物理删除所有已删除记录，然后新增
                    log.info("发现 {} 条历史记录，准备清理", existingList.size());
                    existingList.forEach(c -> {
                        contentMapper.deleteById(c.getId());
                        log.info("物理删除历史内容：nodeId={}, id={}", nodeId, c.getId());
                    });

                    NodeContent newContent = new NodeContent();
                    newContent.setNodeId(nodeId);
                    newContent.setContent(content);
                    contentMapper.insert(newContent);
                    log.info("新增节点内容（清理历史后）：nodeId={}", nodeId);
                }
            } else {
                // 没有任何记录，直接新增
                NodeContent newContent = new NodeContent();
                newContent.setNodeId(nodeId);
                newContent.setContent(content);
                contentMapper.insert(newContent);
                log.info("新增节点内容：nodeId={}", nodeId);
            }
        }

        return Result.success("保存成功", null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteContent(Long userId, Long nodeId) {
        log.info("收到删除内容请求：userId={}, nodeId={}", userId, nodeId);

        Result<Void> checkResult = checkNodeOwnership(userId, nodeId);
        if (!checkResult.isSuccess()) {
            return Result.error(checkResult.getMessage());
        }

        // 查询未删除的记录
        LambdaQueryWrapper<NodeContent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeContent::getNodeId, nodeId)
                .eq(NodeContent::getDeleted, 0);
        NodeContent existing = contentMapper.selectOne(wrapper);

        if (existing != null) {
            String content = existing.getContent();
            if (content != null && !content.isEmpty()) {
                // 删除 MinIO 中的文件
                deleteMinioFiles(content);
            }

            // 直接物理删除，不使用逻辑删除
            contentMapper.deleteById(existing.getId());
            log.info("物理删除节点内容：nodeId={}, contentId={}", nodeId, existing.getId());
        } else {
            log.warn("节点内容不存在，无需删除：nodeId={}", nodeId);
        }

        return Result.success("删除成功", null);
    }

    /**
     * 删除内容中引用的 MinIO 文件
     */
    private void deleteMinioFiles(String content) {
        try {
            // 匹配 Markdown 图片格式：![alt](url)
            Pattern imagePattern = Pattern.compile("!\\[([^\\]]*)]\\(([^)]+)\\)");
            Matcher imageMatcher = imagePattern.matcher(content);
            while (imageMatcher.find()) {
                String imageUrl = imageMatcher.group(2);
                deleteMinioFile(imageUrl, "images");
            }

            // 匹配 HTML 视频格式：<video><source src="url">
            Pattern videoPattern = Pattern.compile("<video[^>]*>\\s*<source\\s+src=\"([^\"]+)\"");
            Matcher videoMatcher = videoPattern.matcher(content);
            while (videoMatcher.find()) {
                String videoUrl = videoMatcher.group(1);
                deleteMinioFile(videoUrl, "videos");
            }

            // 匹配 HTML 图片格式：<img src="url">
            Pattern imgTagPattern = Pattern.compile("<img[^>]+src=\"([^\"]+)\"");
            Matcher imgTagMatcher = imgTagPattern.matcher(content);
            while (imgTagMatcher.find()) {
                String imgUrl = imgTagMatcher.group(1);
                deleteMinioFile(imgUrl, "images");
            }

        } catch (Exception e) {
            log.error("删除 MinIO 文件失败", e);
        }
    }

    /**
     * 删除单个 MinIO 文件
     */
    private void deleteMinioFile(String fileUrl, String folder) {
        try {
            // 解码 URL
            String decodedUrl = URLDecoder.decode(fileUrl, StandardCharsets.UTF_8);

            // 从 URL 中提取对象名称
            // URL 格式：http://host:port/bucket-name/folder/uuid.ext
            int bucketEndIndex = decodedUrl.indexOf("/", decodedUrl.indexOf("://") + 3);
            if (bucketEndIndex > 0) {
                String objectName = decodedUrl.substring(bucketEndIndex + 1);

                // 验证对象名称是否在正确的文件夹中
                if (objectName.startsWith(folder + "/")) {
                    log.info("删除 MinIO 文件：bucket={}, object={}", "knowledge-images", objectName);
                    minioClient.removeObject(
                            RemoveObjectArgs.builder()
                                    .bucket("knowledge-images")
                                    .object(objectName)
                                    .build()
                    );
                    log.info("成功删除 MinIO 文件：{}", objectName);
                }
            }
        } catch (Exception e) {
            log.error("删除 MinIO 文件失败：url={}, folder={}", fileUrl, folder, e);
        }
    }



    /**
     * 验证用户是否拥有该节点
     */
    private Result<Void> checkNodeOwnership(Long userId, Long nodeId) {
        KnowledgeNode node = nodeMapper.selectById(nodeId);
        if (node == null) {
            return Result.error("节点不存在");
        }
        if (!node.getUserId().equals(userId)) {
            return Result.error("无权操作该节点");
        }
        return Result.success(null);
    }
}
