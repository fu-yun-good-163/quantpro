/**
 * 登录状态管理工具
 * 替代各页面散落的 isLogin: true 硬编码
 */
import Storage from './storage.js'

const AUTH_TOKEN_KEY = 'token'
const AUTH_USER_KEY = 'userInfo'
const AUTH_LOGIN_TYPE_KEY = 'loginType'

const Auth = {
  /**
   * 判断是否已登录（有 token 即视为登录）
   */
  isLoggedIn() {
    const token = Storage.get(AUTH_TOKEN_KEY)
    return !!token
  },

  /**
   * 获取 token
   */
  getToken() {
    return Storage.get(AUTH_TOKEN_KEY, '')
  },

  /**
   * 获取登录方式
   */
  getLoginType() {
    return Storage.get(AUTH_LOGIN_TYPE_KEY, '')
  },

  /**
   * 登录成功后保存认证信息
   * @param {string} token
   * @param {string} loginType 'email'
   * @param {object} userInfo 用户信息（可选）
   */
  login(token, loginType = 'email', userInfo = null) {
    Storage.set(AUTH_TOKEN_KEY, token)
    Storage.set(AUTH_LOGIN_TYPE_KEY, loginType)
    if (userInfo) {
      Storage.set(AUTH_USER_KEY, userInfo)
    }
  },

  /**
   * 退出登录，清除所有认证信息
   */
  logout() {
    Storage.remove(AUTH_TOKEN_KEY)
    Storage.remove(AUTH_LOGIN_TYPE_KEY)
    Storage.remove(AUTH_USER_KEY)
  },

  /**
   * 获取缓存的用户信息
   */
  getUserInfo() {
    return Storage.get(AUTH_USER_KEY, null)
  },

  /**
   * 更新缓存的用户信息
   */
  updateUserInfo(info) {
    Storage.set(AUTH_USER_KEY, info)
  },

  /**
   * 未登录时跳转到登录页
   * @param {boolean} redirectBack 登录后是否返回当前页
   */
  redirectToLogin(redirectBack = true) {
    if (redirectBack) {
      uni.navigateTo({ url: '/pages/profile/account/login' })
    } else {
      uni.navigateTo({ url: '/pages/profile/account/login' })
    }
  },

  /**
   * 需要登录的守卫：未登录则弹提示并跳转，已登录则执行回调
   * @param {Function} callback 已登录时执行的函数
   * @param {boolean} autoRedirect 未登录是否自动跳转（默认 false，只提示）
   */
  requireLogin(callback, autoRedirect = false) {
    if (this.isLoggedIn()) {
      if (typeof callback === 'function') callback()
    } else {
      uni.showToast({ title: '请先登录', icon: 'none' })
      if (autoRedirect) {
        setTimeout(() => this.redirectToLogin(), 1000)
      }
    }
  }
}

export default Auth
