-- 将历史 HTTPS localhost 资源地址回退为 HTTP localhost
-- 仅用于本地联调（你已选择不校验证书，且接口回退到 http）

SET @old_base = 'https://localhost:8081';
SET @new_base = 'http://localhost:8081';

UPDATE `user` SET `avatar` = REPLACE(`avatar`, @old_base, @new_base) WHERE `avatar` LIKE CONCAT(@old_base, '%');
UPDATE `admin` SET `avatar` = REPLACE(`avatar`, @old_base, @new_base) WHERE `avatar` LIKE CONCAT(@old_base, '%');
UPDATE `product_category` SET `icon` = REPLACE(`icon`, @old_base, @new_base) WHERE `icon` LIKE CONCAT(@old_base, '%');
UPDATE `product` SET `image` = REPLACE(`image`, @old_base, @new_base) WHERE `image` LIKE CONCAT(@old_base, '%');
UPDATE `points_product` SET `image` = REPLACE(`image`, @old_base, @new_base) WHERE `image` LIKE CONCAT(@old_base, '%');
UPDATE `banner` SET `image` = REPLACE(`image`, @old_base, @new_base) WHERE `image` LIKE CONCAT(@old_base, '%');
UPDATE `store_settings` SET `logo` = REPLACE(`logo`, @old_base, @new_base) WHERE `logo` LIKE CONCAT(@old_base, '%');
UPDATE `order_item` SET `product_image` = REPLACE(`product_image`, @old_base, @new_base) WHERE `product_image` LIKE CONCAT(@old_base, '%');
UPDATE `permission` SET `icon` = REPLACE(`icon`, @old_base, @new_base) WHERE `icon` LIKE CONCAT(@old_base, '%');
UPDATE `feedback` SET `images` = REPLACE(`images`, @old_base, @new_base) WHERE `images` LIKE CONCAT('%', @old_base, '%');
UPDATE `review` SET `images` = REPLACE(`images`, @old_base, @new_base) WHERE `images` LIKE CONCAT('%', @old_base, '%');

