/**
 * 全局配置文件
 * 集中管理 API 地址、颜色主题、常量等配置项
 */

// =====================
// 环境判断
// =====================
// uni-app 通过 process.env.NODE_ENV 区分环境
const isDev = process.env.NODE_ENV === 'development'

// =====================
// API 配置
// =====================
export const API_CONFIG = {
  baseURL: isDev
    ? 'https://quant.yangfly.me/api'   // 真实后端地址（开发）
    : 'https://quant.yangfly.me/api',  // 真实后端地址（生产）
  timeout: 15000,
  // 接口路径
  paths: {
    login: '/auth/login',
    register: '/auth/register',
    sendCode: '/auth/send-code',
    logout: '/auth/logout',
    userInfo: '/user/info',
    apiList: '/api-keys/list',
    apiAdd: '/api-keys/add',
    apiDelete: '/api-keys/delete',
    apiVerify: '/api-keys/verify',
    apiToggle: '/api-keys/toggle',
    strategies: '/strategies/list',
    myStrategies: '/my-strategies/list',
    // 公开策略接口（无需 token）
    publicStrategyList:   '/public/strategy/list',
    publicStrategyDetail: '/public/strategy/detail',
  }
}

// =====================
// 主题颜色
// =====================
export const COLORS = {
  primary: '#1890ff',
  primaryLight: '#40a9ff',
  primaryDark: '#096dd9',
  success: '#52c41a',
  successDark: '#389e0d',
  warning: '#faad14',
  warningDark: '#d48806',
  danger: '#ff4d4f',
  dangerLight: '#ff7875',
  gold: '#f0b429',
  goldDark: '#d4951f',
  textPrimary: '#333333',
  textSecondary: '#666666',
  textPlaceholder: '#999999',
  textDisabled: '#bbbbbbb',
  bgPage: '#f5f7fa',
  bgCard: '#ffffff',
  bgInput: '#fafafa',
  border: '#e8e8e8',
}

// =====================
// 交易所配置
// =====================
export const EXCHANGES = [
  { key: 'okx',     name: 'OKX',     logo: '🟠', color: '#f0b429', needPassphrase: true },
  { key: 'binance', name: 'Binance', logo: '🟡', color: '#faad14', needPassphrase: false },
  { key: 'bybit',   name: 'Bybit',   logo: '🔵', color: '#1890ff', needPassphrase: false },
  { key: 'gate',    name: 'Gate.io', logo: '🟢', color: '#52c41a', needPassphrase: false },
]

// =====================
// 账户类型
// =====================
export const ACCOUNT_TYPES = [
  { key: 'spot',     label: '现货账户' },
  { key: 'contract', label: '合约账户' },
  { key: 'unified',  label: '统一账户' },
]

// =====================
// 套餐权限配置（双轨制）
// =====================
export const VIP_PERMISSIONS = {
  free: {
    maxApiKeys: 1,
    maxStrategies: 2,
    maxFollowStrategies: 2,
    aiGenerateLimit: 3, // 次/月
  },
  personal_pro: {
    maxApiKeys: 5,
    maxStrategies: 20,
    maxFollowStrategies: 20,
    aiGenerateLimit: -1, // 无限
  },
  institution: {
    maxApiKeys: -1, // 无限制
    maxStrategies: -1,
    maxFollowStrategies: -1,
    aiGenerateLimit: -1,
  }
}

// =====================
// 页面路径常量
// =====================
export const PAGES = {
  home:         '/pages/home/home',
  strategy:     '/pages/strategy/strategy',
  myStrategy:   '/pages/myStrategy/myStrategy',
  profile:      '/pages/profile/profile',
  login:        '/pages/profile/account/login',
  settings:     '/pages/profile/account/settings',
  kyc:          '/pages/profile/account/kyc',
  apiManage:    '/pages/profile/strategy/api-manage',
  addApi:       '/pages/profile/strategy/add-api',
  riskControl:  '/pages/profile/strategy/risk-control',
  profitDetail: '/pages/profile/assets/profit-detail',
  tradeRecords: '/pages/profile/assets/trade-records',
  stoploss:     '/pages/profile/assets/stoploss',
  rank:         '/pages/profile/assets/rank',
  vip:          '/pages/profile/vip/index',
  recharge:     '/pages/profile/recharge/index',
  faq:          '/pages/profile/system/faq',
  about:        '/pages/profile/system/about',
}

// =====================
// 本地存储 Key 常量
// =====================
export const STORAGE_KEYS = {
  token:     'token',
  loginType: 'loginType',
  userInfo:  'userInfo',
  theme:     'theme',
  language:  'language',
}

export default {
  API_CONFIG,
  COLORS,
  EXCHANGES,
  ACCOUNT_TYPES,
  VIP_PERMISSIONS,
  PAGES,
  STORAGE_KEYS,
}
