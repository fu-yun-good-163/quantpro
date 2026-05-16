<template>
  <view class="page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">收益明细</text>
      <view style="width:60rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-wrap">

      <!-- 总资产概览 -->
      <view class="overview-card">
        <view class="ov-top">
          <view class="ov-item">
            <text class="ov-val">{{ summary.totalAsset }}</text>
            <text class="ov-label">总资产(USDT)</text>
          </view>
          <view class="ov-divider"></view>
          <view class="ov-item">
            <text class="ov-val up">+{{ summary.totalProfit }}</text>
            <text class="ov-label">累计收益(USDT)</text>
          </view>
          <view class="ov-divider"></view>
          <view class="ov-item">
            <text class="ov-val up">+{{ summary.totalRate }}%</text>
            <text class="ov-label">总收益率</text>
          </view>
        </view>
        <view class="ov-bottom">
          <view class="ov-sub-item">
            <text class="ov-sub-label">今日盈亏</text>
            <text class="ov-sub-val up">+{{ summary.todayProfit }} USDT</text>
          </view>
          <view class="ov-sub-item">
            <text class="ov-sub-label">本周盈亏</text>
            <text class="ov-sub-val up">+{{ summary.weekProfit }} USDT</text>
          </view>
          <view class="ov-sub-item">
            <text class="ov-sub-label">本月盈亏</text>
            <text class="ov-sub-val up">+{{ summary.monthProfit }} USDT</text>
          </view>
        </view>
      </view>

      <!-- ===== 资产净值曲线 ===== -->
      <view class="chart-card">
        <view class="chart-header">
          <view>
            <text class="chart-title">资产净值曲线</text>
            <text class="chart-sub">近 {{ periodLabelMap[activePeriod] }} 表现</text>
          </view>
          <view class="period-tabs">
            <view
              v-for="p in periods"
              :key="p.key"
              class="period-tab"
              :class="{ active: activePeriod === p.key }"
              @click="switchPeriod(p.key)"
            >
              <text>{{ p.label }}</text>
            </view>
          </view>
        </view>

        <!-- SVG 折线图 -->
        <view class="chart-wrap" @touchstart="onTouchStart" @touchmove="onTouchMove" @touchend="onTouchEnd">
          <svg :width="chartW" :height="chartH" :viewBox="`0 0 ${chartW} ${chartH}`">
            <!-- 背景网格线 -->
            <line v-for="(y, i) in gridYs" :key="'gy'+i"
              :x1="padL" :y1="y" :x2="chartW - padR" :y2="y"
              stroke="rgba(255,255,255,0.06)" stroke-width="1"/>
            <!-- Y轴标签 -->
            <text v-for="(y, i) in gridYs" :key="'yl'+i"
              :x="padL - 10" :y="y + 5"
              text-anchor="end" fill="#666" font-size="20">
              {{ gridYLabels[i] }}
            </text>
            <!-- X轴标签 -->
            <text v-for="(p, i) in xLabelPoints" :key="'xl'+i"
              :x="p.x" :y="chartH - 10"
              text-anchor="middle" fill="#666" font-size="20">
              {{ p.label }}
            </text>
            <!-- 渐变定义 -->
            <defs>
              <linearGradient id="lineGrad" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stop-color="#4d9bff" stop-opacity="0.35"/>
                <stop offset="100%" stop-color="#4d9bff" stop-opacity="0"/>
              </linearGradient>
            </defs>
            <!-- 填充区域 -->
            <polygon :points="fillPoints" fill="url(#lineGrad)"/>
            <!-- 折线 -->
            <polyline :points="linePoints" fill="none" stroke="#4d9bff" stroke-width="3" stroke-linejoin="round" stroke-linecap="round"/>
            <!-- 选中点 -->
            <circle v-if="touchIdx >= 0"
              :cx="dotX" :cy="dotY"
              r="7" fill="#fff" stroke="#4d9bff" stroke-width="3"/>
            <!-- 选中竖线 -->
            <line v-if="touchIdx >= 0"
              :x1="dotX" :y1="padT" :x2="dotX" :y2="chartH - padB"
              stroke="rgba(255,255,255,0.3)" stroke-width="1" stroke-dasharray="4,4"/>
          </svg>

          <!-- Tooltip -->
          <view v-if="touchIdx >= 0" class="tooltip" :style="tooltipStyle">
            <text class="tooltip-date">{{ tooltipDate }}</text>
            <text class="tooltip-val">value: {{ tooltipVal }}</text>
          </view>
        </view>
      </view>

      <!-- 分策略收益 -->
      <view class="section-card">
        <view class="sec-header">
          <text class="sec-title">策略收益分布</text>
          <view class="sec-action-btn" @click="goPage('/pages/profile/assets/trade-records')">
            <text class="sec-action-icon">📋</text>
            <text class="sec-action-text">查看历史</text>
          </view>
        </view>
        <view class="strategy-profit-list">
          <view class="sp-item" v-for="(s, i) in strategyProfits" :key="i">
            <view class="sp-left">
              <view class="sp-dot" :style="{background: s.color}"></view>
              <view>
                <text class="sp-name">{{ s.name }}</text>
                <text class="sp-exchange">{{ s.exchange }} · {{ s.api }}</text>
              </view>
            </view>
            <view class="sp-right">
              <text class="sp-val up">+{{ s.profit }} USDT</text>
              <text class="sp-rate up">+{{ s.rate }}%</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 月度收益柱状图 -->
      <view class="section-card">
        <view class="sec-header">
          <view>
            <text class="sec-title">月度收益</text>
            <text class="sec-sub">近12个月</text>
          </view>
          <view class="sec-action-btn" @click="goPage('/pages/profile/assets/monthly-history')">
            <text class="sec-action-icon">📊</text>
            <text class="sec-action-text">查看历史</text>
          </view>
        </view>
        <view class="bar-chart-wrap">
          <view class="bar-row" v-for="(m, i) in monthlyData" :key="i">
            <text class="bar-month">{{ m.month }}</text>
            <view class="bar-track">
              <view
                class="bar-fill"
                :class="m.profit >= 0 ? 'bar-up' : 'bar-down'"
                :style="{width: Math.abs(m.profit) / maxMonthly * 100 + '%'}"
              ></view>
            </view>
            <text class="bar-val" :class="m.profit >= 0 ? 'up' : 'down'">
              {{ m.profit >= 0 ? '+' : '' }}{{ m.profit }}
            </text>
          </view>
        </view>
      </view>

      <view style="height: 40rpx;"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  name: 'ProfitDetail',
  data() {
    return {
      statusBarHeight: 44,
      activePeriod: '6m',
      periods: [
        { key: '6m', label: '6个月' },
        { key: '1y', label: '1年' },
        { key: 'all', label: '全部' }
      ],
      periodLabelMap: { '6m': '6 个月', '1y': '12 个月', 'all': '全部' },

      // 图表尺寸（rpx转px在computed里处理，这里用逻辑像素）
      chartW: 690,
      chartH: 260,
      padL: 60, padR: 20, padT: 20, padB: 40,

      // touch状态
      touchIdx: -1,
      touchClientX: 0,

      summary: {
        totalAsset: '28,640.00',
        totalProfit: '3,420.50',
        totalRate: '13.57',
        todayProfit: '128.30',
        weekProfit: '560.80',
        monthProfit: '1,240.00'
      },

      // 各周期数据
      chartDataMap: {
        '6m': [
          { label: '1月', value: 18500 },
          { label: '2月', value: 19200 },
          { label: '2月中', value: 19800 },
          { label: '3月', value: 19600 },
          { label: '3月末', value: 21000 },
          { label: '4月', value: 22400 },
          { label: '4月末', value: 23100 },
          { label: '5月', value: 24800 },
          { label: '5月末', value: 26300 },
          { label: '6月', value: 27200 },
          { label: '6月末', value: 28640 }
        ],
        '1y': [
          { label: '7月', value: 15000 },
          { label: '8月', value: 15800 },
          { label: '9月', value: 16200 },
          { label: '10月', value: 15900 },
          { label: '11月', value: 17500 },
          { label: '12月', value: 18800 },
          { label: '1月', value: 18500 },
          { label: '2月', value: 19800 },
          { label: '3月', value: 21000 },
          { label: '4月', value: 23100 },
          { label: '5月', value: 26300 },
          { label: '6月', value: 28640 }
        ],
        'all': [
          { label: '2024/1', value: 10000 },
          { label: '2024/3', value: 11200 },
          { label: '2024/5', value: 12800 },
          { label: '2024/7', value: 13500 },
          { label: '2024/9', value: 14900 },
          { label: '2024/11', value: 16000 },
          { label: '2025/1', value: 17200 },
          { label: '2025/3', value: 19500 },
          { label: '2025/5', value: 22000 },
          { label: '2025/6', value: 28640 }
        ]
      },

      strategyProfits: [
        { name: '网格交易-BTC', exchange: 'Binance', api: '主账户', profit: '1,820.30', rate: '18.2', color: '#4d9bff' },
        { name: '趋势跟踪-ETH', exchange: 'OKX', api: '策略账户', profit: '980.50', rate: '12.4', color: '#f0b429' },
        { name: 'DCA定投-SOL', exchange: 'Bybit', api: '现货账户', profit: '619.70', rate: '9.8', color: '#52c41a' }
      ],

      monthlyData: [
        { month: '7月', profit: 280 },
        { month: '8月', profit: 410 },
        { month: '9月', profit: -120 },
        { month: '10月', profit: 530 },
        { month: '11月', profit: 720 },
        { month: '12月', profit: 650 },
        { month: '1月', profit: 480 },
        { month: '2月', profit: 880 },
        { month: '3月', profit: 1020 },
        { month: '4月', profit: 760 },
        { month: '5月', profit: 1240 },
        { month: '6月', profit: 980 }
      ]
    }
  },
  computed: {
    chartData() {
      return this.chartDataMap[this.activePeriod] || []
    },
    // 数据值域
    minVal() { return Math.min(...this.chartData.map(d => d.value)) * 0.98 },
    maxVal() { return Math.max(...this.chartData.map(d => d.value)) * 1.02 },
    // 折线点
    linePoints() {
      return this.chartData.map((d, i) => `${this.ptX(i)},${this.ptY(d.value)}`).join(' ')
    },
    // 填充多边形
    fillPoints() {
      const pts = this.chartData.map((d, i) => `${this.ptX(i)},${this.ptY(d.value)}`).join(' ')
      const n = this.chartData.length
      const bottom = this.chartH - this.padB
      return `${this.ptX(0)},${bottom} ${pts} ${this.ptX(n-1)},${bottom}`
    },
    // Y轴网格线
    gridYs() {
      const steps = 4
      const result = []
      for (let i = 0; i <= steps; i++) {
        result.push(this.padT + (this.chartH - this.padT - this.padB) / steps * i)
      }
      return result
    },
    gridYLabels() {
      return this.gridYs.map(y => {
        const val = this.maxVal - (this.maxVal - this.minVal) * (y - this.padT) / (this.chartH - this.padT - this.padB)
        return (val / 1000).toFixed(0) + 'k'
      })
    },
    // X轴标签（均匀取5个）
    xLabelPoints() {
      const n = this.chartData.length
      const indices = [0, Math.floor(n/4), Math.floor(n/2), Math.floor(3*n/4), n-1]
      return indices.map(i => ({
        x: this.ptX(i),
        label: this.chartData[i] ? this.chartData[i].label : ''
      }))
    },
    // 选中点坐标
    dotX() {
      return this.touchIdx >= 0 ? this.ptX(this.touchIdx) : 0
    },
    dotY() {
      return this.touchIdx >= 0 ? this.ptY(this.chartData[this.touchIdx].value) : 0
    },
    tooltipDate() {
      return this.touchIdx >= 0 ? this.chartData[this.touchIdx].label : ''
    },
    tooltipVal() {
      return this.touchIdx >= 0
        ? this.chartData[this.touchIdx].value.toLocaleString()
        : ''
    },
    tooltipStyle() {
      if (this.touchIdx < 0) return {}
      const x = this.dotX
      const y = this.dotY
      const left = x > this.chartW * 0.7 ? (x - 160) + 'px' : (x + 10) + 'px'
      return {
        left,
        top: (y - 20) + 'px'
      }
    },
    maxMonthly() {
      return Math.max(...this.monthlyData.map(m => Math.abs(m.profit))) || 1
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    // 根据屏幕宽度动态设置图表宽度（去掉两侧padding 30rpx*2）
    const pxRatio = info.windowWidth / 750
    this.chartW = Math.round((750 - 60) * pxRatio)
    this.chartH = Math.round(220 * pxRatio)
    this.padL = Math.round(60 * pxRatio)
    this.padR = Math.round(20 * pxRatio)
    this.padT = Math.round(20 * pxRatio)
    this.padB = Math.round(36 * pxRatio)
  },
  methods: {
    goBack() { uni.navigateBack() },
    goPage(path) { uni.navigateTo({ url: path }) },
    switchPeriod(key) {
      this.activePeriod = key
      this.touchIdx = -1
    },
    ptX(i) {
      const n = this.chartData.length
      if (n <= 1) return this.padL
      return this.padL + (this.chartW - this.padL - this.padR) * i / (n - 1)
    },
    ptY(val) {
      const range = this.maxVal - this.minVal
      const ratio = range === 0 ? 0.5 : (val - this.minVal) / range
      return this.chartH - this.padB - (this.chartH - this.padT - this.padB) * ratio
    },
    onTouchStart(e) {
      this.updateTouch(e)
    },
    onTouchMove(e) {
      this.updateTouch(e)
    },
    onTouchEnd() {
      // 保持显示，不清除
    },
    updateTouch(e) {
      const touches = e.touches || e.changedTouches
      if (!touches || !touches[0]) return
      const touchX = touches[0].clientX
      // 找到图表区域左边距（近似处理）
      const n = this.chartData.length
      if (n === 0) return
      // 通过chartRect查询位置
      uni.createSelectorQuery().in(this).select('.chart-wrap').boundingClientRect(rect => {
        if (!rect) return
        const relX = touchX - rect.left - this.padL
        const chartWidth = this.chartW - this.padL - this.padR
        let idx = Math.round(relX / chartWidth * (n - 1))
        idx = Math.max(0, Math.min(n - 1, idx))
        this.touchIdx = idx
      }).exec()
    }
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%);
  color: #333;
}
.status-bar { background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%); }
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
}
.back-btn {
  width: 60rpx; height: 60rpx;
  display: flex; align-items: center; justify-content: center;
}
.back-icon { font-size: 52rpx; color: #1890ff; line-height: 1; }
.header-title { font-size: 34rpx; font-weight: 700; color: #333; }
.scroll-wrap { height: calc(100vh - 120rpx); }

/* 总览卡 */
.overview-card {
  margin: 0 30rpx 24rpx;
  background: #ffffff;
  border: 1rpx solid #e8e8e8;
  border-radius: 24rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.ov-top {
  display: flex;
  align-items: center;
  margin-bottom: 30rpx;
}
.ov-item { flex: 1; display: flex; flex-direction: column; align-items: center; }
.ov-divider { width: 1rpx; height: 60rpx; background: #e8e8e8; }
.ov-val { font-size: 36rpx; font-weight: 700; color: #333; }
.ov-label { font-size: 22rpx; color: #666; margin-top: 6rpx; }
.ov-bottom {
  display: flex;
  border-top: 1rpx solid #e8e8e8;
  padding-top: 20rpx;
}
.ov-sub-item { flex: 1; display: flex; flex-direction: column; align-items: center; }
.ov-sub-label { font-size: 22rpx; color: #666; margin-bottom: 6rpx; }
.ov-sub-val { font-size: 26rpx; font-weight: 600; color: #666; }
.up { color: #52c41a; }
.down { color: #ff4d4f; }

/* 图表卡 */
.chart-card {
  margin: 0 30rpx 24rpx;
  background: #ffffff;
  border: 1rpx solid #e8e8e8;
  border-radius: 24rpx;
  padding: 30rpx 30rpx 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24rpx;
}
.chart-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #333;
  display: block;
}
.chart-sub {
  font-size: 22rpx;
  color: #666;
  display: block;
  margin-top: 6rpx;
}
.period-tabs {
  display: flex;
  gap: 10rpx;
}
.period-tab {
  padding: 10rpx 22rpx;
  border-radius: 30rpx;
  border: 1rpx solid #e8e8e8;
}
.period-tab text { font-size: 24rpx; color: #666; }
.period-tab.active {
  background: #1890ff;
  border-color: #1890ff;
}
.period-tab.active text { color: #fff; font-weight: 600; }

.chart-wrap {
  position: relative;
  overflow: hidden;
}
svg { display: block; }

.tooltip {
  position: absolute;
  background: rgba(20, 30, 60, 0.92);
  border: 1rpx solid rgba(77,155,255,0.5);
  border-radius: 12rpx;
  padding: 14rpx 20rpx;
  pointer-events: none;
}
.tooltip-date {
  font-size: 26rpx;
  font-weight: 700;
  color: #fff;
  display: block;
  margin-bottom: 6rpx;
}
.tooltip-val {
  font-size: 24rpx;
  color: #4d9bff;
  display: block;
}

/* 策略收益 */
.section-card {
  margin: 0 30rpx 24rpx;
  background: #ffffff;
  border: 1rpx solid #e8e8e8;
  border-radius: 24rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.sec-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}
.sec-title { font-size: 30rpx; font-weight: 700; color: #333; }
.sec-sub { font-size: 22rpx; color: #999; }
.sec-action-btn {
  display: flex; align-items: center; gap: 8rpx;
  padding: 10rpx 22rpx; border-radius: 28rpx;
  background: #e6f7ff; border: 1rpx solid #bae7ff;
}
.sec-action-icon { font-size: 24rpx; }
.sec-action-text { font-size: 24rpx; color: #1890ff; font-weight: 500; }

.strategy-profit-list {}
.sp-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}
.sp-item:last-child { border-bottom: none; }
.sp-left { display: flex; align-items: center; gap: 16rpx; }
.sp-dot { width: 12rpx; height: 40rpx; border-radius: 6rpx; flex-shrink: 0; }
.sp-name { font-size: 28rpx; color: #333; display: block; }
.sp-exchange { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.sp-right { text-align: right; }
.sp-val { font-size: 28rpx; font-weight: 600; display: block; color: #333; }
.sp-rate { font-size: 22rpx; display: block; margin-top: 4rpx; color: #999; }

/* 月度柱状 */
.bar-chart-wrap {}
.bar-row {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}
.bar-month { width: 60rpx; font-size: 22rpx; color: #999; flex-shrink: 0; }
.bar-track {
  flex: 1;
  height: 20rpx;
  background: #f0f0f0;
  border-radius: 10rpx;
  overflow: hidden;
  margin: 0 16rpx;
}
.bar-fill {
  height: 100%;
  border-radius: 10rpx;
  transition: width 0.4s ease;
}
.bar-up { background: linear-gradient(90deg, #52c41a, #73d13d); }
.bar-down { background: linear-gradient(90deg, #ff4d4f, #ff7875); }
.bar-val { width: 100rpx; font-size: 24rpx; text-align: right; flex-shrink: 0; }
</style>
