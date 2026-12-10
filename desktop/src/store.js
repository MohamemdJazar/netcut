'use strict';
const fs = require('fs');
const path = require('path');
const { app } = require('electron');

const file = () => path.join(app.getPath('userData'), 'qat.json');
const defaults = { schedules: [], extra: [] };

function load() {
  try { return { ...defaults, ...JSON.parse(fs.readFileSync(file(), 'utf8')) }; } catch { return { ...defaults }; }
}
function save(data) {
  fs.mkdirSync(path.dirname(file()), { recursive: true });
  fs.writeFileSync(file(), JSON.stringify(data, null, 1), 'utf8');
}
module.exports = { load, save };
