BEGIN TRANSACTION;
CREATE TABLE addresses (
      id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      name TEXT NOT NULL,
      phone TEXT NOT NULL,
      province TEXT NOT NULL,
      city TEXT NOT NULL,
      district TEXT NOT NULL,
      detail TEXT NOT NULL,
      is_default INTEGER DEFAULT 0,
      created_at TEXT DEFAULT (datetime('now', 'localtime')),
      FOREIGN KEY (user_id) REFERENCES users(id)
    );
INSERT INTO "addresses" VALUES('a1','u1','张三','13800138000','广东省','深圳市','南山区','科技园路1号',1,'2026-06-08 18:22:15');
INSERT INTO "addresses" VALUES('a2','u1','张三','13800138000','北京市','北京市','朝阳区','三里屯路19号',0,'2026-06-08 18:22:15');
INSERT INTO "addresses" VALUES('a3','u1','李四','13900139000','上海市','上海市','浦东新区','陆家嘴环路1000号',0,'2026-06-08 18:22:15');
CREATE TABLE banners (
      id TEXT PRIMARY KEY,
      image TEXT DEFAULT '',
      title TEXT DEFAULT '',
      link TEXT DEFAULT '',
      sort_order INTEGER DEFAULT 0
    );
INSERT INTO "banners" VALUES('1','https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=800&h=400&fit=crop','夏日大促','sale',1);
INSERT INTO "banners" VALUES('2','https://images.unsplash.com/photo-1531297484001-80022131f5a1?w=800&h=400&fit=crop','新品上市','new',2);
INSERT INTO "banners" VALUES('3','https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=800&h=400&fit=crop','限时抢购','flash',3);
CREATE TABLE cart_items (
      id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      product_id TEXT NOT NULL,
      product_name TEXT DEFAULT '',
      product_image TEXT DEFAULT '',
      price REAL DEFAULT 0,
      quantity INTEGER DEFAULT 1,
      selected_spec TEXT DEFAULT '{}',
      added_at TEXT DEFAULT (datetime('now', 'localtime')),
      FOREIGN KEY (user_id) REFERENCES users(id),
      FOREIGN KEY (product_id) REFERENCES products(id)
    );
CREATE TABLE categories (
      id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      icon TEXT DEFAULT '',
      sort_order INTEGER DEFAULT 0
    );
INSERT INTO "categories" VALUES('1','手机数码','📱',0);
INSERT INTO "categories" VALUES('2','电脑办公','💻',1);
INSERT INTO "categories" VALUES('3','家用电器','🏠',2);
INSERT INTO "categories" VALUES('4','服饰鞋包','👗',3);
INSERT INTO "categories" VALUES('5','美妆护肤','💄',4);
INSERT INTO "categories" VALUES('6','食品生鲜','🍎',5);
INSERT INTO "categories" VALUES('7','母婴用品','👶',6);
INSERT INTO "categories" VALUES('8','家居家装','🛋️',7);
CREATE TABLE community_posts (
      id TEXT PRIMARY KEY,
      author_id TEXT NOT NULL,
      author_name TEXT DEFAULT '',
      author_avatar TEXT DEFAULT '',
      images TEXT DEFAULT '[]',
      content TEXT DEFAULT '',
      likes INTEGER DEFAULT 0,
      comments INTEGER DEFAULT 0,
      publish_time TEXT DEFAULT (datetime('now', 'localtime')),
      tags TEXT DEFAULT '[]',
      FOREIGN KEY (author_id) REFERENCES users(id)
    );
INSERT INTO "community_posts" VALUES('1','u2','时尚达人Amy','https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100&h=100&fit=crop','["https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=600&h=600&fit=crop","https://images.unsplash.com/photo-1483985988355-763728e1935b?w=600&h=600&fit=crop"]','今日穿搭分享！这套秋季搭配真的太喜欢了，简约又不失个性～ #秋季穿搭 #日常搭配',1234,89,'2024-06-07 16:00:00','["秋季穿搭","日常搭配"]');
INSERT INTO "community_posts" VALUES('2','u3','科技测评君','https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&h=100&fit=crop','["https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=600&h=600&fit=crop","https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&h=600&fit=crop","https://images.unsplash.com/photo-1546868871-af0de0ae72be?w=600&h=600&fit=crop"]','新入手的数码好物分享，性价比超高！强烈推荐给大家 #数码好物 #科技生活',2345,156,'2024-06-07 15:00:00','["数码好物","科技生活"]');
INSERT INTO "community_posts" VALUES('3','u4','美食探店员','https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100&h=100&fit=crop','["https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=600&h=600&fit=crop","https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=600&h=600&fit=crop"]','发现一家超棒的餐厅，环境优雅，味道一级棒！周末约起来～ #美食探店 #周末去哪吃',3456,234,'2024-06-07 14:00:00','["美食探店","周末去哪吃"]');
CREATE TABLE order_items (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      order_id TEXT NOT NULL,
      product_id TEXT DEFAULT '',
      product_name TEXT DEFAULT '',
      product_image TEXT DEFAULT '',
      price REAL DEFAULT 0,
      quantity INTEGER DEFAULT 1,
      selected_spec TEXT DEFAULT '{}',
      FOREIGN KEY (order_id) REFERENCES orders(id)
    );
INSERT INTO "order_items" VALUES(1,'ORD20240601001','1','iPhone 15 Pro Max 256GB','https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400&h=400&fit=crop',9999.0,1,'{"颜色":"原色钛金属","存储容量":"256GB"}');
INSERT INTO "order_items" VALUES(2,'ORD20240602001','6','Nike Air Max 270 运动鞋','https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop',899.0,2,'{"颜色":"红色","尺码":"42"}');
INSERT INTO "order_items" VALUES(3,'ORD20240603001','7','SK-II 神仙水 230ml','https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400&h=400&fit=crop',1540.0,1,'{}');
INSERT INTO "order_items" VALUES(4,'ORD20240604001','8','澳洲进口牛排套餐 10片装','https://images.unsplash.com/photo-1600891964092-4316c288032e?w=400&h=400&fit=crop',299.0,3,'{}');
INSERT INTO "order_items" VALUES(5,'ORD20240605001','3','AirPods Pro 第二代','https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400&h=400&fit=crop',1899.0,1,'{}');
INSERT INTO "order_items" VALUES(6,'ORD20240605001','4','Sony WH-1000XM5','https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop',2499.0,1,'{"颜色":"黑色"}');
CREATE TABLE orders (
      id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      total_price REAL NOT NULL,
      product_price REAL DEFAULT 0,
      delivery_fee REAL DEFAULT 0,
      delivery_method TEXT DEFAULT 'standard',
      status TEXT DEFAULT 'PENDING_PAYMENT',
      order_time TEXT DEFAULT (datetime('now', 'localtime')),
      pay_time TEXT,
      cancel_time TEXT,
      address_id TEXT,
      address_name TEXT DEFAULT '',
      address_phone TEXT DEFAULT '',
      address_province TEXT DEFAULT '',
      address_city TEXT DEFAULT '',
      address_district TEXT DEFAULT '',
      address_detail TEXT DEFAULT '',
      address_is_default INTEGER DEFAULT 0,
      payment_method TEXT DEFAULT '',
      remark TEXT DEFAULT '',
      created_at TEXT DEFAULT (datetime('now', 'localtime')),
      FOREIGN KEY (user_id) REFERENCES users(id)
    );
INSERT INTO "orders" VALUES('ORD20240601001','u1',9999.0,9999.0,0.0,'standard','DELIVERED','2024-06-01 10:30:00',NULL,NULL,'a1','张三','13800138000','广东省','深圳市','南山区','科技园路1号',1,'wechat','','2026-06-08 18:22:15');
INSERT INTO "orders" VALUES('ORD20240602001','u1',1798.0,1798.0,0.0,'standard','SHIPPED','2024-06-02 14:20:00',NULL,NULL,'a1','张三','13800138000','广东省','深圳市','南山区','科技园路1号',1,'alipay','','2026-06-08 18:22:15');
INSERT INTO "orders" VALUES('ORD20240603001','u1',1540.0,1540.0,0.0,'standard','PAID','2024-06-03 09:15:00',NULL,NULL,'a2','张三','13800138000','北京市','北京市','朝阳区','三里屯路19号',0,'wechat','','2026-06-08 18:22:15');
INSERT INTO "orders" VALUES('ORD20240604001','u1',897.0,897.0,0.0,'standard','PENDING_PAYMENT','2024-06-04 18:45:00',NULL,NULL,'a1','张三','13800138000','广东省','深圳市','南山区','科技园路1号',1,'unionpay','','2026-06-08 18:22:15');
INSERT INTO "orders" VALUES('ORD20240605001','u1',4398.0,4398.0,0.0,'standard','COMPLETED','2024-06-05 11:00:00',NULL,NULL,'a1','张三','13800138000','广东省','深圳市','南山区','科技园路1号',1,'alipay','','2026-06-08 18:22:15');
CREATE TABLE products (
      id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      description TEXT DEFAULT '',
      price REAL NOT NULL,
      original_price REAL DEFAULT 0,
      image TEXT DEFAULT '',
      images TEXT DEFAULT '[]',
      category TEXT DEFAULT '',
      category_id TEXT DEFAULT '',
      sales INTEGER DEFAULT 0,
      rating REAL DEFAULT 5.0,
      reviews INTEGER DEFAULT 0,
      stock INTEGER DEFAULT 100,
      specs TEXT DEFAULT '[]'
    );
INSERT INTO "products" VALUES('1','iPhone 15 Pro Max 256GB','全新iPhone 15 Pro Max，搭载A17 Pro芯片，钛金属设计，专业级相机系统',9999.0,10999.0,'https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400&h=400&fit=crop','["https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400&h=400&fit=crop","https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400&h=400&fit=crop","https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=400&h=400&fit=crop"]','手机数码','1',5680,4.9,1256,100,'[{"name":"颜色","options":["原色钛金属","蓝色钛金属","白色钛金属","黑色钛金属"]},{"name":"存储容量","options":["256GB","512GB","1TB"]}]');
INSERT INTO "products" VALUES('2','MacBook Pro 14英寸 M3芯片','Apple M3芯片，14英寸Liquid Retina XDR显示屏，18GB统一内存',14999.0,16499.0,'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop','["https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop","https://images.unsplash.com/photo-1541807084-5c52b6b3adef?w=400&h=400&fit=crop"]','电脑办公','2',2340,4.8,890,50,'[{"name":"颜色","options":["深空灰色","银色"]},{"name":"内存","options":["18GB","36GB"]}]');
INSERT INTO "products" VALUES('3','AirPods Pro 第二代','主动降噪，自适应音频，个性化空间音频，MagSafe充电盒',1899.0,1999.0,'https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400&h=400&fit=crop','["https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400&h=400&fit=crop"]','手机数码','1',8920,4.9,3420,200,'[]');
INSERT INTO "products" VALUES('4','Sony WH-1000XM5 头戴式降噪耳机','行业领先的降噪技术，30小时续航，舒适佩戴体验',2499.0,2999.0,'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop','["https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop"]','手机数码','1',4560,4.7,1890,150,'[{"name":"颜色","options":["黑色","银色","蓝色"]}]');
INSERT INTO "products" VALUES('5','戴森 V15 无线吸尘器','激光探测灰尘，压电式传感器，自动调节吸力',5490.0,5990.0,'https://images.unsplash.com/photo-1558317374-067fb5f30001?w=400&h=400&fit=crop','["https://images.unsplash.com/photo-1558317374-067fb5f30001?w=400&h=400&fit=crop"]','家用电器','3',1230,4.8,567,80,'[]');
INSERT INTO "products" VALUES('6','Nike Air Max 270 运动鞋','经典气垫技术，透气网面鞋面，舒适缓震体验',899.0,1299.0,'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop','["https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop","https://images.unsplash.com/photo-1460353581641-37baddab0fa2?w=400&h=400&fit=crop"]','服饰鞋包','4',15670,4.6,4560,300,'[{"name":"颜色","options":["红色","黑色","白色"]},{"name":"尺码","options":["39","40","41","42","43","44"]}]');
INSERT INTO "products" VALUES('7','SK-II 神仙水 230ml','含超过90%的PITERA™精华，改善肌肤质感，提亮肤色',1540.0,1790.0,'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400&h=400&fit=crop','["https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400&h=400&fit=crop"]','美妆护肤','5',9870,4.9,6780,250,'[]');
INSERT INTO "products" VALUES('8','澳洲进口牛排套餐 10片装','精选澳洲谷饲牛肉，原切非拼接，肉质鲜嫩多汁',299.0,399.0,'https://images.unsplash.com/photo-1600891964092-4316c288032e?w=400&h=400&fit=crop','["https://images.unsplash.com/photo-1600891964092-4316c288032e?w=400&h=400&fit=crop"]','食品生鲜','6',23450,4.7,8900,500,'[]');
INSERT INTO "products" VALUES('9','小米电视 65英寸 4K超高清','4K超高清屏幕，MEMC运动补偿，Dolby Vision & Atmos',2999.0,3499.0,'https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=400&h=400&fit=crop','["https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=400&h=400&fit=crop"]','家用电器','3',6780,4.8,2340,120,'[]');
INSERT INTO "products" VALUES('10','优衣库 轻薄羽绒服','高级轻羽绒，便携收纳，保暖透气，多色可选',499.0,799.0,'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=400&h=400&fit=crop','["https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=400&h=400&fit=crop","https://images.unsplash.com/photo-1539533018447-63fcce2678e3?w=400&h=400&fit=crop"]','服饰鞋包','4',34560,4.5,12340,1000,'[{"name":"颜色","options":["橙色","蓝色","黑色","粉色"]},{"name":"尺码","options":["S","M","L","XL","XXL"]}]');
DELETE FROM "sqlite_sequence";
INSERT INTO "sqlite_sequence" VALUES('order_items',6);
CREATE TABLE sub_categories (
      id TEXT PRIMARY KEY,
      category_id TEXT NOT NULL,
      name TEXT NOT NULL,
      FOREIGN KEY (category_id) REFERENCES categories(id)
    );
INSERT INTO "sub_categories" VALUES('1-1','1','手机');
INSERT INTO "sub_categories" VALUES('1-2','1','平板');
INSERT INTO "sub_categories" VALUES('1-3','1','笔记本');
INSERT INTO "sub_categories" VALUES('2-1','2','台式机');
INSERT INTO "sub_categories" VALUES('2-2','2','显示器');
INSERT INTO "sub_categories" VALUES('2-3','2','外设');
INSERT INTO "sub_categories" VALUES('3-1','3','空调');
INSERT INTO "sub_categories" VALUES('3-2','3','冰箱');
INSERT INTO "sub_categories" VALUES('3-3','3','洗衣机');
INSERT INTO "sub_categories" VALUES('4-1','4','男装');
INSERT INTO "sub_categories" VALUES('4-2','4','女装');
INSERT INTO "sub_categories" VALUES('4-3','4','运动');
INSERT INTO "sub_categories" VALUES('5-1','5','面部护理');
INSERT INTO "sub_categories" VALUES('5-2','5','彩妆');
INSERT INTO "sub_categories" VALUES('5-3','5','香水');
INSERT INTO "sub_categories" VALUES('6-1','6','水果');
INSERT INTO "sub_categories" VALUES('6-2','6','蔬菜');
INSERT INTO "sub_categories" VALUES('6-3','6','肉类');
INSERT INTO "sub_categories" VALUES('7-1','7','奶粉');
INSERT INTO "sub_categories" VALUES('7-2','7','纸尿裤');
INSERT INTO "sub_categories" VALUES('7-3','7','玩具');
INSERT INTO "sub_categories" VALUES('8-1','8','家具');
INSERT INTO "sub_categories" VALUES('8-2','8','家纺');
INSERT INTO "sub_categories" VALUES('8-3','8','灯具');
CREATE TABLE users (
      id TEXT PRIMARY KEY,
      username TEXT NOT NULL,
      phone TEXT UNIQUE NOT NULL,
      email TEXT DEFAULT '',
      password TEXT NOT NULL,
      avatar TEXT DEFAULT '',
      level INTEGER DEFAULT 1,
      points INTEGER DEFAULT 0,
      balance REAL DEFAULT 0,
      created_at TEXT DEFAULT (datetime('now', 'localtime'))
    );
INSERT INTO "users" VALUES('u1','测试用户','13800138000','test@shop.com','$2a$10$737dFsjGWxexEJfnGYl17Oh8TuueCi4.B0bzZ3SCu0T6goHQrvXWS','https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop',3,8888,596.56,'2026-06-08 18:22:15');
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_cart_items_user ON cart_items(user_id);
CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_addresses_user ON addresses(user_id);
CREATE INDEX idx_order_items_order ON order_items(order_id);
COMMIT;
