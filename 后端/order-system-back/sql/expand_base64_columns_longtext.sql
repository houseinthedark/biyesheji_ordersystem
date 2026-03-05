-- 将所有图片/base64相关字段扩容到 LONGTEXT
-- 解决报错：Data too long for column 'image'
-- 建议先备份数据库再执行

USE order_system;

ALTER TABLE `user` MODIFY COLUMN `avatar` LONGTEXT COMMENT '头像(base64)';
ALTER TABLE `admin` MODIFY COLUMN `avatar` LONGTEXT COMMENT '头像(base64)';
ALTER TABLE `product_category` MODIFY COLUMN `icon` LONGTEXT COMMENT '分类图标(base64)';
ALTER TABLE `product` MODIFY COLUMN `image` LONGTEXT COMMENT '主图(base64)';
ALTER TABLE `product` MODIFY COLUMN `images` LONGTEXT COMMENT '多图JSON数组(base64)';
ALTER TABLE `order_item` MODIFY COLUMN `product_image` LONGTEXT COMMENT '商品图快照(base64)';
ALTER TABLE `points_product` MODIFY COLUMN `image` LONGTEXT COMMENT '商品图(base64)';
ALTER TABLE `campaign` MODIFY COLUMN `cover_image` LONGTEXT COMMENT '封面图(base64)';
ALTER TABLE `member_level_config` MODIFY COLUMN `card_bg_image` LONGTEXT COMMENT '卡片背景图(base64)';
ALTER TABLE `member_privilege` MODIFY COLUMN `icon` LONGTEXT COMMENT '图标(base64)';
ALTER TABLE `banner` MODIFY COLUMN `image` LONGTEXT NOT NULL COMMENT 'Banner图(base64)';
ALTER TABLE `feedback` MODIFY COLUMN `images` LONGTEXT COMMENT '反馈图片(base64列表)';
ALTER TABLE `review` MODIFY COLUMN `images` LONGTEXT COMMENT '评价图片(base64列表)';
ALTER TABLE `store_settings` MODIFY COLUMN `logo` LONGTEXT COMMENT '门店Logo(base64)';
ALTER TABLE `permission` MODIFY COLUMN `icon` LONGTEXT COMMENT '菜单图标(base64或图标名)';

