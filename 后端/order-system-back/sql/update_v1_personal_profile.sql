-- 在已有库上增量更新：个人资料与地址相关字段
-- 执行前请确认已运行过 init.sql，且数据库名一致（如 order_system）
-- 使用方式：mysql -u root -p order_system < sql/update_v1_personal_profile.sql
-- 若某条 ALTER 报 Duplicate column name，说明该列已存在，可跳过该条或注释掉后重新执行

USE order_system;

-- 1. 用户表：增加免密支付（0-未开通，1-已开启）
ALTER TABLE `user`
  ADD COLUMN `no_password_pay` TINYINT NOT NULL DEFAULT 0 COMMENT '免密支付：0-未开通，1-已开启' AFTER `last_login_at`;

-- 2. 用户地址表：增加地址标签（家/公司/学校/其他）
ALTER TABLE `user_address`
  ADD COLUMN `tag` VARCHAR(20) DEFAULT NULL COMMENT '地址标签：家/公司/学校/其他' AFTER `address`;
