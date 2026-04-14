-- ============================================
-- 知识库系统数据库结构脚本
-- 适用于 MySQL 8.0+
-- 创建时间: 20260414100000
-- ============================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS knowledge_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE knowledge_db;

-- ============================================
-- Table: user (用户表)
-- ============================================
DROP TABLE IF EXISTS user;

CREATE TABLE user (
    id BIGINT AUTO_INCREMENT COMMENT '用户ID，主键' PRIMARY KEY,
    username VARCHAR(50) NOT NULL COMMENT '用户名，唯一',
    email VARCHAR(100) NOT NULL COMMENT '邮箱，唯一',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    KEY idx_status (status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- Table: knowledge_node (知识节点表)
-- ============================================
DROP TABLE IF EXISTS knowledge_node;

CREATE TABLE knowledge_node (
    id BIGINT AUTO_INCREMENT COMMENT '节点ID，主键' PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    name VARCHAR(200) NOT NULL COMMENT '节点名称',
    parent_id BIGINT NOT NULL DEFAULT 0 COMMENT '父节点ID，0表示根节点',
    level INT NOT NULL DEFAULT 1 COMMENT '节点层级，1-根节点，2-二级节点，以此类推',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序顺序',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    KEY idx_user_id (user_id),
    KEY idx_parent_id (parent_id),
    KEY idx_level (level),
    KEY idx_user_parent (user_id, parent_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识节点表';

-- ============================================
-- Table: node_content (节点内容表)
-- ============================================
DROP TABLE IF EXISTS node_content;

CREATE TABLE node_content (
    id BIGINT AUTO_INCREMENT COMMENT '内容ID，主键' PRIMARY KEY,
    node_id BIGINT NOT NULL COMMENT '所属节点ID',
    content TEXT NOT NULL COMMENT '节点内容（Markdown格式）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    KEY idx_node_id (node_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='节点内容表';

-- ============================================
-- 初始化数据（可选）
-- ============================================

-- 插入测试用户（密码为 123456 的 BCrypt 加密结果，仅用于测试环境）
-- 实际部署时请删除或修改此测试数据
-- INSERT INTO user (username, email, password, status) VALUES
--     ('admin', 'admin@example.com', '$2a$10$XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX', 1);
