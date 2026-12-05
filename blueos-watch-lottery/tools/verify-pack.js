const fs = require('fs');
const path = require('path');
const ROOT = path.join(__dirname, '..');
const tplPath = path.join(ROOT, 'blueos-pack-src/pages/index/index.template.json');
const jsPath = path.join(ROOT, 'blueos-pack-src/pages/index/index.js');
const cssPath = path.join(ROOT, 'blueos-pack-src/pages/index/index.css.json');
const appJs = path.join(ROOT, 'blueos-pack-src/app.js');

const tpl = JSON.parse(fs.readFileSync(tplPath, 'utf8'));
const js = fs.readFileSync(jsPath, 'utf8');
const css = JSON.parse(fs.readFileSync(cssPath, 'utf8'));

// 1. data 字段
const dataBlock = js.slice(js.indexOf('data: function () {'), js.indexOf('onInit: function'));
const dataKeys = new Set();
(dataBlock.match(/^\s{6,}([A-Za-z_$][\w$]*)\s*:\s/gm) || []).forEach((m) => {
  dataKeys.add(m.trim().replace(/\s*:\s*$/, ''));
});

// 2. 方法名
const methodKeys = new Set();
(js.match(/\n\s{2}([A-Za-z_$][\w$]*)\s*:\s*(async\s*)?function\s*\(/g) || []).forEach((m) => {
  methodKeys.add(m.trim().replace(/:\s*(async\s*)?function\s*\($/, ''));
});

// 3. 模板引用
const usedFields = new Set();
const usedMethods = new Set();
const missingClasses = [];
const styleId = String(tpl.styleObjectId);
const styles = css[styleId] || {};

function collectExpr(src) {
  (src.match(/this\.[A-Za-z_$][\w$]*(?:\([^)]*\))?/g) || []).forEach((m) => {
    if (m.indexOf('(') > -1) usedMethods.add(m.slice(5, m.indexOf('(')));
    else usedFields.add(m.slice(5));
  });
}

(function walk(n) {
  if (n.class && !styles['.' + n.class]) missingClasses.push(n.class);
  if (n.attr) {
    Object.keys(n.attr).forEach((k) => {
      const v = String(n.attr[k]);
      if (k.indexOf('$') === 0) collectExpr(v);
      else if (/^[A-Za-z_$][\w$]*$/.test(v) && (k === '$value' || k === 'src')) usedFields.add(v);
    });
    ['$value', 'src'].forEach((k) => {
      const v = n.attr[k];
      if (v && /^[A-Za-z_$][\w$]*$/.test(String(v))) usedFields.add(String(v));
    });
  }
  if (n.$shown) collectExpr(String(n.$shown));
  if (n.events) {
    Object.keys(n.events).forEach((k) => {
      const v = String(n.events[k]);
      if (/^[A-Za-z_$][\w$]*$/.test(v)) usedMethods.add(v);
      else collectExpr(v);
    });
  }
  (n.children || []).forEach(walk);
})(tpl);

const rootFields = new Set(['screen', 'loginTab', 'profile', 'uid']);
const missingFields = [...usedFields].filter((f) => !dataKeys.has(f) && !rootFields.has(f));
const missingMethods = [...usedMethods].filter((m) => !methodKeys.has(m));

console.log('data 字段:', dataKeys.size, '| 方法:', methodKeys.size);
console.log('模板引用字段:', [...usedFields].join(','));
console.log('模板调用方法:', [...usedMethods].join(','));
console.log('字段缺失:', missingFields.length ? missingFields.join(',') : '无');
console.log('方法缺失:', missingMethods.length ? missingMethods.join(',') : '无');
console.log('样式缺失:', missingClasses.length ? missingClasses.join(',') : '无');

// 4. 语法检查（去掉 $app_* 全局调用不影响解析）
const tmp = '/tmp/lq-page-check.js';
fs.writeFileSync(tmp, js);
console.log('页面 js 语法:', require('child_process').spawnSync('node', ['--check', tmp]).status === 0 ? 'ok' : 'FAIL');
const tmp2 = '/tmp/lq-app-check.js';
fs.writeFileSync(tmp2, fs.readFileSync(appJs, 'utf8'));
console.log('app js 语法:', require('child_process').spawnSync('node', ['--check', tmp2]).status === 0 ? 'ok' : 'FAIL');

// 5. styleObjectId 三方一致
console.log('styleObjectId 一致性:', JSON.stringify({
  pageJs: /styleObjectId: (\d+)/.exec(js)[1],
  template: styleId,
  css: Object.keys(css)[0]
}));
