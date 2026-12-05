import $fetch from '@system.fetch'
import $storage from '@system.storage'

const SB_URL = 'https://dtqvmhknipzqbuflutob.supabase.co'
const SB_KEY = 'sb_publishable_csJKpjMoN2IN4Vezf6wfTw_jtQiEUF9'

function parseBody(response) {
  let d = response && response.data
  if (typeof d === 'string') {
    try { d = JSON.parse(d) } catch (e) { return d }
  }
  return d
}

/** 调用 Supabase RPC（配对码守卫） */
export function rpc(fn, body) {
  return new Promise((resolve, reject) => {
    $fetch.fetch({
      url: SB_URL + '/rest/v1/rpc/' + fn,
      method: 'POST',
      headers: {
        apikey: SB_KEY,
        Authorization: 'Bearer ' + SB_KEY,
        'Content-Type': 'application/json'
      },
      data: body || {}
    }).then(resp => {
      const d = parseBody(resp)
      if (d && d.error) return reject(new Error(d.error))
      resolve(d)
    }).catch(err => reject(err))
  })
}

/** 读取公开表（profiles 通讯录） */
export function restGet(path) {
  return new Promise((resolve, reject) => {
    $fetch.fetch({
      url: SB_URL + '/rest/v1/' + path,
      method: 'GET',
      headers: { apikey: SB_KEY, Authorization: 'Bearer ' + SB_KEY }
    }).then(resp => resolve(parseBody(resp))).catch(reject)
  })
}

/** 本地持久化（storage value 必须为字符串） */
export const store = {
  get(key) {
    return new Promise((res, rej) => {
      $storage.get({ key, success: r => res(r), fail: rej })
    })
  },
  set(key, val) {
    return new Promise((res, rej) => {
      $storage.set({ key, value: JSON.stringify(val), success: res, fail: rej })
    })
  },
  del(key) {
    return new Promise((res, rej) => {
      $storage.delete({ key, success: res, fail: rej })
    })
  }
}
