package com.yuemo.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NodeRequest {

    @NotBlank(message = "节点名称不能为空")
    @Size(min = 1, max = 30, message = "节点名称长度1-30位")
    private String name;

    private Long parentId;

    private Integer sortOrder;
}
