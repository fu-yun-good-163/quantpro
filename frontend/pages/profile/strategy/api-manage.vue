<template>
  <view class="page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">API 管理</text>
      <view class="add-btn" @click="goAddApi">
        <text class="add-icon">＋</text>
      </view>
    </view>

    <scroll-view scroll-y class="scroll-body">

      <!-- 加载中 -->
      <view class="empty-wrap" v-if="loading">
        <text class="empty-icon">⏳</text>
        <text class="empty-title">加载中...</text>
        <text class="empty-desc">正在获取 API 列表</text>
      </view>

      <!-- 未登录 -->
      <view class="empty-wrap" v-else-if="needLogin">
        <text class="empty-icon">🔐</text>
        <text class="empty-title">请先登录</text>
        <text class="empty-desc">登录后可管理您的 API 密钥</text>
        <view class="empty-add-btn" @click="goLogin">
          <text>去登录</text>
        </view>
      </view>

      <!-- 网络错误 -->
      <view class="empty-wrap" v-else-if="loadError">
        <text class="empty-icon">📡</text>
        <text class="empty-title">加载失败</text>
        <text class="empty-desc">{{ loadErrorMsg }}</text>
        <view class="empty-add-btn" style="background:#ff4d4f;" @click="loadApiList">
          <text>点击重新加载</text>
        </view>
      </view>

      <!-- 空状态（接口正常但确实没有数据） -->
      <view class="empty-wrap" v-else-if="apiList.length === 0">
        <text class="empty-icon">🔑</text>
        <text class="empty-title">还没有绑定API</text>
        <text class="empty-desc">添加交易所API后才能运行量化策略</text>
        <view class="empty-add-btn" @click="goAddApi">
          <text>＋ 添加第一个API</text>
        </view>
      </view>

      <!-- API 列表 -->
      <view v-else>
        <!-- 汇总数据 -->
        <view class="summary-card">
          <view class="summary-item">
            <text class="sum-val">{{ apiList.length }}</text>
            <text class="sum-label">已绑定</text>
          </view>
          <view class="sum-divider"></view>
          <view class="summary-item">
            <text class="sum-val">{{ enabledCount }}</text>
            <text class="sum-label">已启用</text>
          </view>
          <view class="sum-divider"></view>
          <view class="summary-item">
            <text class="sum-val">{{ runningCount }}</text>
            <text class="sum-label">使用中</text>
          </view>
        </view>

        <!-- API 卡片 -->
        <view
          class="api-card"
          v-for="api in apiList"
          :key="api.id"
        >
          <!-- 卡片头 -->
          <view class="api-card-head">
            <view class="exchange-badge-wrap" :style="{background: api.color + '22', border: '1rpx solid ' + api.color + '44'}">
              <text class="exchange-logo">{{ api.logo }}</text>
            </view>
            <view class="api-name-wrap">
              <text class="api-name">{{ api.name }}</text>
              <view class="api-tags">
                <view class="api-tag">{{ api.exchange }}</view>
                <view class="api-tag">{{ api.accountType }}</view>
                <view class="status-tag" :class="api.enabled ? 'tag-on' : 'tag-off'">
                  {{ api.enabled ? '已启用' : '已禁用' }}
                </view>
              </view>
            </view>
            <!-- 开关 -->
            <view
              class="toggle-switch"
              :class="{on: api.enabled}"
              @click="onToggle(api)"
            >
              <view class="toggle-thumb"></view>
            </view>
          </view>

          <!-- 策略运行情况 -->
          <view class="api-strategies" v-if="api.runningStrategies.length > 0">
            <view class="running-label">
              <text class="running-dot"></text>
              <text class="running-text">正在运行 {{ api.runningStrategies.length }} 个策略</text>
            </view>
            <view class="strategy-chips">
              <view class="strategy-chip" v-for="s in api.runningStrategies" :key="s">
                <text>{{ s }}</text>
              </view>
            </view>
          </view>
          <view class="no-strategy" v-else>
            <text class="no-strategy-text">暂无运行中的策略</text>
          </view>

          <!-- Key 展示 -->
          <view class="key-row">
            <text class="key-label">API Key</text>
            <text class="key-val">{{ maskKey(api.apiKey) }}</text>
            <view class="copy-btn" @click="copyKey(api.apiKey)">
              <text class="copy-text">复制</text>
            </view>
          </view>

          <!-- 操作按钮 -->
          <view class="api-actions">
            <view class="action-btn edit-btn" @click="onEdit(api)">
              <text>✏️ 编辑备注</text>
            </view>
            <view class="action-btn verify-btn" @click="onVerify(api)">
              <text>🔍 验证</text>
            </view>
            <view class="action-btn delete-btn" @click="onDelete(api)">
              <text>🗑 删除</text>
            </view>
          </view>
        </view>

        <!-- 添加更多 -->
        <view class="add-more-card" @click="goAddApi">
          <text class="add-more-icon">＋</text>
          <text class="add-more-text">添加新API接口</text>
        </view>
      </view>

      <view style="height:60rpx;"></view>
    </scroll-view>

    <!-- 删除确认弹窗 -->
    <view class="modal-mask" v-if="showDeleteModal" @click="showDeleteModal = false">
      <view class="modal-dialog" @click.stop>
        <text class="dialog-title">确认删除API？</text>
        <text class="dialog-desc">
          删除后，使用该API运行的策略将自动停止，操作不可逆，请谨慎！
        </text>
        <view class="dialog-btns">
          <view class="dialog-btn cancel" @click="showDeleteModal = false"><text>取消</text></view>
          <view class="dialog-btn confirm-danger" @click="doDelete"><text>确认删除</text></view>
        </view>
      </view>
    </view>

    <!-- 编辑备注弹窗 -->
    <view class="modal-mask" v-if="showEditModal" @click="showEditModal = false">
      <view class="modal-dialog" @click.stop>
        <text class="dialog-title">编辑备注名称</text>
        <view class="edit-input-wrap">
          <input
            class="edit-input"
            v-model="editName"
            placeholder="输入新的备注名"
            placeholder-style="color:#555"
            maxlength="20"
            focus
          />
        </view>
        <view class="dialog-btns">
          <view class="dialog-btn cancel" @click="showEditModal = false"><text>取消</text></view>
          <view class="dialog-btn confirm" @click="doEdit"><text>保存</text></view>
        </view>
      </view>
    </view>

  </view>
</template>

<script>
import api from '@/utils/api.js'
import Auth from '@/utils/auth.js'

export default {
  name: 'ApiManage',
  data() {
    return {
      statusBarHeight: 44,
      showDeleteModal: false,
      showEditModal: false,
      deleteTarget: null,
      editTarget: null,
      editName: '',
      apiList: [],
      loading: false,
      loadError: false,
      loadErrorMsg: '网络连接失败，请检查网络后重试',
      needLogin: false
    }
  },
  computed: {
    enabledCount() {
      return this.apiList.filter(a => a.enabled).length
    },
    runningCount() {
      return this.apiList.filter(a => a.runningStrategies.length > 0).length
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    this._checkLoginAndLoad()
  },
  onShow() {
    // 每次回到页面都重新检查登录态（如从登录页返回后需要刷新）
    this._checkLoginAndLoad()
  },
  methods: {
    _checkLoginAndLoad() {
      if (!Auth.isLoggedIn()) {
        this.needLogin = true
        this.loading = false
        return
      }
      // 已登录：重置 needLogin 以防止之前错误状态残留
      this.needLogin = false
      this.loadApiList()
    },
    async loadApiList() {
      this.loading = true
      this.loadError = false
      try {
        const token = Auth.getToken()
        // dev token 不请求后端，直接展示 mock 数据
        if (token && token.startsWith('dev_token_')) {
          this.apiList = this.getMockList()
          this.loading = false
          return
        }
        const list = await api.apiKeys.list()
        this.apiList = list || []
        uni.setStorageSync('api_accounts', this.apiList)
        console.log('API账户已同步到本地存储，共', this.apiList.length, '个')
      } catch (err) {
        // 有数据返回则显示数据，网络真正失败则显示错误页
        // 不再静默 fallback mock，避免用户误以为是真实数据
        if (err && (err.isNetworkError || err.code === 401)) {
          if (err.code === 401) {
            // token 无效或过期，显示登录引导
            this.needLogin = true
          } else {
            this.loadError = true
            this.loadErrorMsg = err.isTimeout ? '请求超时，请稍后重试' : '网络连接失败，请检查网络后重试'
          }
        } else {
          this.apiList = []
        }
      } finally {
        this.loading = false
      }
    },
    getMockList() {
      return [
        {
          id: 'mock-1',
          name: 'OKX-现货主账户',
          exchange: 'OKX',
          accountType: '现货账户',
          logo: '🟠',
          color: '#FF6600',
          enabled: true,
          apiKey: 'abcdefg1234567890xyz',
          runningStrategies: ['BTC网格策略', 'ETH趋势策略']
        },
        {
          id: 'mock-2',
          name: 'Binance-合约账户',
          exchange: 'Binance',
          accountType: '合约账户',
          logo: '🟡',
          color: '#F3BA2F',
          enabled: false,
          apiKey: 'bnbkey9876543210abcd',
          runningStrategies: []
        }
      ]
    },
    goBack() {
      uni.navigateBack()
    },
    goLogin() {
      uni.navigateTo({ url: '/pages/profile/account/login' })
    },
    goAddApi() {
      uni.navigateTo({ url: '/pages/profile/strategy/add-api' })
    },
    maskKey(key) {
      // 更严格的掩码：只显示前4位和后4位，中间全部隐藏
      if (!key || key.length < 8) return '****'
      return key.slice(0, 4) + '••••••••' + key.slice(-4)
    },
    copyKey(key) {
      // 不允许直接复制明文 Key，提示用户在安全环境操作
      uni.showModal({
        title: '安全提示',
        content: '出于安全考虑，请前往交易所平台复制API Key。',
        showCancel: false,
        confirmText: '我知道了'
      })
    },
    async onToggle(api_item) {
      if (!api_item.enabled && api_item.runningStrategies && api_item.runningStrategies.length > 0) {
        uni.showToast({ title: '有策略运行中，请先停止策略', icon: 'none' })
        return
      }
      const newEnabled = !api_item.enabled
      try {
        await api.apiKeys.toggle({ id: api_item.id, enabled: newEnabled })
        api_item.enabled = newEnabled
        uni.showToast({ title: newEnabled ? '已启用' : '已禁用', icon: 'none' })
      } catch (err) {
        // 错误 toast 已在 request.js 统一处理
      }
    },
    onEdit(api_item) {
      this.editTarget = api_item
      this.editName = api_item.name
      this.showEditModal = true
    },
    async doEdit() {
      if (!this.editTarget) return
      const newName = this.editName || this.editTarget.name
      try {
        await api.apiKeys.rename({ id: this.editTarget.id, name: newName })
        this.editTarget.name = newName
        this.showEditModal = false
        uni.showToast({ title: '备注已更新', icon: 'success' })
      } catch (err) {
        // 错误 toast 已在 request.js 统一处理
      }
    },
    async onVerify(api_item) {
      try {
        await api.apiKeys.verify({ id: api_item.id })
        uni.showToast({ title: `${api_item.name} 连接正常`, icon: 'success' })
      } catch (err) {
        // 错误 toast 已在 request.js 统一处理
      }
    },
    onDelete(api_item) {
      if (api_item.runningStrategies && api_item.runningStrategies.length > 0) {
        uni.showModal({
          title: '无法删除',
          content: `该API正在被 ${api_item.runningStrategies.length} 个策略使用，请先停止相关策略`,
          showCancel: false,
          confirmText: '我知道了'
        })
        return
      }
      this.deleteTarget = api_item
      this.showDeleteModal = true
    },
    async doDelete() {
      if (!this.deleteTarget) return
      try {
        await api.apiKeys.delete({ id: this.deleteTarget.id })
        this.apiList = this.apiList.filter(a => a.id !== this.deleteTarget.id)
        // 同步到本地存储
        uni.setStorageSync('api_accounts', this.apiList)
        this.showDeleteModal = false
        this.deleteTarget = null
        uni.showToast({ title: 'API 已删除', icon: 'success' })
      } catch (err) {
        // 错误 toast 已在 request.js 统一处理
      }
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; color: #333; display: flex; flex-direction: column; }
.status-bar { background: #f5f7fa; }

/* 顶部导航 */
.header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 30rpx;
  background: #fff; border-bottom: 1rpx solid #eee;
}
.back-btn {
  width: 64rpx; height: 64rpx;
  display: flex; align-items: center; justify-content: center;
  background: #f5f5f5; border-radius: 50%;
}
.back-icon { font-size: 44rpx; color: #333; line-height: 1; margin-top: -4rpx; }
.header-title { font-size: 34rpx; font-weight: 700; color: #333; }
.add-btn {
  width: 64rpx; height: 64rpx;
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #f0b429, #d4951f); border-radius: 50%;
}
.add-icon { font-size: 36rpx; color: #fff; font-weight: 700; }

.scroll-body { flex: 1; padding: 0 30rpx; }

/* 空状态 */
.empty-wrap {
  display: flex; flex-direction: column; align-items: center;
  padding: 120rpx 40rpx; gap: 20rpx;
}
.empty-icon { font-size: 80rpx; }
.empty-title { font-size: 30rpx; color: #333; font-weight: 600; }
.empty-desc { font-size: 26rpx; color: #aaa; text-align: center; }
.empty-add-btn {
  background: linear-gradient(135deg, #f0b429, #d4951f);
  padding: 24rpx 70rpx; border-radius: 40rpx; margin-top: 16rpx;
}
.empty-add-btn text { font-size: 28rpx; color: #fff; font-weight: 700; }

/* 汇总卡 */
.summary-card {
  display: flex; align-items: center;
  background: linear-gradient(135deg, #1e2a4a, #2a3a6a);
  border-radius: 20rpx; padding: 28rpx 0;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(30,42,74,0.2);
}
.summary-item { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8rpx; }
.sum-divider { width: 1rpx; height: 50rpx; background: rgba(255,255,255,0.15); flex-shrink: 0; }
.sum-val { font-size: 40rpx; font-weight: 700; color: #f0b429; }
.sum-label { font-size: 22rpx; color: rgba(255,255,255,0.7); }

/* API 卡片 */
.api-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  border: 1rpx solid #f0f0f0;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.api-card-head { display: flex; align-items: center; gap: 20rpx; margin-bottom: 20rpx; }
.exchange-badge-wrap {
  width: 72rpx; height: 72rpx;
  border-radius: 18rpx;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.exchange-logo { font-size: 38rpx; }
.api-name-wrap { flex: 1; }
.api-name { font-size: 30rpx; font-weight: 700; color: #333; display: block; margin-bottom: 10rpx; }
.api-tags { display: flex; gap: 10rpx; flex-wrap: wrap; }
.api-tag {
  padding: 4rpx 14rpx;
  background: #f5f5f5;
  border-radius: 20rpx;
  font-size: 20rpx; color: #999;
}
.status-tag {
  padding: 4rpx 14rpx; border-radius: 20rpx; font-size: 20rpx;
}
.tag-on { background: rgba(82,196,26,0.1); color: #389e0d; }
.tag-off { background: #f5f5f5; color: #bbb; }

/* 拨动开关 */
.toggle-switch {
  width: 88rpx; height: 48rpx;
  background: #e0e0e0;
  border-radius: 24rpx;
  padding: 4rpx;
  display: flex;
  align-items: center;
  flex-shrink: 0;
  transition: all 0.3s;
}
.toggle-switch.on { background: #52c41a; justify-content: flex-end; }
.toggle-thumb {
  width: 40rpx; height: 40rpx;
  background: #fff; border-radius: 50%;
  box-shadow: 0 2rpx 6rpx rgba(0,0,0,0.15);
}

/* 策略运行情况 */
.api-strategies {
  background: rgba(82,196,26,0.06);
  border: 1rpx solid rgba(82,196,26,0.2);
  border-radius: 12rpx;
  padding: 16rpx 20rpx;
  margin-bottom: 16rpx;
}
.running-label { display: flex; align-items: center; gap: 10rpx; margin-bottom: 12rpx; }
.running-dot { width: 12rpx; height: 12rpx; background: #52c41a; border-radius: 50%; flex-shrink: 0; display: block; }
.running-text { font-size: 24rpx; color: #389e0d; }
.strategy-chips { display: flex; flex-wrap: wrap; gap: 10rpx; }
.strategy-chip {
  background: rgba(82,196,26,0.1);
  border: 1rpx solid rgba(82,196,26,0.25);
  border-radius: 20rpx; padding: 6rpx 16rpx;
}
.strategy-chip text { font-size: 22rpx; color: #389e0d; }
.no-strategy {
  padding: 10rpx 0;
  margin-bottom: 16rpx;
}
.no-strategy-text { font-size: 22rpx; color: #ccc; }

/* Key 行 */
.key-row {
  display: flex; align-items: center; gap: 16rpx;
  background: #f8f8f8;
  border-radius: 10rpx; padding: 16rpx 20rpx;
  margin-bottom: 16rpx;
}
.key-label { font-size: 22rpx; color: #aaa; flex-shrink: 0; }
.key-val { flex: 1; font-size: 22rpx; color: #999; font-family: monospace; }
.copy-btn {
  flex-shrink: 0;
  background: rgba(240,180,41,0.1);
  border-radius: 8rpx; padding: 6rpx 16rpx;
  border: 1rpx solid rgba(240,180,41,0.3);
}
.copy-text { font-size: 22rpx; color: #f0b429; }

/* 操作按钮 */
.api-actions { display: flex; gap: 16rpx; }
.action-btn {
  flex: 1; padding: 18rpx 0;
  border-radius: 12rpx; text-align: center; font-size: 24rpx; font-weight: 600;
}
.action-btn text { display: block; }
.edit-btn { background: #f5f5f5; }
.edit-btn text { color: #666; }
.verify-btn { background: rgba(24,144,255,0.08); border: 1rpx solid rgba(24,144,255,0.2); }
.verify-btn text { color: #1890ff; }
.delete-btn { background: rgba(255,77,79,0.06); border: 1rpx solid rgba(255,77,79,0.15); }
.delete-btn text { color: #ff4d4f; }

/* 添加更多 */
.add-more-card {
  display: flex; align-items: center; justify-content: center; gap: 16rpx;
  border: 2rpx dashed rgba(240,180,41,0.4);
  border-radius: 24rpx; padding: 36rpx 0;
  margin-bottom: 20rpx;
  background: rgba(240,180,41,0.03);
}
.add-more-icon { font-size: 40rpx; color: #f0b429; }
.add-more-text { font-size: 28rpx; color: #f0b429; }

/* 弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5); z-index: 999;
  display: flex; align-items: center; justify-content: center;
}
.modal-dialog {
  width: 580rpx; background: #ffffff; border-radius: 24rpx;
  padding: 50rpx 40rpx 40rpx;
  box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.15);
}
.dialog-title { display: block; font-size: 32rpx; font-weight: 700; color: #333; text-align: center; margin-bottom: 16rpx; }
.dialog-desc { display: block; font-size: 26rpx; color: #666; text-align: center; margin-bottom: 40rpx; line-height: 1.6; }
.edit-input-wrap {
  background: #f5f5f5;
  border: 1rpx solid #e0e0e0;
  border-radius: 12rpx;
  padding: 20rpx 24rpx;
  margin-bottom: 40rpx;
}
.edit-input { font-size: 28rpx; color: #333; width: 100%; }
.dialog-btns { display: flex; gap: 20rpx; }
.dialog-btn { flex: 1; padding: 26rpx 0; border-radius: 14rpx; text-align: center; font-size: 28rpx; font-weight: 600; }
.dialog-btn text { display: block; }
.dialog-btn.cancel { background: #f5f5f5; }
.dialog-btn.cancel text { color: #666; }
.dialog-btn.confirm { background: #1890ff; }
.dialog-btn.confirm text { color: #fff; font-weight: 700; }
.dialog-btn.confirm-danger { background: #ff4d4f; }
.dialog-btn.confirm-danger text { color: #fff; }
</style>
