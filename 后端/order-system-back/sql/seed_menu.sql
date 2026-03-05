-- 餐品初始数据种子（base64 方案）
-- 说明：此脚本使用占位 base64 图，确保流程可跑通。
-- 若需要真实图片，请通过管理端上传（已改为前端转 base64）覆盖这些记录。

-- 1x1 透明 PNG（data URI）
SET @img_base64 = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII=';

-- ---------- 1. 商品分类（icon 存 base64） ----------
INSERT INTO `product_category` (`id`, `name`, `icon`, `sort`, `is_active`, `product_count`) VALUES
(1, '川味麻辣风', @img_base64, 1, 1, 3),
(2, '家常小炒', @img_base64, 2, 1, 3),
(3, '时蔬素菜', @img_base64, 3, 1, 3),
(4, '汤品 主食', @img_base64, 4, 1, 4)
ON DUPLICATE KEY UPDATE `name`=VALUES(`name`), `icon`=VALUES(`icon`), `sort`=VALUES(`sort`), `is_active`=VALUES(`is_active`);

-- ---------- 2. 商品（image 存 base64） ----------
INSERT INTO `product` (`id`, `category_id`, `name`, `image`, `description`, `original_price`, `current_price`, `stock`, `sales`, `is_active`, `sort`) VALUES
(1, 1, '干煸芸豆', @img_base64, '芸豆+麻椒+老干妈+芝麻+辣椒', 16.00, 16.00, 999, 0, 1, 1),
(2, 1, '麻婆豆腐', @img_base64, '豆腐+大葱+豆瓣酱+麻椒+干辣椒+葱', 12.00, 12.00, 999, 0, 1, 2),
(3, 1, '鱼香肉丝', @img_base64, '猪肉+土豆丝+胡萝卜+青椒丝+大葱+木耳', 20.00, 20.00, 999, 0, 1, 3),
(4, 2, '糖醋里脊', @img_base64, '猪肉+醋+糖', 28.00, 28.00, 999, 0, 1, 4),
(5, 2, '京酱肉丝', @img_base64, '猪肉+香菜+豆腐皮+葱+糖+甜面酱', 26.00, 26.00, 999, 0, 1, 5),
(6, 2, '回锅肉', @img_base64, '猪五花肉+尖椒+蒜薹', 27.00, 27.00, 999, 0, 1, 6),
(7, 3, '酸辣土豆丝', @img_base64, '土豆+青椒+辣椒', 11.00, 11.00, 999, 0, 1, 7),
(8, 3, '西红柿炒鸡蛋', @img_base64, '西红柿+高筋面粉+鸡蛋+淀粉', 14.00, 14.00, 999, 0, 1, 8),
(9, 3, '红烧茄子', @img_base64, '茄子+鸡蛋+辣椒+盐+青红椒', 19.00, 19.00, 999, 0, 1, 9),
(10, 4, '米饭', @img_base64, '五常大米+水', 2.50, 2.50, 999, 0, 1, 10),
(11, 4, '馒头', @img_base64, '高筋面粉+水', 1.20, 1.20, 999, 0, 1, 11),
(12, 4, '酸辣汤', @img_base64, '猪肝+鸡蛋+豆腐+海参+芥菜+木耳+胡椒+醋', 12.00, 12.00, 999, 0, 1, 12),
(13, 4, '疙瘩汤', @img_base64, '面粉+鸡蛋+海米', 16.00, 16.00, 999, 0, 1, 13)
ON DUPLICATE KEY UPDATE
  `category_id`=VALUES(`category_id`),
  `name`=VALUES(`name`),
  `image`=VALUES(`image`),
  `description`=VALUES(`description`),
  `original_price`=VALUES(`original_price`),
  `current_price`=VALUES(`current_price`),
  `is_active`=VALUES(`is_active`),
  `sort`=VALUES(`sort`);

-- 更新分类下的商品数量（可选，若表中有 product_count 字段且需要统计）
UPDATE `product_category` c
SET c.`product_count` = (SELECT COUNT(*) FROM `product` p WHERE p.`category_id` = c.`id` AND p.`is_active` = 1);
