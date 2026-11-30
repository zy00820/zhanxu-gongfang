import fetch from '@blueos.network.fetch';
import storage from '@blueos.storage.storage';

export const SB_URL = 'https://dtqvmhknipzqbuflutob.supabase.co';
export const SB_KEY = 'sb_publishable_csJKpjMoN2IN4Vezf6wfTw_jtQiEUF9';
export const SITE_BASE = 'https://zy00820.github.io/zhanxu-gongfang/';

export function rpc(name, body) {
  return new Promise((resolve, reject) => {
    fetch.fetch({
      url: SB_URL + '/rest/v1/rpc/' + name,
      method: 'POST',
      responseType: 'json',
      header: {
        apikey: SB_KEY,
        Authorization: 'Bearer ' + SB_KEY,
        'Content-Type': 'application/json'
      },
      data: JSON.stringify(body || {}),
      success: (res) => resolve(res.data),
      fail: (data, code) => reject(new Error('watch api ' + name + ' ' + code))
    });
  });
}

export function restGet(path) {
  return new Promise((resolve, reject) => {
    fetch.fetch({
      url: SB_URL + path,
      method: 'GET',
      responseType: 'json',
      header: { apikey: SB_KEY, Authorization: 'Bearer ' + SB_KEY },
      success: (res) => resolve(res.data),
      fail: (data, code) => reject(new Error('watch rest ' + code))
    });
  });
}

export const store = {
  get(key) { return storage.getSync({ key }); },
  set(key, value) { storage.set({ key, value }); },
  del(key) { storage.delete({ key }); }
};

export function qrPayload(code) {
  return SITE_BASE + 'admin.html?watch_pair=' + code;
}
