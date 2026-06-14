const express = require('express');
const { v4: uuidv4 } = require('uuid');
const { authMiddleware } = require('../middleware/auth');
const { getDb, saveDatabase } = require('../middleware/database');

const router = express.Router();
router.use(authMiddleware);

function toIsoString(value) {
  if (!value) return null;
  const normalized = String(value).replace(' ', 'T');
  const date = new Date(normalized);
  return Number.isNaN(date.getTime()) ? value : date.toISOString();
}

function orderRowToObject(columns, row) {
  const obj = {};
  columns.forEach((col, i) => { obj[col] = row[i]; });
  // 映射下划线字段为驼峰
  const mapping = {
    user_id: 'userId', total_price: 'totalPrice', product_price: 'productPrice',
    delivery_fee: 'deliveryFee', delivery_method: 'deliveryMethod', order_time: 'orderTime',
    pay_time: 'payTime', cancel_time: 'cancelTime', address_id: 'addressId',
    address_name: 'addressName', address_phone: 'addressPhone', address_province: 'addressProvince',
    address_city: 'addressCity', address_district: 'addressDistrict', address_detail: 'addressDetail',
    address_is_default: 'addressIsDefault', payment_method: 'paymentMethod', created_at: 'createdAt'
  };
  for (const [dbField, apiField] of Object.entries(mapping)) {
    if (obj[dbField] !== undefined) {
      obj[apiField] = obj[dbField];
    }
  }
  return obj;
}

function itemRowToObject(columns, row) {
  const obj = {};
  columns.forEach((col, i) => { obj[col] = row[i]; });
  if (obj.selected_spec && typeof obj.selected_spec === 'string') {
    try { obj.selectedSpec = JSON.parse(obj.selected_spec); } catch (e) { obj.selectedSpec = {}; }
    obj.selected_spec = undefined;
  }
  obj.productName = obj.product_name;
  obj.productImage = obj.product_image;
  obj.productId = obj.product_id;
  return obj;
}

function buildOrderResponse(db, orderObj) {
  // 构建地址对象
  const addr = {
    id: orderObj.addressId || orderObj.address_id,
    name: orderObj.addressName || orderObj.address_name,
    phone: orderObj.addressPhone || orderObj.address_phone,
    province: orderObj.addressProvince || orderObj.address_province,
    city: orderObj.addressCity || orderObj.address_city,
    district: orderObj.addressDistrict || orderObj.address_district,
    detail: orderObj.addressDetail || orderObj.address_detail,
    isDefault: !!(orderObj.addressIsDefault || orderObj.address_is_default)
  };

  // 获取订单商品
  const itemsResult = db.exec(`SELECT * FROM order_items WHERE order_id = ?`, [orderObj.id]);
  let items = [];
  if (itemsResult.length > 0) {
    items = itemsResult[0].values.map(row => itemRowToObject(itemsResult[0].columns, row));
  }

  return {
    id: orderObj.id,
    userId: orderObj.userId || orderObj.user_id,
    items,
    totalPrice: orderObj.totalPrice || orderObj.total_price,
    productPrice: orderObj.productPrice || orderObj.product_price,
    deliveryFee: orderObj.deliveryFee || orderObj.delivery_fee,
    deliveryMethod: orderObj.deliveryMethod || orderObj.delivery_method,
    status: orderObj.status,
    orderTime: toIsoString(orderObj.orderTime || orderObj.order_time),
    payTime: toIsoString(orderObj.payTime || orderObj.pay_time),
    cancelTime: toIsoString(orderObj.cancelTime || orderObj.cancel_time),
    address: addr,
    paymentMethod: orderObj.paymentMethod || orderObj.payment_method,
    remark: orderObj.remark
  };
}

// GET /api/orders
router.get('/', (req, res) => {
  const { status, page = 1, pageSize = 10 } = req.query;
  const db = getDb();

  let where = ['user_id = ?'];
  let params = [req.user.id];
  if (status) { where.push('status = ?'); params.push(status); }

  const countResult = db.exec(`SELECT COUNT(*) as count FROM orders WHERE ${where.join(' AND ')}`, params);
  const total = countResult.length > 0 ? countResult[0].values[0][0] : 0;

  const offset = (parseInt(page) - 1) * parseInt(pageSize);
  const result = db.exec(`SELECT * FROM orders WHERE ${where.join(' AND ')} ORDER BY order_time DESC LIMIT ? OFFSET ?`,
    [...params, parseInt(pageSize), offset]);

  let orders = [];
  if (result.length > 0) {
    orders = result[0].values.map(row => {
      const obj = orderRowToObject(result[0].columns, row);
      return buildOrderResponse(db, obj);
    });
  }

  res.json({ success: true, data: { items: orders, total, page: parseInt(page), pageSize: parseInt(pageSize) } });
});

// GET /api/orders/:id
router.get('/:id', (req, res) => {
  const db = getDb();
  const result = db.exec(`SELECT * FROM orders WHERE id = ? AND user_id = ?`, [req.params.id, req.user.id]);
  if (result.length === 0 || result[0].values.length === 0) {
    return res.status(404).json({ success: false, message: '订单不存在' });
  }
  const obj = orderRowToObject(result[0].columns, result[0].values[0]);
  res.json({ success: true, data: buildOrderResponse(db, obj) });
});

// POST /api/orders
router.post('/', (req, res) => {
  const { items, address, paymentMethod, deliveryMethod = 'standard', remark = '' } = req.body;

  if (!items || items.length === 0) {
    return res.status(400).json({ success: false, message: '订单商品不能为空' });
  }
  if (!address) {
    return res.status(400).json({ success: false, message: '请选择收货地址' });
  }

  const db = getDb();
  const productPrice = items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const deliveryFee = deliveryMethod === 'express' ? 10 : 0;
  const totalPrice = productPrice + deliveryFee;
  const orderId = `ORD${Date.now()}${Math.floor(Math.random() * 1000)}`;

  db.run(`INSERT INTO orders (id, user_id, total_price, product_price, delivery_fee, delivery_method, status, order_time, payment_method, remark, address_id, address_name, address_phone, address_province, address_city, address_district, address_detail, address_is_default) VALUES (?, ?, ?, ?, ?, ?, ?, datetime('now','localtime'), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
    [orderId, req.user.id, totalPrice, productPrice, deliveryFee, deliveryMethod, 'PENDING_PAYMENT', paymentMethod, remark,
     address.id || '', address.name, address.phone, address.province, address.city, address.district, address.detail, address.isDefault ? 1 : 0]);

  // 插入订单商品
  items.forEach(item => {
    db.run(`INSERT INTO order_items (order_id, product_id, product_name, product_image, price, quantity, selected_spec) VALUES (?, ?, ?, ?, ?, ?, ?)`,
      [orderId, item.productId, item.productName, item.productImage, item.price, item.quantity, JSON.stringify(item.selectedSpec || {})]);
  });

  // 清空购物车中已下单的商品
  items.forEach(item => {
    db.run(`DELETE FROM cart_items WHERE user_id = ? AND product_id = ?`, [req.user.id, item.productId]);
  });

  saveDatabase();

  const result = db.exec(`SELECT * FROM orders WHERE id = ?`, [orderId]);
  const obj = orderRowToObject(result[0].columns, result[0].values[0]);
  res.json({ success: true, message: '下单成功', data: buildOrderResponse(db, obj) });
});

// PUT /api/orders/:id/pay
router.put('/:id/pay', (req, res) => {
  const db = getDb();
  const check = db.exec(`SELECT status FROM orders WHERE id = ? AND user_id = ?`, [req.params.id, req.user.id]);
  if (check.length === 0 || check[0].values.length === 0) {
    return res.status(404).json({ success: false, message: '订单不存在' });
  }
  if (check[0].values[0][0] !== 'PENDING_PAYMENT') {
    return res.status(400).json({ success: false, message: '订单状态不允许支付' });
  }

  db.run(`UPDATE orders SET status = 'PAID', pay_time = datetime('now','localtime') WHERE id = ?`, [req.params.id]);
  saveDatabase();

  const result = db.exec(`SELECT * FROM orders WHERE id = ?`, [req.params.id]);
  const obj = orderRowToObject(result[0].columns, result[0].values[0]);
  res.json({ success: true, message: '支付成功', data: buildOrderResponse(db, obj) });
});

// PUT /api/orders/:id/cancel
router.put('/:id/cancel', (req, res) => {
  const db = getDb();
  const check = db.exec(`SELECT status FROM orders WHERE id = ? AND user_id = ?`, [req.params.id, req.user.id]);
  if (check.length === 0 || check[0].values.length === 0) {
    return res.status(404).json({ success: false, message: '订单不存在' });
  }
  const status = check[0].values[0][0];
  if (!['PENDING_PAYMENT', 'PAID'].includes(status)) {
    return res.status(400).json({ success: false, message: '当前状态不允许取消' });
  }

  db.run(`UPDATE orders SET status = 'CANCELLED', cancel_time = datetime('now','localtime') WHERE id = ?`, [req.params.id]);
  saveDatabase();

  const result = db.exec(`SELECT * FROM orders WHERE id = ?`, [req.params.id]);
  const obj = orderRowToObject(result[0].columns, result[0].values[0]);
  res.json({ success: true, message: '订单已取消', data: buildOrderResponse(db, obj) });
});

// DELETE /api/orders/:id
router.delete('/:id', (req, res) => {
  const db = getDb();
  const check = db.exec(`SELECT status FROM orders WHERE id = ? AND user_id = ?`, [req.params.id, req.user.id]);
  if (check.length === 0 || check[0].values.length === 0) {
    return res.status(404).json({ success: false, message: '订单不存在' });
  }
  const status = check[0].values[0][0];
  if (!['COMPLETED', 'CANCELLED'].includes(status)) {
    return res.status(400).json({ success: false, message: '只能删除已完成或已取消的订单' });
  }

  db.run(`DELETE FROM order_items WHERE order_id = ?`, [req.params.id]);
  db.run(`DELETE FROM orders WHERE id = ?`, [req.params.id]);
  saveDatabase();
  res.json({ success: true, message: '订单已删除' });
});

module.exports = router;
