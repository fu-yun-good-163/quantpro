/**
 * utils/api.js
 * 按模块组织所有业务接口
 *
 * 使用方式：
 *   import api from '@/utils/api.js'
 *   const res = await api.auth.login({ email, password })
 */
import http from './request.js'
import { API_CONFIG } from '@/config/index.js'

const P = API_CONFIG.paths  // 路径常量快捷引用

// ═══════════════════════════════════════════════════════
// 模块 1：认证 / 账户 (auth)
// ═══════════════════════════════════════════════════════
const auth = {
  /**
   * 邮箱登录
   * POST /auth/login
   * @param {{ email: string, password: string }} params
   * @returns {{ token: string, userInfo: object }}
   */
  login(params) {
    return http.post(P.login, params, { noAuth: true, loadingText: '登录中...' })
  },

  /**
   * 邮箱注册
   * POST /auth/register
   * @param {{ email: string, password: string, emailCode: string, inviteCode?: string }} params
   * @returns {{ token: string, userInfo: object }}
   */
  register(params) {
    return http.post(P.register, params, { noAuth: true, loadingText: '注册中...' })
  },

  /**
   * 发送邮箱验证码
   * POST /auth/send-code
   * @param {{ email: string, type?: 'register'|'reset' }} params
   */
  sendEmailCode(params) {
    return http.post(P.sendCode, params, { noAuth: true, loadingText: '发送中...' })
  },

  /**
   * 登出（通知后端使 token 失效）
   * POST /auth/logout
   */
  logout() {
    return http.post(P.logout, {}, { loading: false })
  },

  /**
   * 获取当前用户信息
   * GET /user/info
   * @returns {object} userInfo
   */
  getUserInfo() {
    return http.get(P.userInfo, {}, { loading: false })
  },

  /**
   * 更新用户信息（昵称、头像等）
   * PUT /user/info
   * @param {object} params
   */
  updateUserInfo(params) {
    return http.put(P.userInfo, params, { loadingText: '保存中...' })
  },

  /**
   * 忘记密码 - 发送重置链接
   * POST /auth/forgot-password
   * @param {{ email: string }} params
   */
  forgotPassword(params) {
    return http.post('/auth/forgot-password', params, { noAuth: true, loadingText: '发送中...' })
  },
}

// ═══════════════════════════════════════════════════════
// 模块 2：API Key 管理 (apiKeys)
// ═══════════════════════════════════════════════════════
const apiKeys = {
  /**
   * 获取 API Key 列表
   * GET /api-keys/list
   * @returns {Array} apiList
   */
  list() {
    return http.get(P.apiList, {}, { loadingText: '加载中...' })
  },

  /**
   * 新增 API Key
   * POST /api-keys/add
   * @param {{
   *   exchange: string,       // 'okx' | 'binance' | 'bybit' | 'gate'
   *   exchangeName: string,   // 显示名称
   *   accountType: string,    // 'spot' | 'contract' | 'unified'
   *   remarkName: string,
   *   apiKey: string,
   *   secretKey: string,
   *   passphrase?: string     // OKX 必填
   * }} params
   * @returns {{ id: string, name: string, ... }}
   */
  add(params) {
    return http.post(P.apiAdd, params, { loadingText: '保存中...' })
  },

  /**
   * 验证 API Key 连接
   * POST /api-keys/verify
   * @param {{
   *   exchange: string,
   *   apiKey: string,
   *   secretKey: string,
   *   passphrase?: string
   * }} params
   * @returns {{ valid: boolean, permissions: string[] }}
   */
  verify(params) {
    return http.post(P.apiVerify, params, { loadingText: '验证中...' })
  },

  /**
   * 启用/禁用 API Key
   * POST /api-keys/toggle
   * @param {{ id: string, enabled: boolean }} params
   */
  toggle(params) {
    return http.post(P.apiToggle, params, { loading: false })
  },

  /**
   * 更新备注名称
   * PUT /api-keys/rename
   * @param {{ id: string, name: string }} params
   */
  rename(params) {
    return http.put('/api-keys/rename', params, { loadingText: '保存中...' })
  },

  /**
   * 删除 API Key
   * DELETE /api-keys/delete
   * @param {{ id: string }} params
   */
  delete(params) {
    return http.delete(P.apiDelete, params, { loadingText: '删除中...' })
  },
}

// ═══════════════════════════════════════════════════════
// 模块 3：策略 (strategies)
// ═══════════════════════════════════════════════════════
const strategies = {
  /**
   * 获取策略广场列表（需登录）
   * GET /public/strategy/list
   * @param {{ page?: number, pageSize?: number }} params
   * @returns {{ list: Array, total: number }}
   */
  publicList(params = {}) {
    return http.get(P.publicStrategyList, params)
  },

  /**
   * 获取策略详情（需登录）
   * GET /public/strategy/detail/:id
   * @param {number|string} id 策略 ID
   * @returns {object} 策略详情
   */
  publicDetail(id) {
    return http.get(`${P.publicStrategyDetail}/${id}`)
  },

  /**
   * 获取策略市场列表（需登录）
   * GET /strategies/list
   * @param {{ page?: number, pageSize?: number, category?: string }} params
   */
  list(params = {}) {
    return http.get(P.strategies, params)
  },

  /**
   * 获取我跟随的策略列表
   * GET /my-strategies/list
   * @param {{ page?: number, pageSize?: number }} params
   */
  myList(params = {}) {
    return http.get(P.myStrategies, params)
  },

  /**
   * 跟随策略
   * POST /strategies/follow
   * @param {{ strategyId: string, apiKeyId: string, amount?: number }} params
   */
  follow(params) {
    return http.post('/strategies/follow', params, { loadingText: '订阅中...' })
  },

  /**
   * 取消跟随
   * POST /strategies/unfollow
   * @param {{ strategyId: string }} params
   */
  unfollow(params) {
    return http.post('/strategies/unfollow', params, { loadingText: '取消中...' })
  },

  /**
   * 获取策略详情（需登录）
   * GET /strategies/detail
   * @param {{ id: string }} params
   */
  detail(params) {
    return http.get('/strategies/detail', params)
  },
}

// ═══════════════════════════════════════════════════════
// 模块 4：资产/收益 (assets)
// ═══════════════════════════════════════════════════════
const assets = {
  /**
   * 获取资产概览
   * GET /assets/overview
   */
  overview() {
    return http.get('/assets/overview', {}, { loading: false })
  },

  /**
   * 获取资产净值曲线数据
   * GET /assets/chart
   * @param {{ period?: '6m'|'1y'|'all' }} params
   */
  chart(params = {}) {
    return http.get('/assets/chart', params, { loading: false })
  },

  /**
   * 获取收益明细
   * GET /assets/profit-detail
   * @param {{ page?: number, pageSize?: number, startDate?: string, endDate?: string }} params
   */
  profitDetail(params = {}) {
    return http.get('/assets/profit-detail', params)
  },

  /**
   * 获取交易记录
   * GET /assets/trade-records
   * @param {{ page?: number, pageSize?: number }} params
   */
  tradeRecords(params = {}) {
    return http.get('/assets/trade-records', params)
  },

  /**
   * 获取收益排名
   * GET /assets/rank
   */
  rank() {
    return http.get('/assets/rank', {}, { loading: false })
  },

  /**
   * 获取止损记录
   * GET /assets/stoploss
   * @param {{ page?: number, pageSize?: number }} params
   */
  stoploss(params = {}) {
    return http.get('/assets/stoploss', params)
  },
}

// ═══════════════════════════════════════════════════════
// 模块 5：实名认证 (kyc)
// ═══════════════════════════════════════════════════════
const kyc = {
  /**
   * 获取实名认证信息
   * GET /user/auth
   * @returns {{ authStatus: number, realName: string, idCard: string, authRejectReason: string, authSubmittedAt: string }}
   */
  getInfo() {
    return http.get('/user/auth', {}, { loading: false })
  },

  /**
   * 提交实名认证
   * POST /user/auth
   * @param {{ realName: string, idCard: string }} params
   */
  submit(params) {
    return http.post('/user/auth', params, { loadingText: '提交中...' })
  },
}

// ═══════════════════════════════════════════════════════
// 模块 6：公告 (notices)
// ═══════════════════════════════════════════════════════
const notices = {
  /**
   * 获取公告列表（无需登录）
   * GET /notices
   * @param {{ type?: string }} params - type: system/maintenance/activity/update
   * @returns {Array} 公告列表
   */
  list(params = {}) {
    return http.get('/notices', params, { noAuth: true, loading: false })
  },
}

// ═══════════════════════════════════════════════════════
// 统一导出
// ═══════════════════════════════════════════════════════
const api = { auth, apiKeys, strategies, assets, kyc, notices }

export default api
export { auth, apiKeys, strategies, assets, notices }
