/**
 * 表单验证工具
 * 提供常用的验证规则
 */

const Validator = {
  /**
   * 验证邮箱
   */
  isEmail(val) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val)
  },

  /**
   * 验证密码：8位以上，必须包含字母和数字
   */
  isValidPassword(val) {
    return val && val.length >= 8 && /[a-zA-Z]/.test(val) && /[0-9]/.test(val)
  },

  /**
   * 验证 API Key（至少16位字母数字下划线）
   */
  isValidApiKey(val) {
    return val && val.trim().length >= 16
  },

  /**
   * 验证 Secret Key（至少20位）
   */
  isValidSecretKey(val) {
    return val && val.trim().length >= 20
  },

  /**
   * 验证 Passphrase（至少6位）
   */
  isValidPassphrase(val) {
    return val && val.trim().length >= 6
  },

  /**
   * 验证手机号（中国大陆）
   */
  isPhone(val) {
    return /^1[3-9]\d{9}$/.test(val)
  },

  /**
   * 验证验证码（4-6位数字）
   */
  isValidCode(val) {
    return /^\d{4,6}$/.test(val)
  },

  /**
   * 登录表单验证
   */
  validateLogin({ email, password }) {
    const errors = {}
    if (!email || !this.isEmail(email)) {
      errors.email = '请输入正确的邮箱地址'
    }
    if (!password || password.length < 8) {
      errors.password = '密码不少于 8 位'
    }
    return { valid: Object.keys(errors).length === 0, errors }
  },

  /**
   * 注册表单验证
   */
  validateRegister({ email, password, confirmPwd, emailCode }) {
    const errors = {}
    if (!email || !this.isEmail(email)) {
      errors.email = '请输入正确的邮箱地址'
    }
    if (!password || !this.isValidPassword(password)) {
      errors.password = '密码至少8位，需包含字母和数字'
    }
    if (password !== confirmPwd) {
      errors.confirmPwd = '两次密码不一致'
    }
    if (!emailCode || !this.isValidCode(emailCode)) {
      errors.emailCode = '请输入正确的邮箱验证码'
    }
    return { valid: Object.keys(errors).length === 0, errors }
  },

  /**
   * API Key 表单验证
   */
  validateApiKey({ apiKey, secretKey, passphrase, exchange }) {
    const errors = {}
    if (!this.isValidApiKey(apiKey)) {
      errors.apiKey = 'API Key 格式不正确（至少16位）'
    }
    if (!this.isValidSecretKey(secretKey)) {
      errors.secretKey = 'Secret Key 格式不正确（至少20位）'
    }
    if (exchange === 'okx' && !this.isValidPassphrase(passphrase)) {
      errors.passphrase = 'Passphrase 不能为空（至少6位）'
    }
    return { valid: Object.keys(errors).length === 0, errors }
  },

  /**
   * 将 errors 对象转为第一条错误消息
   */
  firstError(errors) {
    const keys = Object.keys(errors)
    if (keys.length === 0) return ''
    return errors[keys[0]]
  }
}

export default Validator
