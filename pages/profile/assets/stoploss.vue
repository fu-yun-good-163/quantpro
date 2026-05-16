<template>
  <view class="page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">止损记录</text>
      <view style="width:60rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-body">

      <!-- 汇总栏 -->
      <view class="stat-bar">
        <view class="stat-item">
          <text class="stat-num">{{ stats.total }}</text>
          <text class="stat-label">止损次数</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-num">-{{ stats.totalLoss }}</text>
          <text class="stat-unit">USDT</text>
          <text class="stat-label">累计亏损</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-num">{{ stats.avgRate }}%</text>
          <text class="stat-label">平均亏损率</text>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-wrap" v-if="recordList.length === 0">
        <text class="empty-icon">🛡️</text>
        <text class="empty-text">暂无止损记录</text>
        <text class="empty-hint">触发止损的策略会在此展示</text>
      </view>

      <!-- 止损策略列表 -->
      <view class="record-list">
        <view
          class="record-card"
          v-for="(item, idx) in recordList"
          :key="idx"
          @click="toggleExpand(item)"
        >
          <!-- 主行 -->
          <view class="card-head">
            <view class="card-left">
              <view class="dot dot-loss"></view>
              <view class="info-col">
                <text class="info-name">{{ item.name }}</text>
                <text class="info-sub">{{ item.exchange }} · {{ item.type }}</text>
              </view>
            </view>
            <view class="card-right">
              <view class="tag tag-loss">
                <text>已止损</text>
              </view>
              <text class="arrow">{{ item.expanded ? '∧' : '∨' }}</text>
            </view>
          </view>

          <!-- 展开详情 -->
          <view class="card-body" v-if="item.expanded">
            <view class="body-row">
              <text class="bl-label">累计收益</text>
              <text class="bl-val loss">{{ formatProfit(item.profit) }} USDT</text>
            </view>
            <view class="body-row">
              <text class="bl-label">启动时间</text>
              <text class="bl-val">{{ item.startTime }}</text>
            </view>
            <view class="body-row">
              <text class="bl-label">运行时长</text>
              <text class="bl-val">{{ item.duration }}</text>
            </view>
            <view class="body-row">
              <text class="bl-label">止损时间</text>
              <text class="bl-val">{{ item.stopTime }}</text>
            </view>
            <view class="body-row">
              <text class="bl-label">止损原因</text>
              <text class="bl-val reason">{{ item.stopReason }}</text>
            </view>
            <view class="body-row">
              <text class="bl-label">亏损率</text>
              <text class="bl-val loss">{{ item.lossRate }}%</text>
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
const MOCK_DATA = [
  {
    name: 'BNB网格策略',
    exchange: 'OKX',
    type: '网格',
    profit: -85.20,
    startTime: '2025-03-10 08:00',
    duration: '45天',
    stopTime: '2025-04-24 09:15',
    stopReason: '止损触发（余额不足）',
    lossRate: 2.8,
    expanded: false
  },
  {
    name: 'SOL趋势跟踪',
    exchange: 'Binance',
    type: '趋势',
    profit: -320.60,
    startTime: '2025-02-15 14:30',
    duration: '38天',
    stopTime: '2025-03-25 18:00',
    stopReason: '单笔亏损超阈值',
    lossRate: 5.2,
    expanded: false
  },
  {
    name: 'ETH-DCA定投',
    exchange: 'OKX',
    type: 'DCA',
    profit: -156.00,
    startTime: '2025-01-20 10:00',
    duration: '62天',
    stopTime: '2025-03-23 11:40',
    stopReason: '连续回撤超限',
    lossRate: 3.5,
    expanded: false
  },
  {
    name: 'DOGE网格策略',
    exchange: 'Binance',
    type: '网格',
    profit: -42.30,
    startTime: '2025-04-01 09:00',
    duration: '12天',
    stopTime: '2025-04-13 16:20',
    stopReason: '爆仓风险预警',
    lossRate: 8.1,
    expanded: false
  }
]

export default {
  name: 'StopLossRecords',
  data() {
    return {
      statusBarHeight: 44,
      recordList: MOCK_DATA,
      stats: {
        total: 4,
        totalLoss: '604.10',
        avgRate: 4.9
      }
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
    formatProfit(val) {
      const n = Number(val)
      return (n >= 0 ? '+' : '') + n.toFixed(2)
    }
  }
}
</script>

<style scoped>
/* ===== 页面基础 ===== */
.page { min-height: 100vh; background: #f5f7fa; }
.status-bar { background: #fff; }

/* ===== 导航栏 ===== */
.header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 30rpx; background: #fff;
  border-bottom: 1rpx solid #eee;
}
.back-btn {
  width: 64rpx; height: 64rpx;
  display: flex; align-items: center; justify-content: center;
}
.back-icon { font-size: 48rpx; color: #1890ff; line-height: 1; }
.header-title { font-size: 34rpx; font-weight: 700; color: #1a1a1a; }

/* ===== 滚动区 ===== */
.scroll-body { height: calc(100vh - 108rpx); }

/* ===== 汇总栏 ===== */
.stat-bar {
  display: flex; align-items: center;
  margin: 24rpx 30rpx;
  padding: 28rpx 0;
  border-radius: 20rpx;
  background: linear-gradient(135deg, #ff4d4f 0%, #ff6b6b 100%);
}
.stat-item {
  flex: 1; display: flex; flex-direction: column; align-items: center;
}
.stat-num {
  font-size: 36rpx; font-weight: 800; color: #fff;
  line-height: 1.2;
}
.stat-unit {
  font-size: 20rpx; color: rgba(255,255,255,0.85);
  margin-top: 2rpx;
}
.stat-label {
  font-size: 22rpx; color: rgba(255,255,255,0.75);
  margin-top: 8rpx;
}
.stat-divider {
  width: 1rpx; height: 56rpx;
  background: rgba(255,255,255,0.25);
}

/* ===== 空状态 ===== */
.empty-wrap {
  display: flex; flex-direction: column; align-items: center;
  padding: 160rpx 0;
}
.empty-icon { font-size: 96rpx; }
.empty-text { font-size: 28rpx; color: #999; margin-top: 20rpx; }
.empty-hint { font-size: 24rpx; color: #bbb; margin-top: 10rpx; }

/* ===== 记录列表 ===== */
.record-list { padding: 0 30rpx; }

/* ===== 卡片 ===== */
.record-card {
  background: #fff; border-radius: 20rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.05);
}

/* --- 卡头 --- */
.card-head {
  display: flex; align-items: center; justify-content: space-between;
  padding: 28rpx 28rpx;
}
.card-left { display: flex; align-items: center; gap: 18rpx; flex: 1; min-width: 0; }
.dot {
  width: 18rpx; height: 18rpx; border-radius: 50%;
  flex-shrink: 0;
}
.dot-loss { background: #ff4d4f; }
.info-col { display: flex; flex-direction: column; gap: 8rpx; }
.info-name {
  font-size: 30rpx; font-weight: 700; color: #1a1a1a;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.info-sub { font-size: 24rpx; color: #999; }

.card-right { display: flex; align-items: center; gap: 16rpx; flex-shrink: 0; }
.tag {
  padding: 8rpx 20rpx; border-radius: 8rpx;
}
.tag-loss { background: #fff0f0; }
.tag-loss text { font-size: 22rpx; font-weight: 700; color: #ff4d4f; }
.arrow { font-size: 24rpx; color: #ccc; }

/* --- 卡体（展开详情）--- */
.card-body {
  padding: 0 28rpx 28rpx;
  background: #fafbfc;
  border-top: 1rpx solid #f0f0f0;
}
.body-row {
  display: flex; justify-content: space-between; align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}
.body-row:last-child { border-bottom: none; }
.bl-label { font-size: 26rpx; color: #888; flex-shrink: 0; }
.bl-val {
  font-size: 26rpx; color: #333; font-weight: 600;
  text-align: right; margin-left: 24rpx;
}
.bl-val.loss { color: #ff4d4f; }
.bl-val.reason { color: #ff4d4f; font-weight: 500; max-width: 380rpx; text-align: right; word-break: break-all; }

/* ===== 底部留白 ===== */
.bottom-space { height: 60rpx; }
</style>
