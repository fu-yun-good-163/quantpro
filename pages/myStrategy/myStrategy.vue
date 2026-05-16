<template>
  <view class="page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <text class="header-title">我的策略</text>
      <view class="filter-btn" :class="{active: isFiltering}" @click="showFilterPanel = true">
        <text class="filter-icon">🔽</text>
        <text class="filter-label" v-if="isFiltering">{{ filterLabel }}</text>
        <text class="filter-dot" v-if="isFiltering"></text>
      </view>
    </view>

    <!-- 总收益概览卡 -->
    <view class="overview-card">
      <view class="overview-top">
        <view class="overview-item">
          <text class="ov-val up">+{{ totalProfit }}</text>
          <text class="ov-label">累计收益(USDT)</text>
        </view>
        <view class="ov-divider"></view>
        <view class="overview-item">
          <text class="ov-val up">+{{ totalRate }}%</text>
          <text class="ov-label">总收益率</text>
        </view>
        <view class="ov-divider"></view>
        <view class="overview-item">
          <text class="ov-val">{{ runningCount }}</text>
          <text class="ov-label">运行中</text>
        </view>
      </view>
      <view class="overview-today">
        <text class="ov-today-label">今日盈亏</text>
        <text class="ov-today-val up">+{{ todayProfit }} USDT（+{{ todayRate }}%）</text>
      </view>
    </view>

    <!-- 状态筛选 tab -->
    <view class="filter-tabs">
      <view
        class="filter-item"
        v-for="tab in tabs"
        :key="tab.key"
        :class="{active: currentTab === tab.key}"
        @click="currentTab = tab.key"
      >
        <text>{{ tab.label }}</text>
        <view class="tab-dot" v-if="tab.key === 'running'"></view>
      </view>
    </view>

    <!-- 策略列表 -->
    <scroll-view scroll-y class="list-scroll">

      <!-- 空状态 -->
      <view class="empty-wrap" v-if="filteredList.length === 0">
        <text class="empty-icon">📭</text>
        <text class="empty-text">{{ currentTab === 'running' ? '暂无运行中的策略' : currentTab === 'stopped' ? '暂无已停止的策略' : '还没有运行任何策略' }}</text>
        <view class="empty-btn" @click="goStrategySquare">
          <text>去策略广场选一个</text>
        </view>
      </view>

      <!-- 策略卡片 -->
      <view
        class="strategy-card"
        v-for="item in filteredList"
        :key="item.id"
      >
        <!-- 卡片头部 -->
        <view class="card-head">
          <view class="card-icon-wrap">
            <text class="card-icon">{{ item.icon }}</text>
          </view>
          <view class="card-info">
            <view class="card-name-row">
              <text class="card-name">{{ item.name }}</text>
              <view class="status-badge" :class="item.status === 'running' ? 'status-running' : item.status === 'paused' ? 'status-paused' : 'status-stopped'">
                <view class="status-dot" v-if="item.status === 'running'"></view>
                <text>{{ item.status === 'running' ? '运行中' : item.status === 'paused' ? '已暂停' : '已停止' }}</text>
              </view>
            </view>
            <view class="card-meta-row">
              <text class="card-meta">{{ item.apiName }}</text>
              <text class="card-meta-dot">·</text>
              <text class="card-meta">{{ item.exchange }}</text>
              <text class="card-meta-dot">·</text>
              <text class="card-meta">{{ item.type }}</text>
            </view>
          </view>
        </view>

        <!-- 收益数据 -->
        <view class="card-stats">
          <view class="card-stat">
            <text class="stat-val" :class="item.totalReturn >= 0 ? 'up' : 'down'">
              {{ item.totalReturn >= 0 ? '+' : '' }}{{ item.totalReturn }}%
            </text>
            <text class="stat-key">累计收益</text>
          </view>
          <view class="stat-divider"></view>
          <view class="card-stat">
            <text class="stat-val" :class="item.todayReturn >= 0 ? 'up' : 'down'">
              {{ item.todayReturn >= 0 ? '+' : '' }}{{ item.todayReturn }}%
            </text>
            <text class="stat-key">今日收益</text>
          </view>
          <view class="stat-divider"></view>
          <view class="card-stat">
            <text class="stat-val">{{ item.invest }} USDT</text>
            <text class="stat-key">投入金额</text>
          </view>
          <view class="stat-divider"></view>
          <view class="card-stat">
            <text class="stat-val">{{ item.days }}天</text>
            <text class="stat-key">运行时长</text>
          </view>
        </view>

        <!-- 迷你收益曲线 -->
        <view class="mini-chart">
          <svg width="100%" height="50" viewBox="0 0 300 50" xmlns="http://www.w3.org/2000/svg">
            <defs>
              <linearGradient :id="'mg'+item.id" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stop-color="#52c41a" stop-opacity="0.25"/>
                <stop offset="100%" stop-color="#52c41a" stop-opacity="0"/>
              </linearGradient>
            </defs>
            <path :d="getMiniArea(item.curve)" :fill="'url(#mg'+item.id+')'"/>
            <polyline :points="getMiniPoints(item.curve)" fill="none" stroke="#52c41a" stroke-width="2" stroke-linejoin="round"/>
          </svg>
        </view>

        <!-- 操作按钮 -->
        <view class="card-actions">
          <view class="action-btn detail-btn" @click="goDetail(item)">
            <text>策略详情</text>
          </view>
          <!-- 运行中：可暂停 -->
          <view class="action-btn pause-btn" v-if="item.status === 'running'" @click="onControl(item, 'pause')">
            <text>⏸ 暂停</text>
          </view>
          <!-- 已暂停：可恢复 -->
          <view class="action-btn restart-btn" v-if="item.status === 'paused'" @click="onControl(item, 'resume')">
            <text>▶ 恢复</text>
          </view>
          <!-- 已停止：可重启 -->
          <view class="action-btn restart-btn" v-if="item.status === 'stopped'" @click="onControl(item, 'restart')">
            <text>↺ 重启</text>
          </view>
          <!-- 运行中/已暂停：可停止 -->
          <view class="action-btn stop-btn" v-if="item.status !== 'stopped'" @click="onStop(item)">
            <text>⏹ 停止</text>
          </view>
        </view>
      </view>

      <view style="height:40rpx;"></view>
    </scroll-view>

    <!-- 操作确认弹窗 -->
    <view class="modal-mask" v-if="showControlModal" @click="showControlModal = false">
      <view class="modal-dialog" @click.stop>
        <text class="dialog-title">{{ controlModalTitle }}</text>
        <text class="dialog-desc">{{ controlModalDesc }}</text>
        <view class="dialog-btns">
          <view class="dialog-btn cancel" @click="showControlModal = false"><text>取消</text></view>
          <view class="dialog-btn confirm" :class="pendingAction === 'stop' ? 'confirm-warn' : 'confirm'" @click="doControl">
            <text>{{ pendingAction === 'stop' ? '确认停止' : '确认' }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 筛选抽屉 -->
    <view class="drawer-mask" v-if="showFilterPanel" @click="showFilterPanel = false">
      <view class="drawer-panel" @click.stop :class="{open: showFilterPanel}">
        <view class="drawer-header">
          <text class="drawer-title">筛选策略</text>
          <view class="drawer-close" @click="showFilterPanel = false">
            <text>✕</text>
          </view>
        </view>

        <!-- 运行状态 -->
        <view class="drawer-section">
          <text class="drawer-section-label">运行状态</text>
          <view class="drawer-tags">
            <view
              class="drawer-tag"
              v-for="item in statusOptions"
              :key="item.id"
              :class="{active: filterStatus === item.id}"
              @click="filterStatus = item.id"
            >
              <text>{{ item.name }}</text>
            </view>
          </view>
        </view>

        <!-- 交易类型 -->
        <view class="drawer-section">
          <text class="drawer-section-label">交易类型</text>
          <view class="drawer-tags">
            <view
              class="drawer-tag"
              v-for="item in typeOptions"
              :key="item.id"
              :class="{active: filterType === item.id}"
              @click="filterType = item.id"
            >
              <text>{{ item.name }}</text>
            </view>
          </view>
        </view>

        <!-- 交易所 -->
        <view class="drawer-section">
          <text class="drawer-section-label">交易所</text>
          <view class="drawer-tags">
            <view
              class="drawer-tag"
              v-for="item in exchangeOptions"
              :key="item.id"
              :class="{active: filterExchange === item.id}"
              @click="filterExchange = item.id"
            >
              <text>{{ item.name }}</text>
            </view>
          </view>
        </view>

        <!-- 底部操作 -->
        <view class="drawer-footer">
          <view class="drawer-reset-btn" @click="resetFilter">
            <text>重置</text>
          </view>
          <view class="drawer-confirm-btn" @click="applyFilter">
            <text>确定</text>
          </view>
        </view>
      </view>
    </view>

  </view>
</template>

<script>
import Storage from '@/utils/storage.js'
import http from '@/utils/request.js'
import Auth from '@/utils/auth.js'

// 操作文案
const ACTION_TEXT = {
  pause:   { title: '暂停策略', desc: '暂停后策略停止自动交易，当前持仓不受影响', toast: '策略已暂停' },
  resume:  { title: '恢复策略', desc: '恢复后策略将重新开始自动交易',             toast: '策略已恢复' },
  restart: { title: '重启策略', desc: '重启后策略将重新开始自动交易',             toast: '策略已重启' },
  stop:    { title: '确认停止策略？', desc: '停止后移至已停止列表，可随时重启',    toast: '策略已停止' },
}

export default {
  name: 'MyStrategy',
  data() {
    return {
      statusBarHeight: 44,
      currentTab: 'all',
      // 统一弹窗
      showControlModal: false,
      controlTarget: null,    // 当前操作的策略项
      pendingAction: '',      // pause / resume / restart / stop
      controlModalTitle: '',
      controlModalDesc: '',
      // 筛选
      showFilterPanel: false,
      filterStatus: 'all',
      filterType: 'all',
      filterExchange: 'all',
      statusOptions: [
        { id: 'all', name: '全部' },
        { id: 'running', name: '运行中' },
        { id: 'paused', name: '已暂停' },
        { id: 'stopped', name: '已停止' }
      ],
      typeOptions: [
        { id: 'all', name: '全部' },
        { id: '现货', name: '现货' },
        { id: '合约', name: '合约' }
      ],
      exchangeOptions: [
        { id: 'all', name: '全部' },
        { id: 'OKX', name: 'OKX' },
        { id: 'Binance', name: 'Binance' },
        { id: 'Bybit', name: 'Bybit' }
      ],
      tabs: [
        { key: 'all', label: '全部' },
        { key: 'running', label: '运行中' },
        { key: 'paused', label: '已暂停' },
        { key: 'stopped', label: '已停止' }
      ],
      strategyList: [],
      // 概览数据
      totalProfit: '0',
      totalRate: '0.00',
      todayProfit: '0',
      todayRate: '0.00',
    }
  },
  computed: {
    filteredList() {
      let list = this.strategyList
      if (this.currentTab !== 'all') list = list.filter(s => s.status === this.currentTab)
      if (this.filterStatus !== 'all') list = list.filter(s => s.status === this.filterStatus)
      if (this.filterType !== 'all') list = list.filter(s => s.type === this.filterType)
      if (this.filterExchange !== 'all') list = list.filter(s => s.exchange === this.filterExchange)
      return list
    },
    runningCount() {
      return this.strategyList.filter(s => s.status === 'running').length
    },
    isFiltering() {
      return this.filterStatus !== 'all' || this.filterType !== 'all' || this.filterExchange !== 'all'
    },
    filterLabel() {
      const parts = []
      if (this.filterStatus !== 'all') parts.push(this.statusOptions.find(c => c.id === this.filterStatus)?.name || '')
      if (this.filterType !== 'all') parts.push(this.typeOptions.find(c => c.id === this.filterType)?.name || '')
      if (this.filterExchange !== 'all') parts.push(this.exchangeOptions.find(c => c.id === this.filterExchange)?.name || '')
      return parts.join(' · ')
    },
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
  },
  onShow() {
    this.loadMyStrategies()
  },
  methods: {
    // ───────────────────────────────────────
    // 加载我的策略列表（从真实后端 / fallback 本地）
    // ───────────────────────────────────────
    async loadMyStrategies() {
      const token = Auth.getToken()
      const isDevToken = token && token.startsWith('dev_token_')

      if (!Auth.isLoggedIn()) {
        // 未登录 → 从本地 storage 读取 mock 数据（兼容旧逻辑）
        this._loadLocal()
        return
      }

      if (isDevToken) {
        this._loadMock()
        return
      }

      try {
        const data = await http.get('/my-strategies/list', {}, { loading: false })
        const list = (data || []).map(item => this._adaptStrategy(item))
        // 合并本地新增的（策略广场点击跟随后写入的）
        const localNew = Storage.get('myStrategyList', []).filter(s => !list.find(x => x.id === s.id))
        this.strategyList = [...list, ...localNew]
        this._calcOverview()
      } catch (e) {
        this._loadLocal()
      }
    },

    _adaptStrategy(item) {
      return {
        id: item.followId || item.id,
        strategyId: item.strategyId || item.id,
        name: item.name || '未命名策略',
        icon: item.category === 'grid' ? '⚡' : item.category === 'arbitrage' ? '🔀' : '📊',
        status: item.status || 'running',
        apiKeyId: item.apiKeyId,
        apiName: item.apiKeyId || 'API',
        exchange: (item.supportedExchanges || [])[0] || '—',
        type: item.accountTypeSupport === 'contract' ? '合约' : '现货',
        totalReturn: parseFloat(item.currentProfitRate || item.profitRate || 0).toFixed(2),
        todayReturn: 0,
        invest: item.investAmount || item.minAmount || 0,
        days: item.followedAt ? Math.floor((Date.now() - new Date(item.followedAt).getTime()) / 86400000) : 0,
        curve: this._genCurve(),
      }
    },

    _loadLocal() {
      const savedList = Storage.get('myStrategyList', [])
      if (savedList.length > 0) {
        savedList.forEach(s => {
          if (!this.strategyList.find(x => x.id === s.id)) {
            this.strategyList.unshift(s)
          }
        })
      } else {
        this._loadMock()
      }
    },

    _loadMock() {
      this.strategyList = [
        { id: 'mock1', strategyId: 'st_mock1', name: '黄金趋势策略', icon: '📊', status: 'running',
          apiKeyId: 'ak_mock1', apiName: 'OKX主账户', exchange: 'OKX', type: '现货',
          totalReturn: 8.32, todayReturn: 0.82, invest: 500, days: 12, curve: [30,28,35,32,40,37,45,43,50,48,55,52,60] },
        { id: 'mock2', strategyId: 'st_mock2', name: '资金费趋势策略', icon: '⚡', status: 'running',
          apiKeyId: 'ak_mock2', apiName: 'Binance副账', exchange: 'Binance', type: '合约',
          totalReturn: 5.18, todayReturn: 0.21, invest: 300, days: 8, curve: [20,22,25,23,28,30,29,32,35,34,38,36,40] },
        { id: 'mock3', strategyId: 'st_mock3', name: 'BTC信号跟随', icon: '📡', status: 'stopped',
          apiKeyId: 'ak_mock1', apiName: 'OKX主账户', exchange: 'OKX', type: '合约',
          totalReturn: -1.5, todayReturn: 0, invest: 200, days: 3, curve: [30,28,26,29,27,25,28,24,26,23,25,22,24] },
      ]
      this._calcOverview()
    },

    _calcOverview() {
      const running = this.strategyList.filter(s => s.status === 'running')
      const total = this.strategyList.reduce((sum, s) => sum + (parseFloat(s.totalReturn) * parseFloat(s.invest) / 100), 0)
      const totalInvest = this.strategyList.reduce((sum, s) => sum + parseFloat(s.invest || 0), 0)
      this.totalProfit = total.toFixed(2)
      this.totalRate = totalInvest > 0 ? (total / totalInvest * 100).toFixed(2) : '0.00'
      const today = running.reduce((sum, s) => sum + (parseFloat(s.todayReturn || 0) * parseFloat(s.invest) / 100), 0)
      this.todayProfit = today.toFixed(2)
      const todayInvest = running.reduce((sum, s) => sum + parseFloat(s.invest || 0), 0)
      this.todayRate = todayInvest > 0 ? (today / todayInvest * 100).toFixed(2) : '0.00'
    },

    _genCurve() {
      return Array.from({ length: 13 }, (_, i) => 20 + Math.random() * 30 + i * 1.5)
    },

    // ───────────────────────────────────────
    // 策略控制（暂停 / 恢复 / 重启 / 停止）
    // ───────────────────────────────────────
    onControl(item, action) {
      this.controlTarget = item
      this.pendingAction = action
      const cfg = ACTION_TEXT[action]
      this.controlModalTitle = cfg.title
      this.controlModalDesc = cfg.desc
      this.showControlModal = true
    },

    onStop(item) {
      this.onControl(item, 'stop')
    },

    async doControl() {
      this.showControlModal = false
      const item = this.controlTarget
      const action = this.pendingAction
      if (!item || !action) return

      const cfg = ACTION_TEXT[action]

      // dev token / mock → 直接本地改状态
      const token = Auth.getToken()
      if (!token || token.startsWith('dev_token_') || item.id.startsWith('mock')) {
        this._applyStatusChange(item, action)
        uni.showToast({ title: cfg.toast, icon: 'success' })
        return
      }

      // 真实接口
      try {
        uni.showLoading({ title: '处理中...', mask: true })
        await http.post('/strategies/control', { followId: item.id, action }, { loading: false })
        uni.hideLoading()
        this._applyStatusChange(item, action)
        uni.showToast({ title: cfg.toast, icon: 'success' })
      } catch (e) {
        uni.hideLoading()
        // 错误信息已在 request.js 中 toast 过了
      }
    },

    _applyStatusChange(item, action) {
      const map = {
        pause:   'paused',
        resume:  'running',
        restart: 'running',
        stop:    'stopped',
      }
      item.status = map[action] || item.status
      this._calcOverview()
    },

    // ───────────────────────────────────────
    // 其他方法
    // ───────────────────────────────────────
    goStrategySquare() {
      uni.switchTab({ url: '/pages/strategy/strategy' })
    },
    resetFilter() {
      this.filterStatus = 'all'
      this.filterType = 'all'
      this.filterExchange = 'all'
    },
    applyFilter() {
      this.showFilterPanel = false
    },
    goDetail(item) {
      uni.navigateTo({ url: '/pages/strategy/detail?id=' + item.strategyId })
    },
    getMiniPoints(curve) {
      if (!curve || curve.length === 0) return ''
      const n = curve.length
      const W = 300, H = 44, pad = 4
      const minV = Math.min(...curve)
      const maxV = Math.max(...curve)
      const range = maxV - minV || 1
      return curve.map((v, i) => {
        const x = (i / (n - 1)) * W
        const y = pad + (1 - (v - minV) / range) * (H - pad * 2)
        return `${x.toFixed(1)},${y.toFixed(1)}`
      }).join(' ')
    },
    getMiniArea(curve) {
      if (!curve || curve.length === 0) return ''
      const n = curve.length
      const W = 300, H = 44, pad = 4
      const minV = Math.min(...curve)
      const maxV = Math.max(...curve)
      const range = maxV - minV || 1
      const pts = curve.map((v, i) => {
        const x = (i / (n - 1)) * W
        const y = pad + (1 - (v - minV) / range) * (H - pad * 2)
        return `${x.toFixed(1)},${y.toFixed(1)}`
      })
      return `M ${pts[0]} L ${pts.join(' L ')} L ${W},${H} L 0,${H} Z`
    }
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f7fa;
  color: #333;
  display: flex;
  flex-direction: column;
}
.status-bar { background: #fff; }

/* 顶部导航 */
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background: #fff;
  border-bottom: 1rpx solid #e8e8e8;
}
.header-title { font-size: 38rpx; font-weight: 700; color: #1890ff; }

/* 右上角筛选按钮 */
.filter-btn {
  display: flex; align-items: center; gap: 8rpx;
  padding: 14rpx 24rpx; border-radius: 30rpx;
  background: linear-gradient(135deg, #4facfe, #00f2fe);
  position: relative;
}
.filter-btn.active {
  background: linear-gradient(135deg, #1890ff, #096dd9);
}
.filter-icon { font-size: 28rpx; color: #fff; }
.filter-label { font-size: 22rpx; color: #fff; font-weight: 600; max-width: 200rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.filter-dot {
  position: absolute; top: 8rpx; right: 8rpx;
  width: 12rpx; height: 12rpx;
  background: #ff4d4f; border-radius: 50%;
}

/* 筛选抽屉 */
.drawer-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  z-index: 999;
  background: rgba(0,0,0,0.4);
  display: flex; justify-content: flex-end;
}
.drawer-panel {
  width: 600rpx; height: 100vh;
  background: #fff;
  display: flex; flex-direction: column;
  transform: translateX(100%);
  transition: transform 0.3s ease;
}
.drawer-panel.open {
  transform: translateX(0);
}
.drawer-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 60rpx 30rpx 30rpx;
}
.drawer-title { font-size: 32rpx; font-weight: 700; color: #333; }
.drawer-close {
  width: 56rpx; height: 56rpx; border-radius: 50%;
  background: #f5f5f5; display: flex; align-items: center; justify-content: center;
}
.drawer-close text { font-size: 28rpx; color: #666; }
.drawer-section { padding: 0 30rpx 30rpx; }
.drawer-section-label {
  font-size: 28rpx; font-weight: 700; color: #333;
  display: block; margin-bottom: 20rpx;
}
.drawer-tags { display: flex; flex-wrap: wrap; gap: 16rpx; }
.drawer-tag {
  padding: 14rpx 28rpx; border-radius: 30rpx;
  background: #f5f5f5; border: 1rpx solid #e8e8e8;
}
.drawer-tag text { font-size: 26rpx; color: #666; }
.drawer-tag.active { background: #e6f7ff; border-color: #1890ff; }
.drawer-tag.active text { color: #1890ff; font-weight: 600; }
.drawer-footer {
  margin-top: auto; padding: 30rpx;
  display: flex; gap: 20rpx;
  border-top: 1rpx solid #f0f0f0;
}
.drawer-reset-btn {
  flex: 1; padding: 24rpx 0; border-radius: 30rpx;
  background: #f5f5f5; text-align: center;
}
.drawer-reset-btn text { font-size: 28rpx; color: #666; font-weight: 600; }
.drawer-confirm-btn {
  flex: 1; padding: 24rpx 0; border-radius: 30rpx;
  background: linear-gradient(135deg, #1890ff, #096dd9); text-align: center;
}
.drawer-confirm-btn text { font-size: 28rpx; color: #fff; font-weight: 600; }

/* 概览卡 */
.overview-card {
  margin: 0 30rpx 24rpx;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 24rpx;
  padding: 30rpx;
}
.overview-top { display: flex; align-items: center; margin-bottom: 20rpx; }
.overview-item { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8rpx; }
.ov-divider { width: 1rpx; height: 50rpx; background: rgba(255,255,255,0.2); flex-shrink: 0; }
.ov-val { font-size: 32rpx; font-weight: 700; color: #fff; }
.ov-val.up { color: #fff; }
.ov-val.down { color: #fff; }
.ov-label { font-size: 22rpx; color: rgba(255,255,255,0.8); }
.overview-today {
  display: flex; align-items: center; gap: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid rgba(255,255,255,0.2);
}
.ov-today-label { font-size: 24rpx; color: rgba(255,255,255,0.8); }
.ov-today-val { font-size: 26rpx; font-weight: 600; color: #fff; }

/* 筛选 tab */
.filter-tabs {
  display: flex;
  margin: 0 30rpx 20rpx;
  background: #fff;
  border-radius: 16rpx;
  padding: 6rpx;
  gap: 0;
}
.filter-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 16rpx 0;
  border-radius: 12rpx;
  font-size: 26rpx;
  color: #666;
  position: relative;
}
.filter-item.active {
  background: #e6f7ff;
  color: #1890ff;
  font-weight: 600;
}
.tab-dot {
  width: 12rpx; height: 12rpx;
  background: #52c41a;
  border-radius: 50%;
}

/* 列表 */
.list-scroll { flex: 1; padding: 0 30rpx; }

/* 空状态 */
.empty-wrap {
  display: flex; flex-direction: column; align-items: center;
  padding: 120rpx 40rpx;
  gap: 20rpx;
}
.empty-icon { font-size: 80rpx; }
.empty-text { font-size: 28rpx; color: #666; }
.empty-btn {
  background: linear-gradient(135deg, #f0b429, #ff9a00);
  padding: 20rpx 60rpx;
  border-radius: 40rpx;
  margin-top: 10rpx;
}
.empty-btn text { font-size: 28rpx; color: #000; font-weight: 600; }

/* 策略卡片 */
.strategy-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  border: 1rpx solid #e8e8e8;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}

/* 卡头 */
.card-head { display: flex; align-items: flex-start; gap: 20rpx; margin-bottom: 24rpx; }
.card-icon-wrap {
  width: 80rpx; height: 80rpx;
  background: #e6f7ff;
  border-radius: 18rpx;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.card-icon { font-size: 42rpx; }
.card-info { flex: 1; }
.card-name-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10rpx; }
.card-name { font-size: 30rpx; font-weight: 700; color: #333; }
.status-badge {
  display: flex; align-items: center; gap: 8rpx;
  padding: 6rpx 16rpx; border-radius: 20rpx;
  font-size: 22rpx;
}
.status-running { background: #f6ffed; color: #52c41a; border: 1rpx solid #b7eb8f; }
.status-paused  { background: #fff7e6; color: #faad14; border: 1rpx solid #ffd591; }
.status-stopped { background: #f5f5f5; color: #999; }
.status-dot {
  width: 12rpx; height: 12rpx;
  background: #52c41a; border-radius: 50%;
}
.card-meta-row { display: flex; align-items: center; gap: 8rpx; }
.card-meta { font-size: 22rpx; color: #999; }
.card-meta-dot { font-size: 22rpx; color: #ccc; }

/* 数据行 */
.card-stats {
  display: flex;
  background: #f9f9f9;
  border-radius: 14rpx;
  padding: 20rpx 0;
  margin-bottom: 16rpx;
}
.card-stat { flex: 1; text-align: center; }
.stat-val { font-size: 28rpx; font-weight: 700; color: #333; display: block; margin-bottom: 6rpx; }
.stat-val.up { color: #52c41a; }
.stat-val.down { color: #ff4d4f; }
.stat-key { font-size: 20rpx; color: #999; display: block; }
.stat-divider { width: 1rpx; background: #e8e8e8; }

/* 迷你图 */
.mini-chart { margin: 0 -6rpx 16rpx; overflow: hidden; }

/* 操作按钮 */
.card-actions { display: flex; gap: 16rpx; }
.action-btn {
  flex: 1;
  padding: 18rpx 0;
  border-radius: 12rpx;
  text-align: center;
  font-size: 24rpx;
  font-weight: 600;
}
.action-btn text { display: block; }
.detail-btn { background: #f5f5f5; }
.detail-btn text { color: #666; }
.pause-btn { background: #fff7e6; border: 1rpx solid #ffd591; }
.pause-btn text { color: #faad14; }
.restart-btn { background: #f6ffed; border: 1rpx solid #b7eb8f; }
.restart-btn text { color: #52c41a; }
.stop-btn { background: #fff1f0; border: 1rpx solid #ffa39e; }
.stop-btn text { color: #ff4d4f; }

/* 弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.6); z-index: 999;
  display: flex; align-items: center; justify-content: center;
}
.modal-dialog {
  width: 580rpx; background: #fff; border-radius: 24rpx;
  padding: 50rpx 40rpx 40rpx;
}
.dialog-title { display: block; font-size: 32rpx; font-weight: 700; color: #333; text-align: center; margin-bottom: 16rpx; }
.dialog-desc { display: block; font-size: 26rpx; color: #666; text-align: center; margin-bottom: 40rpx; line-height: 1.6; }
.dialog-btns { display: flex; gap: 20rpx; }
.dialog-btn { flex: 1; padding: 26rpx 0; border-radius: 14rpx; text-align: center; font-size: 28rpx; font-weight: 600; }
.dialog-btn text { display: block; }
.dialog-btn.cancel { background: #f5f5f5; }
.dialog-btn.cancel text { color: #666; }
.dialog-btn.confirm { background: #1890ff; }
.dialog-btn.confirm text { color: #fff; font-weight: 700; }
.dialog-btn.confirm-warn { background: #ff4d4f; }
.dialog-btn.confirm-warn text { color: #fff; }
</style>
