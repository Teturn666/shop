const fs = require('fs');
const path = require('path');

const DB_PATH = path.join(__dirname, '..', 'data', 'db.json');

function readDB() {
  try {
    const data = fs.readFileSync(DB_PATH, 'utf-8');
    return JSON.parse(data);
  } catch (err) {
    console.error('读取数据库失败:', err.message);
    return {};
  }
}

function writeDB(data) {
  try {
    fs.writeFileSync(DB_PATH, JSON.stringify(data, null, 2), 'utf-8');
    return true;
  } catch (err) {
    console.error('写入数据库失败:', err.message);
    return false;
  }
}

function getCollection(collection) {
  const db = readDB();
  return db[collection] || [];
}

function setCollection(collection, data) {
  const db = readDB();
  db[collection] = data;
  return writeDB(db);
}

function findById(collection, id) {
  const items = getCollection(collection);
  return items.find(item => item.id === id);
}

function findOne(collection, predicate) {
  const items = getCollection(collection);
  return items.find(predicate);
}

function insertOne(collection, item) {
  const db = readDB();
  if (!db[collection]) db[collection] = [];
  db[collection].push(item);
  return writeDB(db) ? item : null;
}

function updateOne(collection, id, updates) {
  const db = readDB();
  const items = db[collection] || [];
  const index = items.findIndex(item => item.id === id);
  if (index === -1) return null;
  db[collection][index] = { ...db[collection][index], ...updates };
  return writeDB(db) ? db[collection][index] : null;
}

function deleteOne(collection, id) {
  const db = readDB();
  const items = db[collection] || [];
  const index = items.findIndex(item => item.id === id);
  if (index === -1) return false;
  db[collection].splice(index, 1);
  return writeDB(db);
}

module.exports = { readDB, writeDB, getCollection, setCollection, findById, findOne, insertOne, updateOne, deleteOne };
