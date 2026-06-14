const express = require('express');
const { getDb } = require('../middleware/database');

const router = express.Router();

// GET /api/categories
router.get('/', (req, res) => {
  const db = getDb();
  const catResult = db.exec(`SELECT * FROM categories ORDER BY sort_order`);
  let categories = [];
  if (catResult.length > 0) {
    categories = catResult[0].values.map(row => {
      const obj = {};
      catResult[0].columns.forEach((col, i) => { obj[col] = row[i]; });
      return obj;
    });
  }

  // 为每个分类加载子分类
  categories.forEach(cat => {
    const subResult = db.exec(`SELECT * FROM sub_categories WHERE category_id = ?`, [cat.id]);
    cat.subCategories = [];
    if (subResult.length > 0) {
      cat.subCategories = subResult[0].values.map(row => {
        const obj = {};
        subResult[0].columns.forEach((col, i) => { obj[col] = row[i]; });
        return obj;
      });
    }
  });

  res.json({ success: true, data: categories });
});

// GET /api/categories/banners
router.get('/banners', (req, res) => {
  const db = getDb();
  const result = db.exec(`SELECT * FROM banners ORDER BY sort_order`);
  let banners = [];
  if (result.length > 0) {
    banners = result[0].values.map(row => {
      const obj = {};
      result[0].columns.forEach((col, i) => { obj[col] = row[i]; });
      return obj;
    });
  }
  res.json({ success: true, data: banners });
});

module.exports = router;
