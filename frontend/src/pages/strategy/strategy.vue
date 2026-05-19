<template>
  <view class="strategy-container">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px', background: '#fff'}"></view>

    <!-- 顶部标题栏 -->
    <view class="header">
      <text class="header-title">策略广场</text>
      <view class="filter-btn" :class="{active: isFiltering}" @click="showFilterPanel = true">
        <text class="filter-icon">🔽</text>
        <text class="filter-label" v-if="isFiltering">{{ filterLabel }}</text>
        <text class="filter-dot" v-if="isFiltering"></text>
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

        <!-- 策略类型 -->
        <view class="drawer-section">
          <text class="drawer-section-label">策略类型</text>
          <view class="drawer-tags">
            <view
              class="drawer-tag"
              v-for="cat in tradeTypeCategories"
              :key="cat.id"
              :class="{active: currentTradeType === cat.id}"
              @click="currentTradeType = cat.id"
            >
              <text>{{ cat.name }}</text>
            </view>
          </view>
        </view>

        <!-- 策略风格 -->
        <view class="drawer-section">
          <text class="drawer-section-label">策略风格</text>
          <view class="drawer-tags">
            <view
              class="drawer-tag"
              v-for="cat in styleCategories"
              :key="cat.id"
              :class="{active: currentStyle === cat.id}"
              @click="currentStyle = cat.id"
            >
              <text>{{ cat.name }}</text>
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

    <!-- 资产面板 -->
    <view class="asset-panel">
      <view class="asset-item">
        <text class="asset-label">总资产(USDT)</text>
        <text class="asset-value">0.00</text>
      </view>
      <view class="asset-divider"></view>
      <view class="asset-item">
        <text class="asset-label">今日收益</text>
        <text class="asset-value profit">+0.00%</text>
      </view>
      <view class="asset-divider"></view>
      <view class="asset-item">
        <text class="asset-label">运行策略</text>
        <text class="asset-value">{{ runningCount }}</text>
      </view>
    </view>

    <scroll-view scroll-y class="scroll-content" @scrolltolower="loadMore" :lower-threshold="100">

      <!-- 策略列表 -->
      <view class="strategy-list">
        <view class="strategy-card" v-for="s in filteredStrategies" :key="s.id" @click="onStrategyClick(s)">
          <view class="card-header">
            <view class="card-info">
              <view class="card-icon">
                <text>{{s.icon}}</text>
              </view>
              <view>
                <text class="card-name">{{s.name}}</text>
                <view class="card-tags">
                  <view class="tag" v-for="t in s.tags.slice(0, 2)" :key="t">
                    <text>{{t}}</text>
                  </view>
                  <!-- 现货/合约标签 -->
                  <view class="type-tag" :class="s.tradeType === 'futures' ? 'futures-tag' : 'spot-tag'">
                    <text>{{ s.tradeType === 'futures' ? '合约' : '现货' }}</text>
                  </view>
                </view>
              </view>
            </view>
            <view class="card-profit">
              <text class="profit-value" :class="getReturnClass(s.weeklyReturn)">
                {{ s.weeklyReturn != null ? (Number(s.weeklyReturn) > 0 ? '+' : '') + s.weeklyReturn + '%' : '--' }}
              </text>
              <text class="profit-label">近7日收益</text>
            </view>
          </view>
          <view class="card-stats">
            <view class="stat-item">
              <text class="stat-label">最小投入</text>
              <text class="stat-value">{{ s.minInvest }} USDT</text>
            </view>
            <view class="stat-item">
              <text class="stat-label">运行次数</text>
              <text class="stat-value">{{ s.runCount != null ? s.runCount : '--' }}</text>
            </view>
            <view class="stat-item">
              <text class="stat-label">胜率</text>
              <text class="stat-value" :class="s.winRate != null ? 'success' : ''">
                {{ s.winRate != null ? s.winRate + '%' : '--' }}
              </text>
            </view>
            <!-- 合约策略额外显示杠杆 -->
            <view class="stat-item" v-if="s.tradeType === 'futures' && s.leverage">
              <text class="stat-label">杠杆</text>
              <text class="stat-value">{{ s.leverage }}x</text>
            </view>
          </view>
          <view class="card-footer">
            <!-- 交易所展示，取第一个 -->
            <view class="exchange-badge" v-for="ex in s.exchanges.slice(0, 2)" :key="ex">
              {{ ex }}
            </view>
            <view class="run-btn" @click.stop="onRunClick(s)">
              <text>{{ isRunning(s.id) ? '运行中 ✓' : '立即运行' }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 加载更多状态 -->
      <view class="load-more" v-if="filteredStrategies.length > 0">
        <text v-if="loadingMore" class="load-more-text">加载中...</text>
        <text v-else-if="hasMore" class="load-more-text">上拉加载更多</text>
        <text v-else class="load-more-text">没有更多了</text>
      </view>

      <!-- 空状态 -->
      <view class="empty-wrap" v-if="!loading && filteredStrategies.length === 0">
        <text class="empty-icon">📭</text>
        <text class="empty-text">{{ isFiltering ? '没有符合条件的策略' : '暂无策略' }}</text>
      </view>

      <view style="height: 30rpx;"></view>
    </scroll-view>

    <!-- 底部提示栏 -->
    <view class="add-api-bar">
      <text class="add-api-icon">🔑</text>
      <text class="add-api-text">请先添加交易所API，才能运行策略</text>
      <view class="add-api-btn" @click="goToAddApi">
        <text>去添加</text>
      </view>
    </view>
  </view>
</template>

<script>
import Storage from '@/utils/storage.js'
import api from '@/utils/api.js'

// ── 将后端真实数据适配为前端 UI 所需格式 ──────────────────
// 约定：tradeType = 'futures'(合约) / 'spot'(现货)
//       交易所由 params.exchange[0] 决定，目前只对接 Binance / OKX / Bybit / Gate.io
const MARKET_TYPE_MAP = {
  '趋势': 'trend', '网格': 'grid', '信号': 'signal',
  '套利': 'combo', '综合': 'combo', '合约': 'futures',
}
const CATEGORY_ICONS = {
  trend: '📊', grid: '⚡', signal: '📡', combo: '🌏', futures: '🔷', spot: '📈'
}

function adaptStrategy(raw) {
  // params 可能在详情接口有，列表接口放根层，做兼容兜底
  const params = raw.params || raw
  const perf   = raw.performance || {}

  const marketTypeRaw = params.marketType || ''
  const category      = MARKET_TYPE_MAP[marketTypeRaw] || 'trend'
  const tradeType     = params.tradeType === 'futures' ? 'futures' : 'spot'

  // tags：后端返回字符串 "趋势，严格止损，大盈亏比"，转成数组，取前3个
  const tagsRaw = params.tags || raw.tags || ''
  const tags = typeof tagsRaw === 'string'
    ? tagsRaw.split(/[,，]/).map(t => t.trim()).filter(Boolean).slice(0, 3)
    : (Array.isArray(tagsRaw) ? tagsRaw.slice(0, 3) : [])

  // 收益率格式化：负数显示红色，正数绿色
  const weeklyReturn = perf.weeklyReturn != null ? Number(perf.weeklyReturn).toFixed(2) : null
  const winRate     = perf.winRate       != null ? Number(perf.winRate).toFixed(2)       : null

  return {
    id:         raw.id,
    name:       raw.name,
    description: raw.description || '',
    developer:   raw.developer   || 'QuantPro 策略团队',
    icon:       CATEGORY_ICONS[category] || '📊',
    tags,
    tradeType,
    category,
    // 绩效数据
    weeklyReturn: weeklyReturn,
    monthlyReturn: perf.monthlyReturn != null ? Number(perf.monthlyReturn).toFixed(2) : null,
    winRate,
    runCount:    perf.runCount    ?? null,
    sharpeRatio: perf.sharpeRatio ?? null,
    maxDrawdown: perf.maxDrawdown != null ? Number(perf.maxDrawdown).toFixed(2) : null,
    // 策略参数
    minInvest:   params.minInvestment  ?? 100,
    maxPosition: params.maxPosition   ?? 30,
    stopLoss:    params.defaultStopLoss ?? null,
    cycle:       params.cycle         ?? null,
    leverage:    params.leverage      ?? null,
    // 交易所：约定列表展示第一个，支持多交易所
    exchanges:   params.exchange      ?? [],
    _raw:        raw,
  }
}

export default {
  name: 'StrategySquare',
  data() {
    return {
      statusBarHeight: 44,
      currentTradeType: 'all',
      currentStyle: 'all',
      showFilterPanel: false,
      loading: false,
      loadingMore: false,
      hasMore: true,
      page: 1,
      pageSize: 10,
      total: 0,
      runningStrategyIds: [],
      tradeTypeCategories: [
        { id: 'all', name: '全部' },
        { id: 'spot', name: '现货' },
        { id: 'futures', name: '合约' }
      ],
      styleCategories: [
        { id: 'all', name: '全部' },
        { id: 'trend', name: '趋势策略' },
        { id: 'grid', name: '网格策略' },
        { id: 'signal', name: '信号策略' },
        { id: 'combo', name: '综合策略' }
      ],
      strategies: []
    }
  },
  computed: {
    filteredStrategies() {
      let list = this.strategies
      if (this.currentTradeType !== 'all') {
        list = list.filter(s => s.tradeType === this.currentTradeType)
      }
      if (this.currentStyle !== 'all') {
        list = list.filter(s => s.category === this.currentStyle)
      }
      return list
    },
    runningCount() {
      return this.runningStrategyIds.length
    },
    isFiltering() {
      return this.currentTradeType !== 'all' || this.currentStyle !== 'all'
    },
    filterLabel() {
      const parts = []
      if (this.currentTradeType !== 'all') {
        const t = this.tradeTypeCategories.find(c => c.id === this.currentTradeType)
        parts.push(t ? t.name : '')
      }
      if (this.currentStyle !== 'all') {
        const s = this.styleCategories.find(c => c.id === this.currentStyle)
        parts.push(s ? s.name : '')
      }
      return parts.join(' · ')
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    this.loadStrategies(true)
  },
  onShow() {
    this.runningStrategyIds = Storage.get('runningStrategyIds', [])
  },
  methods: {
    // ── 加载策略列表 ───────────────────────────────────────
    async loadStrategies(reset = false) {
      if (reset) {
        this.page = 1
        this.hasMore = true
        this.strategies = []
      }
      if (!this.hasMore) return

      this.loading = true
      try {
        const res = await api.strategies.publicList({
          page: this.page,
          pageSize: this.pageSize
        })
        const data = res || {}
        const rawList = Array.isArray(data.list) ? data.list : []
        const adaptedList = rawList.map(adaptStrategy)

        if (reset) {
          this.strategies = adaptedList
        } else {
          this.strategies = [...this.strategies, ...adaptedList]
        }

        this.total = data.total || 0
        this.hasMore = this.strategies.length < this.total
        this.page += 1
      } catch (e) {
        console.error('策略列表加载失败', e)
        uni.showToast({ title: '加载策略失败，请刷新重试', icon: 'none' })
      } finally {
        this.loading = false
        this.loadingMore = false
      }
    },

    // ── 加载更多 ───────────────────────────────────────
    loadMore() {
      if (this.loading || this.loadingMore || !this.hasMore) return
      this.loadingMore = true
      this.loadStrategies(false)
    },

    // ── 刷新列表（筛选条件变化时） ───────────────────────────────────────
    refreshList() {
      this.loadStrategies(true)
    },

    selectCategory(id) {
      this.currentTradeType = id
      this.currentStyle = 'all'
      this.showFilterPanel = false
    },
    resetFilter() {
      this.currentTradeType = 'all'
      this.currentStyle = 'all'
    },
    applyFilter() {
      this.showFilterPanel = false
      this.refreshList()
    },
    onStrategyClick(s) {
      uni.navigateTo({ url: '/pages/strategy/detail?id=' + s.id })
    },
    getReturnClass(val) {
      if (val == null) return ''
      return Number(val) >= 0 ? 'profit-up' : 'profit-down'
    },
    onRunClick(s) {
      uni.navigateTo({ url: '/pages/strategy/detail?id=' + s.id })
    },
    isRunning(id) {
      return this.runningStrategyIds.includes(id)
    },
    goToAddApi() {
      uni.navigateTo({ url: '/pages/profile/strategy/api-manage' })
    }
  }
}
</script>

<style scoped>
.strategy-container { min-height: 100vh; background: #f5f7fa; display: flex; flex-direction: column; }
.header { background: #fff; padding: 20rpx 30rpx; display: flex; align-items: center; justify-content: space-between; border-bottom: 1rpx solid #e8e8e8; }
.header-title { font-size: 36rpx; font-weight: 700; color: #1890ff; }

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

.drawer-section {
  padding: 0 30rpx 30rpx;
}
.drawer-section-label {
  font-size: 28rpx; font-weight: 700; color: #333;
  display: block; margin-bottom: 20rpx;
}
.drawer-tags {
  display: flex; flex-wrap: wrap; gap: 16rpx;
}
.drawer-tag {
  padding: 14rpx 28rpx; border-radius: 30rpx;
  background: #f5f5f5; border: 1rpx solid #e8e8e8;
}
.drawer-tag text { font-size: 26rpx; color: #666; }
.drawer-tag.active {
  background: #e6f7ff; border-color: #1890ff;
}
.drawer-tag.active text { color: #1890ff; font-weight: 600; }

.drawer-footer {
  margin-top: auto;
  padding: 30rpx;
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

.asset-panel { background: linear-gradient(135deg, #1890ff, #40a9ff); margin: 20rpx; border-radius: 20rpx; padding: 30rpx; display: flex; align-items: center; }
.asset-item { flex: 1; text-align: center; }
.asset-label { font-size: 22rpx; color: rgba(255,255,255,0.8); display: block; margin-bottom: 10rpx; }
.asset-value { font-size: 34rpx; font-weight: 700; color: #fff; display: block; }
.asset-value.profit { color: #fff; }
.asset-divider { width: 1rpx; height: 60rpx; background: rgba(255,255,255,0.2); }

.scroll-content { flex: 1; }
.strategy-list { padding: 10rpx 20rpx; }
.strategy-card { background: #fff; border-radius: 20rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.card-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 20rpx; }
.card-info { display: flex; align-items: center; gap: 20rpx; }
.card-icon { width: 80rpx; height: 80rpx; background: #e6f7ff; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; font-size: 40rpx; }
.card-name { font-size: 30rpx; font-weight: 700; color: #333; display: block; margin-bottom: 10rpx; }
.card-tags { display: flex; gap: 10rpx; flex-wrap: wrap; }
.tag { padding: 4rpx 14rpx; background: #f0f0f0; border-radius: 8rpx; }
.tag text { font-size: 20rpx; color: #999; }

/* 现货/合约类型标签 */
.type-tag { padding: 4rpx 14rpx; border-radius: 8rpx; }
.type-tag text { font-size: 20rpx; font-weight: 600; }
.spot-tag { background: #e6f7ff; border: 1rpx solid #91d5ff; }
.spot-tag text { color: #1890ff; }
.futures-tag { background: #fff7e6; border: 1rpx solid #ffd591; }
.futures-tag text { color: #fa8c16; }

.card-profit { text-align: right; }
.profit-value { font-size: 36rpx; font-weight: 700; color: #999; display: block; }
.profit-up   { color: #ee4444 !important; }
.profit-down { color: #52c41a !important; }
.profit-label { font-size: 22rpx; color: #999; display: block; }
.card-stats { display: flex; background: #f9f9f9; border-radius: 12rpx; padding: 20rpx 0; margin-bottom: 20rpx; }
.stat-item { flex: 1; text-align: center; }
.stat-label { font-size: 22rpx; color: #999; display: block; margin-bottom: 8rpx; }
.stat-value { font-size: 28rpx; font-weight: 600; color: #333; display: block; }
.stat-value.success { color: #52c41a; }
.card-footer { display: flex; justify-content: space-between; align-items: center; }
.exchange-badge { padding: 8rpx 20rpx; background: #e6f7ff; border-radius: 8rpx; font-size: 22rpx; color: #1890ff; }
.run-btn { background: #1890ff; padding: 16rpx 40rpx; border-radius: 30rpx; }
.run-btn text { color: #fff; font-size: 26rpx; font-weight: 600; }

.add-api-bar {
  position: fixed; bottom: 100rpx; left: 0; right: 0;
  background: #fff7e6; padding: 20rpx 30rpx;
  display: flex; align-items: center;
  border-top: 1rpx solid #ffd591;
}
.add-api-icon { font-size: 32rpx; margin-right: 16rpx; }
.add-api-text { flex: 1; font-size: 26rpx; color: #666; }
.add-api-btn { background: #faad14; padding: 12rpx 30rpx; border-radius: 20rpx; }
.add-api-btn text { font-size: 24rpx; color: #fff; font-weight: 600; }

/* 加载更多 */
.load-more {
  padding: 30rpx 0;
  text-align: center;
}
.load-more-text {
  font-size: 24rpx;
  color: #999;
}

/* 空状态 */
.empty-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
}
.empty-icon {
  font-size: 120rpx;
  margin-bottom: 30rpx;
}
.empty-text {
  font-size: 28rpx;
  color: #999;
}
</style>
