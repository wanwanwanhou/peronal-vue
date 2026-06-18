-- ============================================================
-- 校园活动发布与报名系统 - 数据库初始化脚本
-- 数据库：campus_activity
-- 字符集：utf8mb4
-- 排序规则：utf8mb4_unicode_ci
-- 说明：仅包含表结构，无具体数据
-- ============================================================

CREATE DATABASE IF NOT EXISTS `campus_activity`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `campus_activity`;

-- ============================================================
-- 1. 用户表
-- ============================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL                COMMENT '用户名',
    `password`    VARCHAR(255) NOT NULL                COMMENT '密码（BCrypt加密）',
    `real_name`   VARCHAR(50)  DEFAULT NULL            COMMENT '真实姓名',
    `student_id`  VARCHAR(30)  DEFAULT NULL            COMMENT '学号',
    `phone`       VARCHAR(20)  DEFAULT NULL            COMMENT '手机号',
    `email`       VARCHAR(100) DEFAULT NULL            COMMENT '邮箱',
    `avatar`      VARCHAR(500) DEFAULT NULL            COMMENT '头像URL',
    `role`        TINYINT      NOT NULL DEFAULT 0      COMMENT '角色：0-普通用户 1-组织者 2-管理员',
    `status`      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：0-禁用 1-启用',
    `deleted`     TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除：0-未删除 1-已删除',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_student_id` (`student_id`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================================
-- 2. 活动分类表
-- ============================================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`        VARCHAR(50)  NOT NULL                COMMENT '分类名称',
    `description` VARCHAR(255) DEFAULT NULL            COMMENT '分类描述',
    `sort`        INT          NOT NULL DEFAULT 0      COMMENT '排序权重（越小越靠前）',
    `status`      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：0-禁用 1-启用',
    `deleted`     TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除：0-未删除 1-已删除',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`),
    KEY `idx_status` (`status`),
    KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动分类表';

-- ============================================================
-- 3. 活动表
-- ============================================================
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity` (
    `id`                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '活动ID',
    `title`                VARCHAR(100) NOT NULL                COMMENT '活动标题',
    `poster`               VARCHAR(500) DEFAULT NULL            COMMENT '活动海报URL',
    `category_id`          BIGINT       NOT NULL                COMMENT '分类ID',
    `description`          TEXT         DEFAULT NULL            COMMENT '活动描述（富文本HTML）',
    `location`             VARCHAR(255) NOT NULL                COMMENT '活动地点',
    `max_participants`     INT          NOT NULL DEFAULT 0      COMMENT '最大参与人数（0表示无限制）',
    `current_participants` INT          NOT NULL DEFAULT 0      COMMENT '当前已通过报名人数',
    `start_time`           DATETIME     NOT NULL                COMMENT '活动开始时间',
    `end_time`             DATETIME     NOT NULL                COMMENT '活动结束时间',
    `registration_start`   DATETIME     NOT NULL                COMMENT '报名开始时间',
    `registration_end`     DATETIME     NOT NULL                COMMENT '报名截止时间',
    `status`               TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0-待审核 1-进行中 2-已结束 3-已取消 4-审核不通过',
    `publisher_id`         BIGINT       NOT NULL                COMMENT '发布者用户ID',
    `audit_remark`         VARCHAR(500) DEFAULT NULL            COMMENT '审核备注/驳回原因',
    `deleted`              TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除：0-未删除 1-已删除',
    `create_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_publisher_id` (`publisher_id`),
    KEY `idx_status` (`status`),
    KEY `idx_start_time` (`start_time`),
    KEY `idx_registration_end` (`registration_end`),
    CONSTRAINT `fk_activity_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`),
    CONSTRAINT `fk_activity_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动表';

-- ============================================================
-- 4. 报名表
-- ============================================================
DROP TABLE IF EXISTS `registration`;
CREATE TABLE `registration` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '报名记录ID',
    `activity_id`  BIGINT       NOT NULL                COMMENT '活动ID',
    `user_id`      BIGINT       NOT NULL                COMMENT '用户ID',
    `remark`       VARCHAR(255) DEFAULT NULL            COMMENT '报名备注',
    `status`       TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0-待确认 1-已通过 2-已拒绝 3-已取消',
    `audit_remark` VARCHAR(500) DEFAULT NULL            COMMENT '审核备注/拒绝原因',
    `deleted`      TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除：0-未删除 1-已删除',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
    KEY `idx_activity_id` (`activity_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_registration_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`),
    CONSTRAINT `fk_registration_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报名表';

-- ============================================================
-- 5. 通知表
-- ============================================================
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `user_id`     BIGINT       NOT NULL                COMMENT '接收用户ID',
    `title`       VARCHAR(100) NOT NULL                COMMENT '通知标题',
    `content`     TEXT         DEFAULT NULL            COMMENT '通知内容',
    `type`        TINYINT      NOT NULL DEFAULT 0      COMMENT '类型：0-系统通知 1-审核通知 2-提醒通知',
    `is_read`     TINYINT      NOT NULL DEFAULT 0      COMMENT '是否已读：0-未读 1-已读',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_type` (`type`),
    KEY `idx_is_read` (`is_read`),
    CONSTRAINT `fk_notification_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';

-- 添加管理员：admin / admin123
INSERT INTO `user` (`username`, `password`, `real_name`, `student_id`, `phone`, `email`, `role`, `status`)
VALUES (
    'admin',
    '$2b$10$Gf8k.gWo1qZ7F5cu4SdyBuqHUTWYDNS4qEa4VCxaowx869McIJSPe',
    '系统管理员',
    '2020001',
    '13800138000',
    'admin@campus.edu.cn',
    2,
    1
);

