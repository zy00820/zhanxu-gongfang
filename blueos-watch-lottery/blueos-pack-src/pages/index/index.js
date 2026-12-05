let __S = {"@info": {styleObjectId: 1200001}};

// ---- 原生模块：多路径兼容加载 ----
let __fetch = null;
try { __fetch = $app_require$("@app-module/blueos.network.fetch"); } catch (e0) {}
if (!__fetch) { try { __fetch = $app_require$("@app-module/system.fetch"); } catch (e1) {} }
if (!__fetch) { try { __fetch = $app_require$("@blueos.network.fetch"); } catch (e2) {} }

let __storage = null;
try { __storage = $app_require$("@app-module/blueos.storage.storage"); } catch (e3) {}
if (!__storage) { try { __storage = $app_require$("@app-module/system.storage"); } catch (e4) {} }
if (!__storage) { try { __storage = $app_require$("@blueos.storage.storage"); } catch (e5) {} }

const SB_URL = 'https://dtqvmhknipzqbuflutob.supabase.co';
const SB_KEY = 'sb_publishable_csJKpjMoN2IN4Vezf6wfTw_jtQiEUF9';
const SITE_BASE = 'https://zy00820.github.io/zhanxu-gongfang/';

function callFetch(opt) {
  return new Promise(function (resolve, reject) {
    let fn = null;
    try {
      fn = (typeof __fetch === 'function') ? __fetch : (__fetch && (__fetch.fetch || __fetch.default));
    } catch (e) {}
    if (!fn) { reject(new Error('网络模块不可用')); return; }
    try {
      fn({
        url: opt.url,
        method: opt.method || 'GET',
        responseType: opt.responseType || 'json',
        header: opt.header || {},
        data: opt.data,
        success: function (res) { resolve(res || {}); },
        fail: function (data, code) { reject(new Error((opt.tag || 'request') + ' ' + (code || '') + ' ' + (data && data.errMsg ? data.errMsg : ''))); }
      });
    } catch (e) { reject(new Error('请求发起失败：' + (e && e.message ? e.message : ''))); }
  });
}

function rpc(name, body) {
  return callFetch({
    url: SB_URL + '/rest/v1/rpc/' + name,
    method: 'POST',
    responseType: 'json',
    tag: name,
    header: {
      apikey: SB_KEY,
      Authorization: 'Bearer ' + SB_KEY,
      'Content-Type': 'application/json'
    },
    data: JSON.stringify(body || {})
  }).then(function (res) {
    let d = res.data;
    if (typeof d === 'string') { try { d = JSON.parse(d); } catch (e) {} }
    return d;
  });
}

const __cache = {};

function sget(key) {
  return new Promise(function (resolve) {
    if (__cache.hasOwnProperty(key)) { resolve(__cache[key]); return; }
    if (!__storage) { resolve(''); return; }
    try {
      __storage.get({
        key: key,
        default: '',
        success: function (v) {
          let s = (v === undefined || v === null) ? '' : String(v);
          __cache[key] = s;
          resolve(s);
        },
        fail: function () { __cache[key] = ''; resolve(''); }
      });
    } catch (e) { __cache[key] = ''; resolve(''); }
  });
}

function sset(key, value) {
  let s = String(value === undefined || value === null ? '' : value);
  __cache[key] = s;
  if (!__storage) { return; }
  try {
    __storage.set({ key: key, value: s, success: function () {}, fail: function () {} });
  } catch (e) {}
}

function sdel(key) {
  delete __cache[key];
  if (!__storage) { return; }
  try {
    if (__storage.del) { __storage.del({ key: key }); }
    else if (__storage.delete) { __storage.delete({ key: key }); }
    else { __storage.set({ key: key, value: '', success: function () {}, fail: function () {} }); }
  } catch (e) {}
}

function qrPayload(code) {
  return SITE_BASE + 'admin.html?watch_pair=' + code;
}

function todayStr() {
  const d = new Date();
  const m = (d.getMonth() + 1) < 10 ? '0' + (d.getMonth() + 1) : '' + (d.getMonth() + 1);
  const day = d.getDate() < 10 ? '0' + d.getDate() : '' + d.getDate();
  return d.getFullYear() + '-' + m + '-' + day;
}

const U = {
  data: function () {
    return {
      screen: 'login',
      loginTab: 'qr',
      settingsOpen: false,

      pairCode: '',
      uid: '',
      profile: { uid: '', name: '我', level: '用户', balance: 0, coin: 0, exp: 0, days: 0 },
      profileInitial: '我',
      connStatus: '连接中',

      qrUrl: '',
      status: '正在生成手表登录二维码…',

      pwdUid: '',
      pwdSecret: '',
      pwdErr: '',
      pwdBusy: false,

      checkedIn: false,
      lotteryUsed: 0,
      lotteryMax: 5,
      checkinBusy: false,
      lotteryBusy: false,
      resultText: '',
      records: [],
      lastLabel: '暂无抽奖记录',
      lastDate: ''
    };
  },

  onInit: function () {
    const self = this;
    this.pollTimer = null;
    try {
      sget('lq_watch_pair').then(function (saved) {
        try {
          if (saved) { self.resume(saved); } else { self.createPair(); }
        } catch (e) { self.status = '初始化失败：' + (e && e.message ? e.message : ''); }
      });
    } catch (e) {
      this.status = '初始化失败：' + (e && e.message ? e.message : '');
    }
  },

  onDestroy: function () {
    this.stopPoll();
  },

  resume: function (saved) {
    const self = this;
    this.pairCode = saved;
    rpc('watch_pair_status', { p_code: saved }).then(function (status) {
      if (status && status.status === 'approved') {
        self.uid = status.uid;
        self.loadAll();
      } else if (status && status.status === 'pending') {
        self.startPoll();
      } else {
        self.createPair();
      }
    }).catch(function () {
      self.createPair();
    });
  },

  createPair: function () {
    const self = this;
    this.connStatus = '连接中';
    rpc('create_watch_pair', { p_device: 'iQOO Watch GT' }).then(function (pair) {
      if (!pair || !pair.code) { throw new Error('no code'); }
      self.pairCode = pair.code;
      sset('lq_watch_pair', pair.code);
      self.qrUrl = 'https://api.qrserver.com/v1/create-qr-code/?size=248x248&margin=8&data=' + encodeURIComponent(qrPayload(pair.code));
      self.status = '请用手机扫码，并在手机上确认授权';
      self.startPoll();
    }).catch(function () {
      self.connStatus = '未连接';
      self.status = '二维码生成失败，点击下方刷新';
    });
  },

  startPoll: function () {
    this.stopPoll();
    const self = this;
    this.pollTimer = setInterval(function () { self.pollStatus(); }, 2000);
    this.pollStatus();
  },

  stopPoll: function () {
    if (this.pollTimer) {
      clearInterval(this.pollTimer);
      this.pollTimer = null;
    }
  },

  pollStatus: function () {
    const self = this;
    if (!this.pairCode) { return; }
    rpc('watch_pair_status', { p_code: this.pairCode }).then(function (status) {
      if (status && status.status === 'approved') {
        self.uid = status.uid;
        sset('lq_watch_uid', status.uid);
        self.stopPoll();
        self.loadAll();
      } else if (status && (status.status === 'expired' || status.status === 'rejected')) {
        self.stopPoll();
        self.status = '二维码已失效，点击刷新';
      } else {
        self.status = '等待手机扫码授权…';
      }
    }).catch(function () {
      self.connStatus = '未连接';
      self.status = '连接中，等待授权…';
    });
  },

  switchQr: function () { this.loginTab = 'qr'; },
  switchPwd: function () { this.loginTab = 'pwd'; },

  onPwdUid: function (e) { this.pwdUid = (e && e.value !== undefined) ? e.value : this.pwdUid; },
  onPwdSecret: function (e) { this.pwdSecret = (e && e.value !== undefined) ? e.value : this.pwdSecret; },

  passwordLogin: function () {
    const self = this;
    const uid = String(this.pwdUid || '').trim();
    const secret = String(this.pwdSecret || '');
    if (!uid || !secret) { this.pwdErr = '请输入账号和密码'; return; }
    if (this.pwdBusy) { return; }
    this.pwdErr = '';
    this.pwdBusy = true;
    rpc('watch_password_login', { p_uid: uid, p_secret: secret }).then(function (r) {
      self.pairCode = r.code;
      self.uid = r.uid;
      sset('lq_watch_pair', r.code);
      sset('lq_watch_uid', r.uid);
      self.stopPoll();
      self.loadAll();
    }).catch(function (e) {
      self.pwdErr = (e && e.message) ? e.message : '登录失败，请检查账号密码';
    }).then(function () {
      self.pwdBusy = false;
    });
  },

  loadAll: function () {
    const self = this;
    this.connStatus = '连接中';
    const p1 = rpc('watch_profile', { p_code: this.pairCode }).catch(function () { return null; });
    const p2 = rpc('watch_my_records', { p_code: this.pairCode }).catch(function () { return []; });
    Promise.all([p1, p2]).then(function (arr) {
      const profile = arr[0];
      const records = arr[1];
      self.profile = profile || { uid: self.uid, name: self.uid, level: '用户', balance: 0, coin: 0, exp: 0, days: 0 };
      self.profileInitial = String(self.profile.name || '我').charAt(0);
      self.records = records || [];
      const today = todayStr();
      let hasCheckin = false;
      let todayLottery = 0;
      for (let i = 0; i < self.records.length; i++) {
        const r = self.records[i];
        if (r && r.type === 'checkin' && r.date === today) { hasCheckin = true; }
        if (r && r.type === 'lottery' && r.date === today) { todayLottery++; }
      }
      self.checkedIn = hasCheckin;
      self.lotteryMax = (profile && profile.lottery_max) ? profile.lottery_max : 5;
      self.lotteryUsed = (profile && profile.lottery_used !== undefined && profile.lottery_used !== null) ? profile.lottery_used : todayLottery;
      if (self.records.length > 0 && self.records[0]) {
        self.lastLabel = self.records[0].label || '奖励';
        self.lastDate = self.records[0].date || '';
      }
      self.connStatus = '已连接';
      self.screen = 'home';
      self.settingsOpen = false;
    }).catch(function () {
      self.connStatus = '未连接';
      self.pwdErr = '后端连接失败，请稍后重试';
    });
  },

  doCheckin: function () {
    const self = this;
    if (this.checkinBusy) { return; }
    this.checkinBusy = true;
    this.resultText = '';
    rpc('watch_checkin', { p_code: this.pairCode }).then(function (r) {
      self.checkedIn = true;
      if (r) {
        if (r.coin !== undefined && r.coin !== null) { self.profile.coin = r.coin; }
        if (r.exp !== undefined && r.exp !== null) { self.profile.exp = r.exp; }
        if (r.days !== undefined && r.days !== null) { self.profile.days = r.days; }
        self.resultText = r.label || '签到成功';
        self.lastLabel = r.label || '签到成功';
        self.lastDate = todayStr();
      }
    }).catch(function (e) {
      self.resultText = (e && e.message) ? e.message : '签到失败，请稍后再试';
    }).then(function () {
      self.checkinBusy = false;
    });
  },

  drawLottery: function () {
    const self = this;
    if (this.lotteryBusy || this.lotteryUsed >= this.lotteryMax) { return; }
    this.lotteryBusy = true;
    this.resultText = '';
    rpc('watch_lottery', { p_code: this.pairCode }).then(function (r) {
      if (r) {
        self.lotteryUsed = (r.used !== undefined && r.used !== null) ? r.used : (self.lotteryUsed + 1);
        if (r.coin !== undefined && r.coin !== null) { self.profile.coin = (self.profile.coin || 0) + r.coin; }
        self.resultText = r.label || '抽奖成功';
        self.lastLabel = r.label || '抽奖成功';
        self.lastDate = r.date || todayStr();
      }
    }).catch(function (e) {
      self.resultText = (e && e.message) ? e.message : '抽奖失败，请稍后再试';
    }).then(function () {
      self.lotteryBusy = false;
    });
  },

  onSwipe: function (e) {
    let dir = '';
    try { dir = e.direction || (e.detail && e.detail.direction) || ''; } catch (err) {}
    if (dir === 'right' || dir === 'Right') {
      this.settingsOpen = true;
    } else if (dir === 'left' || dir === 'Left') {
      this.settingsOpen = false;
    } else {
      this.settingsOpen = !this.settingsOpen;
    }
  },

  openSettings: function () { this.settingsOpen = true; },
  closeSettings: function () { this.settingsOpen = false; },

  goProfile: function () { this.screen = 'profile'; },
  backSettings: function () { this.screen = 'home'; this.settingsOpen = true; },

  refreshPair: function () {
    sdel('lq_watch_pair');
    this.pairCode = '';
    this.createPair();
  },

  logout: function () {
    this.stopPoll();
    sdel('lq_watch_pair');
    sdel('lq_watch_uid');
    this.pairCode = '';
    this.uid = '';
    this.screen = 'login';
    this.loginTab = 'qr';
    this.settingsOpen = false;
    this.pwdUid = '';
    this.pwdSecret = '';
    this.pwdErr = '';
    this.createPair();
  }
};

$app_define$("@app-component/index", [], function (t, e, n) {
  n.exports = U;
  n.exports.style = __S;
});
$app_bootstrap$("@app-component/index");
