/**
 * 本地存储工具
 * 统一封装 uni.setStorageSync / getStorageSync，支持敏感数据加密
 */

// 简单的 XOR 加密（适用于小程序/App环境，无需引入第三方库）
// 实际生产建议替换为更安全的加密方案或服务端加密
const SECRET = 'QuantPro@2025#Key'

function xorEncrypt(str, key) {
  let result = ''
  for (let i = 0; i < str.length; i++) {
    result += String.fromCharCode(str.charCodeAt(i) ^ key.charCodeAt(i % key.length))
  }
  // Base64 编码避免乱码
  try {
    return btoa(unescape(encodeURIComponent(result)))
  } catch (e) {
    return result
  }
}

function xorDecrypt(encoded, key) {
  try {
    const str = decodeURIComponent(escape(atob(encoded)))
    let result = ''
    for (let i = 0; i < str.length; i++) {
      result += String.fromCharCode(str.charCodeAt(i) ^ key.charCodeAt(i % key.length))
    }
    return result
  } catch (e) {
    return encoded
  }
}

const Storage = {
  /**
   * 普通存储
   */
  set(key, value) {
    try {
      const data = typeof value === 'object' ? JSON.stringify(value) : String(value)
      uni.setStorageSync(key, data)
    } catch (e) {
      console.warn('[Storage.set] error:', e)
    }
  },

  get(key, defaultValue = null) {
    try {
      const data = uni.getStorageSync(key)
      if (!data) return defaultValue
      try {
        return JSON.parse(data)
      } catch {
        return data
      }
    } catch (e) {
      return defaultValue
    }
  },

  remove(key) {
    try {
      uni.removeStorageSync(key)
    } catch (e) {
      console.warn('[Storage.remove] error:', e)
    }
  },

  /**
   * 加密存储（用于 API Key、Secret Key 等敏感数据）
   */
  setSecure(key, value) {
    try {
      const encrypted = xorEncrypt(String(value), SECRET)
      uni.setStorageSync('__sec_' + key, encrypted)
    } catch (e) {
      console.warn('[Storage.setSecure] error:', e)
    }
  },

  getSecure(key, defaultValue = '') {
    try {
      const encrypted = uni.getStorageSync('__sec_' + key)
      if (!encrypted) return defaultValue
      return xorDecrypt(encrypted, SECRET)
    } catch (e) {
      return defaultValue
    }
  },

  removeSecure(key) {
    this.remove('__sec_' + key)
  },

  /**
   * 清除所有存储（退出登录时调用）
   */
  clearAll() {
    try {
      uni.clearStorageSync()
    } catch (e) {
      console.warn('[Storage.clearAll] error:', e)
    }
  }
}

export default Storage
