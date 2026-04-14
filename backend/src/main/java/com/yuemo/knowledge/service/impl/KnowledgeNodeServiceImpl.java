package com.yuemo.knowledge.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yuemo.knowledge.constant.ResultCode;
import com.yuemo.knowledge.dto.NodeRequest;
import com.yuemo.knowledge.entity.KnowledgeNode;
import com.yuemo.knowledge.entity.NodeContent;
import com.yuemo.knowledge.exception.BusinessException;
import com.yuemo.knowledge.mapper.KnowledgeNodeMapper;
import com.yuemo.knowledge.mapper.NodeContentMapper;
import com.yuemo.knowledge.service.KnowledgeNodeService;
import com.yuemo.knowledge.service.NodeContentService;
import com.yuemo.knowledge.vo.NodeVO;
import com.yuemo.knowledge.vo.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeNodeServiceImpl implements KnowledgeNodeService {

    private final KnowledgeNodeMapper nodeMapper;
    private final StringRedisTemplate redisTemplate;
    private final NodeContentMapper contentMapper;
    private final NodeContentService contentService;

    private static final String CACHE_KEY_PREFIX = "knowledge:tree:";
    private static final long CACHE_EXPIRE_MINUTES = 30;

    @Override
    public Result<List<NodeVO>> getNodes(Long userId, Long parentId) {
        // 判断是查询根节点还是查询子节点
        boolean isRootQuery = parentId == null || parentId == 0L;

        // 如果是查询根节点，先查缓存
        if (isRootQuery) {
            String cacheKey = CACHE_KEY_PREFIX + userId;
            String cachedData = redisTemplate.opsForValue().get(cacheKey);
            if (StrUtil.isNotBlank(cachedData)) {
                log.debug("缓存命中：userId={}", userId);
                List<NodeVO> cachedTree = JSONUtil.toList(cachedData, NodeVO.class);
                // 确保缓存数据中包含 hasChildren 字段
                cachedTree.forEach(vo -> {
                    if (vo.getHasChildren() == null) {
                        vo.setHasChildren(false);
                    }
                });
                return Result.success(cachedTree);
            }
        }

        // 查询数据库
        log.debug("查询节点：userId={}, parentId={}, isRootQuery={}", userId, parentId, isRootQuery);
        LambdaQueryWrapper<KnowledgeNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeNode::getUserId, userId)
                .eq(KnowledgeNode::getDeleted, 0)
                .orderByAsc(KnowledgeNode::getSortOrder);

        if (isRootQuery) {
            wrapper.eq(KnowledgeNode::getLevel, 1);
        } else {
            wrapper.eq(KnowledgeNode::getParentId, parentId);
        }

        List<KnowledgeNode> nodes = nodeMapper.selectList(wrapper);

        // 批量查询子节点存在情况
        List<Long> nodeIds = nodes.stream().map(KnowledgeNode::getId).collect(Collectors.toList());
        Map<Long, Boolean> hasChildrenMap = batchCheckHasChildren(nodeIds, userId);

        List<NodeVO> result = nodes.stream().map(node -> {
            NodeVO vo = new NodeVO();
            vo.setId(node.getId());
            vo.setName(node.getName());
            vo.setParentId(node.getParentId());
            vo.setLevel(node.getLevel());
            vo.setSortOrder(node.getSortOrder());
            vo.setHasChildren(hasChildrenMap.getOrDefault(node.getId(), false));
            return vo;
        }).collect(Collectors.toList());

        // 如果是查询根节点，写入缓存
        if (isRootQuery && !result.isEmpty()) {
            String cacheKey = CACHE_KEY_PREFIX + userId;
            String jsonData = JSONUtil.toJsonStr(result);
            redisTemplate.opsForValue().set(cacheKey, jsonData, CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
            log.debug("缓存已写入：key={}, 数据量={}", cacheKey, result.size());
        }

        return Result.success(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<NodeVO> addNode(Long userId, NodeRequest request) {
        KnowledgeNode node = new KnowledgeNode();
        node.setUserId(userId);
        node.setName(request.getName());
        node.setParentId(request.getParentId() != null ? request.getParentId() : 0L);
        node.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);

        if (request.getParentId() == null || request.getParentId() == 0) {
            node.setLevel(1);
        } else {
            KnowledgeNode parent = nodeMapper.selectById(request.getParentId());
            if (parent == null) {
                throw new BusinessException(ResultCode.NODE_PARENT_NOT_FOUND);
            }
            node.setLevel(parent.getLevel() + 1);
        }

        nodeMapper.insert(node);

        // 清除缓存
        clearCacheInternal(userId);

        NodeVO vo = new NodeVO();
        vo.setId(node.getId());
        vo.setName(node.getName());
        vo.setParentId(node.getParentId());
        vo.setLevel(node.getLevel());
        vo.setSortOrder(node.getSortOrder());
        vo.setHasChildren(false);

        return Result.success("添加成功", vo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<NodeVO> updateNode(Long userId, Long id, NodeRequest request) {
        KnowledgeNode node = nodeMapper.selectById(id);
        if (node == null) {
            throw new BusinessException(ResultCode.NODE_NOT_FOUND);
        }
        if (!node.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NODE_NO_PERMISSION);
        }

        node.setName(request.getName());
        if (request.getSortOrder() != null) {
            node.setSortOrder(request.getSortOrder());
        }
        nodeMapper.updateById(node);

        // 清除缓存
        clearCacheInternal(userId);

        NodeVO vo = new NodeVO();
        vo.setId(node.getId());
        vo.setName(node.getName());
        vo.setParentId(node.getParentId());
        vo.setLevel(node.getLevel());
        vo.setSortOrder(node.getSortOrder());
        // 重新查询是否有子节点
        Map<Long, Boolean> hasChildrenMap = batchCheckHasChildren(List.of(node.getId()), userId);
        vo.setHasChildren(hasChildrenMap.getOrDefault(node.getId(), false));

        return Result.success("更新成功", vo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteNode(Long userId, Long id) {
        KnowledgeNode node = nodeMapper.selectById(id);
        if (node == null) {
            throw new BusinessException(ResultCode.NODE_NOT_FOUND);
        }
        if (!node.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NODE_NO_PERMISSION);
        }

        deleteNodeRecursive(id, userId);

        // 清除缓存
        clearCacheInternal(userId);

        return Result.success("删除成功", null);
    }

    private void deleteNodeRecursive(Long parentId, Long userId) {
        LambdaQueryWrapper<KnowledgeNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeNode::getParentId, parentId);
        List<KnowledgeNode> children = nodeMapper.selectList(wrapper);
        for (KnowledgeNode child : children) {
            if (!child.getUserId().equals(userId)) {
                throw new BusinessException(ResultCode.NODE_NO_PERMISSION);
            }
            deleteNodeRecursive(child.getId(), userId);
        }

        // 删除节点关联的内容（会同时删除 MinIO 中的文件）
        LambdaQueryWrapper<NodeContent> contentWrapper = new LambdaQueryWrapper<>();
        contentWrapper.eq(NodeContent::getNodeId, parentId);
        List<NodeContent> contents = contentMapper.selectList(contentWrapper);
        for (NodeContent content : contents) {
            contentService.deleteContent(userId, parentId);
            log.info("已删除节点内容：nodeId={}, contentId={}", parentId, content.getId());
        }

        nodeMapper.deleteById(parentId);
    }

    /**
     * 清除用户知识树缓存
     */
    private void clearCacheInternal(Long userId) {
        String cacheKey = CACHE_KEY_PREFIX + userId;
        redisTemplate.delete(cacheKey);
        log.debug("缓存已清除：key={}", cacheKey);
    }

    @Override
    public Result<Void> clearCache(Long userId) {
        clearCacheInternal(userId);
        log.info("用户手动清除缓存：userId={}", userId);
        return Result.success("缓存清除成功", null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<NodeVO> addParentNode(Long userId, Long nodeId, NodeRequest request) {
        KnowledgeNode node = nodeMapper.selectById(nodeId);
        if (node == null) {
            throw new BusinessException(ResultCode.NODE_NOT_FOUND);
        }
        if (!node.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NODE_NO_PERMISSION);
        }

        Long oldParentId = node.getParentId();
        Integer oldLevel = node.getLevel();

        KnowledgeNode newParent = new KnowledgeNode();
        newParent.setUserId(userId);
        newParent.setName(request.getName());
        newParent.setParentId(oldParentId);
        newParent.setLevel(oldLevel);
        newParent.setSortOrder(node.getSortOrder());

        nodeMapper.insert(newParent);

        node.setParentId(newParent.getId());
        node.setLevel(oldLevel + 1);
        nodeMapper.updateById(node);

        updateChildrenLevel(nodeId, oldLevel + 1);

        clearCache(userId);

        NodeVO vo = new NodeVO();
        vo.setId(newParent.getId());
        vo.setName(newParent.getName());
        vo.setParentId(newParent.getParentId());
        vo.setLevel(newParent.getLevel());
        vo.setSortOrder(newParent.getSortOrder());
        vo.setHasChildren(true); // 新添加的父节点肯定有子节点（当前节点）

        return Result.success("添加父节点成功", vo);
    }

    private void updateChildrenLevel(Long parentId, Integer newLevel) {
        LambdaQueryWrapper<KnowledgeNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeNode::getParentId, parentId);
        List<KnowledgeNode> children = nodeMapper.selectList(wrapper);
        for (KnowledgeNode child : children) {
            child.setLevel(newLevel);
            nodeMapper.updateById(child);
            updateChildrenLevel(child.getId(), newLevel + 1);
        }
    }

    /**
     * 批量判断节点是否有子节点
     */
    private Map<Long, Boolean> batchCheckHasChildren(List<Long> nodeIds, Long userId) {
        if (nodeIds == null || nodeIds.isEmpty()) {
            return new HashMap<>();
        }

        // 查询所有节点的子节点存在情况
        LambdaQueryWrapper<KnowledgeNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeNode::getUserId, userId)
                .in(KnowledgeNode::getParentId, nodeIds)
                .eq(KnowledgeNode::getDeleted, 0); // 添加逻辑删除条件

        // 只查询父ID，去重
        wrapper.select(KnowledgeNode::getParentId)
                .groupBy(KnowledgeNode::getParentId);

        List<KnowledgeNode> result = nodeMapper.selectList(wrapper);
        Set<Long> parentIdsWithChildren = result.stream()
                .map(KnowledgeNode::getParentId)
                .collect(Collectors.toSet());

        // 构建结果映射
        Map<Long, Boolean> hasChildrenMap = new HashMap<>();
        for (Long nodeId : nodeIds) {
            hasChildrenMap.put(nodeId, parentIdsWithChildren.contains(nodeId));
        }

        return hasChildrenMap;
    }
} 
