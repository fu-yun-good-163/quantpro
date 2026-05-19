/**
 * 状态栏高度 Mixin
 * 解决多个页面重复计算 statusBarHeight 的问题
 */
export const statusBarMixin = {
  data() {
    return {
      statusBarHeight: 44,
      // 底部安全区高度（iPhone X 以上）
      safeAreaBottom: 0
    }
  },
  onLoad() {
    try {
      const info = uni.getSystemInfoSync()
      this.statusBarHeight = info.statusBarHeight || 44
      // 获取安全区底部高度
      if (info.safeAreaInsets) {
        this.safeAreaBottom = info.safeAreaInsets.bottom || 0
      }
    } catch (e) {
      this.statusBarHeight = 44
    }
  }
}

/**
 * 页面 Loading 状态 Mixin
 */
export const loadingMixin = {
  data() {
    return {
      pageLoading: false,
      pageError: false,
      pageErrorMsg: '加载失败，请稍后重试'
    }
  },
  methods: {
    setLoading(val) {
      this.pageLoading = val
    },
    setError(msg = '') {
      this.pageError = true
      this.pageErrorMsg = msg || '加载失败，请稍后重试'
    },
    clearError() {
      this.pageError = false
    },
    async loadData(fetchFn) {
      this.pageLoading = true
      this.pageError = false
      try {
        await fetchFn()
      } catch (e) {
        this.setError(e.message || '加载失败')
      } finally {
        this.pageLoading = false
      }
    }
  }
}

/**
 * 分页加载 Mixin
 */
export const paginationMixin = {
  data() {
    return {
      pagination: {
        page: 1,
        pageSize: 20,
        total: 0,
        loading: false,
        hasMore: true
      }
    }
  },
  methods: {
    resetPagination() {
      this.pagination.page = 1
      this.pagination.hasMore = true
      this.pagination.loading = false
    },
    canLoadMore() {
      return !this.pagination.loading && this.pagination.hasMore
    },
    // 触底加载更多
    onReachBottom() {
      if (this.canLoadMore() && typeof this.loadMore === 'function') {
        this.loadMore()
      }
    }
  }
}

/**
 * 弹窗管理 Mixin
 */
export const modalMixin = {
  data() {
    return {
      _modals: {}
    }
  },
  methods: {
    showModal(name) {
      this.$set ? this.$set(this._modals, name, true) : (this._modals[name] = true)
      // Vue3 响应式处理
      this[`show${name.charAt(0).toUpperCase() + name.slice(1)}Modal`] = true
    },
    hideModal(name) {
      this[`show${name.charAt(0).toUpperCase() + name.slice(1)}Modal`] = false
    }
  }
}
