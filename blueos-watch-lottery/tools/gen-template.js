// 生成 BlueOS 编译产物：index.template.json + index.css.json
const fs = require('fs');
const path = require('path');

const STYLE_ID = 1200001;
const OUT = path.join(__dirname, '..', 'blueos-pack-src', 'pages', 'index');

const S = {};
function st(name, style) { S[name] = style; }

const pad = (t, r, b, l) => ({ paddingTop: t, paddingRight: r, paddingBottom: b, paddingLeft: l });
const mar = (t, r, b, l) => ({ marginTop: t, marginRight: r, marginBottom: b, marginLeft: l });

st('root', { width: '100%', height: '100%', backgroundColor: '#0f172a', flexDirection: 'column' });
st('row-mini', { flexDirection: 'row', alignItems: 'center' });
st('tab-text', { fontSize: '12px', color: '#94a3b8', textAlign: 'center' });
st('tab-on-text', { fontSize: '12px', color: '#bfdbfe', fontWeight: 600, textAlign: 'center' });
st('btn-text', { fontSize: '13px', color: '#bfdbfe', textAlign: 'center' });
st('btn-primary-text', { fontSize: '13.5px', fontWeight: 600, color: '#ffffff', textAlign: 'center' });
st('mini-btn-text', { fontSize: '12px', color: '#bfdbfe', textAlign: 'center' });
st('gear-text', { fontSize: '13px', color: '#93c5fd' });
st('mi-ico-text', { fontSize: '13px', color: '#bfdbfe' });
st('mi-ico-danger-text', { fontSize: '13px', color: '#fca5a5' });
st('avatar-text', { fontSize: '24px', fontWeight: 700, color: '#bfdbfe' });
st('screen', Object.assign({ width: '100%', height: '100%', flexDirection: 'column' }, pad('8px', '10px', '6px', '10px')));
st('top', Object.assign({ width: '100%', flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }, mar('0px', '0px', '8px', '0px')));
st('title', { fontSize: '17px', fontWeight: 700, color: '#f8fafc' });
st('sub', { fontSize: '11px', color: '#94a3b8' });
st('back', { fontSize: '12.5px', color: '#bfdbfe', paddingRight: '6px' });
st('gear', { fontSize: '13px', color: '#93c5fd', paddingLeft: '8px', paddingRight: '2px' });

st('tabs', Object.assign({ flexDirection: 'row', backgroundColor: 'rgba(255,255,255,0.06)', borderRadius: '12px' }, pad('4px', '4px', '4px', '4px'), mar('0px', '0px', '8px', '0px')));
st('ltab', Object.assign({ flexGrow: 1, textAlign: 'center', fontSize: '12px', color: '#94a3b8', borderRadius: '9px' }, pad('7px', '0px', '7px', '0px')));
st('ltab-on', { backgroundColor: 'rgba(96,165,250,0.22)', color: '#bfdbfe' });

st('pane', { flexDirection: 'column', alignItems: 'center', width: '100%' });
st('qr-box', Object.assign({ width: '196px', height: '196px', backgroundColor: '#ffffff', borderRadius: '20px', alignItems: 'center', justifyContent: 'center' }, pad('6px', '6px', '6px', '6px'), mar('0px', '0px', '4px', '0px')));
st('qr-image', { width: '184px', height: '184px' });
st('code', { marginTop: '4px', textAlign: 'center', fontSize: '15px', letterSpacing: '3px', fontWeight: 700, color: '#60a5fa' });
st('status', { marginTop: '3px', textAlign: 'center', fontSize: '10.5px', color: '#94a3b8', lines: 1 });

st('field', Object.assign({ width: '100%', height: '50px', backgroundColor: 'rgba(255,255,255,0.08)', borderRadius: '15px', fontSize: '17px', color: '#f8fafc', placeholderColor: '#94a3b8' }, pad('0px', '14px', '0px', '14px'), mar('0px', '0px', '8px', '0px')));
st('err', Object.assign({ fontSize: '11px', color: '#f87171' }, mar('2px', '0px', '6px', '0px')));
st('btn', Object.assign({ backgroundColor: 'rgba(96,165,250,0.16)', color: '#bfdbfe', borderRadius: '14px', fontSize: '13px', textAlign: 'center' }, pad('9px', '18px', '9px', '18px'), mar('8px', '0px', '0px', '0px')));
st('btn-primary', Object.assign({ width: '100%', backgroundColor: '#3b6ef6', color: '#ffffff', borderRadius: '14px', fontSize: '13.5px', fontWeight: 600, textAlign: 'center' }, pad('11px', '0px', '11px', '0px'), mar('8px', '0px', '0px', '0px')));

st('panel', Object.assign({ width: '100%' }, pad('0px', '0px', '8px', '0px')));
st('coin-row', Object.assign({ flexDirection: 'row', width: '100%' }, mar('0px', '0px', '9px', '0px')));
st('coin-item', Object.assign({ flexGrow: 1, backgroundColor: 'rgba(255,255,255,0.07)', borderRadius: '12px', alignItems: 'center' }, pad('8px', '4px', '8px', '4px'), mar('0px', '6px', '0px', '0px')));
st('coin-item-last', Object.assign({ flexGrow: 1, backgroundColor: 'rgba(255,255,255,0.07)', borderRadius: '12px', alignItems: 'center' }, pad('8px', '4px', '8px', '4px')));
st('coin-value', { fontSize: '16px', fontWeight: 700, color: '#f8fafc', textAlign: 'center' });
st('coin-label', { fontSize: '10px', color: '#94a3b8', textAlign: 'center', marginTop: '2px' });

st('card', Object.assign({ backgroundColor: 'rgba(255,255,255,0.07)', borderRadius: '14px' }, pad('11px', '11px', '11px', '11px'), mar('0px', '0px', '9px', '0px')));
st('card-row', { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' });
st('card-title', { fontSize: '13.5px', fontWeight: 600, color: '#f8fafc' });
st('card-sub', { fontSize: '10.5px', color: '#94a3b8', marginTop: '2px' });
st('mini-btn', Object.assign({ backgroundColor: 'rgba(96,165,250,0.16)', color: '#bfdbfe', borderRadius: '10px', fontSize: '12px', textAlign: 'center' }, pad('7px', '12px', '7px', '12px')));
st('mini-btn-done', Object.assign({ backgroundColor: 'rgba(255,255,255,0.06)', color: '#94a3b8', borderRadius: '10px', fontSize: '12px', textAlign: 'center' }, pad('7px', '12px', '7px', '12px')));

st('pool-title', { fontSize: '11px', color: '#94a3b8', marginTop: '2px', marginBottom: '7px' });
st('pool', { flexDirection: 'row', flexWrap: 'wrap' });
st('pool-item', Object.assign({ width: '100px', backgroundColor: 'rgba(255,255,255,0.05)', borderRadius: '11px', textAlign: 'center', fontSize: '11.5px', color: '#dbeafe' }, pad('9px', '0px', '9px', '0px'), mar('0px', '6px', '6px', '0px')));
st('result', Object.assign({ textAlign: 'center', fontSize: '12.5px', color: '#fbbf24' }, mar('6px', '0px', '2px', '0px')));
st('empty', Object.assign({ textAlign: 'center', color: '#94a3b8', fontSize: '11px', lines: 2 }, pad('12px', '6px', '12px', '6px')));
st('hist-title', { fontSize: '12px', color: '#e2edfc', marginTop: '4px', marginBottom: '4px' });
st('hist-row', { flexDirection: 'row', justifyContent: 'space-between', paddingTop: '5px', paddingBottom: '5px' });
st('hist-label', { fontSize: '11.5px', color: '#dbeafe' });
st('hist-date', { fontSize: '10.5px', color: '#94a3b8' });

st('menu-item', Object.assign({ flexDirection: 'row', alignItems: 'center', backgroundColor: 'rgba(255,255,255,0.06)', borderRadius: '14px' }, pad('11px', '11px', '11px', '11px'), mar('0px', '0px', '9px', '0px')));
st('mi-ico', Object.assign({ width: '34px', height: '34px', borderRadius: '11px', backgroundColor: 'rgba(96,165,250,0.18)', alignItems: 'center', justifyContent: 'center', fontSize: '13px', color: '#bfdbfe' }, mar('0px', '10px', '0px', '0px')));
st('mi-ico-danger', Object.assign({ width: '34px', height: '34px', borderRadius: '11px', backgroundColor: 'rgba(248,113,113,0.16)', alignItems: 'center', justifyContent: 'center', fontSize: '13px', color: '#fca5a5' }, mar('0px', '10px', '0px', '0px')));
st('mi-body', { flexGrow: 1 });
st('mi-title', { fontSize: '13.5px', fontWeight: 600, color: '#f8fafc' });
st('mi-sub', { fontSize: '10.5px', color: '#94a3b8', marginTop: '2px' });
st('mi-arrow', { fontSize: '17px', color: '#64748b' });

st('profile', Object.assign({ flexDirection: 'column', alignItems: 'center', width: '100%' }, pad('10px', '0px', '0px', '0px')));
st('avatar', Object.assign({ width: '56px', height: '56px', borderRadius: '20px', backgroundColor: 'rgba(96,165,250,0.2)', alignItems: 'center', justifyContent: 'center', fontSize: '24px', fontWeight: 700, color: '#bfdbfe' }, mar('0px', '0px', '9px', '0px')));
st('p-name', { fontSize: '17px', fontWeight: 700, color: '#f8fafc' });
st('p-uid', { fontSize: '11px', color: '#94a3b8', marginTop: '3px' });
st('pills', Object.assign({ flexDirection: 'row' }, mar('9px', '0px', '9px', '0px')));
st('pill', Object.assign({ fontSize: '10.5px', backgroundColor: 'rgba(255,255,255,0.12)', color: '#cbd5e1', borderRadius: '10px' }, pad('4px', '9px', '4px', '9px'), mar('0px', '6px', '0px', '0px')));
st('me-grid', { flexDirection: 'row', width: '100%' });
st('me-item', Object.assign({ flexGrow: 1, backgroundColor: 'rgba(255,255,255,0.08)', borderRadius: '14px', alignItems: 'center' }, pad('10px', '4px', '10px', '4px'), mar('0px', '6px', '0px', '0px')));
st('me-item-last', Object.assign({ flexGrow: 1, backgroundColor: 'rgba(255,255,255,0.08)', borderRadius: '14px', alignItems: 'center' }, pad('10px', '4px', '10px', '4px')));
st('me-value', { fontSize: '16px', fontWeight: 700, color: '#f8fafc', textAlign: 'center' });
st('me-label', { fontSize: '10px', color: '#94a3b8', textAlign: 'center', marginTop: '2px' });


// 颜色统一走编译期变量（官方做法：颜色只出现在 inlineStyle 的 $ 键，css 类里不带颜色）
const COLOR_MAP = {
  '#0f172a': 'C.bg',
  '#f8fafc': 'C.fg',
  '#e2edfc': 'C.fg',
  '#dbeafe': 'C.fg',
  '#cbd5e1': 'C.sub',
  '#94a3b8': 'C.sub',
  '#64748b': 'C.sub',
  '#bfdbfe': 'C.primary',
  '#93c5fd': 'C.primary',
  '#60a5fa': 'C.primary',
  '#3b6ef6': 'C.primary',
  '#fbbf24': 'C.primary',
  '#f87171': 'C.danger',
  '#fca5a5': 'C.danger',
  '#ffffff': 'C.onPrimary'
};
function colorToken(v) {
  const s = String(v).toLowerCase().replace(/\s+/g, '');
  if (COLOR_MAP[s]) return COLOR_MAP[s];
  if (s.indexOf('rgba(255,255,255') === 0) return 'C.card';
  if (s.indexOf('rgba(96,165,250') === 0) return 'C.card2';
  if (s.indexOf('rgba(248,113,113') === 0) return 'C.danger';
  if (s.indexOf('rgba(148,163,184') === 0) return 'C.sub';
  return 'C.card';
}
const COLOR_KEYS = { backgroundColor: '$backgroundColor', color: '$color', placeholderColor: '$placeholderColor' };
function toInline(style) {
  const out = {};
  Object.keys(style).forEach(function (k) {
    if (COLOR_KEYS[k]) out[COLOR_KEYS[k]] = colorToken(style[k]);
    else out[k] = style[k];
  });
  return out;
}
function toCss(style) {
  const out = {};
  Object.keys(style).forEach(function (k) {
    if (!COLOR_KEYS[k]) out[k] = style[k];
  });
  return out;
}

function node(type, cls, children, extra) {
  const base = S[cls] || {};
  const n = { type, class: cls, style: toCss(base), inlineStyle: toInline(base) };
  if (children) n.children = children;
  if (extra) Object.assign(n, extra);
  if (n.$shown !== undefined || n.$repeat !== undefined) n.bind = 2;
  return n;
}
const text = (cls, value, extra) => node('text', cls, null, Object.assign({ attr: value === undefined ? undefined : { value }, bind: 1 }, extra || {}));
function bindExpr(expr) {
  const t = String(expr).trim();
  if (/^this\.[A-Za-z_$][\w$]*$/.test(t)) return t.slice(5);
  if (/^[A-Za-z_$][\w$]*$/.test(t)) return t;
  return 'function () { return (' + t + '); }';
}
const dyn = (cls, fn, extra) => node('text', cls, null, Object.assign({ attr: { $value: bindExpr(fn) }, bind: 1 }, extra || {}));
const box = (cls, children, extra) => node('div', cls, children, Object.assign({ bind: 1 }, extra || {}));
const show = (expr, initial) => ({ $shown: bindExpr(expr), shown: initial === undefined ? false : initial });
const tap = (fn) => ({ events: { $click: 'function (evt) { return this.' + fn + '(evt); }' } });

const POOL = ['5 积分', '10 积分', '15 积分', '20 积分', '30 积分'];

const loginScreen = box('screen', [
  box('top', [text('title', '腕抽'), text('sub', '签到抽奖')], show("this.screen === 'login'")),
  box('tabs', [
    node('div', 'ltab', [
      text('tab-on-text', '扫码登录', show("this.loginTab === 'qr'")),
      text('tab-text', '扫码登录', show("this.loginTab !== 'qr'"))
    ], Object.assign({ bind: 2 }, tap('switchQr'))),
    node('div', 'ltab', [
      text('tab-on-text', '账号登录', show("this.loginTab === 'pwd'")),
      text('tab-text', '账号登录', show("this.loginTab !== 'pwd'"))
    ], Object.assign({ bind: 2 }, tap('switchPwd')))
  ]),
  box('pane', [
    box('qr-box', [node('image', 'qr-image', null, { attr: { $src: 'qrUrl' }, bind: 1 })]),
    dyn('code', 'this.pairCode'),
    dyn('status', 'this.status'),
    node('div', 'btn', [text('btn-text', '刷新二维码')], Object.assign({ bind: 1 }, tap('refreshPair')))
  ], show("this.loginTab === 'qr'")),
  box('pane', [
    node('input', 'field', null, { attr: { type: 'text', $value: 'pwdUid', placeholder: '账号' }, bind: 1, events: { change: 'onPwdUid' } }),
    node('input', 'field', null, { attr: { type: 'password', $value: 'pwdSecret', placeholder: '密码' }, bind: 1, events: { change: 'onPwdSecret' } }),
    dyn('err', 'this.pwdErr', show('this.pwdErr')),
    node('div', 'btn', [text('btn-text', '登录')], Object.assign({ bind: 1 }, tap('passwordLogin')))
  ], show("this.loginTab === 'pwd'"))
], show("this.screen === 'login'"));

const homeScreen = box('screen', [
  box('top', [
    dyn('title', "this.profile.name || '腕抽'"),
    box('row-mini', [
      dyn('sub', 'this.connStatus'),
      node('div', 'gear', [text('gear-text', '设置')], Object.assign({ bind: 1 }, tap('openSettings')))
    ])
  ], show("this.screen === 'home'")),
  box('panel', [
    box('coin-row', [
      box('coin-item', [dyn('coin-value', "(this.profile.coin || 0) + ''"), text('coin-label', '积分')]),
      box('coin-item', [dyn('coin-value', "(this.profile.exp || 0) + ''"), text('coin-label', '经验')]),
      box('coin-item-last', [dyn('coin-value', "(this.profile.days || 0) + ''"), text('coin-label', '连续天数')])
    ]),
    box('card', [
      box('card-row', [
        box('mi-body', [text('card-title', '每日签到'), dyn('card-sub', "'连续签到 ' + (this.profile.days || 0) + ' 天'")]),
        node('div', 'mini-btn', [dyn('mini-btn-text', "this.checkedIn ? '已签到' : '签到'")], Object.assign({ bind: 1 }, tap('doCheckin')))
      ])
    ]),
    dyn('pool-title', "'每日免费抽奖 ' + this.lotteryMax + ' 次 · 已抽 ' + this.lotteryUsed + '/' + this.lotteryMax"),
    box('pool', POOL.map((p) => box('pool-item', [text('pool-item', p)]))),
    dyn('result', 'this.resultText', show('this.resultText')),
    node('div', 'btn-primary', [dyn('btn-primary-text', "this.lotteryUsed >= this.lotteryMax ? '今日次数已用完' : (this.lotteryBusy ? '抽奖中…' : '立即抽奖 · 剩 ' + (this.lotteryMax - this.lotteryUsed) + ' 次')")], Object.assign({ bind: 1 }, tap('drawLottery'))),
    box('hist-row', [
      dyn('hist-label', 'this.lastLabel'),
      dyn('hist-date', 'this.lastDate')
    ], show('this.lastDate'))
  ], show('!this.settingsOpen')),
  box('panel', [
    box('menu-item', [
      box('mi-ico', [text('mi-ico-text', '人')]),
      box('mi-body', [text('mi-title', '个人信息'), text('mi-sub', '昵称、等级、余额与积分')]),
      text('mi-arrow', '›')
    ], tap('goProfile')),
    box('menu-item', [
      box('mi-ico-danger', [text('mi-ico-danger-text', '退')]),
      box('mi-body', [text('mi-title', '退出登录'), text('mi-sub', '清除本机登录状态')]),
      text('mi-arrow', '›')
    ], tap('logout')),
    text('empty', '左滑或点右上角切换面板')
  ], show('this.settingsOpen'))
], Object.assign({}, { events: { swipe: 'onSwipe' } }, show("this.screen === 'home'")));

const profileScreen = box('screen', [
  box('top', [
    node('div', 'back', [text('back', '‹ 返回')], Object.assign({ bind: 1 }, tap('backSettings'))),
    text('title', '个人信息'),
    text('sub', '')
  ], show("this.screen === 'profile'")),
  box('profile', [
    box('avatar', [dyn('avatar-text', 'this.profileInitial')]),
    dyn('p-name', "this.profile.name || '我'"),
    dyn('p-uid', "'ID：' + (this.profile.uid || this.uid)"),
    box('pills', [
      dyn('pill', "this.profile.level || this.profile.role || '用户'"),
      text('pill', '腕抽')
    ]),
    box('me-grid', [
      box('me-item', [dyn('me-value', "'¥' + (this.profile.balance || 0)"), text('me-label', '余额')]),
      box('me-item-last', [dyn('me-value', "(this.profile.coin || 0) + ''"), text('me-label', '积分')])
    ])
  ])
], show("this.screen === 'profile'"));

const root = {
  type: 'stack',
  class: 'root',
  style: Object.assign({}, S.root),
  styleObjectId: STYLE_ID,
  children: [loginScreen, homeScreen, profileScreen]
};

const css = {};
const S_DOT = {};
Object.keys(S).forEach(function (k) { S_DOT['.' + k] = toCss(S[k]); });
css[String(STYLE_ID)] = S_DOT;

fs.mkdirSync(OUT, { recursive: true });
fs.writeFileSync(path.join(OUT, 'index.template.json'), JSON.stringify(root));
fs.writeFileSync(path.join(OUT, 'index.css.json'), JSON.stringify(css));
console.log('template nodes:', JSON.stringify(root).length, 'bytes');
console.log('style classes:', Object.keys(S).length);
