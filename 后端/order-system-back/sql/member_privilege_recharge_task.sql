-- 会员权益库、储值规则、任务管理 建表脚本
-- 执行前请确保已创建数据库并 USE order_system; 或先执行 init.sql 中的库创建部分
-- 可与 init.sql 同库执行，也可单独在已有 order_system 库中执行

USE order_system;

-- ---------- 1. 权益库表 ----------
CREATE TABLE IF NOT EXISTS `member_privilege` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(64) NOT NULL COMMENT '权益名称',
  `icon` LONGTEXT COMMENT '图标(base64)',
  `type` VARCHAR(32) NOT NULL DEFAULT 'discount' COMMENT '类型：discount-折扣, service-服务, gift-礼品',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
  `detail_text` TEXT COMMENT '详情文案',
  `related_coupon_id` BIGINT DEFAULT NULL COMMENT '关联优惠券ID',
  `related_discount` DECIMAL(5,2) DEFAULT NULL COMMENT '关联折扣',
  `is_active` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-否，1-是',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员权益库';

-- ---------- 2. 储值规则表 ----------
CREATE TABLE IF NOT EXISTS `recharge_package` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
  `actual_amount` DECIMAL(10,2) NOT NULL COMMENT '到账金额',
  `gift_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '赠送金额',
  `tag` VARCHAR(32) DEFAULT NULL COMMENT '标签文案',
  `is_active` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-否，1-是',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_is_active_sort` (`is_active`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='储值规则';

-- ---------- 3. 任务管理表 ----------
CREATE TABLE IF NOT EXISTS `member_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(64) NOT NULL COMMENT '任务名称',
  `type` VARCHAR(32) NOT NULL DEFAULT 'profile' COMMENT '类型：profile-资料, invite-邀请, daily_order-每日下单, share-分享, review-评价',
  `reward_points` INT NOT NULL DEFAULT 0 COMMENT '奖励积分',
  `jump_url` VARCHAR(255) DEFAULT NULL COMMENT '跳转链接',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
  `is_active` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-否，1-是',
  `daily_limit` INT NOT NULL DEFAULT 1 COMMENT '每日次数上限',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员任务';
