const express = require('express');
const { v4: uuidv4 } = require('uuid');
const { authMiddleware } = require('../middleware/auth');
const { getDb, saveDatabase } = require('../middleware/database');

const router = express.Router();
router.use(authMiddleware);

// GET /api/addresses
router.get('/', (req, res) => {
  const db = getDb();
  const result = db.exec(`SELECT * FROM addresses WHERE user_id = ? ORDER BY is_default DESC, created_at DESC`, [req.user.id]);
  let addresses = [];
  if (result.length > 0) {
    addresses = result[0].values.map(row => {
      const obj = {};
      result[0].columns.forEach((col, i) => { obj[col] = row[i]; });
      obj.isDefault = !!obj.is_default;
      return obj;
    });
  }
  res.json({ success: true, data: addresses });
});

// GET /api/addresses/:id
router.get('/:id', (req, res) => {
  const db = getDb();
  const result = db.exec(`SELECT * FROM addresses WHERE id = ? AND user_id = ?`, [req.params.id, req.user.id]);
  if (result.length === 0 || result[0].values.length === 0) {
    return res.status(404).json({ success: false, message: '地址不存在' });
  }
  const obj = {};
  result[0].columns.forEach((col, i) => { obj[col] = result[0].values[0][i]; });
  obj.isDefault = !!obj.is_default;
  res.json({ success: true, data: obj });
});

// POST /api/addresses
router.post('/', (req, res) => {
  const { name, phone, province, city, district, detail, isDefault = false } = req.body;
  if (!name || !phone || !province || !city || !district || !detail) {
    return res.status(400).json({ success: false, message: '请填写完整的地址信息' });
  }
  if (!/^1[3-9]\d{9}$/.test(phone)) {
    return res.status(400).json({ success: false, message: '手机号格式不正确' });
  }

  const db = getDb();
  const id = uuidv4();

  // 如果设为默认，取消其他默认地址
  if (isDefault) {
    db.run(`UPDATE addresses SET is_default = 0 WHERE user_id = ?`, [req.user.id]);
  }

  db.run(`INSERT INTO addresses (id, user_id, name, phone, province, city, district, detail, is_default) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    [id, req.user.id, name, phone, province, city, district, detail, isDefault ? 1 : 0]);
  saveDatabase();

  res.json({ success: true, message: '地址添加成功', data: { id, userId: req.user.id, name, phone, province, city, district, detail, isDefault } });
});

// PUT /api/addresses/:id
router.put('/:id', (req, res) => {
  const { name, phone, province, city, district, detail, isDefault } = req.body;
  const db = getDb();

  const check = db.exec(`SELECT id FROM addresses WHERE id = ? AND user_id = ?`, [req.params.id, req.user.id]);
  if (check.length === 0 || check[0].values.length === 0) {
    return res.status(404).json({ success: false, message: '地址不存在' });
  }

  if (isDefault) {
    db.run(`UPDATE addresses SET is_default = 0 WHERE user_id = ?`, [req.user.id]);
  }

  const updates = [];
  const values = [];
  if (name) { updates.push('name = ?'); values.push(name); }
  if (phone) { updates.push('phone = ?'); values.push(phone); }
  if (province) { updates.push('province = ?'); values.push(province); }
  if (city) { updates.push('city = ?'); values.push(city); }
  if (district) { updates.push('district = ?'); values.push(district); }
  if (detail) { updates.push('detail = ?'); values.push(detail); }
  if (isDefault !== undefined) { updates.push('is_default = ?'); values.push(isDefault ? 1 : 0); }

  if (updates.length > 0) {
    values.push(req.params.id);
    db.run(`UPDATE addresses SET ${updates.join(', ')} WHERE id = ?`, values);
    saveDatabase();
  }

  res.json({ success: true, message: '地址更新成功' });
});

// DELETE /api/addresses/:id
router.delete('/:id', (req, res) => {
  const db = getDb();
  const check = db.exec(`SELECT id FROM addresses WHERE id = ? AND user_id = ?`, [req.params.id, req.user.id]);
  if (check.length === 0 || check[0].values.length === 0) {
    return res.status(404).json({ success: false, message: '地址不存在' });
  }

  db.run(`DELETE FROM addresses WHERE id = ?`, [req.params.id]);
  saveDatabase();
  res.json({ success: true, message: '地址已删除' });
});

module.exports = router;
