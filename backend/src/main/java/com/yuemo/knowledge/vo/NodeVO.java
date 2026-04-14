package com.yuemo.knowledge.vo;

import lombok.Data;

@Data
public class NodeVO {

    private Long id;

    private String name;

    private Long parentId;

    private Integer level;

    private Integer sortOrder;

    private Boolean hasChildren;
}
