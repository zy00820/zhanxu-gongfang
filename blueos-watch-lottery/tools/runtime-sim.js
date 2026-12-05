// 运行时模拟：执行 index.js 得到页面对象，按各状态渲染模板，检查表达式与文案
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const ROOT = path.join(__dirname, '..');
const jsCode = fs.readFileSync(path.join(ROOT, 'blueos-pack-src/pages/index/index.js'), 'utf8');
const tpl = JSON.parse(fs.readFileSync(path.join(ROOT, 'blueos-pack-src/pages/index/index.template.json'), 'utf8'));

let captured = null;
const storageStub = {
  get(o) { if (o.success) o.success(o.default !== undefined ? o.default : ''); },
  set(o) { if (o.success) o.success(); },
  del(o) { if (o.success) o.success(); },
  delete(o) { if (o.success) o.success(); }
};
const fetchStub = function (o) { if (o.fail) o.fail({ errMsg: 'stub' }, 500); };

const ctx = {
  console,
  setTimeout,
  clearTimeout,
  setInterval,
  clearInterval,
  Date,
  Promise,
  JSON,
  encodeURIComponent,
  $app_require$: function (id) {
    if (id.indexOf('storage') > -1) return storageStub;
    if (id.indexOf('fetch') > -1) return fetchStub;
    throw new Error('no module ' + id);
  },
  $app_define$: function (id, deps, factory) {
    const mod = { exports: {} };
    factory(null, null, mod);
    captured = mod.exports;
  },
  $app_bootstrap$: function () {}
};
ctx.globalThis = ctx;
vm.createContext(ctx);
vm.runInContext(jsCode, ctx);

if (!captured) { console.error('页面对象未导出'); process.exit(1); }
const U = captured;

function makeInstance(overrides) {
  const inst = Object.assign({}, U.data());
  Object.keys(U).forEach(function (k) {
    if (typeof U[k] === 'function' && k !== 'data') inst[k] = U[k].bind(inst);
  });
  Object.assign(inst, overrides || {});
  return inst;
}

function render(n, inst, depth, out) {
  if (n.$shown !== undefined) {
    let vis;
    try {
      vis = evalExpr(n.$shown, inst);
    } catch (e) { throw new Error('$shown 求值失败: ' + n.$shown + ' -> ' + e.message); }
    if (!vis) return;
  }
  if (n.attr) {
    let txt = n.attr.value;
    if (n.attr.$value !== undefined) {
      const v = n.attr.$value;
      try {
        txt = evalExpr(v, inst);
      } catch (e) { throw new Error('$value 求值失败: ' + v + ' -> ' + e.message); }
    }
    if (txt !== undefined && String(txt).trim() !== '') {
      out.push('  '.repeat(depth) + '[' + n.type + '] ' + txt);
    }
  }
  if (n.type === 'input' && n.attr) {
    out.push('  '.repeat(depth) + '[input:' + n.attr.type + '] value=' + (inst[n.attr.$value] || '') + ' placeholder=' + (n.attr.placeholder || ''));
  }
  (n.children || []).forEach(function (c) { render(c, inst, depth + 1, out); });
  return out;
}

function evalExpr(expr, inst) {
  if (typeof expr === 'function') return expr.call(inst);
  const src = String(expr).trim();
  if (src.indexOf('function') === 0) {
    // 引擎行为：函数源码字符串先求值成函数，再以组件实例为 this 调用
    const fn = new Function('return (' + src + ');')();
    return fn.call(inst);
  }
  if (/^[A-Za-z_$][\w$]*$/.test(src)) return inst[src];
  return new Function('with (this) { return (' + src + '); }').call(inst);
}

const profile = { uid: '100000000', name: '张岳', level: '超级管理员', balance: 949.96, coin: 35, exp: 10, days: 2 };

const states = [
  { name: 'login-qr', ov: { screen: 'login', loginTab: 'qr', pairCode: '831953', status: '等待手机扫码授权…', qrUrl: 'https://x/y.png' } },
  { name: 'login-pwd', ov: { screen: 'login', loginTab: 'pwd', pwdErr: '' } },
  { name: 'login-pwd-err', ov: { screen: 'login', loginTab: 'pwd', pwdErr: '账号或密码错误' } },
  { name: 'home-未抽', ov: { screen: 'home', profile: profile, connStatus: '已连接', lotteryUsed: 0, lotteryMax: 5, checkedIn: false, resultText: '', lastLabel: '暂无抽奖记录', lastDate: '' } },
  { name: 'home-已抽5次', ov: { screen: 'home', profile: profile, connStatus: '已连接', lotteryUsed: 5, lotteryMax: 5, checkedIn: true, resultText: '恭喜获得 30 积分', lastLabel: '恭喜获得 30 积分', lastDate: '2026-12-06' } },
  { name: 'home-设置面板', ov: { screen: 'home', settingsOpen: true, profile: profile, connStatus: '已连接' } },
  { name: 'profile', ov: { screen: 'profile', profile: profile, profileInitial: '张', uid: '100000000' } }
];

let fail = 0;
states.forEach(function (s) {
  const inst = makeInstance(s.ov);
  const out = [];
  try {
    render(tpl, inst, 0, out);
    console.log('\n===== ' + s.name + ' =====');
    console.log(out.join('\n'));
  } catch (e) {
    fail++;
    console.log('\n===== ' + s.name + ' 失败 =====\n' + e.message);
  }
});

console.log('\n渲染状态失败数:', fail);
process.exit(fail ? 1 : 0);
