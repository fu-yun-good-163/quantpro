<template>
  <view class="page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">月度收益历史</text>
      <view style="width: 60rpx;"></view>
    </view>

    <!-- 汇总栏 -->
    <view class="stat-bar">
      <view class="stat-item">
        <text class="stat-val up">+{{ filteredProfit }}</text>
        <text class="stat-label">总收益(USDT)</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-val up">{{ filteredAvgMonthly }}</text>
        <text class="stat-label">月均收益</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-val up">{{ filteredProfitMonths }}/{{ filteredData.length }}</text>
        <text class="stat-label">盈利月份</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <view class="filter-trigger" :class="{active: showFilter}" @click="showFilter = !showFilter">
          <text class="ft-icon">🔽</text>
          <text class="ft-text">筛选</text>
        </view>
      </view>
    </view>

    <!-- 筛选下拉面板 -->
    <view class="filter-panel" :class="{open: showFilter}">
      <view class="fp-overlay" @click="showFilter = false"></view>
      <view class="fp-body">
        <!-- 日期筛选 -->
        <view class="fp-section">
          <text class="fp-label">时间范围</text>
          <view class="fp-date-row">
            <picker mode="date" :value="startDate" @change="onStartDateChange" fields="month">
              <view class="fp-date-btn">
                <text>{{ startDateLabel }}起</text>
                <text class="fp-date-arrow">▾</text>
              </view>
            </picker>
            <text class="fp-date-sep">至</text>
            <picker mode="date" :value="endDate" @change="onEndDateChange" fields="month">
              <view class="fp-date-btn">
                <text>{{ endDateLabel }}止</text>
                <text class="fp-date-arrow">▾</text>
              </view>
            </picker>
          </view>
        </view>
        <!-- 底部 -->
        <view class="fp-footer">
          <view class="fp-reset" @click="resetFilter">
            <text>重置</text>
          </view>
          <view class="fp-confirm" @click="showFilter = false">
            <text>确定</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 月度列表 -->
    <scroll-view scroll-y class="list-scroll">
      <view class="record-card" v-for="(m, i) in filteredData" :key="i">
        <view class="rc-left">
          <view class="month-badge" :class="m.profit >= 0 ? 'badge-up' : 'badge-down'">
            <text class="month-text">{{ m.label }}</text>
          </view>
          <view class="rc-info">
            <text class="rc-amount" :class="m.profit >= 0 ? 'up' : 'down'">
              {{ m.profit >= 0 ? '+' : '' }}{{ m.profit }} USDT
            </text>
            <text class="rc-rate" :class="m.rate >= 0 ? 'up' : 'down'">
              收益率 {{ m.rate >= 0 ? '+' : '' }}{{ m.rate }}%
            </text>
          </view>
        </view>
        <view class="rc-right">
          <view class="mini-bar-wrap">
            <view class="mini-bar-track">
              <view
                class="mini-bar-fill"
                :class="m.profit >= 0 ? 'bar-up' : 'bar-down'"
                :style="{width: Math.abs(m.profit) / filteredMaxAbs * 100 + '%'}"
              ></view>
            </view>
          </view>
          <text class="rc-period">{{ m.dateRange }}</text>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-wrap" v-if="filteredData.length === 0">
        <text class="empty-icon">📊</text>
        <text class="empty-text">暂无该时段收益数据</text>
      </view>

      <view style="height: 40rpx;"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  name: 'MonthlyHistory',
  data() {
    return {
      statusBarHeight: 44,
      showFilter: false,
      startDate: '2024-01',
      endDate: '2026-12',
      monthlyData: [
        { label: '4月', profit: 560.80, rate: 2.0, dateRange: '04.01 - 04.30', year: '2026', sortKey: '2026-04' },
        { label: '3月', profit: 1240.00, rate: 4.5, dateRange: '03.01 - 03.31', year: '2026', sortKey: '2026-03' },
        { label: '2月', profit: 880.50, rate: 3.2, dateRange: '02.01 - 02.28', year: '2026', sortKey: '2026-02' },
        { label: '1月', profit: 480.20, rate: 1.7, dateRange: '01.01 - 01.31', year: '2026', sortKey: '2026-01' },
        { label: '12月', profit: 650.30, rate: 2.4, dateRange: '12.01 - 12.31', year: '2025', sortKey: '2025-12' },
        { label: '11月', profit: 720.00, rate: 2.6, dateRange: '11.01 - 11.30', year: '2025', sortKey: '2025-11' },
        { label: '10月', profit: 530.40, rate: 1.9, dateRange: '10.01 - 10.31', year: '2025', sortKey: '2025-10' },
        { label: '9月', profit: -120.60, rate: -0.4, dateRange: '09.01 - 09.30', year: '2025', sortKey: '2025-09' },
        { label: '8月', profit: 410.20, rate: 1.5, dateRange: '08.01 - 08.31', year: '2025', sortKey: '2025-08' },
        { label: '7月', profit: 280.00, rate: 1.0, dateRange: '07.01 - 07.31', year: '2025', sortKey: '2025-07' },
        { label: '6月', profit: 350.50, rate: 1.3, dateRange: '06.01 - 06.30', year: '2025', sortKey: '2025-06' },
        { label: '5月', profit: 520.80, rate: 1.9, dateRange: '05.01 - 05.31', year: '2025', sortKey: '2025-05' },
        { label: '12月', profit: 380.00, rate: 1.4, dateRange: '12.01 - 12.31', year: '2024', sortKey: '2024-12' },
        { label: '11月', profit: -45.30, rate: -0.2, dateRange: '11.01 - 11.30', year: '2024', sortKey: '2024-11' },
        { label: '10月', profit: 290.60, rate: 1.1, dateRange: '10.01 - 10.31', year: '2024', sortKey: '2024-10' },
        { label: '9月', profit: 210.40, rate: 0.8, dateRange: '09.01 - 09.30', year: '2024', sortKey: '2024-09' },
        { label: '8月', profit: 160.20, rate: 0.6, dateRange: '08.01 - 08.31', year: '2024', sortKey: '2024-08' },
        { label: '7月', profit: 180.00, rate: 0.7, dateRange: '07.01 - 07.31', year: '2024', sortKey: '2024-07' }
      ]
    }
  },
  computed: {
    startDateLabel() {
      return this.startDate ? this.startDate.substring(0, 7) : ''
    },
    endDateLabel() {
      return this.endDate ? this.endDate.substring(0, 7) : ''
    },
    filteredData() {
      let list = this.monthlyData
      if (this.startDate) {
        const s = this.startDate.substring(0, 7)
        list = list.filter(m => m.sortKey >= s)
      }
      if (this.endDate) {
        const e = this.endDate.substring(0, 7)
        list = list.filter(m => m.sortKey <= e)
      }
      return list
    },
    filteredMaxAbs() {
      return Math.max(...this.filteredData.map(m => Math.abs(m.profit)), 1)
    },
    filteredProfit() {
      return this.filteredData.reduce((s, m) => s + m.profit, 0).toFixed(2)
    },
    filteredAvgMonthly() {
      if (this.filteredData.length === 0) return '0'
      return (this.filteredData.reduce((s, m) => s + m.profit, 0) / this.filteredData.length).toFixed(0)
    },
    filteredProfitMonths() {
      return this.filteredData.filter(m => m.profit >= 0).length
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
  },
  methods: {
    goBack() { uni.navigateBack() },
    goPage(path) { uni.navigateTo({ url: path }) },
    resetFilter() {
      this.startDate = '2024-01'
      this.endDate = '2026-12'
    },
    onStartDateChange(e) { this.startDate = e.detail.value },
    onEndDateChange(e) { this.endDate = e.detail.value }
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

/* 汇总栏 */
.stat-bar {
  display: flex; align-items: center;
  padding: 24rpx 20rpx; background: #ffffff;
  border-bottom: 1rpx solid #f0f0f0;
}
.stat-item { flex: 1; display: flex; flex-direction: column; align-items: center; }
.stat-val { font-size: 28rpx; font-weight: 700; color: #333; }
.stat-label { font-size: 20rpx; color: #999; margin-top: 6rpx; }
.stat-divider { width: 1rpx; height: 50rpx; background: #e8e8e8; }
.up { color: #52c41a; }
.down { color: #ff4d4f; }

/* 筛选按钮 */
.filter-trigger {
  display: flex; align-items: center; gap: 4rpx;
  padding: 8rpx 18rpx; border-radius: 24rpx;
  background: #f0f0f0; position: relative;
}
.filter-trigger.active { background: #e6f7ff; }
.filter-trigger.active .ft-text { color: #1890ff; }
.ft-icon { font-size: 20rpx; }
.ft-text { font-size: 22rpx; color: #666; }

/* 筛选下拉面板 */
.filter-panel { position: relative; z-index: 100; }
.fp-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  z-index: 1; display: none;
}
.filter-panel.open .fp-overlay { display: block; }
.fp-body {
  position: absolute; top: 0; left: 0; right: 0;
  background: #ffffff; border-radius: 0 0 24rpx 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(0,0,0,0.1);
  padding: 24rpx 30rpx; z-index: 2;
  transform: translateY(-100%); opacity: 0;
  transition: all 0.25s ease;
  pointer-events: none;
}
.filter-panel.open .fp-body {
  transform: translateY(0); opacity: 1;
  pointer-events: auto;
}
.fp-section { margin-bottom: 24rpx; }
.fp-label { font-size: 26rpx; font-weight: 600; color: #333; display: block; margin-bottom: 16rpx; }

/* 面板日期行 */
.fp-date-row { display: flex; align-items: center; gap: 16rpx; }
.fp-date-btn {
  flex: 1; display: flex; align-items: center; justify-content: space-between;
  padding: 16rpx 24rpx; border-radius: 16rpx;
  background: #f5f5f5; border: 1rpx solid #e8e8e8;
}
.fp-date-btn text { font-size: 26rpx; color: #333; }
.fp-date-arrow { color: #999; font-size: 24rpx; }
.fp-date-sep { font-size: 26rpx; color: #999; flex-shrink: 0; }

/* 面板底部 */
.fp-footer { display: flex; gap: 20rpx; padding-top: 8rpx; }
.fp-reset {
  flex: 1; text-align: center; padding: 18rpx 0; border-radius: 28rpx;
  background: #f5f5f5; border: 1rpx solid #e8e8e8;
}
.fp-reset text { font-size: 28rpx; color: #666; }
.fp-confirm {
  flex: 1; text-align: center; padding: 18rpx 0; border-radius: 28rpx;
  background: #1890ff;
}
.fp-confirm text { font-size: 28rpx; color: #ffffff; font-weight: 600; }

/* 列表 */
.list-scroll { height: calc(100vh - 280rpx); padding: 0 30rpx; }
.record-card {
  display: flex; align-items: center; justify-content: space-between;
  background: #ffffff; border-radius: 16rpx;
  padding: 28rpx 24rpx; margin-top: 16rpx;
  border: 1rpx solid #e8e8e8;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.04);
}
.rc-left { display: flex; align-items: center; gap: 20rpx; }
.month-badge {
  width: 80rpx; height: 80rpx; border-radius: 18rpx;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.badge-up { background: #f6ffed; }
.badge-down { background: #fff1f0; }
.month-text { font-size: 30rpx; font-weight: 700; color: #333; }
.rc-info {}
.rc-amount { font-size: 28rpx; font-weight: 700; display: block; }
.rc-rate { font-size: 22rpx; display: block; margin-top: 4rpx; }
.rc-right { text-align: right; flex-shrink: 0; margin-left: 20rpx; }
.mini-bar-wrap { width: 160rpx; margin-bottom: 8rpx; }
.mini-bar-track {
  height: 16rpx; background: #f0f0f0; border-radius: 8rpx; overflow: hidden;
}
.mini-bar-fill { height: 100%; border-radius: 8rpx; transition: width 0.4s ease; }
.bar-up { background: linear-gradient(90deg, #52c41a, #73d13d); }
.bar-down { background: linear-gradient(90deg, #ff4d4f, #ff7875); }
.rc-period { font-size: 20rpx; color: #ccc; display: block; }

/* 空状态 */
.empty-wrap { padding: 120rpx 0; text-align: center; }
.empty-icon { font-size: 64rpx; display: block; margin-bottom: 16rpx; }
.empty-text { font-size: 26rpx; color: #ccc; }
</style>
