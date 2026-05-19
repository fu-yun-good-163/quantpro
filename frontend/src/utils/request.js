/**
 * utils/request.js
 * uni.request 封装
 * - 自动注入 Authorization: Bearer token
 * - 统一错误处理（网络错误 / 业务错误码）
 * - 401 自动清除登录态并跳转登录页
 * - 支持 loading 显示
 */
import { API_CONFIG } from '@/config/index.js'
import Auth from './auth.js'

/** 本地 API 根地址（写死在请求层，禁止走线上） */
const API_ROOT = 'http://localhost:8080/api'

/** 任意传入路径/完整 URL，统一转成本地 API 地址 */
function buildApiUrl(url) {
  let path = String(url || '')
  if (/^https?:\/\//i.test(path)) {
    path = path.replace(/^https?:\/\/[^/]+/i, '')
  }
  if (path.startsWith('/api')) {
    path = path.slice(4)
  }
  if (!path.startsWith('/')) {
    path = '/' + path
  }
  return API_ROOT + path
}

// ─────────────────────────────────────────────
// 内部工具：显示 / 隐藏 Loading
// ─────────────────────────────────────────────
let loadingCount = 0

function showLoading(title = '加载中...') {
  loadingCount++
  uni.showLoading({ title, mask: true })
}

function hideLoading() {
  loadingCount = Math.max(0, loadingCount - 1)
  if (loadingCount === 0) {
    uni.hideLoading()
  }
}

// ─────────────────────────────────────────────
// 核心请求函数
// ─────────────────────────────────────────────
/**
 * @param {object} options
 * @param {string}  options.url          - 接口路径（会拼接 baseURL），或完整 URL
 * @param {string}  [options.method]     - HTTP 方法，默认 GET
 * @param {object}  [options.data]       - 请求体 / 查询参数
 * @param {object}  [options.header]     - 额外请求头
 * @param {boolean} [options.loading]    - 是否显示 loading，默认 true
 * @param {string}  [options.loadingText]- loading 文案
 * @param {boolean} [options.noAuth]     - 是否跳过 token 注入（登录/注册接口用）
 * @returns {Promise<any>}               - resolve 业务 data，reject 错误信息
 */
function request(options = {}) {
  const {
    url,
    method = 'GET',
    data = {},
    header = {},
    loading = true,
    loadingText = '加载中...',
    noAuth = false,
  } = options

  const fullUrl = buildApiUrl(url)
  if (/^https?:\/\//i.test(String(url)) || String(url).includes('yangfly')) {
    console.warn('[QuantPro] 已强制改成本地 API:', url, '->', fullUrl)
  }

  // 构造请求头
  const headers = {
    'Content-Type': 'application/json',
    ...header,
  }

  // 注入 token
  if (!noAuth) {
    const token = Auth.getToken()
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }
  }

  if (loading) showLoading(loadingText)

  return new Promise((resolve, reject) => {
    uni.request({
      url: fullUrl,
      method: method.toUpperCase(),
      data,
      header: headers,
      timeout: API_CONFIG.timeout,
      success(res) {
        if (loading) hideLoading()

        const { statusCode, data: resData } = res

        // ── HTTP 层错误 ──────────────────────────────
        if (statusCode === 401) {
          // token 过期或无效，清除登录态并跳转
          Auth.logout()
          uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          setTimeout(() => {
            uni.navigateTo({ url: '/pages/profile/account/login' })
          }, 1200)
          return reject({ code: 401, message: '登录已过期' })
        }

        if (statusCode === 403) {
          uni.showToast({ title: '无权限执行此操作', icon: 'none' })
          return reject({ code: 403, message: '无权限' })
        }

        if (statusCode === 404) {
          return reject({ code: 404, message: '接口不存在' })
        }

        if (statusCode >= 500) {
          uni.showToast({ title: '服务器异常，请稍后重试', icon: 'none' })
          return reject({ code: statusCode, message: '服务器异常' })
        }

        if (statusCode < 200 || statusCode >= 300) {
          const msg = resData?.message || `请求失败(${statusCode})`
          uni.showToast({ title: msg, icon: 'none' })
          return reject({ code: statusCode, message: msg })
        }

        // ── 业务层错误 ───────────────────────────────
        // 兼容两种后端约定：
        //   code === 0   （自建后端约定）
        //   code === 200 （真实后端 quant.yangfly.me 约定）
        if (resData && typeof resData === 'object' && 'code' in resData) {
          const isSuccess = resData.code === 0 || resData.code === 200
          if (!isSuccess) {
            const bizMsg = resData.message || '操作失败'
            uni.showToast({ title: bizMsg, icon: 'none' })
            return reject({ code: resData.code, message: bizMsg })
          }
          return resolve(resData.data)
        }

        // 后端没有包裹层（兼容直接返回数据）
        resolve(resData)
      },
      fail(err) {
        if (loading) hideLoading()
        const errMsg = err?.errMsg || ''
        console.error('[request] 网络请求失败', fullUrl, err)
        const isTimeout = errMsg.includes('timeout')
        const isConnRefused = errMsg.includes('fail') || errMsg.includes('connect')
        let tipMsg = '网络异常，请检查网络连接'
        if (isTimeout) {
          tipMsg = '请求超时，请稍后重试'
        } else if (isConnRefused && (fullUrl.includes('localhost') || fullUrl.includes('127.0.0.1'))) {
          tipMsg = '无法连接后端，请确认已启动服务（localhost:8080）'
        }
        uni.showToast({ title: tipMsg, icon: 'none', duration: 2500 })
        reject({ code: -1, message: tipMsg, isNetworkError: true, isTimeout, raw: err })
      },
    })
  })
}

// ─────────────────────────────────────────────
// 语义化快捷方法
// ─────────────────────────────────────────────
const http = {
  get(url, data = {}, options = {}) {
    return request({ ...options, url, method: 'GET', data })
  },
  post(url, data = {}, options = {}) {
    return request({ ...options, url, method: 'POST', data })
  },
  put(url, data = {}, options = {}) {
    return request({ ...options, url, method: 'PUT', data })
  },
  delete(url, data = {}, options = {}) {
    return request({ ...options, url, method: 'DELETE', data })
  },
  patch(url, data = {}, options = {}) {
    return request({ ...options, url, method: 'PATCH', data })
  },
}

export default http
