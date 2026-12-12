// BlueOS 官方模块名（1070 类型定义）：@blueos.network.fetch / @blueos.storage.storage
// 旧版 @system.* 在部分引擎上不可解析，接口风格也不一致，这里统一做一层回调/超时封装。
import $fetch from '@blueos.network.fetch'
import $storage from '@blueos.storage.storage'

const SB_URL = 'https://dtqvmhknipzqbuflutob.supabase.co'
const SB_KEY = 'sb_publishable_csJKpjMoN2IN4Vezf6wfTw_jtQiEUF9'
const TIMEOUT = 12000

function parseBody(resp) {
  let d = resp && (resp.data !== undefined ? resp.data : resp)
  if (typeof d === 'string') {
    try { d = JSON.parse(d) } catch (e) { return d }
  }
  return d
}

// 统一请求：兼容回调式与 Promise 式两种实现，带硬超时，任何异常都只会 reject，不会卡死页面
function request(opts) {
  return new Promise((resolve, reject) => {
    let done = false
    const timer = setTimeout(() => {
      if (done) return
      done = true
      reject(new Error('网络超时'))
    }, TIMEOUT)

    const ok = (resp) => {
      if (done) return
      done = true
      clearTimeout(timer)
      const code = resp && (resp.code || resp.statusCode || 0)
      if (code && code >= 400) {
        const d = parseBody(resp)
        const msg = (d && (d.message || d.error || d.hint)) || ('HTTP ' + code)
        return reject(new Error(msg))
      }
      resolve(resp)
    }
    const bad = (data, code) => {
      if (done) return
      done = true
      clearTimeout(timer)
      const msg = (data && (data.message || data.errMsg)) || ('网络错误' + (code ? ' ' + code : ''))
      reject(new Error(msg))
    }

    try {
      const ret = $fetch.fetch({
        url: opts.url,
        method: opts.method || 'GET',
        header: opts.header || {},
        data: opts.data,
        responseType: 'text',
        success: ok,
        fail: bad,
        complete() {}
      })
      if (ret && typeof ret.then === 'function') ret.then(ok).catch(bad)
    } catch (e) {
      bad({ message: (e && e.message) || '请求异常' })
    }
  })
}

/** 调用 Supabase RPC */
export function rpc(fn, body) {
  return request({
    url: SB_URL + '/rest/v1/rpc/' + fn,
    method: 'POST',
    header: {
      apikey: SB_KEY,
      Authorization: 'Bearer ' + SB_KEY,
      'Content-Type': 'application/json'
    },
    data: body || {}
  }).then((resp) => {
    const d = parseBody(resp)
    if (d && d.error) throw new Error(d.error)
    return d
  })
}

/** 读取公开表 */
export function restGet(path) {
  return request({
    url: SB_URL + '/rest/v1/' + path,
    method: 'GET',
    header: { apikey: SB_KEY, Authorization: 'Bearer ' + SB_KEY }
  }).then(parseBody)
}

// 存储：读失败一律回退默认值，绝不抛错，避免首帧因为存储异常白屏
function storageGet(key) {
  return new Promise((resolve) => {
    try {
      $storage.get({
        key,
        success(v) { resolve(v === undefined || v === null ? '' : v) },
        fail() { resolve('') }
      })
    } catch (e) { resolve('') }
  })
}

function storageSet(key, value) {
  return new Promise((resolve) => {
    try {
      $storage.set({ key, value, success() { resolve(true) }, fail() { resolve(false) } })
    } catch (e) { resolve(false) }
  })
}

function storageDel(key) {
  return new Promise((resolve) => {
    try {
      $storage.delete({ key, success() { resolve(true) }, fail() { resolve(false) } })
    } catch (e) { resolve(false) }
  })
}

/** 本地持久化（value 统一 JSON 字符串） */
export const store = {
  get(key) { return storageGet(key) },
  set(key, val) {
    let text = ''
    try { text = JSON.stringify(val) } catch (e) { text = String(val) }
    return storageSet(key, text)
  },
  del(key) { return storageDel(key) }
}
