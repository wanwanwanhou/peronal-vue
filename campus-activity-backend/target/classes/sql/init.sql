-- ============================================
-- 校园活动发布与报名系统 - 数据库初始化脚本
-- 使用前请先手动创建数据库:
--   CREATE DATABASE campus_activity DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- ============================================

-- ----------------------------
-- 1. 用户表
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username`      VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`      VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    `real_name`     VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    `student_id`    VARCHAR(30)  DEFAULT NULL COMMENT '学号',
    `phone`         VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `email`         VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar`        VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `role`          TINYINT      NOT NULL DEFAULT 0 COMMENT '角色: 0-普通用户, 1-活动组织者, 2-管理员',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删, 1-已删',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_student_id` (`student_id`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- 2. 活动分类表
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name`          VARCHAR(50)  NOT NULL COMMENT '分类名称',
    `description`   VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
    `sort`          INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动分类表';

-- ----------------------------
-- 3. 活动表
-- ----------------------------
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title`           VARCHAR(200) NOT NULL COMMENT '活动标题',
    `poster`          VARCHAR(500) DEFAULT NULL COMMENT '活动海报URL',
    `category_id`     BIGINT       DEFAULT NULL COMMENT '分类ID',
    `description`     TEXT         COMMENT '活动描述(富文本)',
    `location`        VARCHAR(255) DEFAULT NULL COMMENT '活动地点',
    `max_participants` INT         NOT NULL DEFAULT 0 COMMENT '最大参与人数(0表示不限)',
    `current_participants` INT     NOT NULL DEFAULT 0 COMMENT '当前参与人数',
    `start_time`      DATETIME     NOT NULL COMMENT '活动开始时间',
    `end_time`        DATETIME     NOT NULL COMMENT '活动结束时间',
    `registration_start` DATETIME  DEFAULT NULL COMMENT '报名开始时间',
    `registration_end`   DATETIME  DEFAULT NULL COMMENT '报名截止时间',
    `status`          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核, 1-进行中, 2-已结束, 3-已取消, 4-审核不通过',
    `publisher_id`    BIGINT       NOT NULL COMMENT '发布者ID',
    `audit_remark`    VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `deleted`         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_publisher` (`publisher_id`),
    KEY `idx_status` (`status`),
    KEY `idx_start_time` (`start_time`),
    KEY `idx_registration` (`registration_start`, `registration_end`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动表';

-- ----------------------------
-- 4. 报名表
-- ----------------------------
DROP TABLE IF EXISTS `registration`;
CREATE TABLE `registration` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `activity_id`   BIGINT       NOT NULL COMMENT '活动ID',
    `user_id`       BIGINT       NOT NULL COMMENT '用户ID',
    `remark`        VARCHAR(500) DEFAULT NULL COMMENT '报名备注',
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态: 0-待确认, 1-已通过, 2-已拒绝, 3-已取消',
    `audit_remark`  VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报名表';

-- ----------------------------
-- 5. 通知/消息表
-- ----------------------------
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`       BIGINT       NOT NULL COMMENT '接收用户ID',
    `title`         VARCHAR(200) NOT NULL COMMENT '消息标题',
    `content`       TEXT         COMMENT '消息内容',
    `type`          TINYINT      NOT NULL DEFAULT 0 COMMENT '类型: 0-系统通知, 1-审核结果, 2-活动提醒',
    `is_read`       TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_read` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';

-- ----------------------------
-- 初始化数据
-- ----------------------------
INSERT INTO `category` (`name`, `description`, `sort`) VALUES
('学术讲座', '学术讲座、论坛、研讨会等活动', 1),
('文体竞赛', '体育、文艺比赛等活动', 2),
('社团活动', '各社团组织的日常活动', 3),
('志愿服务', '志愿者、公益类活动', 4),
('就业创业', '招聘会、创业指导等活动', 5),
('其他', '其他类型的校园活动', 99);
