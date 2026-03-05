-- Banner 建表脚本（内容-轮播图）
-- 执行前请确保已创建数据库 order_system

USE order_system;

CREATE TABLE IF NOT EXISTS `banner` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` VARCHAR(128) DEFAULT NULL COMMENT '标题',
  `image` TEXT COMMENT '图片(base64或URL)',
  `position` VARCHAR(32) NOT NULL DEFAULT 'home' COMMENT '位置：home-首页, member-会员, activity-活动',
  `jump_url` VARCHAR(255) DEFAULT NULL COMMENT '跳转链接',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `is_active` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-否，1-是',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_position` (`position`),
  KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Banner轮播图';
