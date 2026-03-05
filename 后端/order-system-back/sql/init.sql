-- 点餐系统数据库初始化脚本（与《数据库设计文档》一致，避免业务问题）
-- 表名使用 orders 避免 MySQL 保留字 order；枚举与前端一致使用 VARCHAR
--
-- 若使用数据库名 order-system（带连字符），请先执行下面两行再执行本脚本其余部分：
-- CREATE DATABASE IF NOT EXISTS `order-system` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE `order-system`;
--
-- 若使用数据库名 order_system（下划线），则使用下面两行：
CREATE DATABASE IF NOT EXISTS order_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE order_system;

-- ---------- 1. 用户相关 ----------
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `phone` VARCHAR(11) NOT NULL COMMENT '手机号',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `avatar` TEXT COMMENT '头像(base64)',
  `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
  `birthday` DATE DEFAULT NULL COMMENT '生日',
  `level` INT NOT NULL DEFAULT 1 COMMENT '会员等级：1-青铜，2-黄金，3-黑金',
  `current_exp` INT NOT NULL DEFAULT 0 COMMENT '当前经验值',
  `next_level_exp` INT NOT NULL DEFAULT 100 COMMENT '下一级所需经验值',
  `points` INT NOT NULL DEFAULT 0 COMMENT '积分',
  `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '余额',
  `total_recharge` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '累计充值金额',
  `total_spent` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '累计消费金额',
  `consecutive_checkin_days` INT NOT NULL DEFAULT 0 COMMENT '连续签到天数',
  `wheel_free_spins` INT NOT NULL DEFAULT 0 COMMENT '大转盘免费次数',
  `is_banned` TINYINT NOT NULL DEFAULT 0 COMMENT '是否封禁：0-否，1-是',
  `last_login_at` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_level` (`level`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- ---------- 2. 管理员与权限 ----------
CREATE TABLE IF NOT EXISTS `role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `code` VARCHAR(50) NOT NULL,
  `description` VARCHAR(200) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS `permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `code` VARCHAR(100) NOT NULL,
  `type` TINYINT NOT NULL COMMENT '1-菜单，2-按钮',
  `parent_id` BIGINT DEFAULT NULL,
  `path` VARCHAR(200) DEFAULT NULL,
  `icon` LONGTEXT COMMENT '图标(base64或图标名)',
  `sort` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

CREATE TABLE IF NOT EXISTS `role_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `role_id` BIGINT NOT NULL,
  `permission_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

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
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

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
  `version` INT NOT NULL DEFAULT 0 COMMENT '版本号（乐观锁）',
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `sort` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

CREATE TABLE IF NOT EXISTS `product_member_price` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `product_id` BIGINT NOT NULL,
  `level` INT NOT NULL,
  `discount` DECIMAL(5,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_level` (`product_id`, `level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品会员价表';

-- ---------- 4. 订单（表名 orders，避免保留字） ----------
CREATE TABLE IF NOT EXISTS `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(32) NOT NULL,
  `user_id` BIGINT NOT NULL,
  `type` VARCHAR(20) NOT NULL COMMENT 'dine_in/takeaway/delivery',
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/paid/preparing/delivering/completed/cancelled/refunded',
  `total_amount` DECIMAL(10,2) NOT NULL,
  `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `pay_amount` DECIMAL(10,2) NOT NULL,
  `user_coupon_id` BIGINT DEFAULT NULL COMMENT '使用的用户优惠券ID',
  `coupon_id` BIGINT DEFAULT NULL COMMENT '使用的优惠券模板ID（冗余字段）',
  `address_snapshot` VARCHAR(500) DEFAULT NULL COMMENT '收货地址快照',
  `table_no` VARCHAR(20) DEFAULT NULL,
  `people_count` INT DEFAULT NULL COMMENT '堂食用餐人数',
  `delivery_time` VARCHAR(100) DEFAULT NULL COMMENT '期望配送时间',
  `pay_method` VARCHAR(20) DEFAULT NULL COMMENT 'wallet/wechat等',
  `pay_transaction_id` VARCHAR(64) DEFAULT NULL,
  `cancel_reason` VARCHAR(200) DEFAULT NULL,
  `refund_reason` VARCHAR(200) DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `paid_at` DATETIME DEFAULT NULL,
  `completed_at` DATETIME DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

CREATE TABLE IF NOT EXISTS `order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL COMMENT '关联 orders.id',
  `product_id` BIGINT NOT NULL,
  `product_name` VARCHAR(100) NOT NULL,
  `product_image` LONGTEXT,
  `spec` VARCHAR(100) DEFAULT NULL,
  `extras` VARCHAR(500) DEFAULT NULL COMMENT '加料JSON',
  `quantity` INT NOT NULL,
  `price` DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

-- ---------- 5. 营销：优惠券 ----------
CREATE TABLE IF NOT EXISTS `coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `type` VARCHAR(20) NOT NULL COMMENT 'cash/discount/free_delivery',
  `value` DECIMAL(10,2) NOT NULL,
  `min_spend` DECIMAL(10,2) NOT NULL,
  `valid_type` VARCHAR(20) NOT NULL COMMENT 'days/range',
  `valid_days` INT DEFAULT NULL,
  `start_date` DATE DEFAULT NULL,
  `end_date` DATE DEFAULT NULL,
  `total_count` INT NOT NULL,
  `claimed_count` INT NOT NULL DEFAULT 0,
  `used_count` INT NOT NULL DEFAULT 0,
  `limit_per_user` INT NOT NULL DEFAULT 1,
  `channels` VARCHAR(200) NOT NULL,
  `version` INT NOT NULL DEFAULT 0 COMMENT '版本号（乐观锁）',
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

CREATE TABLE IF NOT EXISTS `user_coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `coupon_id` BIGINT NOT NULL,
  `status` VARCHAR(20) NOT NULL COMMENT 'unused/used/expired',
  `valid_start` DATETIME NOT NULL,
  `valid_end` DATETIME NOT NULL,
  `used_at` DATETIME DEFAULT NULL,
  `order_id` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_coupon_id` (`coupon_id`),
  KEY `idx_status` (`status`),
  KEY `idx_valid_end` (`valid_end`),
  KEY `idx_user_coupon` (`user_id`, `coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- ---------- 5. 营销：积分商城等 ----------
CREATE TABLE IF NOT EXISTS `points_product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `image` LONGTEXT,
  `type` VARCHAR(20) NOT NULL COMMENT 'coupon-虚拟券，physical-实物',
  `related_coupon_id` BIGINT DEFAULT NULL,
  `points_price` INT NOT NULL,
  `cash_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `original_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `stock` INT NOT NULL DEFAULT 0,
  `limit_per_user` INT NOT NULL DEFAULT 1,
  `version` INT NOT NULL DEFAULT 0 COMMENT '版本号（乐观锁）',
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分商城商品表';

CREATE TABLE IF NOT EXISTS `points_exchange_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `product_id` BIGINT NOT NULL,
  `product_name_snapshot` VARCHAR(100) NOT NULL,
  `points_price` INT NOT NULL,
  `cash_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `status` VARCHAR(20) NOT NULL COMMENT 'pending/shipped/completed',
  `tracking_no` VARCHAR(100) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分兑换记录表';

CREATE TABLE IF NOT EXISTS `campaign` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL,
  `subtitle` VARCHAR(200) DEFAULT NULL,
  `cover_image` LONGTEXT,
  `type` VARCHAR(20) NOT NULL COMMENT 'discount/gift/package/flash_sale/new_product/custom',
  `start_time` DATETIME NOT NULL,
  `end_time` DATETIME NOT NULL,
  `rules` TEXT,
  `reward` TEXT,
  `target_scope` VARCHAR(20) NOT NULL COMMENT 'all/category/product',
  `target_ids` VARCHAR(500) DEFAULT NULL,
  `tag` VARCHAR(50) DEFAULT NULL,
  `sort` INT NOT NULL DEFAULT 0,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `participant_count` INT NOT NULL DEFAULT 0,
  `page_views` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_is_active` (`is_active`),
  KEY `idx_start_end_time` (`start_time`, `end_time`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

CREATE TABLE IF NOT EXISTS `campaign_participant` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `campaign_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `reward_points` INT DEFAULT NULL,
  `reward_coupon_id` BIGINT DEFAULT NULL,
  `reward_user_coupon_id` BIGINT DEFAULT NULL,
  `reward_gift_product_id` BIGINT DEFAULT NULL,
  `reward_discount_rate` DECIMAL(5,2) DEFAULT NULL,
  `order_id` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_campaign_id` (`campaign_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_campaign_user` (`campaign_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动参与记录表';

CREATE TABLE IF NOT EXISTS `checkin_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `cycle_type` VARCHAR(20) NOT NULL COMMENT 'weekly-周，monthly-月',
  `rules` TEXT NOT NULL,
  `allow_makeup` TINYINT NOT NULL DEFAULT 0,
  `makeup_cost` INT NOT NULL DEFAULT 0,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到配置表';

CREATE TABLE IF NOT EXISTS `user_checkin` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `checkin_date` DATE NOT NULL,
  `reward_points` INT NOT NULL DEFAULT 0,
  `reward_coupon_id` BIGINT DEFAULT NULL,
  `is_makeup` TINYINT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_date` (`user_id`, `checkin_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户签到记录表';

CREATE TABLE IF NOT EXISTS `wheel_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `sectors` TEXT NOT NULL,
  `free_spins` INT NOT NULL DEFAULT 0,
  `cost_per_spin` INT NOT NULL DEFAULT 0,
  `show_fake_winners` TINYINT NOT NULL DEFAULT 0,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='大转盘配置表';

CREATE TABLE IF NOT EXISTS `wheel_spin_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `reward_type` VARCHAR(20) NOT NULL,
  `reward_value` INT DEFAULT NULL,
  `coupon_id` BIGINT DEFAULT NULL,
  `user_coupon_id` BIGINT DEFAULT NULL,
  `cost_points` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='大转盘抽奖记录表';

CREATE TABLE IF NOT EXISTS `referral_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `inviter_reward_type` VARCHAR(20) NOT NULL COMMENT 'points-积分，coupon-优惠券',
  `inviter_reward_value` INT NOT NULL,
  `inviter_reward_coupon_id` BIGINT DEFAULT NULL,
  `invitee_reward_coupon_ids` VARCHAR(500) NOT NULL,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邀请配置表';

CREATE TABLE IF NOT EXISTS `user_referral` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `inviter_id` BIGINT NOT NULL,
  `invitee_id` BIGINT NOT NULL,
  `inviter_reward_points` INT DEFAULT NULL,
  `inviter_reward_coupon_id` BIGINT DEFAULT NULL,
  `reward_claimed` TINYINT NOT NULL DEFAULT 0 COMMENT '奖励是否已发放：0-否，1-是',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invitee_id` (`invitee_id`),
  KEY `idx_inviter_id` (`inviter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户邀请记录表';

CREATE TABLE IF NOT EXISTS `member_level_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `level` INT NOT NULL,
  `name` VARCHAR(50) NOT NULL,
  `required_exp` INT NOT NULL,
  `points_rate` DECIMAL(5,4) NOT NULL DEFAULT 0.0100 COMMENT '积分比例（如0.01表示1%）',
  `card_bg_image` LONGTEXT,
  `privileges` VARCHAR(500) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员等级配置表';

CREATE TABLE IF NOT EXISTS `privilege` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `icon` LONGTEXT,
  `type` TINYINT NOT NULL,
  `description` VARCHAR(200) DEFAULT NULL,
  `detail_text` TEXT,
  `related_coupon_id` BIGINT DEFAULT NULL,
  `related_discount` DECIMAL(5,2) DEFAULT NULL,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益库表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='储值套餐表';

CREATE TABLE IF NOT EXISTS `recharge_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `package_id` BIGINT DEFAULT NULL COMMENT '充值套餐ID',
  `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
  `actual_amount` DECIMAL(10,2) NOT NULL COMMENT '实际到账金额',
  `gift_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '赠送金额',
  `pay_method` VARCHAR(20) NOT NULL COMMENT '支付方式：wallet/wechat等',
  `pay_transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '第三方支付单号',
  `status` VARCHAR(20) NOT NULL COMMENT '状态：pending/success/failed',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值记录表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员任务表';

CREATE TABLE IF NOT EXISTS `user_task_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `task_id` BIGINT NOT NULL,
  `record_date` DATE NOT NULL,
  `completed_count` INT NOT NULL DEFAULT 0,
  `reward_claimed` TINYINT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_task_date` (`user_id`, `task_id`, `record_date`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户任务完成记录表';

-- ---------- 6. 内容管理 ----------
CREATE TABLE IF NOT EXISTS `banner` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) DEFAULT NULL,
  `image` LONGTEXT NOT NULL,
  `position` TINYINT NOT NULL COMMENT '1-首页，2-会员中心，3-活动中心',
  `jump_url` VARCHAR(500) DEFAULT NULL,
  `sort` INT NOT NULL DEFAULT 0,
  `is_active` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_position` (`position`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Banner表';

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
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='意见反馈表';

CREATE TABLE IF NOT EXISTS `agreement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `key` VARCHAR(50) NOT NULL COMMENT 'user_agreement/privacy_policy/member_agreement',
  `title` VARCHAR(100) NOT NULL,
  `content` TEXT NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_key` (`key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协议表';

-- ---------- 7. 评价 ----------
CREATE TABLE IF NOT EXISTS `review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL COMMENT '一单一次评价',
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
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_featured` (`is_featured`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ---------- 8. 门店设置 ----------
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店设置表';

-- ---------- 9. 操作日志 ----------
CREATE TABLE IF NOT EXISTS `points_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `type` TINYINT NOT NULL COMMENT '1-增加，2-减少',
  `amount` INT NOT NULL,
  `points_before` INT DEFAULT NULL,
  `points_after` INT DEFAULT NULL,
  `reason` VARCHAR(200) NOT NULL,
  `operator_type` TINYINT NOT NULL,
  `operator_id` BIGINT DEFAULT NULL,
  `related_type` VARCHAR(50) DEFAULT NULL,
  `related_id` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分操作日志表';

CREATE TABLE IF NOT EXISTS `balance_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `type` TINYINT NOT NULL COMMENT '1-充值，2-消费，3-退款，4-调整',
  `amount` DECIMAL(10,2) NOT NULL,
  `balance_before` DECIMAL(10,2) DEFAULT NULL,
  `balance_after` DECIMAL(10,2) DEFAULT NULL,
  `reason` VARCHAR(200) NOT NULL,
  `operator_type` TINYINT NOT NULL,
  `operator_id` BIGINT DEFAULT NULL,
  `related_type` VARCHAR(50) DEFAULT NULL,
  `related_id` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='余额操作日志表';

CREATE TABLE IF NOT EXISTS `order_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL COMMENT 'orders.id',
  `action` VARCHAR(50) NOT NULL,
  `old_status` VARCHAR(20) DEFAULT NULL,
  `new_status` VARCHAR(20) DEFAULT NULL,
  `remark` VARCHAR(500) DEFAULT NULL,
  `operator_type` TINYINT NOT NULL,
  `operator_id` BIGINT NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单操作日志表';

-- ---------- 初始数据 ----------
INSERT INTO `role` (`id`, `name`, `code`, `description`) VALUES (1, '超级管理员', 'SUPER_ADMIN', '拥有所有权限')
ON DUPLICATE KEY UPDATE `name`=`name`;

INSERT INTO `admin` (`username`, `password`, `nickname`, `role_id`, `is_active`)
SELECT 'admin', 'admin123', '超级管理员', 1, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `admin` WHERE `username` = 'admin' LIMIT 1);
