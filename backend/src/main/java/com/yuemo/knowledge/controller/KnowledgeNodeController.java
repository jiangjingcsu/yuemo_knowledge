package com.yuemo.knowledge.controller;

import com.yuemo.knowledge.constant.ApiConstants;
import com.yuemo.knowledge.dto.NodeRequest;
import com.yuemo.knowledge.service.KnowledgeNodeService;
import com.yuemo.knowledge.util.UserContext;
import com.yuemo.knowledge.vo.NodeVO;
import com.yuemo.knowledge.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "知识节点接口")
@RestController
@RequestMapping(ApiConstants.NODE)
@RequiredArgsConstructor
@Validated
public class KnowledgeNodeController {

    private final KnowledgeNodeService nodeService;

    @Operation(summary = "获取节点（通用）")
    @GetMapping(ApiConstants.NODE_GET_NODES)
    public Result<List<NodeVO>> getNodes(@RequestParam(required = false) Long parentId) {
        Long userId = UserContext.getUserId();
        return nodeService.getNodes(userId, parentId);
    }

    @Operation(summary = "添加节点")
    @PostMapping(ApiConstants.NODE_ADD)
    public Result<NodeVO> addNode(@Valid @RequestBody NodeRequest request) {
        Long userId = UserContext.getUserId();
        return nodeService.addNode(userId, request);
    }

    @Operation(summary = "更新节点")
    @PutMapping(ApiConstants.NODE_UPDATE)
    public Result<NodeVO> updateNode(@PathVariable Long id, @Valid @RequestBody NodeRequest request) {
        Long userId = UserContext.getUserId();
        return nodeService.updateNode(userId, id, request);
    }

    @Operation(summary = "删除节点")
    @DeleteMapping(ApiConstants.NODE_DELETE)
    public Result<Void> deleteNode(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        return nodeService.deleteNode(userId, id);
    }

    @Operation(summary = "添加父节点")
    @PostMapping(ApiConstants.NODE_ADD_PARENT)
    public Result<NodeVO> addParentNode(@PathVariable Long id, @Valid @RequestBody NodeRequest request) {
        Long userId = UserContext.getUserId();
        return nodeService.addParentNode(userId, id, request);
    }

    @Operation(summary = "清除缓存")
    @PostMapping(ApiConstants.NODE_CLEAR_CACHE)
    public Result<Void> clearCache() {
        Long userId = UserContext.getUserId();
        return nodeService.clearCache(userId);
    }
}
