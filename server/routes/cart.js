const express = require('express');
const { v4: uuidv4 } = require('uuid');
const { authMiddleware } = require('../middleware/auth');
const { getDb, saveDatabase } = require('../middleware/database');

const router = express.Router();
router.use(authMiddleware);

function rowToObject(columns, row) {
  const obj = {};
  columns.forEach((col, i) => { obj[col] = row[i]; });
  ['selected_spec'].forEach(field => {
    if (obj[field] && typeof obj[field] === 'string') {
      try { obj[field] = JSON.parse(obj[field]); } catch (e) { obj[field] = {}; }
    }
  });
  // 映射数据库字段名为API字段名
  if (obj.product_name) obj.productName = obj.product_name;
  if (obj.product_image) obj.productImage = obj.product_image;
  if (obj.product_id) obj.productId = obj.product_id;
  if (obj.selected_spec) obj.selectedSpec = obj.selected_spec;
  if (obj.added_at) obj.addedAt = obj.added_at;
  return obj;
}

// GET /api/cart
router.get('/', (req, res) => {
  const db = getDb();
  const result = db.exec(`SELECT * FROM cart_items WHERE user_id = ?`, [req.user.id]);
  let items = [];
  if (result.length > 0) {
    items = result[0].values.map(row => rowToObject(result[0].columns, row));
  }
  const totalPrice = items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const totalQuantity = items.reduce((sum, item) => sum + item.quantity, 0);
  res.json({ success: true, data: { items, totalPrice, totalQuantity } });
});

// POST /api/cart/add
router.post('/add', (req, res) => {
  const { productId, productName, productImage, price, quantity = 1, selectedSpec = {} } = req.body;
  if (!productId || !productName || !price) {
    return res.status(400).json({ success: false, message: '缺少必要参数' });
  }

  const db = getDb();
  const specJson = JSON.stringify(selectedSpec);

  // 查找是否有相同商品+规格
  const existing = db.exec(`SELECT id, quantity FROM cart_items WHERE user_id = ? AND product_id = ? AND selected_spec = ?`,
    [req.user.id, productId, specJson]);

  if (existing.length > 0 && existing[0].values.length > 0) {
    const existingId = existing[0].values[0][0];
    const existingQty = existing[0].values[0][1];
    db.run(`UPDATE cart_items SET quantity = ? WHERE id = ?`, [existingQty + quantity, existingId]);
  } else {
    const id = uuidv4();
    db.run(`INSERT INTO cart_items (id, user_id, product_id, product_name, product_image, price, quantity, selected_spec) VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
      [id, req.user.id, productId, productName, productImage, price, quantity, specJson]);
  }
  saveDatabase();

  // 返回更新后的购物车
  const result = db.exec(`SELECT * FROM cart_items WHERE user_id = ?`, [req.user.id]);
  let items = result.length > 0 ? result[0].values.map(row => rowToObject(result[0].columns, row)) : [];
  const totalPrice = items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const totalQuantity = items.reduce((sum, item) => sum + item.quantity, 0);
  res.json({ success: true, message: '已添加到购物车', data: { items, totalPrice, totalQuantity } });
});

// PUT /api/cart/update
router.put('/update', (req, res) => {
  const { productId, quantity, selectedSpec = {} } = req.body;
  if (!productId || quantity === undefined) {
    return res.status(400).json({ success: false, message: '缺少必要参数' });
  }

  const db = getDb();
  const specJson = JSON.stringify(selectedSpec);

  if (quantity <= 0) {
    db.run(`DELETE FROM cart_items WHERE user_id = ? AND product_id = ? AND selected_spec = ?`,
      [req.user.id, productId, specJson]);
  } else {
    db.run(`UPDATE cart_items SET quantity = ? WHERE user_id = ? AND product_id = ? AND selected_spec = ?`,
      [Math.min(quantity, 99), req.user.id, productId, specJson]);
  }
  saveDatabase();

  const result = db.exec(`SELECT * FROM cart_items WHERE user_id = ?`, [req.user.id]);
  let items = result.length > 0 ? result[0].values.map(row => rowToObject(result[0].columns, row)) : [];
  const totalPrice = items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const totalQuantity = items.reduce((sum, item) => sum + item.quantity, 0);
  res.json({ success: true, data: { items, totalPrice, totalQuantity } });
});

// DELETE /api/cart/remove/:productId
router.delete('/remove/:productId', (req, res) => {
  const db = getDb();
  db.run(`DELETE FROM cart_items WHERE user_id = ? AND product_id = ?`, [req.user.id, req.params.productId]);
  saveDatabase();

  const result = db.exec(`SELECT * FROM cart_items WHERE user_id = ?`, [req.user.id]);
  let items = result.length > 0 ? result[0].values.map(row => rowToObject(result[0].columns, row)) : [];
  const totalPrice = items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const totalQuantity = items.reduce((sum, item) => sum + item.quantity, 0);
  res.json({ success: true, data: { items, totalPrice, totalQuantity } });
});

// DELETE /api/cart/clear
router.delete('/clear', (req, res) => {
  const db = getDb();
  db.run(`DELETE FROM cart_items WHERE user_id = ?`, [req.user.id]);
  saveDatabase();
  res.json({ success: true, message: '购物车已清空' });
});

module.exports = router;
