package com.yuemo.knowledge.service;

import com.yuemo.knowledge.dto.NodeRequest;
import com.yuemo.knowledge.vo.NodeVO;
import com.yuemo.knowledge.vo.Result;

import java.util.List;

public interface KnowledgeNodeService {

    Result<List<NodeVO>> getNodes(Long userId, Long parentId);

    Result<NodeVO> addNode(Long userId, NodeRequest request);

    Result<NodeVO> updateNode(Long userId, Long id, NodeRequest request);

    Result<Void> deleteNode(Long userId, Long id);

    Result<NodeVO> addParentNode(Long userId, Long nodeId, NodeRequest request);

    Result<Void> clearCache(Long userId);
}
