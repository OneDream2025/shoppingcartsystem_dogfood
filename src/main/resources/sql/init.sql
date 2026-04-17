CREATE DATABASE IF NOT EXISTS shopping_cart DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE shopping_cart;

DROP TABLE IF EXISTS product_category;
CREATE TABLE product_category (
    id BIGINT PRIMARY KEY COMMENT '分类ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(255) COMMENT '分类图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_parent_id(parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

DROP TABLE IF EXISTS product;
CREATE TABLE product (
    id BIGINT PRIMARY KEY COMMENT '商品ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    image VARCHAR(255) COMMENT '商品图片',
    images TEXT COMMENT '商品图片集，JSON格式',
    description TEXT COMMENT '商品描述',
    price DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    spec VARCHAR(100) COMMENT '商品规格',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_category_id(category_id),
    INDEX idx_name(name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

DROP TABLE IF EXISTS cart;
CREATE TABLE cart (
    id BIGINT PRIMARY KEY COMMENT '购物车ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    spec VARCHAR(100) COMMENT '商品规格',
    quantity INT NOT NULL DEFAULT 1 COMMENT '商品数量',
    selected TINYINT DEFAULT 1 COMMENT '是否选中：0-未选中，1-选中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    UNIQUE KEY uk_user_product(user_id, product_id, spec),
    INDEX idx_user_id(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

DROP TABLE IF EXISTS user_address;
CREATE TABLE user_address (
    id BIGINT PRIMARY KEY COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    receiver VARCHAR(50) NOT NULL COMMENT '收货人',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    province VARCHAR(50) NOT NULL COMMENT '省份',
    city VARCHAR(50) NOT NULL COMMENT '城市',
    district VARCHAR(50) NOT NULL COMMENT '区县',
    detail_address VARCHAR(255) NOT NULL COMMENT '详细地址',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_user_id(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收货地址表';

DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
    id BIGINT PRIMARY KEY COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    address_id BIGINT NOT NULL COMMENT '收货地址ID',
    receiver VARCHAR(50) NOT NULL COMMENT '收货人',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    address VARCHAR(500) NOT NULL COMMENT '收货地址',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    pay_amount DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    pay_type TINYINT COMMENT '支付方式：1-支付宝，2-微信',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '订单状态：1-待支付，2-已支付，3-待发货，4-已发货，5-已完成，6-已取消',
    remark VARCHAR(500) COMMENT '订单备注',
    expire_time DATETIME COMMENT '过期时间',
    pay_time DATETIME COMMENT '支付时间',
    ship_time DATETIME COMMENT '发货时间',
    finish_time DATETIME COMMENT '完成时间',
    cancel_time DATETIME COMMENT '取消时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_user_id(user_id),
    INDEX idx_order_no(order_no),
    INDEX idx_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

DROP TABLE IF EXISTS order_item;
CREATE TABLE order_item (
    id BIGINT PRIMARY KEY COMMENT '订单项ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    product_image VARCHAR(255) COMMENT '商品图片',
    spec VARCHAR(100) COMMENT '商品规格',
    price DECIMAL(10,2) NOT NULL COMMENT '商品单价',
    quantity INT NOT NULL COMMENT '商品数量',
    total_price DECIMAL(10,2) NOT NULL COMMENT '商品总价',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id(order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

INSERT INTO product_category (id, parent_id, name, sort) VALUES
(1, 0, '数码电器', 1),
(2, 0, '服装鞋帽', 2),
(3, 0, '食品生鲜', 3),
(4, 1, '手机数码', 1),
(5, 1, '电脑办公', 2),
(6, 1, '家用电器', 3),
(7, 2, '男装', 1),
(8, 2, '女装', 2),
(9, 3, '水果', 1),
(10, 3, '蔬菜', 2);

INSERT INTO product (id, category_id, name, image, description, price, stock, spec) VALUES
(1, 4, 'iPhone 15 Pro', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20smartphone%20product%20photo&image_size=square_hd', '苹果最新款旗舰手机，A17 Pro芯片，钛金属边框', 8999.00, 100, '256GB 原色钛金属'),
(2, 4, '华为Mate 60 Pro', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20smartphone%20product%20photo&image_size=square_hd', '华为旗舰手机，麒麟芯片，卫星通话功能', 6999.00, 150, '512GB 雅丹黑'),
(3, 5, 'MacBook Pro 14', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20product%20photo&image_size=square_hd', 'Apple M3 Pro芯片，18GB内存，512GB存储', 14999.00, 50, 'M3 Pro 18GB+512GB'),
(4, 6, '戴森V15吸尘器', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Dyson%20V15%20vacuum%20cleaner%20product%20photo&image_size=square_hd', '激光探测灰尘，智能感应吸力', 4990.00, 80, '标准版'),
(5, 7, '优衣库男士T恤', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=men%20white%20cotton%20t-shirt%20product%20photo&image_size=square_hd', '纯棉材质，舒适透气', 99.00, 500, 'XL 白色'),
(6, 8, 'ZARA女士连衣裙', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=women%20summer%20dress%20fashion%20product%20photo&image_size=square_hd', '夏季新款，优雅设计', 299.00, 200, 'M 蓝色'),
(7, 9, '进口车厘子', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=red%20cherries%20fresh%20fruit%20product%20photo&image_size=square_hd', '智利进口，新鲜甜美', 89.00, 300, '2斤装 J级'),
(8, 10, '有机西兰花', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=organic%20broccoli%20fresh%20vegetable%20product%20photo&image_size=square_hd', '绿色有机，营养健康', 12.90, 1000, '500g');

INSERT INTO user_address (id, user_id, receiver, phone, province, city, district, detail_address, is_default) VALUES
(1, 1, '张三', '13800138001', '北京市', '北京市', '朝阳区', '建国门外大街1号国贸大厦A座1001室', 1),
(2, 1, '李四', '13800138002', '上海市', '上海市', '浦东新区', '陆家嘴金融中心88号金茂大厦50层', 0),
(3, 1, '王五', '13800138003', '广东省', '深圳市', '南山区', '科技园南区腾讯大厦20层', 0);
