const express = require('express');
const { getDb } = require('../middleware/database');
const { optionalAuth } = require('../middleware/auth');

const router = express.Router();

function toIsoString(value) {
  if (!value) return null;
  const normalized = String(value).replace(' ', 'T');
  const date = new Date(normalized);
  return Number.isNaN(date.getTime()) ? value : date.toISOString();
}

// GET /api/community
router.get('/', optionalAuth, (req, res) => {
  const { page = 1, pageSize = 10 } = req.query;
  const db = getDb();

  const countResult = db.exec(`SELECT COUNT(*) as count FROM community_posts`);
  const total = countResult.length > 0 ? countResult[0].values[0][0] : 0;

  const offset = (parseInt(page) - 1) * parseInt(pageSize);
  const result = db.exec(`SELECT * FROM community_posts ORDER BY publish_time DESC LIMIT ? OFFSET ?`,
    [parseInt(pageSize), offset]);

  let posts = [];
  if (result.length > 0) {
    posts = result[0].values.map(row => {
      const obj = {};
      result[0].columns.forEach((col, i) => { obj[col] = row[i]; });
      // 解析JSON字段
      ['images', 'tags'].forEach(field => {
        if (obj[field] && typeof obj[field] === 'string') {
          try { obj[field] = JSON.parse(obj[field]); } catch (e) { obj[field] = []; }
        }
      });
      // 映射字段名
      obj.authorId = obj.author_id;
      obj.authorName = obj.author_name;
      obj.authorAvatar = obj.author_avatar;
      obj.publishTime = toIsoString(obj.publish_time);
      // 构建 author 对象
      obj.author = { id: obj.author_id, username: obj.author_name, avatar: obj.author_avatar };
      return obj;
    });
  }

  res.json({ success: true, data: { items: posts, total, page: parseInt(page), pageSize: parseInt(pageSize) } });
});

module.exports = router;
