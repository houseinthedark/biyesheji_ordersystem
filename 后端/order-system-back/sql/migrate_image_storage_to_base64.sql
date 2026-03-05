-- ============================================================
-- 图片存储策略迁移：统一为 base64（推荐 data:image/{type};base64,xxx）
-- 说明：
-- 1) 本脚本更新字段注释与策略，不强制把 URL 自动转为 base64（SQL 无法直接拉远端二进制）
-- 2) 现有 URL 数据可保留兼容，后续由管理端上传组件改为直接写入 base64
-- 3) 若你已有离线转换程序，可在转换后批量 UPDATE 到对应字段
-- ============================================================

-- ---------- 1. 字段注释统一为 base64 ----------
ALTER TABLE `user` MODIFY COLUMN `avatar` LONGTEXT COMMENT '头像(base64)';
ALTER TABLE `admin` MODIFY COLUMN `avatar` LONGTEXT COMMENT '头像(base64)';
ALTER TABLE `product_category` MODIFY COLUMN `icon` LONGTEXT COMMENT '分类图标(base64)';
ALTER TABLE `product` MODIFY COLUMN `image` LONGTEXT COMMENT '主图(base64)';
ALTER TABLE `product` MODIFY COLUMN `images` LONGTEXT COMMENT '多图JSON数组(base64)';
ALTER TABLE `order_item` MODIFY COLUMN `product_image` LONGTEXT COMMENT '商品图快照(base64)';
ALTER TABLE `points_product` MODIFY COLUMN `image` LONGTEXT COMMENT '商品图(base64)';
ALTER TABLE `banner` MODIFY COLUMN `image` LONGTEXT NOT NULL COMMENT 'Banner图(base64)';
ALTER TABLE `feedback` MODIFY COLUMN `images` LONGTEXT COMMENT '截图(base64列表)';
ALTER TABLE `review` MODIFY COLUMN `images` LONGTEXT COMMENT '评价图(base64列表)';
ALTER TABLE `store_settings` MODIFY COLUMN `logo` LONGTEXT COMMENT '门店Logo(base64)';
ALTER TABLE `permission` MODIFY COLUMN `icon` LONGTEXT COMMENT '菜单图标(base64或图标名)';

-- ---------- 2. 数据检查（可选，执行前先 SELECT 看规模） ----------
-- SELECT COUNT(*) FROM product WHERE image LIKE 'http%';
-- SELECT COUNT(*) FROM banner WHERE image LIKE 'http%';
-- SELECT COUNT(*) FROM user WHERE avatar LIKE 'http%';

-- ---------- 3. 建议 ----------
-- 后续写入统一使用 data:image/{type};base64,xxx 完整格式
-- 前端已兼容：
--  - data:image 开头：直接渲染
--  - 原始 base64：自动补 data:image/png;base64, 前缀渲染

