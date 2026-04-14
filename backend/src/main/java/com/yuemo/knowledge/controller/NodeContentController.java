package com.yuemo.knowledge.controller;

import com.yuemo.knowledge.constant.ApiConstants;
import com.yuemo.knowledge.dto.ContentRequest;
import com.yuemo.knowledge.service.FileUploadService;
import com.yuemo.knowledge.service.NodeContentService;
import com.yuemo.knowledge.util.UserContext;
import com.yuemo.knowledge.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "节点内容接口")
@RestController
@RequestMapping(ApiConstants.NODE_CONTENT)
@RequiredArgsConstructor
@Validated
@Slf4j
public class NodeContentController {

    private final NodeContentService contentService;
    private final FileUploadService fileUploadService;

    @Operation(summary = "获取节点内容")
    @GetMapping(ApiConstants.NODE_CONTENT_GET)
    public Result<String> getContent(@PathVariable Long nodeId) {
        Long userId = UserContext.getUserId();
        return contentService.getContent(userId, nodeId);
    }

    @Operation(summary = "上传图片")
    @PostMapping(ApiConstants.NODE_CONTENT_UPLOAD_IMAGE)
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.error("上传文件不能为空");
            }
            String imageUrl = fileUploadService.uploadImage(file);
            return Result.success("上传成功", imageUrl);
        } catch (IllegalArgumentException e) {
            log.error("参数错误：", e);
            return Result.error("参数错误：" + e.getMessage());
        } catch (Exception e) {
            log.error("上传失败：", e);
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    @Operation(summary = "上传视频")
    @PostMapping(ApiConstants.NODE_CONTENT_UPLOAD_VIDEO)
    public Result<String> uploadVideo(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.error("上传文件不能为空");
            }
            String videoUrl = fileUploadService.uploadVideo(file);
            return Result.success("上传成功", videoUrl);
        } catch (IllegalArgumentException e) {
            log.error("参数错误：", e);
            return Result.error("参数错误：" + e.getMessage());
        } catch (Exception e) {
            log.error("上传失败：", e);
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    @Operation(summary = "保存节点内容")
    @PostMapping(ApiConstants.NODE_CONTENT_SAVE)
    public Result<Void> saveContent(@PathVariable Long nodeId, @RequestBody ContentRequest request) {
        Long userId = UserContext.getUserId();
        return contentService.saveContent(userId, nodeId, request.getContent());
    }

    @Operation(summary = "删除节点内容")
    @DeleteMapping(ApiConstants.NODE_CONTENT_DELETE)
    public Result<Void> deleteContent(@PathVariable Long nodeId) {
        Long userId = UserContext.getUserId();
        return contentService.deleteContent(userId, nodeId);
    }


}
