-- =========================================================
-- 点餐系统「完整初始化」脚本（v2，单文件独立版）
-- 新环境仅执行本文件即可完成初始化，不依赖其它 SQL 文件
-- =========================================================

CREATE DATABASE IF NOT EXISTS order_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE order_system;

-- ---------- 1. 用户 ----------
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `phone` VARCHAR(11) NOT NULL,
  `nickname` VARCHAR(50) DEFAULT NULL,
  `avatar` LONGTEXT,
  `gender` TINYINT DEFAULT 0,
  `birthday` DATE DEFAULT NULL,
  `no_password_pay` TINYINT NOT NULL DEFAULT 0 COMMENT '0-关闭，1-开启',
  `level` INT NOT NULL DEFAULT 1,
  `current_exp` INT NOT NULL DEFAULT 0,
  `next_level_exp` INT NOT NULL DEFAULT 1000,
  `points` INT NOT NULL DEFAULT 0,
  `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `total_recharge` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `total_spent` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `consecutive_checkin_days` INT NOT NULL DEFAULT 0,
  `wheel_free_spins` INT NOT NULL DEFAULT 0,
  `is_banned` TINYINT NOT NULL DEFAULT 0,
  `last_login_at` DATETIME DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_address` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `name` VARCHAR(50) NOT NULL,
  `phone` VARCHAR(11) NOT NULL,
  `province` VARCHAR(50) NOT NULL,
  `city` VARCHAR(50) NOT NULL,
  `district` VARCHAR(50) NOT NULL,
  `address` VARCHAR(200) NOT NULL,
  `is_default` TINYINT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 2. 系统权限 ----------
CREATE TABLE IF NOT EXISTS `role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `code` VARCHAR(50) NOT NULL,
  `description` VARCHAR(200) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `code` VARCHAR(100) NOT NULL,
  `type` TINYINT NOT NULL COMMENT '1-菜单，2-按钮',
  `parent_id` BIGINT DEFAULT NULL,
  `path` VARCHAR(200) DEFAULT NULL,
  `icon` LONGTEXT,
  `sort` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code` (`code`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `role_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `role_id` BIGINT NOT NULL,
  `permission_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `admin` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `password` VARCHAR(100) NOT NULL,
  `nickname` VARCHAR(50) DEFAULT NULL,
  `avatar` LONGTEXT,
  `phone` VARCHAR(11) DEFAULT NULL,
  `role_id` BIGINT NOT NULL,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `last_login_at` DATETIME DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 3. 商品 ----------
CREATE TABLE IF NOT EXISTS `product_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `icon` LONGTEXT,
  `sort` INT NOT NULL DEFAULT 0,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `product_count` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `category_id` BIGINT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `image` LONGTEXT,
  `images` LONGTEXT,
  `description` TEXT,
  `original_price` DECIMAL(10,2) NOT NULL,
  `current_price` DECIMAL(10,2) NOT NULL,
  `specs` TEXT,
  `extras` TEXT,
  `stock` INT NOT NULL DEFAULT 0,
  `sales` INT NOT NULL DEFAULT 0,
  `version` INT NOT NULL DEFAULT 0,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `sort` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product_category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 4. 订单 ----------
CREATE TABLE IF NOT EXISTS `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(32) NOT NULL,
  `user_id` BIGINT NOT NULL,
  `type` VARCHAR(20) NOT NULL COMMENT 'dine_in/takeaway/delivery',
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending',
  `total_amount` DECIMAL(10,2) NOT NULL,
  `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `pay_amount` DECIMAL(10,2) NOT NULL,
  `user_coupon_id` BIGINT DEFAULT NULL,
  `coupon_id` BIGINT DEFAULT NULL,
  `address_snapshot` VARCHAR(500) DEFAULT NULL,
  `table_no` VARCHAR(20) DEFAULT NULL,
  `people_count` INT DEFAULT NULL,
  `delivery_time` VARCHAR(100) DEFAULT NULL,
  `pay_method` VARCHAR(20) DEFAULT NULL,
  `pay_transaction_id` VARCHAR(64) DEFAULT NULL,
  `cancel_reason` VARCHAR(200) DEFAULT NULL,
  `refund_reason` VARCHAR(200) DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `campaign_id` BIGINT DEFAULT NULL COMMENT '关联的活动ID',
  `campaign_reward_snapshot` TEXT DEFAULT NULL COMMENT '活动奖励快照JSON',
  `paid_at` DATETIME DEFAULT NULL,
  `completed_at` DATETIME DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_order_user` (`user_id`),
  KEY `idx_order_campaign` (`campaign_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL,
  `product_id` BIGINT NOT NULL,
  `product_name` VARCHAR(100) NOT NULL,
  `product_image` LONGTEXT,
  `spec` VARCHAR(100) DEFAULT NULL,
  `extras` VARCHAR(500) DEFAULT NULL,
  `quantity` INT NOT NULL,
  `price` DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_item_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 5. 营销 ----------
CREATE TABLE IF NOT EXISTS `coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `type` TINYINT NOT NULL COMMENT '1-cash，2-discount，3-free_delivery',
  `value` DECIMAL(10,2) NOT NULL,
  `min_spend` DECIMAL(10,2) NOT NULL,
  `valid_type` TINYINT NOT NULL COMMENT '1-days，2-range',
  `valid_days` INT DEFAULT NULL,
  `start_date` DATE DEFAULT NULL,
  `end_date` DATE DEFAULT NULL,
  `total_count` INT NOT NULL,
  `claimed_count` INT NOT NULL DEFAULT 0,
  `used_count` INT NOT NULL DEFAULT 0,
  `limit_per_user` INT NOT NULL DEFAULT 1,
  `channels` VARCHAR(200) NOT NULL,
  `version` INT NOT NULL DEFAULT 0,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `coupon_id` BIGINT NOT NULL,
  `status` VARCHAR(20) NOT NULL,
  `valid_start` DATETIME NOT NULL,
  `valid_end` DATETIME NOT NULL,
  `used_at` DATETIME DEFAULT NULL,
  `order_id` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `points_product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `image` LONGTEXT,
  `type` VARCHAR(20) NOT NULL,
  `related_coupon_id` BIGINT DEFAULT NULL,
  `related_product_id` BIGINT DEFAULT NULL,
  `points_price` INT NOT NULL,
  `cash_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `original_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `stock` INT NOT NULL DEFAULT 0,
  `limit_per_user` INT NOT NULL DEFAULT 1,
  `version` INT NOT NULL DEFAULT 0,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `points_exchange_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `product_id` BIGINT NOT NULL,
  `product_name_snapshot` VARCHAR(100) NOT NULL,
  `points_price` INT NOT NULL,
  `cash_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `status` VARCHAR(20) NOT NULL,
  `tracking_no` VARCHAR(100) DEFAULT NULL,
  `product_type` VARCHAR(20) DEFAULT NULL COMMENT 'coupon-虚拟券 physical-实物',
  `related_user_coupon_id` BIGINT DEFAULT NULL COMMENT '虚拟券兑换时发放的user_coupon记录ID',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_exchange_user` (`user_id`),
  KEY `idx_exchange_status` (`status`),
  KEY `idx_exchange_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `campaign` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL,
  `subtitle` VARCHAR(200) DEFAULT NULL,
  `cover_image` LONGTEXT,
  `type` VARCHAR(20) NOT NULL,
  `start_time` DATETIME NOT NULL,
  `end_time` DATETIME NOT NULL,
  `rules` TEXT,
  `reward` TEXT,
  `target_scope` VARCHAR(20) NOT NULL,
  `target_ids` VARCHAR(500) DEFAULT NULL,
  `tag` VARCHAR(50) DEFAULT NULL,
  `sort` INT NOT NULL DEFAULT 0,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `participant_count` INT NOT NULL DEFAULT 0,
  `page_views` INT NOT NULL DEFAULT 0,
  `per_user_limit` INT NOT NULL DEFAULT 1 COMMENT '每人参与上限',
  `max_participants` INT NOT NULL DEFAULT 0 COMMENT '总参与上限，0=不限',
  `min_spend` DECIMAL(10,2) DEFAULT NULL COMMENT '最低消费门槛',
  `fulfill_mode` VARCHAR(20) NOT NULL DEFAULT 'instant' COMMENT 'instant=立即发放/order_bind=下单生效',
  `rule_description` VARCHAR(500) DEFAULT NULL COMMENT '活动规则说明文本',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `campaign_participant` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `campaign_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'fulfilled' COMMENT 'fulfilled=已发放/pending=待下单/cancelled=已取消',
  `reward_points` INT DEFAULT NULL,
  `reward_coupon_id` BIGINT DEFAULT NULL,
  `reward_user_coupon_id` BIGINT DEFAULT NULL,
  `reward_gift_product_id` BIGINT DEFAULT NULL,
  `reward_discount_rate` DECIMAL(5,2) DEFAULT NULL,
  `order_id` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `checkin_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `cycle_type` VARCHAR(20) NOT NULL,
  `rules` TEXT NOT NULL,
  `allow_makeup` TINYINT NOT NULL DEFAULT 0,
  `makeup_cost` INT NOT NULL DEFAULT 0,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_checkin` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `checkin_date` DATE NOT NULL,
  `reward_points` INT NOT NULL DEFAULT 0,
  `reward_coupon_id` BIGINT DEFAULT NULL,
  `is_makeup` TINYINT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_checkin` (`user_id`,`checkin_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `wheel_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `sectors` TEXT NOT NULL,
  `free_spins` INT NOT NULL DEFAULT 0,
  `cost_per_spin` INT NOT NULL DEFAULT 0,
  `show_fake_winners` TINYINT NOT NULL DEFAULT 0,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `referral_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `inviter_reward_type` VARCHAR(20) NOT NULL,
  `inviter_reward_value` INT NOT NULL,
  `inviter_reward_coupon_id` BIGINT DEFAULT NULL,
  `invitee_reward_coupon_ids` VARCHAR(500) NOT NULL,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 6. 会员 ----------
CREATE TABLE IF NOT EXISTS `member_level_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `level` INT NOT NULL,
  `name` VARCHAR(50) NOT NULL,
  `required_exp` INT NOT NULL,
  `points_rate` DECIMAL(5,4) NOT NULL DEFAULT 0.0100,
  `card_bg_image` LONGTEXT,
  `privileges` VARCHAR(500) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `member_privilege` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `icon` LONGTEXT,
  `type` VARCHAR(20) NOT NULL COMMENT 'discount/gift',
  `description` VARCHAR(200) DEFAULT NULL,
  `detail_text` TEXT,
  `related_coupon_id` BIGINT DEFAULT NULL,
  `related_discount` DECIMAL(5,2) DEFAULT NULL,
  `min_level` INT NOT NULL DEFAULT 1 COMMENT '解锁所需最低等级',
  `claim_period` VARCHAR(20) NOT NULL DEFAULT 'monthly' COMMENT '领取周期：daily/weekly/monthly/once',
  `claim_limit` INT NOT NULL DEFAULT 1 COMMENT '每周期最多领取次数',
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `user_privilege_claim` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `privilege_id` BIGINT NOT NULL,
  `user_coupon_id` BIGINT DEFAULT NULL,
  `claimed_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_privilege` (`user_id`, `privilege_id`),
  KEY `idx_claimed_at` (`claimed_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户权益领取记录';

CREATE TABLE IF NOT EXISTS `recharge_package` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `pay_amount` DECIMAL(10,2) NOT NULL,
  `actual_amount` DECIMAL(10,2) NOT NULL,
  `gift_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `tag` VARCHAR(50) DEFAULT NULL,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `sort` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `member_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `type` VARCHAR(20) NOT NULL,
  `reward_points` INT NOT NULL,
  `jump_url` VARCHAR(200) DEFAULT NULL,
  `description` VARCHAR(500) DEFAULT NULL,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `daily_limit` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 7. 内容与评价 ----------
CREATE TABLE IF NOT EXISTS `banner` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) DEFAULT NULL,
  `image` LONGTEXT NOT NULL,
  `position` VARCHAR(32) NOT NULL DEFAULT 'home' COMMENT '位置：home/member/activity',
  `jump_url` VARCHAR(500) DEFAULT NULL,
  `sort` INT NOT NULL DEFAULT 0,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `feedback` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `type` TINYINT NOT NULL,
  `content` TEXT NOT NULL,
  `images` LONGTEXT,
  `contact` VARCHAR(50) DEFAULT NULL,
  `reply` TEXT,
  `reward_points` INT DEFAULT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `agreement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `key` VARCHAR(50) NOT NULL,
  `title` VARCHAR(100) NOT NULL,
  `content` TEXT NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_agreement_key` (`key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `rating` TINYINT NOT NULL,
  `tags` VARCHAR(200) DEFAULT NULL,
  `content` TEXT,
  `images` LONGTEXT,
  `reply` TEXT,
  `is_featured` TINYINT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `review_uk_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 8. 门店 ----------
CREATE TABLE IF NOT EXISTS `store_settings` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `logo` LONGTEXT,
  `phone` VARCHAR(20) NOT NULL,
  `address` VARCHAR(200) NOT NULL,
  `business_hours` VARCHAR(100) NOT NULL,
  `announcement` TEXT,
  `online_service_enabled` TINYINT NOT NULL DEFAULT 1,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 9. 日志 ----------
CREATE TABLE IF NOT EXISTS `points_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `type` TINYINT NOT NULL,
  `amount` INT NOT NULL,
  `points_before` INT DEFAULT NULL,
  `points_after` INT DEFAULT NULL,
  `reason` VARCHAR(200) NOT NULL,
  `operator_type` TINYINT NOT NULL,
  `operator_id` BIGINT DEFAULT NULL,
  `related_type` VARCHAR(50) DEFAULT NULL,
  `related_id` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `balance_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `type` TINYINT NOT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `balance_before` DECIMAL(10,2) DEFAULT NULL,
  `balance_after` DECIMAL(10,2) DEFAULT NULL,
  `reason` VARCHAR(200) NOT NULL,
  `operator_type` TINYINT NOT NULL,
  `operator_id` BIGINT DEFAULT NULL,
  `related_type` VARCHAR(50) DEFAULT NULL,
  `related_id` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- 初始数据 ----------
INSERT INTO `role` (`id`, `name`, `code`, `description`)
VALUES (1, '超级管理员', 'SUPER_ADMIN', '拥有所有权限')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

INSERT INTO `admin` (`username`, `password`, `nickname`, `role_id`, `is_active`)
SELECT 'admin', 'admin123', '超级管理员', 1, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `admin` WHERE `username` = 'admin' LIMIT 1);

INSERT INTO `member_level_config` (`level`, `name`, `required_exp`, `points_rate`, `card_bg_image`, `privileges`)
VALUES
  (1, '青铜会员', 0, 0.0100, NULL, '[]'),
  (2, '黄金会员', 1000, 0.0120, NULL, '[]'),
  (3, '黑金会员', 3000, 0.0150, NULL, '[]')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `required_exp` = VALUES(`required_exp`),
  `points_rate` = VALUES(`points_rate`);

INSERT INTO `checkin_config` (`id`, `cycle_type`, `rules`, `allow_makeup`, `makeup_cost`)
SELECT 1, 'weekly', '[]', 1, 20
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `checkin_config` LIMIT 1);

INSERT INTO `wheel_config` (`id`, `sectors`, `free_spins`, `cost_per_spin`, `show_fake_winners`)
SELECT 1, '[]', 1, 50, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `wheel_config` LIMIT 1);

INSERT INTO `referral_config` (`id`, `inviter_reward_type`, `inviter_reward_value`, `invitee_reward_coupon_ids`, `is_active`)
SELECT 1, 'points', 50, '[]', 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `referral_config` LIMIT 1);

-- ---------- 菜单基础数据初始化（保留） ----------
-- 使用真实菜单图片路径（由后端统一读取并返回）

INSERT INTO `product_category` (`id`, `name`, `icon`, `sort`, `is_active`, `product_count`) VALUES
(1, '川味麻辣风', '/static/menu/menutab/cwmlf.png', 1, 1, 3),
(2, '家常小炒', '/static/menu/menutab/jcxc.png', 2, 1, 3),
(3, '时蔬素菜', '/static/menu/menutab/sssc.png', 3, 1, 3),
(4, '汤品 主食', '/static/menu/menutab/tpzs.png', 4, 1, 4)
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `icon` = VALUES(`icon`),
  `sort` = VALUES(`sort`),
  `is_active` = VALUES(`is_active`);

INSERT INTO `product` (`id`, `category_id`, `name`, `image`, `description`, `original_price`, `current_price`, `stock`, `sales`, `is_active`, `sort`) VALUES
(1, 1, '干煸芸豆', '/static/menu/menulist/gbyd.png', '芸豆+麻椒+老干妈+芝麻+辣椒', 16.00, 16.00, 999, 0, 1, 1),
(2, 1, '麻婆豆腐', '/static/menu/menulist/mpdf.png', '豆腐+大葱+豆瓣酱+麻椒+干辣椒+葱', 12.00, 12.00, 999, 0, 1, 2),
(3, 1, '鱼香肉丝', '/static/menu/menulist/yxrs.png', '猪肉+土豆丝+胡萝卜+青椒丝+大葱+木耳', 20.00, 20.00, 999, 0, 1, 3),
(4, 2, '糖醋里脊', '/static/menu/menulist/tclj.png', '猪肉+醋+糖', 28.00, 28.00, 999, 0, 1, 4),
(5, 2, '京酱肉丝', '/static/menu/menulist/jjrs.png', '猪肉+香菜+豆腐皮+葱+糖+甜面酱', 26.00, 26.00, 999, 0, 1, 5),
(6, 2, '回锅肉', '/static/menu/menulist/hgr.png', '猪五花肉+尖椒+蒜薹', 27.00, 27.00, 999, 0, 1, 6),
(7, 3, '酸辣土豆丝', '/static/menu/menulist/sltds.png', '土豆+青椒+辣椒', 11.00, 11.00, 999, 0, 1, 7),
(8, 3, '西红柿炒鸡蛋', '/static/menu/menulist/xhscjd.png', '西红柿+鸡蛋', 14.00, 14.00, 999, 0, 1, 8),
(9, 3, '红烧茄子', '/static/menu/menulist/hsqz.png', '茄子+青红椒', 19.00, 19.00, 999, 0, 1, 9),
(10, 4, '米饭', '/static/menu/menulist/mf.png', '五常大米+水', 2.50, 2.50, 999, 0, 1, 10),
(11, 4, '馒头', '/static/menu/menulist/mt.png', '高筋面粉+水', 1.20, 1.20, 999, 0, 1, 11),
(12, 4, '酸辣汤', '/static/menu/menulist/slt.png', '鸡蛋+豆腐+木耳', 12.00, 12.00, 999, 0, 1, 12),
(13, 4, '疙瘩汤', '/static/menu/menulist/gdt.png', '面粉+鸡蛋+海米', 16.00, 16.00, 999, 0, 1, 13)
ON DUPLICATE KEY UPDATE
  `category_id` = VALUES(`category_id`),
  `name` = VALUES(`name`),
  `image` = VALUES(`image`),
  `description` = VALUES(`description`),
  `original_price` = VALUES(`original_price`),
  `current_price` = VALUES(`current_price`),
  `is_active` = VALUES(`is_active`),
  `sort` = VALUES(`sort`);

-- 将历史占位图数据回填为真实图片路径（兼容已初始化过的旧库）
UPDATE `product_category`
SET `icon` = CASE `name`
  WHEN '川味麻辣风' THEN '/static/menu/menutab/cwmlf.png'
  WHEN '家常小炒' THEN '/static/menu/menutab/jcxc.png'
  WHEN '时蔬素菜' THEN '/static/menu/menutab/sssc.png'
  WHEN '汤品 主食' THEN '/static/menu/menutab/tpzs.png'
  ELSE `icon`
END
WHERE `icon` IS NULL
   OR `icon` = ''
   OR `icon` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`icon` LIKE 'data:image/svg+xml%' AND `icon` LIKE '%NO IMAGE%');

UPDATE `product`
SET `image` = CASE `name`
  WHEN '干煸芸豆' THEN '/static/menu/menulist/gbyd.png'
  WHEN '麻婆豆腐' THEN '/static/menu/menulist/mpdf.png'
  WHEN '鱼香肉丝' THEN '/static/menu/menulist/yxrs.png'
  WHEN '糖醋里脊' THEN '/static/menu/menulist/tclj.png'
  WHEN '京酱肉丝' THEN '/static/menu/menulist/jjrs.png'
  WHEN '回锅肉' THEN '/static/menu/menulist/hgr.png'
  WHEN '酸辣土豆丝' THEN '/static/menu/menulist/sltds.png'
  WHEN '西红柿炒鸡蛋' THEN '/static/menu/menulist/xhscjd.png'
  WHEN '红烧茄子' THEN '/static/menu/menulist/hsqz.png'
  WHEN '米饭' THEN '/static/menu/menulist/mf.png'
  WHEN '馒头' THEN '/static/menu/menulist/mt.png'
  WHEN '酸辣汤' THEN '/static/menu/menulist/slt.png'
  WHEN '疙瘩汤' THEN '/static/menu/menulist/gdt.png'
  ELSE `image`
END
WHERE `image` IS NULL
   OR `image` = ''
   OR `image` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`image` LIKE 'data:image/svg+xml%' AND `image` LIKE '%NO IMAGE%');

-- 历史订单快照图回填为真实图片路径
UPDATE `order_item`
SET `product_image` = CASE `product_name`
  WHEN '干煸芸豆' THEN '/static/menu/menulist/gbyd.png'
  WHEN '麻婆豆腐' THEN '/static/menu/menulist/mpdf.png'
  WHEN '鱼香肉丝' THEN '/static/menu/menulist/yxrs.png'
  WHEN '糖醋里脊' THEN '/static/menu/menulist/tclj.png'
  WHEN '京酱肉丝' THEN '/static/menu/menulist/jjrs.png'
  WHEN '回锅肉' THEN '/static/menu/menulist/hgr.png'
  WHEN '酸辣土豆丝' THEN '/static/menu/menulist/sltds.png'
  WHEN '西红柿炒鸡蛋' THEN '/static/menu/menulist/xhscjd.png'
  WHEN '红烧茄子' THEN '/static/menu/menulist/hsqz.png'
  WHEN '米饭' THEN '/static/menu/menulist/mf.png'
  WHEN '馒头' THEN '/static/menu/menulist/mt.png'
  WHEN '酸辣汤' THEN '/static/menu/menulist/slt.png'
  WHEN '疙瘩汤' THEN '/static/menu/menulist/gdt.png'
  ELSE '/static/menu/menulist/gbyd.png'
END
WHERE `product_image` IS NULL
   OR `product_image` = ''
   OR `product_image` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`product_image` LIKE 'data:image/svg+xml%' AND `product_image` LIKE '%NO IMAGE%')
   OR `product_image` LIKE '%your-domain.com%';

-- 其它模块图片字段统一回填到真实静态图
UPDATE `banner`
SET `image` = '/static/menu/menulist/yxrs.png'
WHERE `image` IS NULL
   OR `image` = ''
   OR `image` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`image` LIKE 'data:image/svg+xml%' AND `image` LIKE '%NO IMAGE%')
   OR `image` LIKE '%your-domain.com%';

UPDATE `campaign`
SET `cover_image` = '/static/menu/menulist/tclj.png'
WHERE `cover_image` IS NULL
   OR `cover_image` = ''
   OR `cover_image` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`cover_image` LIKE 'data:image/svg+xml%' AND `cover_image` LIKE '%NO IMAGE%')
   OR `cover_image` LIKE '%your-domain.com%';

UPDATE `points_product`
SET `image` = '/static/menu/menulist/jjrs.png'
WHERE `image` IS NULL
   OR `image` = ''
   OR `image` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`image` LIKE 'data:image/svg+xml%' AND `image` LIKE '%NO IMAGE%')
   OR `image` LIKE '%your-domain.com%';

UPDATE `member_level_config`
SET `card_bg_image` = '/static/menu/menulist/hsqz.png'
WHERE `card_bg_image` IS NULL
   OR `card_bg_image` = ''
   OR `card_bg_image` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`card_bg_image` LIKE 'data:image/svg+xml%' AND `card_bg_image` LIKE '%NO IMAGE%')
   OR `card_bg_image` LIKE '%your-domain.com%';

UPDATE `member_privilege`
SET `icon` = '/static/menu/menutab/jcxc.png'
WHERE `icon` IS NULL
   OR `icon` = ''
   OR `icon` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`icon` LIKE 'data:image/svg+xml%' AND `icon` LIKE '%NO IMAGE%')
   OR `icon` LIKE '%your-domain.com%';

UPDATE `store_settings`
SET `logo` = '/static/menu/menutab/cwmlf.png'
WHERE `logo` IS NULL
   OR `logo` = ''
   OR `logo` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`logo` LIKE 'data:image/svg+xml%' AND `logo` LIKE '%NO IMAGE%')
   OR `logo` LIKE '%your-domain.com%';

UPDATE `admin`
SET `avatar` = '/static/avatar/default-admin.svg'
WHERE `avatar` IS NULL
   OR `avatar` = ''
   OR `avatar` LIKE '/static/menu/%'
   OR `avatar` LIKE 'static/menu/%'
   OR `avatar` LIKE '/menu/%'
   OR `avatar` LIKE 'menu/%'
   OR `avatar` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`avatar` LIKE 'data:image/svg+xml%' AND `avatar` LIKE '%NO IMAGE%')
   OR `avatar` LIKE '%your-domain.com%';

UPDATE `user`
SET `avatar` = '/static/avatar/default-user.svg'
WHERE `avatar` IS NULL
   OR `avatar` = ''
   OR `avatar` LIKE '/static/menu/%'
   OR `avatar` LIKE 'static/menu/%'
   OR `avatar` LIKE '/menu/%'
   OR `avatar` LIKE 'menu/%'
   OR `avatar` = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII='
   OR (`avatar` LIKE 'data:image/svg+xml%' AND `avatar` LIKE '%NO IMAGE%')
   OR `avatar` LIKE '%your-domain.com%';

-- 按分类统计并回填 product_count（拆成两段以满足“WHERE 不能恒为真”的安全检查）
UPDATE `product_category` c
SET c.`product_count` = (
  SELECT COUNT(*)
  FROM `product` p
  WHERE p.`category_id` = c.`id` AND p.`is_active` = 1
)
WHERE c.`id` IN (SELECT DISTINCT `category_id` FROM `product`);

UPDATE `product_category` c
SET c.`product_count` = 0
WHERE c.`id` NOT IN (SELECT DISTINCT `category_id` FROM `product`);

-- ---------- 用户数据重置（确保无初始用户） ----------
-- 说明：保留管理员 admin 数据；仅清空用户及其业务数据
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE `user_checkin`;
TRUNCATE TABLE `campaign_participant`;
TRUNCATE TABLE `points_exchange_record`;
TRUNCATE TABLE `user_coupon`;
TRUNCATE TABLE `review`;
TRUNCATE TABLE `feedback`;
TRUNCATE TABLE `order_item`;
TRUNCATE TABLE `orders`;
TRUNCATE TABLE `points_log`;
TRUNCATE TABLE `balance_log`;
TRUNCATE TABLE `user_address`;
TRUNCATE TABLE `user`;

SET FOREIGN_KEY_CHECKS = 1;

SELECT 'init_full_v2.sql 执行完成（单文件版）' AS msg;
