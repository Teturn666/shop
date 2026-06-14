const express = require('express');
const cors = require('cors');
const path = require('path');
const { initDatabase } = require('./middleware/database');

const app = express();
const PORT = process.env.PORT || 3000;

// 中间件
app.use(cors());
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));

// 静态文件
app.use(express.static(path.join(__dirname, 'public')));

// API路由
const authRoutes = require('./routes/auth');
const productRoutes = require('./routes/products');
const categoryRoutes = require('./routes/categories');
const cartRoutes = require('./routes/cart');
const orderRoutes = require('./routes/orders');
const addressRoutes = require('./routes/addresses');
const communityRoutes = require('./routes/community');

app.use('/api/auth', authRoutes);
app.use('/api/products', productRoutes);
app.use('/api/categories', categoryRoutes);
app.use('/api/cart', cartRoutes);
app.use('/api/orders', orderRoutes);
app.use('/api/addresses', addressRoutes);
app.use('/api/community', communityRoutes);

// 健康检查
app.get('/api/health', (req, res) => {
  res.json({
    success: true,
    message: '星店购物 API 服务运行中 (SQLite)',
    version: '2.0.0',
    database: 'SQLite',
    timestamp: new Date().toISOString()
  });
});

// API文档首页
app.get('/', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// 404处理
app.use('/api', (req, res) => {
  res.status(404).json({ success: false, message: `接口不存在: ${req.method} ${req.path}` });
});

// 全局错误处理
app.use((err, req, res, next) => {
  console.error('Server Error:', err);
  res.status(500).json({ success: false, message: '服务器内部错误', error: process.env.NODE_ENV === 'development' ? err.message : undefined });
});

// 启动服务器 - 先初始化数据库
initDatabase().then(() => {
  app.listen(PORT, '0.0.0.0', () => {
    console.log(`
  ╔══════════════════════════════════════╗
  ║   🛍️  星店购物 API 服务已启动         ║
  ║   💾  数据库: SQLite (shop.db)        ║
  ║                                      ║
  ║   地址: http://localhost:${PORT}        ║
  ║   API:  http://localhost:${PORT}/api    ║
  ║                                      ║
  ║   Navicat连接:                       ║
  ║   类型: SQLite                       ║
  ║   数据库文件: server/data/shop.db     ║
  ╚══════════════════════════════════════╝
    `);
  });
}).catch(err => {
  console.error('❌ 数据库初始化失败:', err);
  process.exit(1);
});

module.exports = app;
