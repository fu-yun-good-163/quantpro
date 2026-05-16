<template>
  <view class="page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">交易记录</text>
      <view style="width:60rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-body">

      <!-- 汇总栏 -->
      <view class="stat-bar">
        <view class="stat-item">
          <text class="stat-val">{{ stats.total }}</text>
          <text class="stat-label">总策略数</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-val up">{{ stats.running }}</text>
          <text class="stat-label">运行中</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-val warn">{{ stats.paused }}</text>
          <text class="stat-label">已暂停</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-val down">{{ stats.stopped }}</text>
          <text class="stat-label">已停止</text>
        </view>
      </view>

      <!-- 筛选 Tab -->
      <view class="filter-tabs">
        <view
          v-for="tab in filterTabs"
          :key="tab.key"
          class="tab-item"
          :class="{ active: activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          <text>{{ tab.label }}</text>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-wrap" v-if="filteredList.length === 0">
        <text class="empty-icon">📊</text>
        <text class="empty-text">暂无运行记录</text>
      </view>

      <!-- 策略运行记录列表 -->
      <view
        class="record-card"
        v-for="(item, idx) in filteredList"
        :key="idx"
        @click="toggleExpand(item)"
      >
        <!-- 主行 -->
        <view class="record-main">
          <view class="record-left">
            <view class="status-dot" :class="'dot-' + item.status"></view>
            <view class="record-info">
              <text class="record-name">{{ item.name }}</text>
              <text class="record-meta">{{ item.exchange }} · {{ item.type }}</text>
            </view>
          </view>
          <view class="record-right">
            <view class="status-badge" :class="'badge-' + item.status">
              <text>{{ statusLabel(item.status) }}</text>
            </view>
            <text class="expand-icon">{{ item.expanded ? '∧' : '∨' }}</text>
          </view>
        </view>

        <!-- 展开详情 -->
        <view class="record-detail" v-if="item.expanded">
          <view class="detail-row">
            <text class="detail-label">累计收益</text>
            <text class="detail-val" :class="item.profit >= 0 ? 'up' : 'down'">
              {{ item.profit >= 0 ? '+' : '' }}{{ item.profit }} USDT
            </text>
          </view>
          <view class="detail-row">
            <text class="detail-label">启动时间</text>
            <text class="detail-val">{{ item.startTime }}</text>
          </view>
          <view class="detail-row">
            <text class="detail-label">运行时长</text>
            <text class="detail-val">{{ item.duration }}</text>
          </view>
          <view class="detail-row" v-if="item.pauseTime">
            <text class="detail-label">最近暂停</text>
            <text class="detail-val">{{ item.pauseTime }}</text>
          </view>
          <view class="detail-row" v-if="item.stopTime">
            <text class="detail-label">停止时间</text>
            <text class="detail-val">{{ item.stopTime }}</text>
          </view>
          <view class="detail-row">
            <text class="detail-label">停止原因</text>
            <text class="detail-val note">{{ item.stopReason || '—' }}</text>
          </view>
        </view>
      </view>

      <view style="height:60rpx;"></view>
    </scroll-view>
  </view>
</template>

<script>
const MOCK_DATA = [
  {
    name: 'BTC网格策略',
    exchange: 'Binance',
    type: '网格',
    status: 'running',
    profit: 1280.50,
    startTime: '2025-05-01 09:30',
    duration: '8天2小时',
    pauseTime: '',
    stopTime: '',
    stopReason: '',
    expanded: false
  },
  {
    name: 'ETH趋势跟踪',
    exchange: 'OKX',
    type: '趋势',
    status: 'paused',
    profit: 420.00,
    startTime: '2025-04-20 14:00',
    duration: '19天',
    pauseTime: '2025-05-09 11:20',
    stopTime: '',
    stopReason: '手动暂停',
    expanded: false
  },
  {
    name: 'SOL-DCA定投',
    exchange: 'Binance',
    type: 'DCA',
    status: 'running',
    profit: 315.80,
    startTime: '2025-05-05 10:00',
    duration: '4天3小时',
    pauseTime: '',
    stopTime: '',
    stopReason: '',
    expanded: false
  },
  {
    name: 'BNB网格策略',
    exchange: 'OKX',
    type: '网格',
    status: 'stopped',
    profit: -85.20,
    startTime: '2025-03-10 08:00',
    duration: '45天',
    pauseTime: '2025-04-20 16:30',
    stopTime: '2025-04-24 09:15',
    stopReason: '止损触发（余额不足）',
    expanded: false
  },
  {
    name: 'BTC趋势跟踪',
    exchange: 'Binance',
    type: '趋势',
    status: 'stopped',
    profit: 2100.00,
    startTime: '2025-01-15 10:00',
    duration: '60天',
    pauseTime: '',
    stopTime: '2025-03-16 10:00',
    stopReason: '达到目标价止盈',
    expanded: false
  },
  {
    name: 'ETH网格策略',
    exchange: 'OKX',
    type: '网格',
    status: 'paused',
    profit: 680.30,
    startTime: '2025-04-01 09:00',
    duration: '38天',
    pauseTime: '2025-05-08 17:45',
    stopTime: '',
    stopReason: '手动暂停',
    expanded: false
  }
]

export default {
  name: 'TradeRecords',
  data() {
    return {
      statusBarHeight: 44,
      activeTab: 'all',
      filterTabs: [
        { key: 'all', label: '全部' },
        { key: 'running', label: '运行中' },
        { key: 'paused', label: '已暂停' },
        { key: 'stopped', label: '已停止' }
      ],
      rawList: MOCK_DATA,
      stats: {
        total: 6,
        running: 2,
        paused: 2,
        stopped: 2
      }
    }
  },
  computed: {
    filteredList() {
      if (this.activeTab === 'all') return this.rawList
      return this.rawList.filter(item => item.status === this.activeTab)
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
  },
  methods: {
    goBack() { uni.navigateBack() },
    toggleExpand(item) {
      item.expanded = !item.expanded
    },
    statusLabel(status) {
      return { running: '运行中', paused: '已暂停', stopped: '已停止' }[status] || status
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; color: #333; }
.status-bar { background: #ffffff; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 30rpx; background: #ffffff; border-bottom: 1rpx solid #e8e8e8;
}
.back-btn { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.back-icon { font-size: 52rpx; color: #1890ff; line-height: 1; }
.header-title { font-size: 34rpx; font-weight: 700; color: #333; }

.scroll-body { height: calc(100vh - 120rpx); }

/* 汇总栏 */
.stat-bar {
  display: flex; align-items: center;
  margin: 20rpx 30rpx;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 20rpx; padding: 24rpx 0;
}
.stat-item { flex: 1; display: flex; flex-direction: column; align-items: center; }
.stat-divider { width: 1rpx; height: 50rpx; background: rgba(255,255,255,0.3); }
.stat-val { font-size: 32rpx; font-weight: 700; color: #fff; }
.stat-val.up { color: #fff; }
.stat-val.warn { color: #fff; }
.stat-val.down { color: #fff; }
.stat-label { font-size: 22rpx; color: rgba(255,255,255,0.8); margin-top: 6rpx; }

/* 筛选 Tab */
.filter-tabs {
  display: flex; gap: 16rpx;
  padding: 0 30rpx 16rpx;
}
.tab-item {
  padding: 10rpx 28rpx; border-radius: 24rpx;
  background: #fff; border: 1rpx solid #e8e8e8;
}
.tab-item text { font-size: 24rpx; color: #666; }
.tab-item.active { background: #1890ff; border-color: #1890ff; }
.tab-item.active text { color: #fff; font-weight: 600; }

/* 空状态 */
.empty-wrap { display: flex; flex-direction: column; align-items: center; padding: 120rpx 0; }
.empty-icon { font-size: 80rpx; margin-bottom: 20rpx; }
.empty-text { font-size: 28rpx; color: #999; }

/* 记录卡片 */
.record-card {
  margin: 0 30rpx 16rpx;
  background: #ffffff; border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.record-main {
  display: flex; align-items: center; justify-content: space-between;
  padding: 24rpx 24rpx;
}
.record-left { display: flex; align-items: center; gap: 16rpx; flex: 1; min-width: 0; }
.status-dot { width: 16rpx; height: 16rpx; border-radius: 50%; flex-shrink: 0; }
.dot-running { background: #52c41a; }
.dot-paused { background: #faad14; }
.dot-stopped { background: #ff4d4f; }
.record-info { display: flex; flex-direction: column; gap: 6rpx; }
.record-name { font-size: 28rpx; font-weight: 600; color: #333; }
.record-meta { font-size: 22rpx; color: #999; }
.record-right { display: flex; align-items: center; gap: 12rpx; flex-shrink: 0; }
.status-badge { padding: 6rpx 16rpx; border-radius: 8rpx; }
.badge-running { background: #f6ffed; }
.badge-running text { color: #52c41a; font-size: 22rpx; font-weight: 600; }
.badge-paused { background: #fff7e6; }
.badge-paused text { color: #faad14; font-size: 22rpx; font-weight: 600; }
.badge-stopped { background: #fff1f0; }
.badge-stopped text { color: #ff4d4f; font-size: 22rpx; font-weight: 600; }
.expand-icon { font-size: 22rpx; color: #ccc; }

/* 展开详情 */
.record-detail {
  border-top: 1rpx solid #f0f0f0;
  padding: 20rpx 24rpx;
  background: #fafafa;
}
.detail-row {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10rpx 0;
}
.detail-label { font-size: 24rpx; color: #999; }
.detail-val { font-size: 24rpx; color: #333; font-weight: 500; }
.detail-val.up { color: #52c41a; }
.detail-val.down { color: #ff4d4f; }
.detail-val.note { color: #faad14; }
</style>
