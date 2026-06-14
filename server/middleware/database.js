const initSqlJs = require('sql.js');
const fs = require('fs');
const path = require('path');

const DB_PATH = path.join(__dirname, '..', 'data', 'shop.db');
const SQL_INIT_PATH = path.join(__dirname, '..', 'data', 'shop.sql');
const WASM_PATH = path.join(__dirname, '..', 'node_modules', 'sql.js', 'dist', 'sql-wasm.wasm');

let db = null;

async function initDatabase() {
  const SQL = await initSqlJs({
    locateFile: () => WASM_PATH
  });

  // 如果已有数据库文件，加载它
  if (fs.existsSync(DB_PATH)) {
    const buffer = fs.readFileSync(DB_PATH);
    db = new SQL.Database(buffer);
    console.log('✅ 已加载现有数据库: shop.db');
  } else {
    db = new SQL.Database();
    console.log('✅ 创建新数据库: shop.db');
    initializeFreshDatabase();
  }

  ensureDatabaseReady();

  saveDatabase();
  return db;
}

function initializeFreshDatabase() {
  if (fs.existsSync(SQL_INIT_PATH)) {
    db.exec(fs.readFileSync(SQL_INIT_PATH, 'utf8'));
    console.log('✅ 已从 shop.sql 初始化数据库');
    return;
  }

  createTables();
  seedData();
  console.log('✅ 已使用内置种子数据初始化数据库');
}

function ensureDatabaseReady() {
  createTables();

  const userCountResult = db.exec('SELECT COUNT(*) as count FROM users');
  const userCount = userCountResult.length > 0 ? userCountResult[0].values[0][0] : 0;
  if (userCount === 0) {
    if (fs.existsSync(SQL_INIT_PATH)) {
      db.exec(fs.readFileSync(SQL_INIT_PATH, 'utf8'));
      console.log('✅ 检测到空数据库，已按 shop.sql 重新初始化');
    } else {
      seedData();
      console.log('✅ 数据库为空，已写入内置种子数据');
    }
  } else {
    console.log('✅ 数据库已有数据，跳过种子初始化');
  }
}

function createTables() {
  db.run(`
    CREATE TABLE IF NOT EXISTS users (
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
    )
  `);

  db.run(`
    CREATE TABLE IF NOT EXISTS products (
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
    )
  `);

  db.run(`
    CREATE TABLE IF NOT EXISTS categories (
      id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      icon TEXT DEFAULT '',
      sort_order INTEGER DEFAULT 0
    )
  `);

  db.run(`
    CREATE TABLE IF NOT EXISTS sub_categories (
      id TEXT PRIMARY KEY,
      category_id TEXT NOT NULL,
      name TEXT NOT NULL,
      FOREIGN KEY (category_id) REFERENCES categories(id)
    )
  `);

  db.run(`
    CREATE TABLE IF NOT EXISTS banners (
      id TEXT PRIMARY KEY,
      image TEXT DEFAULT '',
      title TEXT DEFAULT '',
      link TEXT DEFAULT '',
      sort_order INTEGER DEFAULT 0
    )
  `);

  db.run(`
    CREATE TABLE IF NOT EXISTS cart_items (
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
    )
  `);

  db.run(`
    CREATE TABLE IF NOT EXISTS orders (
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
    )
  `);

  db.run(`
    CREATE TABLE IF NOT EXISTS order_items (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      order_id TEXT NOT NULL,
      product_id TEXT DEFAULT '',
      product_name TEXT DEFAULT '',
      product_image TEXT DEFAULT '',
      price REAL DEFAULT 0,
      quantity INTEGER DEFAULT 1,
      selected_spec TEXT DEFAULT '{}',
      FOREIGN KEY (order_id) REFERENCES orders(id)
    )
  `);

  db.run(`
    CREATE TABLE IF NOT EXISTS addresses (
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
    )
  `);

  db.run(`
    CREATE TABLE IF NOT EXISTS community_posts (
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
    )
  `);

  // 创建索引
  db.run('CREATE INDEX IF NOT EXISTS idx_products_category ON products(category_id)');
  db.run('CREATE INDEX IF NOT EXISTS idx_cart_items_user ON cart_items(user_id)');
  db.run('CREATE INDEX IF NOT EXISTS idx_orders_user ON orders(user_id)');
  db.run('CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status)');
  db.run('CREATE INDEX IF NOT EXISTS idx_addresses_user ON addresses(user_id)');
  db.run('CREATE INDEX IF NOT EXISTS idx_order_items_order ON order_items(order_id)');
}

function seedData() {
  const bcrypt = require('bcryptjs');

  // === 用户 ===
  const hashedPassword = bcrypt.hashSync('123456', 10);
  db.run(`INSERT INTO users (id, username, phone, email, password, avatar, level, points, balance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    ['u1', '测试用户', '13800138000', 'test@shop.com', hashedPassword,
     'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop', 3, 8888, 596.56]);

  // === 分类 + 子分类 ===
  const cats = [
    { id: '1', name: '手机数码', icon: '📱', subs: ['手机', '平板', '笔记本'] },
    { id: '2', name: '电脑办公', icon: '💻', subs: ['台式机', '显示器', '外设'] },
    { id: '3', name: '家用电器', icon: '🏠', subs: ['空调', '冰箱', '洗衣机'] },
    { id: '4', name: '服饰鞋包', icon: '👗', subs: ['男装', '女装', '运动'] },
    { id: '5', name: '美妆护肤', icon: '💄', subs: ['面部护理', '彩妆', '香水'] },
    { id: '6', name: '食品生鲜', icon: '🍎', subs: ['水果', '蔬菜', '肉类'] },
    { id: '7', name: '母婴用品', icon: '👶', subs: ['奶粉', '纸尿裤', '玩具'] },
    { id: '8', name: '家居家装', icon: '🛋️', subs: ['家具', '家纺', '灯具'] }
  ];

  cats.forEach((cat, idx) => {
    db.run(`INSERT INTO categories (id, name, icon, sort_order) VALUES (?, ?, ?, ?)`,
      [cat.id, cat.name, cat.icon, idx]);
    cat.subs.forEach((sub, sIdx) => {
      db.run(`INSERT INTO sub_categories (id, category_id, name) VALUES (?, ?, ?)`,
        [`${cat.id}-${sIdx + 1}`, cat.id, sub]);
    });
  });

  // === 轮播图 ===
  db.run(`INSERT INTO banners (id, image, title, link, sort_order) VALUES (?, ?, ?, ?, ?)`,
    ['1', 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=800&h=400&fit=crop', '夏日大促', 'sale', 1]);
  db.run(`INSERT INTO banners (id, image, title, link, sort_order) VALUES (?, ?, ?, ?, ?)`,
    ['2', 'https://images.unsplash.com/photo-1531297484001-80022131f5a1?w=800&h=400&fit=crop', '新品上市', 'new', 2]);
  db.run(`INSERT INTO banners (id, image, title, link, sort_order) VALUES (?, ?, ?, ?, ?)`,
    ['3', 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=800&h=400&fit=crop', '限时抢购', 'flash', 3]);

  // === 商品 ===
  const products = [
    { id: '1', name: 'iPhone 15 Pro Max 256GB', desc: '全新iPhone 15 Pro Max，搭载A17 Pro芯片，钛金属设计，专业级相机系统', price: 9999.0, orig: 10999.0, img: 'https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400&h=400&fit=crop', imgs: '["https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400&h=400&fit=crop","https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400&h=400&fit=crop","https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=400&h=400&fit=crop"]', cat: '手机数码', catId: '1', sales: 5680, rating: 4.9, reviews: 1256, stock: 100, specs: '[{"name":"颜色","options":["原色钛金属","蓝色钛金属","白色钛金属","黑色钛金属"]},{"name":"存储容量","options":["256GB","512GB","1TB"]}]' },
    { id: '2', name: 'MacBook Pro 14英寸 M3芯片', desc: 'Apple M3芯片，14英寸Liquid Retina XDR显示屏，18GB统一内存', price: 14999.0, orig: 16499.0, img: 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop', imgs: '["https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop","https://images.unsplash.com/photo-1541807084-5c52b6b3adef?w=400&h=400&fit=crop"]', cat: '电脑办公', catId: '2', sales: 2340, rating: 4.8, reviews: 890, stock: 50, specs: '[{"name":"颜色","options":["深空灰色","银色"]},{"name":"内存","options":["18GB","36GB"]}]' },
    { id: '3', name: 'AirPods Pro 第二代', desc: '主动降噪，自适应音频，个性化空间音频，MagSafe充电盒', price: 1899.0, orig: 1999.0, img: 'https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400&h=400&fit=crop', imgs: '["https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400&h=400&fit=crop"]', cat: '手机数码', catId: '1', sales: 8920, rating: 4.9, reviews: 3420, stock: 200, specs: '[]' },
    { id: '4', name: 'Sony WH-1000XM5 头戴式降噪耳机', desc: '行业领先的降噪技术，30小时续航，舒适佩戴体验', price: 2499.0, orig: 2999.0, img: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop', imgs: '["https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop"]', cat: '手机数码', catId: '1', sales: 4560, rating: 4.7, reviews: 1890, stock: 150, specs: '[{"name":"颜色","options":["黑色","银色","蓝色"]}]' },
    { id: '5', name: '戴森 V15 无线吸尘器', desc: '激光探测灰尘，压电式传感器，自动调节吸力', price: 5490.0, orig: 5990.0, img: 'https://images.unsplash.com/photo-1558317374-067fb5f30001?w=400&h=400&fit=crop', imgs: '["https://images.unsplash.com/photo-1558317374-067fb5f30001?w=400&h=400&fit=crop"]', cat: '家用电器', catId: '3', sales: 1230, rating: 4.8, reviews: 567, stock: 80, specs: '[]' },
    { id: '6', name: 'Nike Air Max 270 运动鞋', desc: '经典气垫技术，透气网面鞋面，舒适缓震体验', price: 899.0, orig: 1299.0, img: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop', imgs: '["https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop","https://images.unsplash.com/photo-1460353581641-37baddab0fa2?w=400&h=400&fit=crop"]', cat: '服饰鞋包', catId: '4', sales: 15670, rating: 4.6, reviews: 4560, stock: 300, specs: '[{"name":"颜色","options":["红色","黑色","白色"]},{"name":"尺码","options":["39","40","41","42","43","44"]}]' },
    { id: '7', name: 'SK-II 神仙水 230ml', desc: '含超过90%的PITERA™精华，改善肌肤质感，提亮肤色', price: 1540.0, orig: 1790.0, img: 'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400&h=400&fit=crop', imgs: '["https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400&h=400&fit=crop"]', cat: '美妆护肤', catId: '5', sales: 9870, rating: 4.9, reviews: 6780, stock: 250, specs: '[]' },
    { id: '8', name: '澳洲进口牛排套餐 10片装', desc: '精选澳洲谷饲牛肉，原切非拼接，肉质鲜嫩多汁', price: 299.0, orig: 399.0, img: 'https://images.unsplash.com/photo-1600891964092-4316c288032e?w=400&h=400&fit=crop', imgs: '["https://images.unsplash.com/photo-1600891964092-4316c288032e?w=400&h=400&fit=crop"]', cat: '食品生鲜', catId: '6', sales: 23450, rating: 4.7, reviews: 8900, stock: 500, specs: '[]' },
    { id: '9', name: '小米电视 65英寸 4K超高清', desc: '4K超高清屏幕，MEMC运动补偿，Dolby Vision & Atmos', price: 2999.0, orig: 3499.0, img: 'https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=400&h=400&fit=crop', imgs: '["https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=400&h=400&fit=crop"]', cat: '家用电器', catId: '3', sales: 6780, rating: 4.8, reviews: 2340, stock: 120, specs: '[]' },
    { id: '10', name: '优衣库 轻薄羽绒服', desc: '高级轻羽绒，便携收纳，保暖透气，多色可选', price: 499.0, orig: 799.0, img: 'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=400&h=400&fit=crop', imgs: '["https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=400&h=400&fit=crop","https://images.unsplash.com/photo-1539533018447-63fcce2678e3?w=400&h=400&fit=crop"]', cat: '服饰鞋包', catId: '4', sales: 34560, rating: 4.5, reviews: 12340, stock: 1000, specs: '[{"name":"颜色","options":["橙色","蓝色","黑色","粉色"]},{"name":"尺码","options":["S","M","L","XL","XXL"]}]' }
  ];

  products.forEach(p => {
    db.run(`INSERT INTO products (id, name, description, price, original_price, image, images, category, category_id, sales, rating, reviews, stock, specs) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      [p.id, p.name, p.desc, p.price, p.orig, p.img, p.imgs, p.cat, p.catId, p.sales, p.rating, p.reviews, p.stock, p.specs]);
  });

  // === 地址 ===
  db.run(`INSERT INTO addresses (id, user_id, name, phone, province, city, district, detail, is_default) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    ['a1', 'u1', '张三', '13800138000', '广东省', '深圳市', '南山区', '科技园路1号', 1]);
  db.run(`INSERT INTO addresses (id, user_id, name, phone, province, city, district, detail, is_default) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    ['a2', 'u1', '张三', '13800138000', '北京市', '北京市', '朝阳区', '三里屯路19号', 0]);
  db.run(`INSERT INTO addresses (id, user_id, name, phone, province, city, district, detail, is_default) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    ['a3', 'u1', '李四', '13900139000', '上海市', '上海市', '浦东新区', '陆家嘴环路1000号', 0]);

  // === 订单 ===
  const orders = [
    { id: 'ORD20240601001', userId: 'u1', totalPrice: 9999.0, productPrice: 9999.0, deliveryFee: 0, status: 'DELIVERED', orderTime: '2024-06-01 10:30:00', paymentMethod: 'wechat', addrId: 'a1', addrName: '张三', addrPhone: '13800138000', addrProv: '广东省', addrCity: '深圳市', addrDist: '南山区', addrDetail: '科技园路1号', addrDefault: 1, items: [{ productId: '1', productName: 'iPhone 15 Pro Max 256GB', productImage: 'https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400&h=400&fit=crop', price: 9999.0, quantity: 1, spec: '{"颜色":"原色钛金属","存储容量":"256GB"}' }] },
    { id: 'ORD20240602001', userId: 'u1', totalPrice: 1798.0, productPrice: 1798.0, deliveryFee: 0, status: 'SHIPPED', orderTime: '2024-06-02 14:20:00', paymentMethod: 'alipay', addrId: 'a1', addrName: '张三', addrPhone: '13800138000', addrProv: '广东省', addrCity: '深圳市', addrDist: '南山区', addrDetail: '科技园路1号', addrDefault: 1, items: [{ productId: '6', productName: 'Nike Air Max 270 运动鞋', productImage: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop', price: 899.0, quantity: 2, spec: '{"颜色":"红色","尺码":"42"}' }] },
    { id: 'ORD20240603001', userId: 'u1', totalPrice: 1540.0, productPrice: 1540.0, deliveryFee: 0, status: 'PAID', orderTime: '2024-06-03 09:15:00', paymentMethod: 'wechat', addrId: 'a2', addrName: '张三', addrPhone: '13800138000', addrProv: '北京市', addrCity: '北京市', addrDist: '朝阳区', addrDetail: '三里屯路19号', addrDefault: 0, items: [{ productId: '7', productName: 'SK-II 神仙水 230ml', productImage: 'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400&h=400&fit=crop', price: 1540.0, quantity: 1, spec: '{}' }] },
    { id: 'ORD20240604001', userId: 'u1', totalPrice: 897.0, productPrice: 897.0, deliveryFee: 0, status: 'PENDING_PAYMENT', orderTime: '2024-06-04 18:45:00', paymentMethod: 'unionpay', addrId: 'a1', addrName: '张三', addrPhone: '13800138000', addrProv: '广东省', addrCity: '深圳市', addrDist: '南山区', addrDetail: '科技园路1号', addrDefault: 1, items: [{ productId: '8', productName: '澳洲进口牛排套餐 10片装', productImage: 'https://images.unsplash.com/photo-1600891964092-4316c288032e?w=400&h=400&fit=crop', price: 299.0, quantity: 3, spec: '{}' }] },
    { id: 'ORD20240605001', userId: 'u1', totalPrice: 4398.0, productPrice: 4398.0, deliveryFee: 0, status: 'COMPLETED', orderTime: '2024-06-05 11:00:00', paymentMethod: 'alipay', addrId: 'a1', addrName: '张三', addrPhone: '13800138000', addrProv: '广东省', addrCity: '深圳市', addrDist: '南山区', addrDetail: '科技园路1号', addrDefault: 1, items: [
      { productId: '3', productName: 'AirPods Pro 第二代', productImage: 'https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400&h=400&fit=crop', price: 1899.0, quantity: 1, spec: '{}' },
      { productId: '4', productName: 'Sony WH-1000XM5', productImage: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop', price: 2499.0, quantity: 1, spec: '{"颜色":"黑色"}' }
    ] }
  ];

  orders.forEach(o => {
    db.run(`INSERT INTO orders (id, user_id, total_price, product_price, delivery_fee, status, order_time, payment_method, address_id, address_name, address_phone, address_province, address_city, address_district, address_detail, address_is_default) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      [o.id, o.userId, o.totalPrice, o.productPrice, o.deliveryFee, o.status, o.orderTime, o.paymentMethod, o.addrId, o.addrName, o.addrPhone, o.addrProv, o.addrCity, o.addrDist, o.addrDetail, o.addrDefault]);
    o.items.forEach(item => {
      db.run(`INSERT INTO order_items (order_id, product_id, product_name, product_image, price, quantity, selected_spec) VALUES (?, ?, ?, ?, ?, ?, ?)`,
        [o.id, item.productId, item.productName, item.productImage, item.price, item.quantity, item.spec]);
    });
  });

  // === 社区帖子 ===
  db.run(`INSERT INTO community_posts (id, author_id, author_name, author_avatar, images, content, likes, comments, publish_time, tags) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    ['1', 'u2', '时尚达人Amy', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100&h=100&fit=crop',
     '["https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=600&h=600&fit=crop","https://images.unsplash.com/photo-1483985988355-763728e1935b?w=600&h=600&fit=crop"]',
     '今日穿搭分享！这套秋季搭配真的太喜欢了，简约又不失个性～ #秋季穿搭 #日常搭配', 1234, 89, '2024-06-07 16:00:00', '["秋季穿搭","日常搭配"]']);
  db.run(`INSERT INTO community_posts (id, author_id, author_name, author_avatar, images, content, likes, comments, publish_time, tags) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    ['2', 'u3', '科技测评君', 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&h=100&fit=crop',
     '["https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=600&h=600&fit=crop","https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&h=600&fit=crop","https://images.unsplash.com/photo-1546868871-af0de0ae72be?w=600&h=600&fit=crop"]',
     '新入手的数码好物分享，性价比超高！强烈推荐给大家 #数码好物 #科技生活', 2345, 156, '2024-06-07 15:00:00', '["数码好物","科技生活"]']);
  db.run(`INSERT INTO community_posts (id, author_id, author_name, author_avatar, images, content, likes, comments, publish_time, tags) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    ['3', 'u4', '美食探店员', 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100&h=100&fit=crop',
     '["https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=600&h=600&fit=crop","https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=600&h=600&fit=crop"]',
     '发现一家超棒的餐厅，环境优雅，味道一级棒！周末约起来～ #美食探店 #周末去哪吃', 3456, 234, '2024-06-07 14:00:00', '["美食探店","周末去哪吃"]']);
}

function saveDatabase() {
  const data = db.export();
  const buffer = Buffer.from(data);
  fs.writeFileSync(DB_PATH, buffer);
}

function getDb() {
  return db;
}

module.exports = { initDatabase, getDb, saveDatabase };
