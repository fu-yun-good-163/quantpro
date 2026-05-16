<template>
  <view class="home-container">
    <!-- 状态栏占位 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
	  <view class="logo-area">
	     <text class="logo-text">首页</text>

	   </view>
      <view class="header-right">
        <view class="notification-btn" @click="goToMessages">
          <text class="icon">🔔</text>
          <view v-if="unreadCount > 0" class="notif-badge">
            <text>{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 滚动内容区 -->
    <scroll-view scroll-y class="scroll-content">

	<!-- 轮播图 -->
	<swiper class="banner-swiper" circular autoplay interval="3000" indicator-dots indicator-color="rgba(255,255,255,0.4)" indicator-active-color="#f0b429">
	<!-- 轮播一：广告 -->
	  <swiper-item>
		<view class="swiper-card swiper-card-1" @click="uni.navigateTo({url:'/pages/strategy/strategy'})">
		  <view class="swiper-badge">HOT</view>
		  <view class="swiper-content">
			<text class="swiper-title">🚀 QuantPro 正式上线！</text>
			<text class="swiper-desc">专业量化交易平台，智能策略一键部署</text>
			<view class="swiper-btn" @click.stop="uni.navigateTo({url:'/pages/strategy/strategy'})"><text class="swiper-btn-text">立即体验 →</text></view>
		  </view>
		  <text class="swiper-icon">📊</text>
		</view>
	  </swiper-item>

	  <!-- 轮播二：申请合作 -->
	  <swiper-item>
		<view class="swiper-card swiper-card-2" @click="uni.navigateTo({url:'/pages/profile/vip/apply-pro'})">
		  <view class="swiper-badge">NEW</view>
		  <view class="swiper-content">
			<text class="swiper-title">🏆 申请成为交易员</text>
			<text class="swiper-desc">发布您的策略，让更多人跟随您的交易</text>
			<view class="swiper-btn" @click.stop="uni.navigateTo({url:'/pages/profile/vip/apply-pro'})"><text class="swiper-btn-text">立即申请 →</text></view>
		  </view>
		  <text class="swiper-icon">🏆</text>
		</view>
	  </swiper-item>
	</swiper>

	<!-- 公告栏 -->
	<view class="notice-bar" @click="uni.navigateTo({url:'/pages/service/message/list'})">
	  <view class="notice-icon-wrap">
		<text class="notice-icon">📢</text>
	  </view>
	  <swiper class="notice-swiper" vertical autoplay interval="3000" circular>
		<swiper-item>
		  <text class="notice-text">平台公告：QuantPro v1.0 正式上线，欢迎体验全新量化交易功能！</text>
		</swiper-item>
		<swiper-item>
		  <text class="notice-text">新功能：申请合作已开放，欢迎优秀交易员入驻，共享收益！</text>
		</swiper-item>
		<swiper-item>
		  <text class="notice-text">提示：请妥善保管您的API密钥，切勿泄露给他人</text>
		</swiper-item>
	  </swiper>
	  <text class="notice-arrow">›</text>
	</view>

      <!-- 功能入口 -->
      <view class="section">
        <view class="section-title">
          <text>快捷功能</text>
        </view>
        <view class="feature-grid">
          <view class="feature-item" v-for="item in features" :key="item.name" @click="onFeatureClick(item)">
            <view class="feature-icon-wrap" :style="{background: item.color}">
              <text class="feature-icon">{{item.icon}}</text>
            </view>
            <text class="feature-name">{{item.name}}</text>
          </view>
        </view>
      </view>

	<!-- 资产净值曲线 -->
	<view class="section" v-if="isLogin">
	  <view class="section-header">
		<view>
		  <text class="section-title-text">资产净值曲线</text>
		  <text class="asset-curve-sub">近 {{ periodLabelMap[assetPeriod] }} 表现</text>
		</view>
		<view class="period-tabs">
		  <view
			v-for="p in assetPeriods"
			:key="p.key"
			class="period-tab"
			:class="{ active: assetPeriod === p.key }"
			@click="switchAssetPeriod(p.key)"
		  >
			<text>{{ p.label }}</text>
		  </view>
		</view>
	  </view>

	  <!-- SVG 折线图 -->
	  <view class="asset-chart-wrap" @touchstart="onChartTouchStart" @touchmove="onChartTouchMove">
		<svg :width="chartW" :height="chartH" :viewBox="`0 0 ${chartW} ${chartH}`">
		  <!-- Y轴网格线 -->
		  <line v-for="(y, i) in acGridYs" :key="'gy'+i"
			:x1="acPadL" :y1="y" :x2="chartW - acPadR" :y2="y"
			stroke="rgba(255,255,255,0.06)" stroke-width="1"/>
		  <!-- Y轴标签 -->
		  <text v-for="(y, i) in acGridYs" :key="'yl'+i"
			:x="acPadL - 8" :y="y + 5"
			text-anchor="end" fill="#666" font-size="18">{{ acGridYLabels[i] }}</text>
		  <!-- X轴标签 -->
		  <text v-for="(p, i) in acXLabels" :key="'xl'+i"
			:x="p.x" :y="chartH - 8"
			text-anchor="middle" fill="#666" font-size="18">{{ p.label }}</text>
		  <!-- 渐变 -->
		  <defs>
			<linearGradient id="homeLineGrad" x1="0" y1="0" x2="0" y2="1">
			  <stop offset="0%" stop-color="#4d9bff" stop-opacity="0.3"/>
			  <stop offset="100%" stop-color="#4d9bff" stop-opacity="0"/>
			</linearGradient>
		  </defs>
		  <!-- 填充 -->
		  <polygon :points="acFillPoints" fill="url(#homeLineGrad)"/>
		  <!-- 折线 -->
		  <polyline :points="acLinePoints" fill="none" stroke="#4d9bff" stroke-width="2.5" stroke-linejoin="round" stroke-linecap="round"/>
		  <!-- 选中点 + 竖线 -->
		  <line v-if="acTouchIdx >= 0"
			:x1="acDotX" :y1="acPadT" :x2="acDotX" :y2="chartH - acPadB"
			stroke="rgba(255,255,255,0.25)" stroke-width="1" stroke-dasharray="4,4"/>
		  <circle v-if="acTouchIdx >= 0"
			:cx="acDotX" :cy="acDotY"
			r="6" fill="#fff" stroke="#4d9bff" stroke-width="2.5"/>
		</svg>
		<!-- Tooltip -->
		<view v-if="acTouchIdx >= 0" class="ac-tooltip" :style="acTooltipStyle">
		  <text class="ac-tt-date">{{ acTooltipDate }}</text>
		  <text class="ac-tt-val">{{ acTooltipVal }}</text>
		</view>
	  </view>
	</view>

	<!-- 最新行情 -->
	<view class="section">
	  <view class="section-header">
		<text class="section-title-text">最新行情</text>
		<view style="display:flex;gap:20rpx;">
		  <text class="section-more" @click="fetchMarket()">刷新 ↻</text>
		  <text class="section-more" @click="toggleMarket">
		    {{ showAllMarket ? '收起 ↑' : '查看全部 ↓' }}
		  </text>
		</view>
	  </view>
	  <view class="market-loading" v-if="marketLoading">
		<text style="color:#888;font-size:26rpx;">行情加载中...</text>
	  </view>
	  <view class="market-loading" v-else-if="marketError">
		<text style="color:#ff4d4f;font-size:26rpx;">行情加载失败，请检查网络</text>
		<text style="color:#1890ff;font-size:24rpx;margin-left:20rpx;" @click="fetchMarket">重新加载 ↻</text>
	  </view>
	  <view class="market-list" v-else>
		<view class="market-header-row">
		  <text class="mh-col">币种</text>
		  <text class="mh-col center">最新价(USDT)</text>
		  <text class="mh-col right">24H涨跌</text>
		</view>
		<view class="market-item" v-for="item in (showAllMarket ? marketList : marketList.slice(0, 10))" :key="item.symbol">
		  <view class="market-left">
			<text class="market-symbol">{{item.symbol}}</text>
			<text class="market-volume">量 {{item.volume}}</text>
		  </view>
		  <text class="market-price">{{item.price}}</text>
		  <view class="market-change" :class="item.change >= 0 ? 'up-bg' : 'down-bg'">
			<text>{{item.change >= 0 ? '+' : ''}}{{item.change}}%</text>
		  </view>
		</view>
	  </view>
	</view>


      <view style="height: 30rpx;"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
	data() {
	  return {
		statusBarHeight: 44,
		isLogin: true,
		unreadCount: 0, // 消息未读总数

		// 资产曲线图
		assetPeriod: '6m',
		assetPeriods: [
		  { key: '6m', label: '6个月' },
		  { key: '1y', label: '1年' },
		  { key: 'all', label: '全部' }
		],
		periodLabelMap: { '6m': '6 个月', '1y': '12 个月', 'all': '全部' },
		chartW: 690, chartH: 200,
		acPadL: 52, acPadR: 16, acPadT: 16, acPadB: 32,
		acTouchIdx: -1,
		assetChartDataMap: {
		  '6m': [
			{ label: '1月', value: 18500 }, { label: '2月', value: 19200 },
			{ label: '3月', value: 21000 }, { label: '4月', value: 23100 },
			{ label: '5月', value: 26300 }, { label: '6月', value: 28640 }
		  ],
		  '1y': [
			{ label: '7月', value: 15000 }, { label: '8月', value: 15800 },
			{ label: '9月', value: 16200 }, { label: '10月', value: 15900 },
			{ label: '11月', value: 17500 }, { label: '12月', value: 18800 },
			{ label: '1月', value: 18500 }, { label: '2月', value: 19800 },
			{ label: '3月', value: 21000 }, { label: '4月', value: 23100 },
			{ label: '5月', value: 26300 }, { label: '6月', value: 28640 }
		  ],
		  'all': [
			{ label: '24/1', value: 10000 }, { label: '24/3', value: 11200 },
			{ label: '24/5', value: 12800 }, { label: '24/7', value: 13500 },
			{ label: '24/9', value: 14900 }, { label: '24/11', value: 16000 },
			{ label: '25/1', value: 17200 }, { label: '25/3', value: 19500 },
			{ label: '25/5', value: 22000 }, { label: '25/6', value: 28640 }
		  ]
		},

		features: [
		  { name: '交易所注册', icon: '🌐', color: 'linear-gradient(135deg,#1890ff,#36cfc9)', path: '/pages/home/exchange-register' },
		  { name: 'API管理', icon: '🔑', color: 'linear-gradient(135deg,#f093fb,#f5576c)', path: '/pages/profile/strategy/api-manage' },
		  { name: '成为交易员', icon: '🏆', color: 'linear-gradient(135deg,#4facfe,#00f2fe)', path: '/pages/profile/vip/apply-pro' },
		  { name: '储值中心', icon: '💰', color: 'linear-gradient(135deg,#43e97b,#38f9d7)', path: '/pages/profile/recharge/index' },
		  { name: '电子账单', icon: '📋', color: 'linear-gradient(135deg,#fa709a,#fee140)', path: '/pages/profile/assets/bills' },
		  { name: '风险控制', icon: '🛡️', color: 'linear-gradient(135deg,#52c41a,#389e0d)', path: '/pages/profile/strategy/risk-control' },
		  { name: '帮助中心', icon: '❓', color: 'linear-gradient(135deg,#a18cd1,#fbc2eb)', path: '/pages/profile/system/faq' }
		],
		marketList: [],
		marketLoading: true,
		marketError: false,
		showAllMarket:false
	  }
	},
	onLoad() {
	  const info = uni.getSystemInfoSync()
	  this.statusBarHeight = info.statusBarHeight
	  // 图表宽度自适应屏幕
	  const ratio = info.windowWidth / 750
	  this.chartW = Math.round((750 - 60) * ratio)
	  this.chartH = Math.round(200 * ratio)
	  this.acPadL = Math.round(52 * ratio)
	  this.acPadR = Math.round(16 * ratio)
	  this.acPadT = Math.round(16 * ratio)
	  this.acPadB = Math.round(32 * ratio)
	  this.fetchMarket()
	},
	onShow() {
	  // 每次切回首页刷新未读数
	  const count = uni.getStorageSync('msg_unread_count') || 0
	  this.unreadCount = count
	},
	computed: {
	  acData() { return this.assetChartDataMap[this.assetPeriod] || [] },
	  acMinVal() { return Math.min(...this.acData.map(d => d.value)) * 0.97 },
	  acMaxVal() { return Math.max(...this.acData.map(d => d.value)) * 1.02 },
	  acLinePoints() {
		return this.acData.map((d, i) => `${this.acPtX(i)},${this.acPtY(d.value)}`).join(' ')
	  },
	  acFillPoints() {
		const pts = this.acData.map((d, i) => `${this.acPtX(i)},${this.acPtY(d.value)}`).join(' ')
		const n = this.acData.length
		const b = this.chartH - this.acPadB
		return `${this.acPtX(0)},${b} ${pts} ${this.acPtX(n-1)},${b}`
	  },
	  acGridYs() {
		const result = []
		for (let i = 0; i <= 3; i++) {
		  result.push(this.acPadT + (this.chartH - this.acPadT - this.acPadB) / 3 * i)
		}
		return result
	  },
	  acGridYLabels() {
		return this.acGridYs.map(y => {
		  const val = this.acMaxVal - (this.acMaxVal - this.acMinVal) * (y - this.acPadT) / (this.chartH - this.acPadT - this.acPadB)
		  return (val / 1000).toFixed(0) + 'k'
		})
	  },
	  acXLabels() {
		const n = this.acData.length
		if (n === 0) return []
		const step = Math.max(1, Math.floor(n / 4))
		const indices = []
		for (let i = 0; i < n; i += step) indices.push(i)
		if (indices[indices.length - 1] !== n - 1) indices.push(n - 1)
		return indices.map(i => ({ x: this.acPtX(i), label: this.acData[i].label }))
	  },
	  acDotX() { return this.acTouchIdx >= 0 ? this.acPtX(this.acTouchIdx) : 0 },
	  acDotY() { return this.acTouchIdx >= 0 ? this.acPtY(this.acData[this.acTouchIdx].value) : 0 },
	  acTooltipDate() { return this.acTouchIdx >= 0 ? this.acData[this.acTouchIdx].label : '' },
	  acTooltipVal() { return this.acTouchIdx >= 0 ? this.acData[this.acTouchIdx].value.toLocaleString() : '' },
	  acTooltipStyle() {
		if (this.acTouchIdx < 0) return {}
		const x = this.acDotX
		const left = x > this.chartW * 0.65 ? (x - 150) + 'px' : (x + 12) + 'px'
		return { left, top: (this.acDotY - 16) + 'px' }
	  }
	},
	methods: {
	  switchAssetPeriod(key) { this.assetPeriod = key; this.acTouchIdx = -1 },
	  acPtX(i) {
		const n = this.acData.length
		if (n <= 1) return this.acPadL
		return this.acPadL + (this.chartW - this.acPadL - this.acPadR) * i / (n - 1)
	  },
	  acPtY(val) {
		const range = this.acMaxVal - this.acMinVal
		const ratio = range === 0 ? 0.5 : (val - this.acMinVal) / range
		return this.chartH - this.acPadB - (this.chartH - this.acPadT - this.acPadB) * ratio
	  },
	  onChartTouchStart(e) { this.updateChartTouch(e) },
	  onChartTouchMove(e) { this.updateChartTouch(e) },
	  updateChartTouch(e) {
		const touches = e.touches || e.changedTouches
		if (!touches || !touches[0]) return
		const touchX = touches[0].clientX
		const n = this.acData.length
		if (n === 0) return
		uni.createSelectorQuery().in(this).select('.asset-chart-wrap').boundingClientRect(rect => {
		  if (!rect) return
		  const relX = touchX - rect.left - this.acPadL
		  const w = this.chartW - this.acPadL - this.acPadR
		  let idx = Math.round(relX / w * (n - 1))
		  this.acTouchIdx = Math.max(0, Math.min(n - 1, idx))
		}).exec()
	  },
		  goToMessages() {
		uni.navigateTo({ url: '/pages/service/message/list' })
	  },
	  onFeatureClick(item) {
		if (!item.path) {
		  uni.showToast({ title: item.desc || '功能开发中', icon: 'none' })
		  return
		}
		uni.navigateTo({ url: item.path })
	  },
	  toggleMarket() {
		uni.navigateTo({ url: '/pages/home/market' })
	  },
	  fetchMarket() {
		this.marketLoading = true
		this.marketError = false
		const symbols = [
		  'BTCUSDT','ETHUSDT','BNBUSDT','SOLUSDT','XRPUSDT',
		  'DOGEUSDT','ADAUSDT','AVAXUSDT','SHIBUSDT','DOTUSDT',
		  'LINKUSDT','MATICUSDT','LTCUSDT','UNIUSDT','ATOMUSDT',
		  'XLMUSDT','ETCUSDT','VETUSDT','FILUSDT','TRXUSDT',
		  'APTUSDT','ARBUSDT','OPUSDT','NEARUSDT','INJUSDT',
		  'SUIUSDT','RUNEUSDT','STXUSDT','ORDIUSDT','WLDUSDT'
		]
		const symbolsParam = JSON.stringify(symbols)

		uni.request({
		  url: `https://data-api.binance.vision/api/v3/ticker/24hr?symbols=${encodeURIComponent(symbolsParam)}`,
		  method: 'GET',
		  success: (res) => {
			if (res.statusCode === 200 && Array.isArray(res.data)) {
			  this.marketList = res.data.map(item => ({
				symbol: item.symbol.replace('USDT', ''),
				price: parseFloat(item.lastPrice).toFixed(2),
				change: parseFloat(item.priceChangePercent).toFixed(2),
				volume: (parseFloat(item.quoteVolume) / 1e8).toFixed(2) + '亿'
			  }))
			} else {
			  uni.showToast({ title: '行情数据异常', icon: 'none' })
			}
			this.marketLoading = false
		  },
		  fail: (err) => {
			const isTimeout = (err && (err.errMsg || '').includes('timeout'))
			uni.showToast({
			  title: isTimeout ? '行情请求超时，请稍后重试' : '行情获取失败，请检查网络',
			  icon: 'none'
			})
			this.marketError = true
			this.marketLoading = false
		  }
		})
	  }
	}
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: #f5f7fa !important;
  color: #333;
}
.status-bar { background: #ffffff !important; }
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 30rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
}
.long-area{flex:1;}
.header-right{flex-shrink: 0;}
.logo-text { font-size: 40rpx; font-weight: 700; color: #1890ff; }
.logo-sub { font-size: 22rpx; color: #999; margin-left: 10rpx; }
.notification-btn {
  width: 70rpx; height: 70rpx; background: #f0f0f0; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  position: relative;
}
.notif-badge {
  position: absolute;
  top: -4rpx;
  right: -4rpx;
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  background: #ff4d4f;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 3rpx solid #f5f7fa;
}
.notif-badge text { font-size: 17rpx; color: #fff; font-weight: 700; }
.scroll-content { height: calc(100vh - 180rpx); }

.banner-card {
  margin: 20rpx 30rpx;
  background: linear-gradient(135deg, #1e3a5f, #0d2137);
  border: 1rpx solid rgba(240,180,41,0.3);
  border-radius: 24rpx;
  padding: 30rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  overflow: hidden;
}
.banner-badge {
  position: absolute; top: 20rpx; right: 20rpx;
  background: #f0b429; color: #000; font-size: 20rpx; font-weight: 700;
  padding: 6rpx 16rpx; border-radius: 20rpx;
}
.banner-title { font-size: 36rpx; font-weight: 700; color: #fff; display: block; margin-bottom: 10rpx; }
.banner-desc { font-size: 24rpx; color: #aaa; display: block; margin-bottom: 20rpx; }
.banner-btn { background: #f0b429; padding: 14rpx 30rpx; border-radius: 30rpx; display: inline-block; }
.banner-btn-text { color: #000; font-size: 26rpx; font-weight: 600; }
.banner-icon { font-size: 100rpx; }

.section { padding: 30rpx 30rpx 0; }
.section-title text { font-size: 32rpx; font-weight: 700; color: #333; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; }
.section-title-text { font-size: 32rpx; font-weight: 700; color: #333; }
.section-more { font-size: 24rpx; color: #1890ff; }

.feature-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;
  margin-top: 20rpx;
}
.feature-item { display: flex; flex-direction: column; align-items: center; gap: 10rpx; }
.feature-icon-wrap {
  width: 88rpx; height: 88rpx; border-radius: 22rpx;
  display: flex; align-items: center; justify-content: center;
}
.feature-icon { font-size: 38rpx; }
.feature-name { font-size: 22rpx; color: #666; }

.signal-list { background: #252545; border-radius: 16rpx; overflow: hidden; }
.signal-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 24rpx 30rpx; border-bottom: 1rpx solid rgba(255,255,255,0.06);
}
.signal-item:last-child { border-bottom: none; }
.signal-pair { font-size: 28rpx; font-weight: 600; color: #fff; display: block; }
.signal-time { font-size: 22rpx; color: #666; display: block; margin-top: 4rpx; }
.signal-direction {
  padding: 8rpx 20rpx; border-radius: 8rpx; font-size: 22rpx; font-weight: 700;
}
.signal-direction.long { background: rgba(82,196,26,0.2); color: #52c41a; }
.signal-direction.short { background: rgba(255,77,79,0.2); color: #ff4d4f; }
.signal-price { font-size: 30rpx; font-weight: 700; }
.up { color: #52c41a; }
.down { color: #ff4d4f; }

.log-list { background: #252545; border-radius: 16rpx; overflow: hidden; }
.log-item { display: flex; align-items: flex-start; padding: 20rpx 30rpx; border-bottom: 1rpx solid rgba(255,255,255,0.06); }
.log-item:last-child { border-bottom: none; }
.log-dot { width: 16rpx; height: 16rpx; border-radius: 50%; margin-top: 8rpx; margin-right: 20rpx; flex-shrink: 0; }
.log-dot.success { background: #52c41a; }
.log-dot.info { background: #1890ff; }
.log-dot.warning { background: #faad14; }
.log-text { font-size: 26rpx; color: #ccc; display: block; }
.log-time { font-size: 22rpx; color: #666; display: block; margin-top: 6rpx; }

.news-list { background: #252545; border-radius: 16rpx; overflow: hidden; }
.news-item { display: flex; align-items: center; justify-content: space-between; padding: 24rpx 30rpx; border-bottom: 1rpx solid rgba(255,255,255,0.06); }
.news-item:last-child { border-bottom: none; }
.news-title { font-size: 26rpx; color: #ddd; display: block; line-height: 1.5; }
.news-time { font-size: 22rpx; color: #666; display: block; margin-top: 6rpx; }
.news-tag { padding: 6rpx 16rpx; border-radius: 8rpx; margin-left: 20rpx; flex-shrink: 0; }
.news-tag.bull { background: rgba(82,196,26,0.2); }
.news-tag.bull text { color: #52c41a; font-size: 22rpx; }
.news-tag.neutral { background: rgba(250,173,20,0.2); }
.news-tag.neutral text { color: #faad14; font-size: 22rpx; }

.market-list { background: #ffffff; border-radius: 16rpx; overflow: hidden; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.market-header-row {
  display: flex;
  padding: 20rpx 30rpx;
  border-bottom: 1rpx solid #e8e8e8;
  font-size: 24rpx;
  color: #666;
}
.mh-col { flex: 1; }
.mh-col.center { text-align: center; }
.mh-col.right { text-align: right; }

.market-item {
  display: flex;
  align-items: center;
  padding: 24rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.market-left { flex: 1; display: flex; flex-direction: column; }
.market-symbol { font-size: 30rpx; font-weight: 600; color: #333; }
.market-volume { font-size: 22rpx; color: #999; margin-top: 4rpx; }
.market-price { flex: 1; text-align: center; font-size: 28rpx; color: #333; }
.market-change {
  flex: 1;
  text-align: right;
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
}
.up-bg { background: #e6f7ff; color: #52c41a; }
.down-bg { background: #fff1f0; color: #ff4d4f; }


/* 资产曲线图 */
.asset-curve-sub { font-size: 22rpx; color: #666; display: block; margin-top: 4rpx; }
.period-tabs { display: flex; gap: 10rpx; align-items: center; }
.period-tab {
  padding: 8rpx 20rpx; border-radius: 30rpx;
  border: 1rpx solid #d9d9d9;
}
.period-tab text { font-size: 22rpx; color: #666; }
.period-tab.active { background: #1890ff; border-color: #1890ff; }
.period-tab.active text { color: #fff; font-weight: 600; }

.asset-chart-wrap {
  position: relative;
  background: #ffffff;
  border-radius: 20rpx;
  padding: 20rpx 16rpx 10rpx;
  margin-top: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
svg { display: block; }
.ac-tooltip {
  position: absolute;
  background: rgba(255, 255, 255, 0.95);
  border: 1rpx solid #e8e8e8;
  border-radius: 12rpx;
  padding: 12rpx 18rpx;
  pointer-events: none;
  box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.1);
}
.ac-tt-date { font-size: 26rpx; font-weight: 700; color: #333; display: block; margin-bottom: 4rpx; }
.ac-tt-val { font-size: 24rpx; color: #1890ff; display: block; }



.banner-swiper {
  height: 220rpx;
  margin: 20rpx 30rpx;
  border-radius: 24rpx;
  overflow: hidden;
}
.swiper-card {
  height: 220rpx;
  border-radius: 24rpx;
  padding: 30rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  overflow: hidden;
}
.swiper-card-1 {
  background: linear-gradient(135deg, #1e3a5f, #0d2137);
  border: 1rpx solid rgba(240,180,41,0.3);
}
.swiper-card-2 {
  background: linear-gradient(135deg, #1a1a4e, #2d1b69);
  border: 1rpx solid rgba(120,80,255,0.4);
}
.swiper-badge {
  position: absolute; top: 20rpx; right: 20rpx;
  background: #f0b429; color: #000;
  font-size: 20rpx; font-weight: 700;
  padding: 6rpx 16rpx; border-radius: 20rpx;
}
.swiper-content { flex: 1; }
.swiper-title { font-size: 34rpx; font-weight: 700; color: #fff; display: block; margin-bottom: 10rpx; }
.swiper-desc { font-size: 24rpx; color: #aaa; display: block; margin-bottom: 20rpx; }
.swiper-btn { background: #f0b429; padding: 12rpx 28rpx; border-radius: 30rpx; display: inline-block; }
.swiper-btn-text { color: #000; font-size: 24rpx; font-weight: 600; }
.swiper-icon { font-size: 90rpx; margin-left: 20rpx; }

/* 公告栏 */
.notice-bar {
  display: flex;
  align-items: center;
  margin: 0 30rpx 20rpx;
  background: #fff7e6;
  border: 1rpx solid #ffd591;
  border-radius: 12rpx;
  padding: 16rpx 20rpx;
  gap: 16rpx;
}
.notice-icon-wrap {
  width: 44rpx; height: 44rpx;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.notice-icon { font-size: 30rpx; }
.notice-swiper { flex: 1; height: 44rpx; }
.notice-text { font-size: 26rpx; color: #faad14; line-height: 44rpx; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.notice-arrow { font-size: 32rpx; color: #faad14; flex-shrink: 0; }


</style>
