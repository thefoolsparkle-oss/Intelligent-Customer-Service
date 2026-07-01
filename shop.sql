-- ============================================================
-- 微商城数据库初始化脚本（含第17周数据驱动智能营销功能）
-- ============================================================
CREATE DATABASE IF NOT EXISTS demo3;
USE demo3;
SET NAMES utf8mb4;

-- ============================================================
-- 1. 基础表
-- ============================================================

DROP TABLE IF EXISTS `shop_recommend_log`;
DROP TABLE IF EXISTS `shop_user_rfm`;
DROP TABLE IF EXISTS `shop_user_tag`;
DROP TABLE IF EXISTS `shop_event`;
DROP TABLE IF EXISTS `shop_order_item`;
DROP TABLE IF EXISTS `shop_order`;
DROP TABLE IF EXISTS `shop_goods_album`;
DROP TABLE IF EXISTS `shop_goods`;
DROP TABLE IF EXISTS `shop_category`;
DROP TABLE IF EXISTS `shop_user`;
DROP TABLE IF EXISTS `shop_admin`;

CREATE TABLE `shop_admin` (
    `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '用户id',
    `username` VARCHAR(255) UNIQUE NOT NULL COMMENT '用户名',
    `password` CHAR(32) DEFAULT ''  NOT NULL COMMENT '密码',
    `salt` VARCHAR(32) DEFAULT '' NOT NULL COMMENT '密码盐',
    `avatar` VARCHAR(255) DEFAULT '' NOT NULL COMMENT '用户头像',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB CHARSET=utf8mb4;

INSERT INTO `shop_admin` (`id`, `username`, `password`, `salt`, `avatar`) VALUES 
(1, 'admin', MD5(CONCAT(MD5('123456'), 'ItCast')), 'ItCast', ''),
(2, 'demo', MD5(CONCAT(MD5('123456'), 'ItCast')), 'ItCast', '');

CREATE TABLE `shop_user` (
    `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '用户id',
    `username` VARCHAR(255) UNIQUE NOT NULL COMMENT '用户名',
    `password` CHAR(32) DEFAULT ''  NOT NULL COMMENT '密码',
    `salt` VARCHAR(32) DEFAULT '' NOT NULL COMMENT '密码盐',
    `avatar` VARCHAR(255) DEFAULT '' NOT NULL COMMENT '用户头像',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间'
) ENGINE = InnoDB CHARSET = utf8mb4;

INSERT INTO `shop_user` (`id`, `username`, `password`, `salt`, `avatar`, `create_time`) VALUES 
(1, 'demo1', MD5(CONCAT(MD5('123456'), 'ItCast')), 'ItCast', '', DATE_ADD(DATE_SUB(NOW(), INTERVAL 30 DAY), INTERVAL '10:00:00' HOUR_SECOND)),
(2, 'demo2', MD5(CONCAT(MD5('123456'), 'ItCast')), 'ItCast', '', DATE_ADD(DATE_SUB(NOW(), INTERVAL 28 DAY), INTERVAL '14:30:00' HOUR_SECOND)),
(3, 'demo3', MD5(CONCAT(MD5('123456'), 'ItCast')), 'ItCast', '', DATE_ADD(DATE_SUB(NOW(), INTERVAL 25 DAY), INTERVAL '09:00:00' HOUR_SECOND)),
(4, 'demo4', MD5(CONCAT(MD5('123456'), 'ItCast')), 'ItCast', '', DATE_ADD(DATE_SUB(NOW(), INTERVAL 22 DAY), INTERVAL '23:15:00' HOUR_SECOND)),
(5, 'demo5', MD5(CONCAT(MD5('123456'), 'ItCast')), 'ItCast', '', DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '10:00:00' HOUR_SECOND)),
(6, 'demo6', MD5(CONCAT(MD5('123456'), 'ItCast')), 'ItCast', '', DATE_ADD(DATE_SUB(NOW(), INTERVAL 20 DAY), INTERVAL '16:00:00' HOUR_SECOND)),
(7, 'demo7', MD5(CONCAT(MD5('123456'), 'ItCast')), 'ItCast', '', DATE_ADD(DATE_SUB(NOW(), INTERVAL 32 DAY), INTERVAL '08:00:00' HOUR_SECOND)),
(8, 'demo8', MD5(CONCAT(MD5('123456'), 'ItCast')), 'ItCast', '', DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '11:00:00' HOUR_SECOND));

CREATE TABLE `shop_category` (
    `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '分类id',
    `name` VARCHAR(255) DEFAULT '' NOT NULL COMMENT '分类名称',
    `picture` VARCHAR(255) DEFAULT '' NOT NULL COMMENT '分类图片',
    `pid` BIGINT UNSIGNED DEFAULT 0 NOT NULL COMMENT '上级分类id',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB CHARSET=utf8mb4;

INSERT INTO `shop_category` (`id`, `name`, `picture`, `pid`) VALUES
(1, '潮流女装', '', 0),(2, '羽绒服', 'static/image/category/clothes/jackets.png', 1),
(3, '毛呢大衣', 'static/image/category/clothes/overcoat.jpg', 1),
(4, '连衣裙', 'static/image/category/clothes/dress.png', 1),
(5, '食品', '', 0),(6, '休闲零食', 'static/image/category/foods/biscuit.jpg', 5),
(7, '生鲜果蔬', 'static/image/category/foods/tomato.jpg', 5),
(8, '饮料汽水', 'static/image/category/foods/drinks.jpg', 5),
(9, '四季茗茶', 'static/image/category/foods/tea.jpg', 5),
(10, '粮油调味', 'static/image/category/foods/oil.jpg', 5),   
(11, '珠宝配饰', '', 0),(12, '时尚饰品', 'static/image/category/jewelry/ornaments.jpg', 11),
(13, '品质手表', 'static/image/category/jewelry/watch.jpg', 11),
(14, 'DIY饰品', 'static/image/category/jewelry/diy.jpg', 11),
(15, '日用百货', '', 0),(16, '居家日用', 'static/image/category/store/towel.png', 15),
(17, '个人清洁', 'static/image/category/store/paper.png', 15),
(18, '盆碗碟筷', 'static/image/category/store/bowl.png', 15),
(19, '茶杯茶具', 'static/image/category/store/cup.png', 15),
(20, '收纳整理', 'static/image/category/store/box.png', 15), 
(21, '手机数码', '', 0),(22, '手机', 'static/image/category/phone/phone.png', 21),
(23, '笔记本', 'static/image/category/phone/computer.png', 21),
(24, '数码配件', 'static/image/category/phone/headset.png', 21),
(25, '平板', 'static/image/category/phone/flat.png', 21),
(26, '相机', 'static/image/category/phone/camera.png', 21), 
(27, '户外运动', '', 0),(28, '运动鞋', 'static/image/category/motion/shoes.jpg', 27),
(29, '球类运动', 'static/image/category/motion/ball.png', 27),
(30, '垂钓用品', 'static/image/category/motion/fishingrod.png', 27),
(31, '运动服', 'static/image/category/motion/clothes.png', 27),
(32, '骑行装备', 'static/image/category/motion/bicycle.png', 27),
(33, '电动车', 'static/image/category/motion/vehicle.png', 27);

CREATE TABLE `shop_goods` (
    `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '商品id',
    `category_id` BIGINT UNSIGNED DEFAULT 0 NOT NULL COMMENT '分类id ',
    `name` VARCHAR(255) DEFAULT '' NOT NULL COMMENT '商品名称',
    `price` DECIMAL(10, 2) DEFAULT 0 NOT NULL COMMENT '商品价格',
    `picture` VARCHAR(255) DEFAULT '' NOT NULL COMMENT '商品图片',
    `stock` INT DEFAULT 0 NOT NULL COMMENT '商品库存',
    `spec` VARCHAR(255) DEFAULT '' NOT NULL COMMENT '商品规格', 
    `description` MEDIUMTEXT NOT NULL COMMENT '商品简介',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB CHARSET=utf8mb4;

INSERT INTO `shop_goods` (`id`, `category_id`, `name`, `price`, `picture`, `stock`, `spec`, `description`) VALUES
-- Existing 10 goods (IDs 1-10, category 7 生鲜果蔬, unchanged)
(1, 7, '葡萄柚', 10.00, 'static/image/goods/grapefruit.png', 10, '大果 300g','葡萄柚含有丰富的蛋白质、维生素、叶酸、无机盐、纤维素等等。'),
(2, 7, '葡萄', 10.00, 'static/image/goods/grape.png', 20, '一级果（净重4.5斤）','葡萄含有大量的维生素C，丰富的矿物质，日常食用，可以抗氧化、起到美容养颜的作用。'),
(3, 7, '西红柿', 3.00, 'static/image/goods/tomatoes.png', 20, '5斤装','西红柿属于常见的水果，不仅美味，还营养丰富，具有美容养颜、保护视力等功效。'),
(4, 7, '生菜', 6.00, 'static/image/goods/lettuce.png', 20, '1斤装','生菜可生食，脆嫩爽口，略甜，具有改善睡眠、减肥瘦身、保护视力等功效。'),
(5, 7, '菠菜', 4.00, 'static/image/goods/spinach.png', 50, '1斤装','菠菜富含类胡萝卜素、维生素C、维生素K，具有保护视力、美容养颜、缓解贫血、通肠导便的功效。'),
(6, 7, '脐橙', 8.00, 'static/image/goods/orange.png', 50, '1斤装', '赣南脐橙，江西省赣州市特产，中国国家地理标志产品。'),
(7, 7, '香菇', 8.00, 'static/image/goods/mushroom.jpg', 500, '1斤装','香菇肉质肥厚细嫩，味道鲜美，香气独特，营养丰富。'),
(8, 7, '进口香蕉', 2.00, 'static/image/goods/banana.jpeg', 60, '约250g，2根','香蕉为芭蕉科植物甘蕉的果实，果肉香甜。'),
(9, 7, '陕西蜜梨', 6.90, 'static/image/goods/pear.jpeg', 30, '约600g','梨味美汁多、甜中带酸，而且营养丰富。'),
(10, 7, '加力果', 26.80, 'static/image/goods/apple.jpeg', 19, '约680g/3个','加力果属于苹果的一种，只是普通水果，功效主要是提供营养物质。'),
-- 潮流女装 (IDs 11-13)
(11, 2,  '时尚羽绒服',  399.00, 'static/image/goods/down_jacket.jpg',        15, 'M/L/XL',    '冬季保暖羽绒服，90%白鹅绒填充'),
(12, 3,  '韩版毛呢大衣', 599.00, 'static/image/goods/wool_coat.jpg',          10, 'S/M/L',     '澳洲羊毛面料，经典双排扣设计'),
(13, 4,  '碎花连衣裙',   199.00, 'static/image/goods/floral_dress.jpg',        30, '均码',       '春夏新款碎花连衣裙，雪纺面料'),
-- 食品-零食 (IDs 14-15)
(14, 6,  '手工曲奇饼干', 29.90,  'static/image/goods/cookies.jpg',            80, '500g/盒',    '丹麦配方手工曲奇，奶香酥脆'),
(15, 6,  '坚果大礼包',   89.00,  'static/image/goods/nuts_gift.jpg',           40, '1.2kg/箱',  '6种坚果混装，每日坚果零食'),
-- 食品-饮料 (IDs 16-17)
(16, 8,  '无糖可乐',     4.00,   'static/image/goods/cola.jpg',              200, '330ml/罐',  '零度无糖可乐，0卡路里'),
(17, 8,  'NFC鲜榨橙汁',  12.90,  'static/image/goods/orange_juice.jpg',       60, '1L/瓶',      '100%NFC鲜榨橙汁，不加糖不加水'),
-- 食品-茗茶 (IDs 18-19)
(18, 9,  '龙井绿茶',     68.00,  'static/image/goods/longjing_tea.jpg',       35, '250g/罐',    '西湖龙井，明前特级绿茶'),
(19, 9,  '金骏眉红茶',   128.00, 'static/image/goods/black_tea.jpg',           25, '150g/罐',    '武夷山金骏眉，蜜香型红茶'),
-- 食品-粮油 (ID 20)
(20, 10, '特级初榨橄榄油',79.00, 'static/image/goods/olive_oil.jpg',          50, '500ml/瓶',  '意大利进口特级初榨橄榄油'),
-- 珠宝配饰-饰品 (IDs 21-22)
(21, 12, '925银耳钉',    99.00,  'static/image/goods/silver_earring.jpg',     20, '一对装',     'S925银针，简约几何造型'),
(22, 12, '水晶手链',    159.00,  'static/image/goods/crystal_bracelet.jpg',   15, '均码',        '天然白水晶，14K包金链'),
-- 珠宝配饰-手表 (ID 23)
(23, 13, '商务石英表',  899.00,  'static/image/goods/business_watch.jpg',      8, '表盘40mm',   '进口石英机芯，蓝宝石玻璃表镜'),
-- 日用百货 (IDs 24-29)
(24, 16, '纯棉浴巾',     49.00,  'static/image/goods/bath_towel.jpg',         30, '70×140cm',   '新疆长绒棉，600g加厚'),
(25, 16, '加厚垃圾袋',   15.90,  'static/image/goods/garbage_bag.jpg',       100, '100只/卷',   '加厚PE材质，承重15kg'),
(26, 17, '电动牙刷',    199.00,  'static/image/goods/electric_toothbrush.jpg',25, 'IPX7防水',   '声波震动，5档模式，USB充电'),
(27, 18, '骨瓷碗套装',   89.00,  'static/image/goods/bone_china_bowl.jpg',    20, '4只装',      '釉下彩骨瓷，微波炉可用'),
(28, 19, '紫砂茶杯',    129.00,  'static/image/goods/purple_clay_cup.jpg',    12, '250ml',      '宜兴紫砂，手工制作'),
(29, 20, '衣物收纳箱',   39.00,  'static/image/goods/storage_box.jpg',        40, '60×40×30cm','牛津布钢架收纳箱，可折叠'),
-- 手机数码 (IDs 30-32)
(30, 22, '智能手机壳',   29.00,  'static/image/goods/phone_case.jpg',         50, 'iPhone通用', 'TPU软壳，防摔防滑'),
(31, 23, '笔记本散热支架',79.00, 'static/image/goods/laptop_stand.jpg',       20, '可折叠',     '铝合金材质，6档高度调节'),
(32, 24, '无线蓝牙耳机',299.00, 'static/image/goods/bluetooth_earphone.jpg',  30, '蓝牙5.3',   '主动降噪，续航24小时'),
-- 户外运动 (IDs 33-34)
(33, 28, '轻量跑鞋',    399.00,  'static/image/goods/running_shoes.jpg',      25, '39-44码',    '全掌气垫缓震，透气飞织鞋面'),
(34, 31, '速干运动T恤',  79.00,  'static/image/goods/sport_tee.jpg',          35, 'M/L/XL/2XL','吸湿排汗面料，UPF50+防晒'),
-- 首页-HomeNew 每周上新 (IDs 35-38)
(35, 4,  '新春碎花连衣裙',  299.00, 'static/image/goods/spring_dress.jpg',    20, '均码',       '2023春季新款，雪纺碎花连衣裙'),
(36, 28, '商务休闲皮鞋',    399.00, 'static/image/goods/biz_shoes.jpg',        15, '39-44码',    '头层牛皮，商务休闲百搭款'),
(37, 13, '智能运动手表',    599.00, 'static/image/goods/sport_watch.jpg',      10, '表盘46mm',   '心率血氧GPS，运动模式20+'),
(38, 16, '北欧简约台灯',    129.00, 'static/image/goods/desk_lamp.jpg',        25, '可调亮度',   '北欧极简设计，三档色温调节'),
-- 首页-HomeTop 排行榜 (IDs 39-43)
(39, 22, '华为Mate 50 Pro', 5999.00, 'static/image/goods/huawei_mate50.jpg',    5, '256GB',      '超聚光XMAGE影像，鸿蒙操作系统'),
(40, 24, 'AirPods Pro 2代', 1799.00, 'static/image/goods/airpods_pro.jpg',    12, 'USB-C',      '自适应降噪，个性化空间音频'),
(41, 16, '戴森V12吸尘器',   3890.00, 'static/image/goods/dyson_v12.jpg',        3, '主机+6吸头', '激光探测微尘，LCD实时显示'),
(42, 17, 'SK-II神仙水230ml',1370.00, 'static/image/goods/skii_lotion.jpg',      8, '230ml',      'PITERA精华露护肤套装'),
(43, 16, '小米空气净化器',  1799.00, 'static/image/goods/xiaomi_purifier.jpg',  6, '适用48m²',  '甲醛净化，除菌除病毒'),
-- 首页-HomeProduct 商品推荐 (IDs 44-47)
(44, 16, '泰国天然乳胶枕',  299.00, 'static/image/goods/latex_pillow.jpg',    15, '60×40cm',   '泰国进口天然乳胶，护颈助眠'),
(45, 4,  '韩版新款女装',    199.00, 'static/image/goods/korea_fashion.jpg',    20, '均码',       '韩国东大门同款，宽松显瘦'),
(46, 6,  '北海道白色恋人',  89.00,  'static/image/goods/white_lovers.jpg',     30, '12枚/盒',   '日本进口，白巧克力夹心饼干'),
(47, 10, '澳洲天然蜂蜜',    128.00, 'static/image/goods/aussie_honey.jpg',    25, '500g/罐',   '澳洲麦卢卡蜂蜜，MGO100+');

CREATE TABLE `shop_goods_album` (
    `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '图片id',
    `goods_id` BIGINT UNSIGNED NOT NULL COMMENT '商品id',
    `picture` VARCHAR(255) DEFAULT '' NOT NULL COMMENT '商品图片',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB CHARSET=utf8mb4;

INSERT INTO `shop_goods_album` (`id`, `goods_id`, `picture`) VALUES
(1, 10, 'static/image/goods/album/apple1.jpg'),
(2, 10, 'static/image/goods/album/apple2.jpg'),
(3, 7, 'static/image/goods/spinach.png'),
(4, 7, 'static/image/goods/spinach.png'),
(5, 12, 'static/image/goods/wool_coat.jpg'),
(6, 15, 'static/image/goods/nuts_gift.jpg'),
(7, 22, 'static/image/goods/crystal_bracelet.jpg'),
(8, 23, 'static/image/goods/business_watch.jpg'),
(9, 32, 'static/image/goods/bluetooth_earphone.jpg'),
(10, 33, 'static/image/goods/running_shoes.jpg'),
(11, 39, 'static/image/goods/huawei_mate50.jpg'),
(12, 44, 'static/image/goods/latex_pillow.jpg');

-- ============================================================
-- 2. 订单相关表
-- ============================================================

CREATE TABLE `shop_order` (
    `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '订单id',
    `order_no` VARCHAR(32) UNIQUE NOT NULL COMMENT '订单号',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户id',
    `total_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '订单总金额',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态: 0-待支付 1-已支付',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='订单表';

INSERT INTO `shop_order` (`id`, `order_no`, `user_id`, `total_amount`, `status`, `pay_time`, `create_time`) VALUES
(1,  'ORD2026060101', 1, 120.40, 1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '11:30:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '11:20:00' HOUR_SECOND)),
(2,  'ORD2026060501', 1, 357.00, 1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '12:10:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '12:00:00' HOUR_SECOND)),
(3,  'ORD2026061001', 1, 200.00, 1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '20:30:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '20:20:00' HOUR_SECOND)),
(4,  'ORD2026061501', 1, 134.00, 1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '10:45:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '10:35:00' HOUR_SECOND)),
(5,  'ORD2026060301', 2, 41.00,  1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '15:20:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '15:10:00' HOUR_SECOND)),
(6,  'ORD2026061201', 2, 84.40,  1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '14:00:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:50:00' HOUR_SECOND)),
(7,  'ORD2026060201', 4, 190.00, 1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '23:40:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '23:30:00' HOUR_SECOND)),
(8,  'ORD2026060801', 4, 44.00,  1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '01:15:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '01:05:00' HOUR_SECOND)),
(9,  'ORD2026061801', 4, 35.00,  0, NULL,                  DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '00:30:00' HOUR_SECOND)),
(10, 'ORD2026061401', 6, 258.00, 1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '17:00:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '16:50:00' HOUR_SECOND)),
(11, 'ORD2026060701', 8, 1027.00,1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '12:30:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '12:20:00' HOUR_SECOND)),
(12, 'ORD2026061601', 8, 189.60, 1, DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '11:10:00' HOUR_SECOND), DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '11:00:00' HOUR_SECOND));

CREATE TABLE `shop_order_item` (
    `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '订单项id',
    `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单id',
    `goods_id` BIGINT UNSIGNED NOT NULL COMMENT '商品id',
    `goods_name` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '商品名称（快照）',
    `goods_price` DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '商品单价（快照）',
    `goods_picture` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '商品图片（快照）',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '购买数量',
    `subtotal` DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '小计金额',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    INDEX `idx_order_id` (`order_id`)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='订单项表';

INSERT INTO `shop_order_item` (`id`, `order_id`, `goods_id`, `goods_name`, `goods_price`, `goods_picture`, `quantity`, `subtotal`) VALUES
-- Order 1: demo1 - 加力果×3 + 脐橙×5 = 120.40
(1,  1, 10, '加力果',  26.80, 'static/image/goods/apple.jpeg',    3, 80.40),
(2,  1, 6,  '脐橙',    8.00,  'static/image/goods/orange.png',   5, 40.00),
-- Order 2: demo1 - 蓝牙耳机×1 + 手机壳×2 = 357.00
(3,  2, 32, '无线蓝牙耳机',  299.00, 'static/image/goods/bluetooth_earphone.jpg', 1, 299.00),
(4,  2, 30, '智能手机壳',    29.00,  'static/image/goods/phone_case.jpg',         2, 58.00),
-- Order 3: demo1 - 葡萄×10 + 菠菜×5 + 葡萄柚×8 = 200.00
(5,  3, 2,  '葡萄',    10.00, 'static/image/goods/grape.png',    10, 100.00),
(6,  3, 5,  '菠菜',    4.00,  'static/image/goods/spinach.png',  5,  20.00),
(7,  3, 1,  '葡萄柚',  10.00, 'static/image/goods/grapefruit.png',8,  80.00),
-- Order 4: demo1 - 加力果×5 = 134.00
(8,  4, 10, '加力果',  26.80, 'static/image/goods/apple.jpeg',   5, 134.00),
-- Order 5: demo2 - 西红柿×5 + 生菜×3 + 可乐×2 = 41.00
(9,  5, 3,  '西红柿',  3.00,  'static/image/goods/tomatoes.png',  5, 15.00),
(10, 5, 4,  '生菜',    6.00,  'static/image/goods/lettuce.png',   3, 18.00),
(11, 5, 16, '无糖可乐',4.00,  'static/image/goods/cola.jpg',      2, 8.00),
-- Order 6: demo2 - 香蕉×10 + 蜜梨×5 + 曲奇×1 = 84.40
(12, 6, 8,  '进口香蕉',2.00,  'static/image/goods/banana.jpeg',   10, 20.00),
(13, 6, 9,  '陕西蜜梨',6.90,  'static/image/goods/pear.jpeg',    5,  34.50),
(14, 6, 14, '手工曲奇饼干', 29.90, 'static/image/goods/cookies.jpg', 1, 29.90),
-- Order 7: demo4 - 坚果×2 + 可乐×3 = 190.00
(15, 7, 15, '坚果大礼包',  89.00, 'static/image/goods/nuts_gift.jpg',  2, 178.00),
(16, 7, 16, '无糖可乐',    4.00,  'static/image/goods/cola.jpg',       3, 12.00),
-- Order 8: demo4 - 香菇×4 + 菠菜×3 = 44.00
(17, 8, 7,  '香菇',    8.00,  'static/image/goods/mushroom.jpg',  4, 32.00),
(18, 8, 5,  '菠菜',    4.00,  'static/image/goods/spinach.png',   3, 12.00),
-- Order 9: demo4 - 葡萄柚×2 + 西红柿×5 = 35.00 (unpaid)
(19, 9, 1,  '葡萄柚',  10.00, 'static/image/goods/grapefruit.png', 2, 20.00),
(20, 9, 3,  '西红柿',  3.00,  'static/image/goods/tomatoes.png',   5, 15.00),
-- Order 10: demo6 - 银耳钉×1 + 水晶手链×1 = 258.00
(21, 10, 21, '925银耳钉',   99.00,  'static/image/goods/silver_earring.jpg',   1, 99.00),
(22, 10, 22, '水晶手链',   159.00,  'static/image/goods/crystal_bracelet.jpg', 1, 159.00),
-- Order 11: demo8 - 石英表×1 + 红茶×1 = 1027.00
(23, 11, 23, '商务石英表',  899.00, 'static/image/goods/business_watch.jpg',   1, 899.00),
(24, 11, 19, '金骏眉红茶',  128.00, 'static/image/goods/black_tea.jpg',         1, 128.00),
-- Order 12: demo8 - 加力果×2 + 龙井×2 = 189.60
(25, 12, 10, '加力果',  26.80, 'static/image/goods/apple.jpeg',    2, 53.60),
(26, 12, 18, '龙井绿茶',68.00, 'static/image/goods/longjing_tea.jpg',2, 136.00);

-- ============================================================
-- 3. 第17周新增：用户行为事件表
-- ============================================================

CREATE TABLE `shop_event` (
    `id`          BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '用户id',
    `event_type`  VARCHAR(32)     NOT NULL COMMENT '事件类型',
    `event_data`  JSON            DEFAULT NULL COMMENT '事件负载',
    `source`      VARCHAR(16)     NOT NULL DEFAULT 'frontend' COMMENT 'frontend/backend',
    `event_time`  DATETIME        NOT NULL COMMENT '事件发生时间',
    `create_time` DATETIME        DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user_time` (`user_id`, `event_time`),
    INDEX `idx_type_time` (`event_type`, `event_time`)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='用户行为事件';

-- 种子事件数据（模拟8个用户的不同行为模式）
INSERT INTO `shop_event` (`user_id`, `event_type`, `event_data`, `source`, `event_time`) VALUES
-- demo1: 活跃高价值 — 生鲜果蔬+手机数码, 高频高价值 (40条)
(1, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '10:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '10:05:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":10,"goodsName":"加力果"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '10:10:00' HOUR_SECOND)),
(1, 'add_cart','{"goodsId":10,"price":26.80}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '10:15:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":6,"goodsName":"脐橙"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '10:20:00' HOUR_SECOND)),
(1, 'add_cart','{"goodsId":6,"price":8.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '10:25:00' HOUR_SECOND)),
(1, 'create_order','{"orderNo":"ORD2026060101"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '11:20:00' HOUR_SECOND)),
(1, 'pay_order','{"orderNo":"ORD2026060101"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 18 DAY), INTERVAL '11:30:00' HOUR_SECOND)),
(1, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '11:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '11:05:00' HOUR_SECOND)),
(1, 'search','{"keyword":"耳机"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '11:20:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":32,"goodsName":"无线蓝牙耳机"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '11:25:00' HOUR_SECOND)),
(1, 'add_cart','{"goodsId":32,"price":299.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '11:30:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":30,"goodsName":"智能手机壳"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '11:40:00' HOUR_SECOND)),
(1, 'add_cart','{"goodsId":30,"price":29.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '11:45:00' HOUR_SECOND)),
(1, 'create_order','{"orderNo":"ORD2026060501"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '12:00:00' HOUR_SECOND)),
(1, 'pay_order','{"orderNo":"ORD2026060501"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 14 DAY), INTERVAL '12:10:00' HOUR_SECOND)),
(1, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '19:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '19:10:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":2,"goodsName":"葡萄"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '19:30:00' HOUR_SECOND)),
(1, 'add_cart','{"goodsId":2,"price":10.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '19:35:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":5,"goodsName":"菠菜"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '19:50:00' HOUR_SECOND)),
(1, 'add_cart','{"goodsId":5,"price":4.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '19:55:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '20:00:00' HOUR_SECOND)),
(1, 'add_cart','{"goodsId":1,"price":10.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '20:05:00' HOUR_SECOND)),
(1, 'create_order','{"orderNo":"ORD2026061001"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '20:20:00' HOUR_SECOND)),
(1, 'pay_order','{"orderNo":"ORD2026061001"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 9 DAY), INTERVAL '20:30:00' HOUR_SECOND)),
(1, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '09:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '09:10:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":10,"goodsName":"加力果"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '10:00:00' HOUR_SECOND)),
(1, 'add_cart','{"goodsId":10,"price":26.80}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '10:15:00' HOUR_SECOND)),
(1, 'create_order','{"orderNo":"ORD2026061501"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '10:35:00' HOUR_SECOND)),
(1, 'pay_order','{"orderNo":"ORD2026061501"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '10:45:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '09:30:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":3,"goodsName":"西红柿"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '09:40:00' HOUR_SECOND)),
(1, 'add_cart','{"goodsId":3,"price":3.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '09:45:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":31,"goodsName":"笔记本散热支架"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '10:00:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":39,"goodsName":"华为Mate 50 Pro"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '10:10:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/admin","title":"后台首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '14:00:00' HOUR_SECOND)),
(1, 'click','{"target":"menu_goods","page":"/admin/goods"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '14:05:00' HOUR_SECOND)),
-- demo2: 中等活跃 — 食品+粮油, 浏览+下单 (30条)
(2, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '14:00:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '14:10:00' HOUR_SECOND)),
(2, 'search','{"keyword":"蔬菜"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '14:30:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":3,"goodsName":"西红柿"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '14:35:00' HOUR_SECOND)),
(2, 'add_cart','{"goodsId":3,"price":3.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '14:40:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":4,"goodsName":"生菜"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '14:50:00' HOUR_SECOND)),
(2, 'add_cart','{"goodsId":4,"price":6.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '15:00:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":16,"goodsName":"无糖可乐"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '15:05:00' HOUR_SECOND)),
(2, 'add_cart','{"goodsId":16,"price":4.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '15:08:00' HOUR_SECOND)),
(2, 'create_order','{"orderNo":"ORD2026060301"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '15:10:00' HOUR_SECOND)),
(2, 'pay_order','{"orderNo":"ORD2026060301"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 16 DAY), INTERVAL '15:20:00' HOUR_SECOND)),
(2, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:00:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:10:00' HOUR_SECOND)),
(2, 'search','{"keyword":"水果"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:20:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":8,"goodsName":"进口香蕉"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:25:00' HOUR_SECOND)),
(2, 'add_cart','{"goodsId":8,"price":2.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:30:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":9,"goodsName":"陕西蜜梨"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:35:00' HOUR_SECOND)),
(2, 'add_cart','{"goodsId":9,"price":6.90}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:40:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":14,"goodsName":"手工曲奇饼干"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:43:00' HOUR_SECOND)),
(2, 'add_cart','{"goodsId":14,"price":29.90}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:46:00' HOUR_SECOND)),
(2, 'create_order','{"orderNo":"ORD2026061201"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '13:50:00' HOUR_SECOND)),
(2, 'pay_order','{"orderNo":"ORD2026061201"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL '14:00:00' HOUR_SECOND)),
(2, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '15:00:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '15:10:00' HOUR_SECOND)),
(2, 'search','{"keyword":"饮料"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '15:15:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":17,"goodsName":"NFC鲜榨橙汁"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '15:20:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":20,"goodsName":"特级初榨橄榄油"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '15:30:00' HOUR_SECOND)),
(2, 'login','{}','backend',DATE_ADD(NOW(), INTERVAL '10:00:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(NOW(), INTERVAL '10:10:00' HOUR_SECOND)),
(2, 'search','{"keyword":"茶"}','frontend',DATE_ADD(NOW(), INTERVAL '10:15:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":18,"goodsName":"龙井绿茶"}','frontend',DATE_ADD(NOW(), INTERVAL '10:20:00' HOUR_SECOND)),
-- demo3: 沉默用户 — 仅浏览女装 (6条)
(3, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 25 DAY), INTERVAL '09:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 25 DAY), INTERVAL '09:05:00' HOUR_SECOND)),
(3, 'browse_goods','{"goodsId":11,"goodsName":"时尚羽绒服"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 25 DAY), INTERVAL '09:10:00' HOUR_SECOND)),
(3, 'browse_goods','{"goodsId":13,"goodsName":"碎花连衣裙"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 25 DAY), INTERVAL '09:15:00' HOUR_SECOND)),
(3, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 24 DAY), INTERVAL '08:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 24 DAY), INTERVAL '08:05:00' HOUR_SECOND)),
-- demo4: 夜猫族 — 零食+饮料, 22:00-2:00活动 (25条)
(4, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '22:00:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '22:10:00' HOUR_SECOND)),
(4, 'search','{"keyword":"零食"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '22:20:00' HOUR_SECOND)),
(4, 'browse_goods','{"goodsId":15,"goodsName":"坚果大礼包"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '22:25:00' HOUR_SECOND)),
(4, 'add_cart','{"goodsId":15,"price":89.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '22:30:00' HOUR_SECOND)),
(4, 'browse_goods','{"goodsId":16,"goodsName":"无糖可乐"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '22:35:00' HOUR_SECOND)),
(4, 'add_cart','{"goodsId":16,"price":4.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '22:40:00' HOUR_SECOND)),
(4, 'create_order','{"orderNo":"ORD2026060201"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '23:30:00' HOUR_SECOND)),
(4, 'pay_order','{"orderNo":"ORD2026060201"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 17 DAY), INTERVAL '23:40:00' HOUR_SECOND)),
(4, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '00:00:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '00:10:00' HOUR_SECOND)),
(4, 'search','{"keyword":"香菇"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '00:20:00' HOUR_SECOND)),
(4, 'browse_goods','{"goodsId":7,"goodsName":"香菇"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '00:25:00' HOUR_SECOND)),
(4, 'add_cart','{"goodsId":7,"price":8.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '00:35:00' HOUR_SECOND)),
(4, 'browse_goods','{"goodsId":5,"goodsName":"菠菜"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '00:45:00' HOUR_SECOND)),
(4, 'add_cart','{"goodsId":5,"price":4.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '00:50:00' HOUR_SECOND)),
(4, 'create_order','{"orderNo":"ORD2026060801"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '01:05:00' HOUR_SECOND)),
(4, 'pay_order','{"orderNo":"ORD2026060801"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 11 DAY), INTERVAL '01:15:00' HOUR_SECOND)),
(4, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '23:30:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '23:35:00' HOUR_SECOND)),
(4, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '23:50:00' HOUR_SECOND)),
(4, 'add_cart','{"goodsId":1,"price":10.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '23:55:00' HOUR_SECOND)),
(4, 'browse_goods','{"goodsId":3,"goodsName":"西红柿"}','frontend',DATE_ADD(NOW(), INTERVAL '00:15:00' HOUR_SECOND)),
(4, 'add_cart','{"goodsId":3,"price":3.00}','frontend',DATE_ADD(NOW(), INTERVAL '00:20:00' HOUR_SECOND)),
(4, 'create_order','{"orderNo":"ORD2026061801"}','backend',DATE_ADD(NOW(), INTERVAL '00:30:00' HOUR_SECOND)),
-- demo5: 新用户 — 户外运动, 仅浏览 (12条)
(5, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '10:00:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '10:05:00' HOUR_SECOND)),
(5, 'search','{"keyword":"跑鞋"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '10:20:00' HOUR_SECOND)),
(5, 'browse_goods','{"goodsId":33,"goodsName":"轻量跑鞋"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '10:25:00' HOUR_SECOND)),
(5, 'browse_goods','{"goodsId":34,"goodsName":"速干运动T恤"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '10:30:00' HOUR_SECOND)),
(5, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '14:00:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '14:05:00' HOUR_SECOND)),
(5, 'search','{"keyword":"跑步"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '14:10:00' HOUR_SECOND)),
(5, 'browse_goods','{"goodsId":33,"goodsName":"轻量跑鞋"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '14:15:00' HOUR_SECOND)),
(5, 'login','{}','backend',DATE_ADD(NOW(), INTERVAL '09:00:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(NOW(), INTERVAL '09:05:00' HOUR_SECOND)),
(5, 'browse_goods','{"goodsId":36,"goodsName":"商务休闲皮鞋"}','frontend',DATE_ADD(NOW(), INTERVAL '09:10:00' HOUR_SECOND)),
(5, 'search','{"keyword":"运动鞋"}','frontend',DATE_ADD(NOW(), INTERVAL '09:15:00' HOUR_SECOND)),
-- demo6: 偶尔登录 — 珠宝配饰 (18条)
(6, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '15:00:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '15:05:00' HOUR_SECOND)),
(6, 'search','{"keyword":"饰品"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '15:20:00' HOUR_SECOND)),
(6, 'browse_goods','{"goodsId":21,"goodsName":"925银耳钉"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '15:25:00' HOUR_SECOND)),
(6, 'browse_goods','{"goodsId":22,"goodsName":"水晶手链"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '15:35:00' HOUR_SECOND)),
(6, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '15:30:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '15:35:00' HOUR_SECOND)),
(6, 'browse_goods','{"goodsId":21,"goodsName":"925银耳钉"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '16:00:00' HOUR_SECOND)),
(6, 'add_cart','{"goodsId":21,"price":99.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '16:05:00' HOUR_SECOND)),
(6, 'browse_goods','{"goodsId":22,"goodsName":"水晶手链"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '16:15:00' HOUR_SECOND)),
(6, 'add_cart','{"goodsId":22,"price":159.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '16:20:00' HOUR_SECOND)),
(6, 'create_order','{"orderNo":"ORD2026061401"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '16:50:00' HOUR_SECOND)),
(6, 'pay_order','{"orderNo":"ORD2026061401"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '17:00:00' HOUR_SECOND)),
(6, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '11:00:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '11:05:00' HOUR_SECOND)),
(6, 'browse_goods','{"goodsId":23,"goodsName":"商务石英表"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '11:10:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home/goods","title":"商品列表"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '11:15:00' HOUR_SECOND)),
(6, 'click','{"target":"goods_jewelry"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '11:16:00' HOUR_SECOND)),
-- demo7: 沉睡用户 — 仅登录+首页 (5条)
(7, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 32 DAY), INTERVAL '08:00:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 32 DAY), INTERVAL '08:05:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home/goods","title":"商品列表"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 32 DAY), INTERVAL '08:10:00' HOUR_SECOND)),
(7, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 31 DAY), INTERVAL '09:00:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 31 DAY), INTERVAL '09:05:00' HOUR_SECOND)),
-- demo8: 高客单价 — 品质手表+茗茶 (20条)
(8, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '10:00:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '10:05:00' HOUR_SECOND)),
(8, 'search','{"keyword":"手表"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '10:20:00' HOUR_SECOND)),
(8, 'browse_goods','{"goodsId":23,"goodsName":"商务石英表"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '10:25:00' HOUR_SECOND)),
(8, 'add_cart','{"goodsId":23,"price":899.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '10:30:00' HOUR_SECOND)),
(8, 'browse_goods','{"goodsId":19,"goodsName":"金骏眉红茶"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '10:40:00' HOUR_SECOND)),
(8, 'add_cart','{"goodsId":19,"price":128.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '10:45:00' HOUR_SECOND)),
(8, 'browse_goods','{"goodsId":18,"goodsName":"龙井绿茶"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '11:00:00' HOUR_SECOND)),
(8, 'create_order','{"orderNo":"ORD2026060701"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '12:20:00' HOUR_SECOND)),
(8, 'pay_order','{"orderNo":"ORD2026060701"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 12 DAY), INTERVAL '12:30:00' HOUR_SECOND)),
(8, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '09:30:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '09:35:00' HOUR_SECOND)),
(8, 'search','{"keyword":"茶叶"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '09:50:00' HOUR_SECOND)),
(8, 'browse_goods','{"goodsId":18,"goodsName":"龙井绿茶"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '10:00:00' HOUR_SECOND)),
(8, 'add_cart','{"goodsId":18,"price":68.00}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '10:05:00' HOUR_SECOND)),
(8, 'browse_goods','{"goodsId":10,"goodsName":"加力果"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '10:10:00' HOUR_SECOND)),
(8, 'add_cart','{"goodsId":10,"price":26.80}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '10:15:00' HOUR_SECOND)),
(8, 'create_order','{"orderNo":"ORD2026061601"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '11:00:00' HOUR_SECOND)),
(8, 'pay_order','{"orderNo":"ORD2026061601"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '11:10:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '11:00:00' HOUR_SECOND)),
(8, 'browse_goods','{"goodsId":23,"goodsName":"商务石英表"}','frontend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '11:10:00' HOUR_SECOND));

-- ============================================================
-- 4. 用户画像表
-- ============================================================

CREATE TABLE `shop_user_tag` (
    `id`         BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    `user_id`    BIGINT UNSIGNED NOT NULL,
    `tag_key`    VARCHAR(32)     NOT NULL,
    `tag_value`  VARCHAR(64)     NOT NULL,
    `tag_source` VARCHAR(16)     NOT NULL DEFAULT 'rule',
    `created_at` DATETIME        DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_user_tag` (`user_id`, `tag_key`),
    INDEX `idx_tag` (`tag_key`, `tag_value`)
) ENGINE=InnoDB CHARSET=utf8mb4;

CREATE TABLE `shop_user_rfm` (
    `id`           BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    `user_id`      BIGINT UNSIGNED NOT NULL UNIQUE,
    `recency`      INT             NOT NULL,
    `frequency`    INT             NOT NULL,
    `monetary`     DECIMAL(10,2)   NOT NULL,
    `cluster`      TINYINT         DEFAULT NULL,
    `cluster_name` VARCHAR(16)     DEFAULT NULL,
    `update_time`  DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_cluster` (`cluster`)
) ENGINE=InnoDB CHARSET=utf8mb4;

INSERT INTO `shop_user_rfm` (`user_id`, `recency`, `frequency`, `monetary`, `cluster`, `cluster_name`) VALUES
(1, 5,  4, 811.40,  0, '重要价值用户'),
(2, 8,  2, 125.40,  1, '重要发展用户'),
(4, 2,  3, 269.00,  2, '重要保持用户'),
(6, 6,  1, 258.00,  1, '重要发展用户'),
(8, 4,  2, 1216.60, 1, '重要发展用户');

-- ============================================================
-- 5. 推荐日志表
-- ============================================================

CREATE TABLE `shop_recommend_log` (
    `id`          BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    `user_id`     BIGINT UNSIGNED NOT NULL,
    `strategy`    VARCHAR(16)     NOT NULL,
    `goods_ids`   JSON            NOT NULL,
    `create_time` DATETIME        DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user` (`user_id`)
) ENGINE=InnoDB CHARSET=utf8mb4;

-- ============================================================
-- 6. 冷启动迁移：为历史用户标记已完成
-- ============================================================

-- shop_user_tag: 标记 preferred_category（6个顶级分类）
INSERT IGNORE INTO `shop_user_tag` (`user_id`, `tag_key`, `tag_value`, `tag_source`, `created_at`) VALUES
(1, 'preferred_category', '1,5,11,15,21,27', 'migration', NOW()),
(2, 'preferred_category', '1,5,11,15,21,27', 'migration', NOW()),
(3, 'preferred_category', '1,5,11,15,21,27', 'migration', NOW()),
(4, 'preferred_category', '1,5,11,15,21,27', 'migration', NOW()),
(5, 'preferred_category', '1,5,11,15,21,27', 'migration', NOW()),
(6, 'preferred_category', '1,5,11,15,21,27', 'migration', NOW()),
(7, 'preferred_category', '1,5,11,15,21,27', 'migration', NOW()),
(8, 'preferred_category', '1,5,11,15,21,27', 'migration', NOW());

-- shop_event: 记录冷启动完成事件

INSERT INTO `shop_event` (`user_id`, `event_type`, `event_data`, `source`, `event_time`) VALUES
(1, 'coldstart_complete', '{"source":"migration"}', 'backend', NOW()),
(2, 'coldstart_complete', '{"source":"migration"}', 'backend', NOW()),
(3, 'coldstart_complete', '{"source":"migration"}', 'backend', NOW()),
(4, 'coldstart_complete', '{"source":"migration"}', 'backend', NOW()),
(5, 'coldstart_complete', '{"source":"migration"}', 'backend', NOW()),
(6, 'coldstart_complete', '{"source":"migration"}', 'backend', NOW()),
(7, 'coldstart_complete', '{"source":"migration"}', 'backend', NOW()),
(8, 'coldstart_complete', '{"source":"migration"}', 'backend', NOW());

-- ============================================================
-- 7. 一周流量模拟数据（PV/UV/DAU/GMV统计用）
-- ============================================================
-- PV/UV: count($$page_view$$ events) / distinct(page_view users)
-- DAU: distinct users across ALL events
-- Target per day (PV, UV, DAU):
-- Day0(Thu): 20, 6, 8 | Day-1(Fri): 22, 7, 8 | Day-2(Sat): 25, 8, 8
-- Day-3(Sun): 28, 8, 8 | Day-4(Mon): 30, 8, 8 | Day-5(Tue): 12, 5, 8
-- Today(Wed):  8, 4, 6
-- Note: DAU cannot exceed 8 (total users); Sat/Sun show DAU>UV gap

INSERT INTO `shop_event` (`user_id`, `event_type`, `event_data`, `source`, `event_time`) VALUES
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '08:05:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '08:15:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '08:25:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '09:00:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '09:10:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '09:20:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '12:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '12:15:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '12:30:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '13:00:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '13:15:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '14:00:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '14:10:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '14:20:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '14:30:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '15:00:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '15:10:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '15:30:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '16:00:00' HOUR_SECOND)),
(7, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '16:15:00' HOUR_SECOND)),
(7, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '19:00:00' HOUR_SECOND)),
(8, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '19:20:00' HOUR_SECOND)),
(8, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '19:30:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '20:00:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL '20:10:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '20:30:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '21:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '21:15:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '21:30:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '22:00:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '08:05:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '08:15:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '08:25:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '09:00:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '09:10:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '09:20:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '12:00:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '12:15:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '12:30:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '13:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '13:15:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '14:00:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '14:10:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '14:20:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '14:30:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '15:00:00' HOUR_SECOND)),
(8, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '15:10:00' HOUR_SECOND)),
(8, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '15:30:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '16:00:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL '16:15:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '19:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '19:20:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '19:30:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '20:00:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '20:10:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '20:30:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '21:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '21:15:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '21:30:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '22:00:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '08:05:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '08:15:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '08:25:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '09:00:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '09:10:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '09:20:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '12:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '12:15:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '12:30:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '13:00:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '13:15:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '14:00:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '14:10:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '14:20:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '14:30:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL '15:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '15:10:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '15:30:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '16:00:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '16:15:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '19:00:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '19:20:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '19:30:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '20:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '20:10:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '20:30:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '21:00:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '21:15:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '21:30:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '22:00:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '08:05:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '08:15:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '08:25:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '09:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '09:10:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '09:20:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '12:00:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '12:15:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '12:30:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '13:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '13:15:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '14:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '14:10:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '14:20:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '14:30:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL '15:00:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '15:10:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '15:30:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '16:00:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '16:15:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '19:00:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '19:20:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '19:30:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '20:00:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '20:10:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '20:30:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '21:00:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '21:15:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '21:30:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '22:00:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '08:05:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '08:15:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '08:25:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '09:00:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '09:10:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '09:20:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '12:00:00' HOUR_SECOND)),
(7, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '12:15:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '12:30:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '13:00:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '13:15:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '14:00:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '14:10:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '14:20:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '14:30:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '15:00:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL '15:10:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '15:30:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '16:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '16:15:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '19:00:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '19:20:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '19:30:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '20:00:00' HOUR_SECOND)),
(3, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '20:10:00' HOUR_SECOND)),
(4, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '20:30:00' HOUR_SECOND)),
(5, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '21:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '21:15:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '21:30:00' HOUR_SECOND)),
(6, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '22:00:00' HOUR_SECOND)),
(6, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '08:05:00' HOUR_SECOND)),
(7, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '08:15:00' HOUR_SECOND)),
(7, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '08:25:00' HOUR_SECOND)),
(8, 'login','{}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '09:00:00' HOUR_SECOND)),
(8, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '09:10:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '09:20:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL '12:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(NOW(), INTERVAL '12:15:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(NOW(), INTERVAL '12:30:00' HOUR_SECOND)),
(8, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(NOW(), INTERVAL '13:00:00' HOUR_SECOND)),
(1, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(NOW(), INTERVAL '13:15:00' HOUR_SECOND)),
(2, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(NOW(), INTERVAL '14:00:00' HOUR_SECOND)),
(6, 'page_view','{"page":"/home","title":"首页"}','backend',DATE_ADD(NOW(), INTERVAL '14:10:00' HOUR_SECOND)),
(3, 'login','{}','backend',DATE_ADD(NOW(), INTERVAL '14:20:00' HOUR_SECOND)),
(3, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(NOW(), INTERVAL '14:30:00' HOUR_SECOND)),
(4, 'login','{}','backend',DATE_ADD(NOW(), INTERVAL '15:00:00' HOUR_SECOND)),
(4, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(NOW(), INTERVAL '15:10:00' HOUR_SECOND)),
(1, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(NOW(), INTERVAL '15:30:00' HOUR_SECOND)),
(2, 'browse_goods','{"goodsId":1,"goodsName":"葡萄柚"}','backend',DATE_ADD(NOW(), INTERVAL '16:00:00' HOUR_SECOND));

-- ============================================================
-- Demo3 新增表
-- ============================================================

-- 4. 聊天会话表

CREATE TABLE IF NOT EXISTS `shop_chat_session` (
    `id`          BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `title`       VARCHAR(128) NOT NULL DEFAULT '新对话' COMMENT '会话标题',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='聊天会话';

-- 5. 聊天消息表

CREATE TABLE IF NOT EXISTS `shop_chat_message` (
    `id`           BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    `session_id`   BIGINT UNSIGNED NOT NULL COMMENT '会话ID',
    `role`         VARCHAR(16) NOT NULL COMMENT '角色: user / assistant / system',
    `content`      MEDIUMTEXT NOT NULL COMMENT '消息内容(Markdown)',
    `msg_type`     VARCHAR(16) NOT NULL DEFAULT 'text' COMMENT '消息类型: text / image / voice / image_gen',
    `meta`         JSON DEFAULT NULL COMMENT '元数据（图片URL、语音URL、引用来源等）',
    `create_time`  DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    INDEX `idx_session_id` (`session_id`)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='聊天消息';

-- 6. 知识库文章表

CREATE TABLE IF NOT EXISTS `shop_knowledge` (
    `id`          BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    `title`       VARCHAR(255) NOT NULL COMMENT '文章标题',
    `content`     MEDIUMTEXT NOT NULL COMMENT '文章内容',
    `category`    VARCHAR(32) NOT NULL DEFAULT 'general' COMMENT '分类: general/return/delivery/payment/product',
    `embedding`   JSON DEFAULT NULL COMMENT '文本向量（JSON数组，BGE-large-zh 1024维）',
    `enabled`     TINYINT NOT NULL DEFAULT 1 COMMENT '启用: 0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='知识库';

-- 7. 种子知识数据

INSERT INTO `shop_knowledge` (`title`, `content`, `category`, `embedding`) VALUES
('退换货政策', '本商城支持7天无理由退换货。商品需保持原包装完好，不影响二次销售。退货运费由买家承担，换货运费由商城承担。退款将在收到退货后3个工作日内原路返回。', 'return', NULL),
('发货说明', '订单支付成功后，我们会在48小时内发货。默认使用圆通快递，全国大部分地区3-5天送达。满99元包邮，不满99元收取8元运费。', 'delivery', NULL),
('支付方式', '本商城支持微信支付和支付宝支付。暂不支持货到付款和银行卡直接支付。支付过程中如遇问题，请联系客服。', 'payment', NULL),
('关于我们', '微商城是一家专注于品质生活的综合电商平台，涵盖女装、食品、珠宝配饰、日用百货、手机数码、户外运动等品类。我们致力于为顾客提供优质商品和贴心服务。', 'general', NULL),
('商品咨询', '商品的规格、材质、尺寸等信息请查看商品详情页。如有特殊需求，可在下单时备注。商品图片均为实物拍摄，因显示器差异可能存在轻微色差。', 'product', NULL),
('售后服务', '收到商品后如有质量问题，请在24小时内联系客服并提供照片凭证。确认质量问题后，我们将安排补发或退款。人为损坏不在售后范围内。', 'return', NULL),
('优惠活动', '新用户注册即送10元无门槛优惠券。每周三为会员日，全场9折。邀请好友注册可获得20元优惠券。优惠券不可叠加使用。', 'general', NULL),
('会员权益', '普通会员享9.8折，银卡会员（年消费满1000元）享9.5折，金卡会员（年消费满5000元）享9折。会员等级每年1月1日重置。', 'general', NULL);


-- 8. AI配置表

CREATE TABLE IF NOT EXISTS `shop_ai_config` (
    `id`          BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    `config_key`  VARCHAR(64) UNIQUE NOT NULL COMMENT '配置键',
    `config_value` TEXT NOT NULL COMMENT '配置值',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='AI配置';

INSERT IGNORE INTO `shop_ai_config` (`config_key`, `config_value`) VALUES
('api_key', ''),
('base_url', ''),
('chat_model', ''),
('vision_model', ''),
('asr_model', ''),
('image_gen_model', ''),
('embedding_model', ''),
('tool_call_enabled', 'true'),
('system_prompt', '');