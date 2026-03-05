-- 兼容历史数据：将 your-domain.com 图片地址统一替换为本地后端地址
-- 场景：数据库中残留 https://your-domain.com/static/... 导致 403
-- 当前联调约定：后端 baseurl = http://localhost:8081

SET @old_https = 'https://your-domain.com';
SET @old_http = 'http://your-domain.com';
SET @new_base = 'http://localhost:8081';

UPDATE `user`
SET `avatar` = REPLACE(REPLACE(`avatar`, @old_https, @new_base), @old_http, @new_base)
WHERE `avatar` LIKE CONCAT(@old_https, '%') OR `avatar` LIKE CONCAT(@old_http, '%');

UPDATE `admin`
SET `avatar` = REPLACE(REPLACE(`avatar`, @old_https, @new_base), @old_http, @new_base)
WHERE `avatar` LIKE CONCAT(@old_https, '%') OR `avatar` LIKE CONCAT(@old_http, '%');

UPDATE `product_category`
SET `icon` = REPLACE(REPLACE(`icon`, @old_https, @new_base), @old_http, @new_base)
WHERE `icon` LIKE CONCAT(@old_https, '%') OR `icon` LIKE CONCAT(@old_http, '%');

UPDATE `product`
SET `image` = REPLACE(REPLACE(`image`, @old_https, @new_base), @old_http, @new_base)
WHERE `image` LIKE CONCAT(@old_https, '%') OR `image` LIKE CONCAT(@old_http, '%');

UPDATE `points_product`
SET `image` = REPLACE(REPLACE(`image`, @old_https, @new_base), @old_http, @new_base)
WHERE `image` LIKE CONCAT(@old_https, '%') OR `image` LIKE CONCAT(@old_http, '%');

UPDATE `banner`
SET `image` = REPLACE(REPLACE(`image`, @old_https, @new_base), @old_http, @new_base)
WHERE `image` LIKE CONCAT(@old_https, '%') OR `image` LIKE CONCAT(@old_http, '%');

UPDATE `store_settings`
SET `logo` = REPLACE(REPLACE(`logo`, @old_https, @new_base), @old_http, @new_base)
WHERE `logo` LIKE CONCAT(@old_https, '%') OR `logo` LIKE CONCAT(@old_http, '%');

UPDATE `order_item`
SET `product_image` = REPLACE(REPLACE(`product_image`, @old_https, @new_base), @old_http, @new_base)
WHERE `product_image` LIKE CONCAT(@old_https, '%') OR `product_image` LIKE CONCAT(@old_http, '%');

UPDATE `permission`
SET `icon` = REPLACE(REPLACE(`icon`, @old_https, @new_base), @old_http, @new_base)
WHERE `icon` LIKE CONCAT(@old_https, '%') OR `icon` LIKE CONCAT(@old_http, '%');

UPDATE `feedback`
SET `images` = REPLACE(REPLACE(`images`, @old_https, @new_base), @old_http, @new_base)
WHERE `images` LIKE CONCAT('%', @old_https, '%') OR `images` LIKE CONCAT('%', @old_http, '%');

UPDATE `review`
SET `images` = REPLACE(REPLACE(`images`, @old_https, @new_base), @old_http, @new_base)
WHERE `images` LIKE CONCAT('%', @old_https, '%') OR `images` LIKE CONCAT('%', @old_http, '%');

