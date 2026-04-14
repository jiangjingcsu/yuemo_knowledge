package com.yuemo.knowledge.service;

import com.yuemo.knowledge.vo.Result;

public interface NodeContentService {

    Result<String> getContent(Long userId, Long nodeId);

    Result<Void> saveContent(Long userId, Long nodeId, String content);

    Result<Void> deleteContent(Long userId, Long nodeId);


}
