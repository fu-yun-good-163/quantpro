/**
 * Loading 状态管理工具
 * 支持并发请求计数，防止多次调用 showLoading/hideLoading 导致的闪烁问题
 */

let loadingCount = 0
let loadingTimer = null

const Loading = {
  /**
   * 显示 Loading
   * @param {string} title 提示文字
   * @param {boolean} mask 是否显示遮罩（防止穿透点击）
   */
  show(title = '加载中...', mask = true) {
    loadingCount++
    if (loadingCount === 1) {
      // 延迟50ms再显示，避免快速请求闪烁
      loadingTimer = setTimeout(() => {
        uni.showLoading({ title, mask })
      }, 50)
    }
  },

  /**
   * 隐藏 Loading
   * 必须与 show 配对调用
   */
  hide() {
    loadingCount = Math.max(0, loadingCount - 1)
    if (loadingCount === 0) {
      if (loadingTimer) {
        clearTimeout(loadingTimer)
        loadingTimer = null
      }
      uni.hideLoading()
    }
  },

  /**
   * 强制隐藏（忽略计数）
   */
  forceHide() {
    loadingCount = 0
    if (loadingTimer) {
      clearTimeout(loadingTimer)
      loadingTimer = null
    }
    uni.hideLoading()
  },

  /**
   * 包装一个 async 函数，自动显示/隐藏 Loading
   * @param {Function} fn 异步函数
   * @param {string} title 加载文字
   * @returns {Function}
   */
  wrap(fn, title = '加载中...') {
    return async (...args) => {
      this.show(title)
      try {
        return await fn(...args)
      } finally {
        this.hide()
      }
    }
  }
}

export default Loading
