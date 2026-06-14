const express = require('express');
const { getDb, saveDatabase } = require('../middleware/database');

const router = express.Router();

function rowToObject(columns, row) {
  const obj = {};
  columns.forEach((col, i) => { obj[col] = row[i]; });
  // 解析 JSON 字段
  ['images', 'specs'].forEach(field => {
    if (obj[field] && typeof obj[field] === 'string') {
      try { obj[field] = JSON.parse(obj[field]); } catch (e) {}
    }
  });
  // 将数据库下划线字段映射为前端需要的驼峰字段
  if (obj.original_price !== undefined) obj.originalPrice = obj.original_price;
  if (obj.category_id !== undefined) obj.categoryId = obj.category_id;
  return obj;
}

// GET /api/products
router.get('/', (req, res) => {
  const { category, categoryId, search, page = 1, pageSize = 20, sort } = req.query;
  const db = getDb();

  let where = [];
  let params = [];

  if (category) { where.push('category = ?'); params.push(category); }
  if (categoryId) { where.push('category_id = ?'); params.push(categoryId); }
  if (search) { where.push('(name LIKE ? OR description LIKE ?)'); params.push(`%${search}%`, `%${search}%`); }

  const whereClause = where.length > 0 ? 'WHERE ' + where.join(' AND ') : '';

  let orderBy = 'ORDER BY sales DESC';
  if (sort === 'price_asc') orderBy = 'ORDER BY price ASC';
  else if (sort === 'price_desc') orderBy = 'ORDER BY price DESC';
  else if (sort === 'rating') orderBy = 'ORDER BY rating DESC';

  const countResult = db.exec(`SELECT COUNT(*) as count FROM products ${whereClause}`, params);
  const total = countResult.length > 0 ? countResult[0].values[0][0] : 0;

  const offset = (parseInt(page) - 1) * parseInt(pageSize);
  const result = db.exec(`SELECT * FROM products ${whereClause} ${orderBy} LIMIT ? OFFSET ?`,
    [...params, parseInt(pageSize), offset]);

  let items = [];
  if (result.length > 0) {
    items = result[0].values.map(row => rowToObject(result[0].columns, row));
  }

  res.json({
    success: true,
    data: { items, total, page: parseInt(page), pageSize: parseInt(pageSize), totalPages: Math.ceil(total / parseInt(pageSize)) }
  });
});

// GET /api/products/flash-sale
router.get('/flash-sale', (req, res) => {
  const db = getDb();
  const result = db.exec(`SELECT * FROM products WHERE original_price > price ORDER BY (original_price - price) / original_price DESC LIMIT 5`);
  let items = [];
  if (result.length > 0) {
    items = result[0].values.map(row => rowToObject(result[0].columns, row));
  }
  const endTime = new Date(Date.now() + 6 * 60 * 60 * 1000).toISOString();
  res.json({ success: true, data: { items, endTime } });
});

// GET /api/products/recommend
router.get('/recommend', (req, res) => {
  const db = getDb();
  const result = db.exec(`SELECT * FROM products ORDER BY sales DESC LIMIT 8`);
  let items = [];
  if (result.length > 0) {
    items = result[0].values.map(row => rowToObject(result[0].columns, row));
  }
  res.json({ success: true, data: items });
});

// GET /api/products/ranking
router.get('/ranking', (req, res) => {
  const db = getDb();
  const result = db.exec(`SELECT * FROM products ORDER BY sales DESC LIMIT 5`);
  let items = [];
  if (result.length > 0) {
    items = result[0].values.map(row => rowToObject(result[0].columns, row));
  }
  res.json({ success: true, data: items });
});

// GET /api/products/:id
router.get('/:id', (req, res) => {
  const db = getDb();
  const result = db.exec(`SELECT * FROM products WHERE id = ?`, [req.params.id]);
  if (result.length === 0 || result[0].values.length === 0) {
    return res.status(404).json({ success: false, message: '商品不存在' });
  }

  const product = rowToObject(result[0].columns, result[0].values[0]);

  // 相关商品
  const relatedResult = db.exec(`SELECT * FROM products WHERE category_id = ? AND id != ? LIMIT 4`,
    [product.category_id || product.categoryId, product.id]);
  let related = [];
  if (relatedResult.length > 0) {
    related = relatedResult[0].values.map(row => rowToObject(relatedResult[0].columns, row));
  }

  res.json({ success: true, data: { ...product, related } });
});

module.exports = router;
