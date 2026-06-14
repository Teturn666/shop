const express = require('express');
const bcrypt = require('bcryptjs');
const { v4: uuidv4 } = require('uuid');
const { generateToken, authMiddleware } = require('../middleware/auth');
const { getDb, saveDatabase } = require('../middleware/database');

const router = express.Router();

// POST /api/auth/register
router.post('/register', (req, res) => {
  const { phone, email, password, username, code } = req.body;
  const db = getDb();

  if (!phone || !password) {
    return res.status(400).json({ success: false, message: '手机号和密码不能为空' });
  }
  if (password.length < 6) {
    return res.status(400).json({ success: false, message: '密码至少6位' });
  }

  // 检查手机号是否已注册
  const existing = db.exec(`SELECT id FROM users WHERE phone = '${phone}'`);
  if (existing.length > 0 && existing[0].values.length > 0) {
    return res.status(400).json({ success: false, message: '该手机号已注册' });
  }

  const hashedPassword = bcrypt.hashSync(password, 10);
  const id = uuidv4();
  const displayName = username || `用户${phone.slice(-4)}`;
  const avatar = `https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop`;

  db.run(`INSERT INTO users (id, username, phone, email, password, avatar) VALUES (?, ?, ?, ?, ?, ?)`,
    [id, displayName, phone, email || '', hashedPassword, avatar]);
  saveDatabase();

  const token = generateToken({ id, phone });
  res.json({
    success: true,
    message: '注册成功',
    data: { token, user: { id, username: displayName, phone, email: email || '', avatar, level: 1, points: 0, balance: 0 } }
  });
});

// POST /api/auth/login
router.post('/login', (req, res) => {
  const { phone, email, password } = req.body;
  const db = getDb();

  if ((!phone && !email) || !password) {
    return res.status(400).json({ success: false, message: '请输入账号和密码' });
  }

  const result = db.exec(`SELECT * FROM users WHERE phone = ? OR email = ?`, [phone || '', email || '']);
  if (result.length === 0 || result[0].values.length === 0) {
    return res.status(400).json({ success: false, message: '账号不存在' });
  }

  const columns = result[0].columns;
  const row = result[0].values[0];
  const user = {};
  columns.forEach((col, i) => { user[col] = row[i]; });

  if (!bcrypt.compareSync(password, user.password)) {
    return res.status(400).json({ success: false, message: '密码错误' });
  }

  const token = generateToken({ id: user.id, phone: user.phone });
  const { password: _, ...userWithoutPassword } = user;
  res.json({
    success: true,
    message: '登录成功',
    data: { token, user: userWithoutPassword }
  });
});

// GET /api/auth/profile
router.get('/profile', authMiddleware, (req, res) => {
  const db = getDb();
  const result = db.exec(`SELECT * FROM users WHERE id = ?`, [req.user.id]);
  if (result.length === 0 || result[0].values.length === 0) {
    return res.status(404).json({ success: false, message: '用户不存在' });
  }
  const columns = result[0].columns;
  const row = result[0].values[0];
  const user = {};
  columns.forEach((col, i) => { user[col] = row[i]; });
  const { password: _, ...userWithoutPassword } = user;
  res.json({ success: true, data: userWithoutPassword });
});

// PUT /api/auth/profile
router.put('/profile', authMiddleware, (req, res) => {
  const { username, email, avatar } = req.body;
  const db = getDb();

  const updates = [];
  const values = [];
  if (username) { updates.push('username = ?'); values.push(username); }
  if (email) { updates.push('email = ?'); values.push(email); }
  if (avatar) { updates.push('avatar = ?'); values.push(avatar); }

  if (updates.length === 0) {
    return res.status(400).json({ success: false, message: '没有需要更新的字段' });
  }

  values.push(req.user.id);
  db.run(`UPDATE users SET ${updates.join(', ')} WHERE id = ?`, values);
  saveDatabase();

  const result = db.exec(`SELECT * FROM users WHERE id = ?`, [req.user.id]);
  const columns = result[0].columns;
  const row = result[0].values[0];
  const user = {};
  columns.forEach((col, i) => { user[col] = row[i]; });
  const { password: _, ...userWithoutPassword } = user;
  res.json({ success: true, data: userWithoutPassword });
});

// POST /api/auth/change-password
router.post('/change-password', authMiddleware, (req, res) => {
  const { oldPassword, newPassword } = req.body;
  if (!oldPassword || !newPassword) {
    return res.status(400).json({ success: false, message: '请输入旧密码和新密码' });
  }
  if (newPassword.length < 6) {
    return res.status(400).json({ success: false, message: '新密码至少6位' });
  }

  const db = getDb();
  const result = db.exec(`SELECT password FROM users WHERE id = ?`, [req.user.id]);
  if (result.length === 0) return res.status(404).json({ success: false, message: '用户不存在' });

  const hashedPw = result[0].values[0][0];
  if (!bcrypt.compareSync(oldPassword, hashedPw)) {
    return res.status(400).json({ success: false, message: '旧密码错误' });
  }

  const newHashed = bcrypt.hashSync(newPassword, 10);
  db.run(`UPDATE users SET password = ? WHERE id = ?`, [newHashed, req.user.id]);
  saveDatabase();
  res.json({ success: true, message: '密码修改成功' });
});

module.exports = router;
