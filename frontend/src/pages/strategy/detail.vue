<template>
  <view class="detail-container">
    <!-- 状态栏占位 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">策略详情</text>
      <view class="fav-btn" @click="toggleFav">
        <text class="fav-icon">{{ isFav ? '★' : '☆' }}</text>
      </view>
    </view>

    <scroll-view scroll-y class="scroll-body">

      <!-- 策略基本信息卡 -->
      <view class="info-card">
        <view class="info-top">
          <view class="strategy-icon-wrap">
            <text class="strategy-icon">{{ strategy.icon }}</text>
          </view>
          <view class="info-meta">
            <text class="strategy-name">{{ strategy.name }}</text>
            <view class="tag-row">
              <view class="tag" v-for="t in (strategy.tags || []).slice(0, 3)" :key="t">
                <text>{{ t }}</text>
              </view>
              <view class="exchange-tag">
                <text>{{ strategy.exchange }}</text>
              </view>
            </view>
          </view>
          <view class="profit-block">
            <text class="profit-big">{{ strategy.profit }}</text>
            <text class="profit-sub">近7日收益</text>
          </view>
        </view>
        <view class="stats-row">
          <view class="stat-block">
            <text class="stat-val">{{ strategy.winRate }}</text>
            <text class="stat-key">胜率</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-block">
            <text class="stat-val warn">{{ strategy.maxDrawdown }}</text>
            <text class="stat-key">最大回撤</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-block">
            <text class="stat-val">{{ strategy.sharpe }}</text>
            <text class="stat-key">夏普比率</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-block">
            <text class="stat-val">{{ strategy.runCount }}</text>
            <text class="stat-key">运行次数</text>
          </view>
        </view>
      </view>

      <!-- 收益曲线图（模拟折线） -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-title">收益走势</text>
          <view class="period-tabs">
            <view
              class="period-item"
              v-for="p in periods"
              :key="p.key"
              :class="{active: currentPeriod === p.key}"
              @click="currentPeriod = p.key"
            >
              <text>{{ p.label }}</text>
            </view>
          </view>
        </view>
        <!-- SVG 折线图 -->
        <view class="chart-wrap">
          <svg width="100%" height="160" viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
            <defs>
              <linearGradient id="lineGrad" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stop-color="#f0b429" stop-opacity="0.3"/>
                <stop offset="100%" stop-color="#f0b429" stop-opacity="0"/>
              </linearGradient>
            </defs>
            <!-- 网格线 -->
            <line x1="0" y1="40" x2="340" y2="40" stroke="rgba(255,255,255,0.06)" stroke-width="1"/>
            <line x1="0" y1="80" x2="340" y2="80" stroke="rgba(255,255,255,0.06)" stroke-width="1"/>
            <line x1="0" y1="120" x2="340" y2="120" stroke="rgba(255,255,255,0.06)" stroke-width="1"/>
            <!-- 面积填充 -->
            <path :d="areaPath" fill="url(#lineGrad)"/>
            <!-- 折线 -->
            <polyline :points="chartPoints" fill="none" stroke="#f0b429" stroke-width="2.5" stroke-linejoin="round" stroke-linecap="round"/>
            <!-- 最后一个点高亮 -->
            <circle :cx="lastPoint.x" :cy="lastPoint.y" r="5" fill="#f0b429"/>
            <circle :cx="lastPoint.x" :cy="lastPoint.y" r="9" fill="none" stroke="#f0b429" stroke-width="1.5" opacity="0.5"/>
          </svg>
          <view class="chart-labels">
            <text v-for="l in chartLabels" :key="l" class="chart-label">{{ l }}</text>
          </view>
        </view>
      </view>

      <!-- 策略说明 -->
      <view class="section-card">
        <view class="section-header" @click="showDesc = !showDesc">
          <text class="section-title">策略说明</text>
          <text class="fold-icon">{{ showDesc ? '▲' : '▼' }}</text>
        </view>
        <view v-if="showDesc" class="desc-content">
          <text class="desc-text">{{ strategy.desc }}</text>
          <view class="param-list">
            <view class="param-item" v-for="p in strategy.params" :key="p.key">
              <text class="param-key">{{ p.key }}</text>
              <text class="param-val">{{ p.val }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 选择交易API -->
      <view class="section-card">
        <text class="section-title" style="display:block;margin-bottom:24rpx;">选择交易API</text>

        <!-- 无API时的提示 -->
        <view v-if="apiList.length === 0" class="no-api-tip">
          <text class="no-api-icon">🔑</text>
          <text class="no-api-text">你还没有添加交易所API</text>
          <view class="add-api-btn" @click="goAddApi">
            <text>去添加</text>
          </view>
        </view>

        <!-- API列表选择 -->
        <view v-else class="api-select-list">
          <view
            class="api-item"
            v-for="api in apiList"
            :key="api.id"
            :class="{selected: selectedApiId === api.id}"
            @click="selectedApiId = api.id"
          >
            <view class="api-item-left">
              <view class="api-exchange-dot" :style="{background: api.color}"></view>
              <view>
                <text class="api-name">{{ api.name }}</text>
                <text class="api-exchange">{{ api.exchange }}</text>
              </view>
            </view>
            <view class="api-check" v-if="selectedApiId === api.id">
              <text class="check-icon">✓</text>
            </view>
          </view>
          <view class="add-more-api" @click="goAddApi">
            <text class="add-more-icon">＋</text>
            <text class="add-more-text">新增API接口</text>
          </view>
        </view>
      </view>

      <!-- 投入设置 -->
      <view class="section-card">
        <text class="section-title" style="display:block;margin-bottom:24rpx;">投入设置</text>

        <!-- 交易类型（API 已定，不可切换） -->
        <view class="trade-type-row">
          <text class="input-label">交易类型</text>
          <view class="type-readonly">
            <text class="type-tag-text" :class="strategy.tradeType === 'futures' ? 'tag-futures' : 'tag-spot'">
              {{ strategy.tradeType === 'futures' ? '⚙ 合约交易' : '📈 现货交易' }}
            </text>
          </view>
        </view>

        <view class="input-row" style="margin-top:24rpx;">
          <text class="input-label">投入金额</text>
          <view class="input-wrap">
            <input
              class="amount-input"
              type="digit"
              v-model="investAmount"
              placeholder="请输入金额"
              placeholder-style="color:#555"
            />
            <text class="input-unit">USDT</text>
          </view>
        </view>
        <view class="min-invest-tip">
          <text>最小投入：{{ strategy.minInvest }} USDT</text>
        </view>

        <!-- 止损设置 -->
        <view class="input-row" style="margin-top:24rpx;">
          <text class="input-label">止损比例</text>
          <view class="input-wrap">
            <input
              class="amount-input"
              type="digit"
              v-model="stopLoss"
              placeholder="可选"
              placeholder-style="color:#555"
            />
            <text class="input-unit">%</text>
          </view>
        </view>
      </view>

      <!-- 底部占位 -->
      <view style="height: 160rpx;"></view>
    </scroll-view>

    <!-- 底部运行按钮 -->
    <view class="bottom-bar">
      <view class="run-info">
        <text class="run-label">投入</text>
        <text class="run-amount">{{ investAmount || '0' }} USDT</text>
      </view>
      <view
        class="run-btn"
        :class="{disabled: !canRun}"
        @click="onRun"
      >
        <text class="run-btn-text">{{ canRun ? '立即运行' : '请完善设置' }}</text>
      </view>
    </view>

  </view>
</template>

<script>
import Storage from '@/utils/storage.js'
import api from '@/utils/api.js'

// 将后端详情数据适配为详情页所需字段
function adaptDetail(raw) {
  // tags 字符串转数组
  const tagsRaw = raw.tags || ''
  const tags = typeof tagsRaw === 'string'
    ? tagsRaw.split(/[,，]/).map(t => t.trim()).filter(Boolean).slice(0, 4)
    : (Array.isArray(tagsRaw) ? tagsRaw : [])

  // 策略参数列表（从后端字段组装，后端暂无专项收益数据则显示占位）
  const params = [
    { key: '交易周期',   val: raw.cycle         || '--'   },
    { key: '最大持仓',   val: raw.maxPosition   ? raw.maxPosition + '%' : '--' },
    { key: '默认止损',   val: raw.defaultStopLoss ? raw.defaultStopLoss + '%' : '--' },
    { key: '市场类型',   val: raw.marketType    || '--'   },
    { key: '开发者',     val: raw.developer     || '--'   },
  ]

  return {
    id:          raw.id,
    name:        raw.name,
    icon:        '📊',
    tags,
    exchange:    raw.developer || 'QuantPro',
    profit:      '--%',       // 后端暂无收益数据
    winRate:     '--%',
    maxDrawdown: '--%',
    sharpe:      '--',
    runCount:    '--',
    minInvest:   raw.minInvestment ?? 100,
    desc:        raw.description || raw.remark || '暂无策略说明',
    params,
    _raw:        raw,
  }
}

export default {
  name: 'StrategyDetail',
  data() {
    return {
      statusBarHeight: 44,
      isFav: false,
      showDesc: true,
      currentPeriod: '7d',
      selectedApiId: null,
      investAmount: '',
      stopLoss: '10',
      tradeType: 'spot',
      loading: false,

      periods: [
        { key: '7d', label: '7日' },
        { key: '30d', label: '30日' },
        { key: '90d', label: '90日' }
      ],

      // 策略数据（onLoad 加载真实接口后填充）
      strategy: {
        id: 0, name: '加载中...', icon: '📊',
        tags: [], exchange: '', profit: '--%',
        winRate: '--%', maxDrawdown: '--%', sharpe: '--',
        runCount: '--', minInvest: 100,
        desc: '', params: []
      },

      // apiList 保持本地模拟（API管理功能接入后替换）
      apiList: [],

      // 收益曲线保持模拟数据（后端暂无此字段）
      chartData: {
        '7d':  [60, 55, 70, 65, 80, 75, 95],
        '30d': [50, 55, 48, 62, 70, 65, 80, 75, 88, 92, 85, 100, 95, 110, 105, 115, 108, 120, 118, 130, 125, 135, 128, 140, 132, 145, 138, 150, 142, 155],
        '90d': [40, 45, 50, 48, 55, 60, 58, 65, 70, 68, 75, 80, 78, 85, 90, 88, 95, 100, 98, 105, 110, 108, 115, 120, 118, 125, 130, 128, 135, 140, 138, 145, 150, 148, 155, 160, 158, 165, 170, 168, 175, 180, 178, 185, 190, 188, 195, 200, 195, 205, 200, 210, 205, 215, 208, 218, 212, 220, 215, 225, 218, 228, 222, 230, 224, 232, 226, 234, 228, 236, 230, 238, 232, 240, 234, 242, 236, 244, 238, 246, 240, 248, 242, 250, 244, 252, 246, 254, 248, 255]
      }
    }
  },
  computed: {
    // 根据当前周期生成折线图 points
    chartPoints() {
      const raw = this.chartData[this.currentPeriod] || []
      const n = raw.length
      if (n === 0) return ''
      const W = 340, H = 140, padT = 10, padB = 10
      const minV = Math.min(...raw)
      const maxV = Math.max(...raw)
      const range = maxV - minV || 1
      return raw.map((v, i) => {
        const x = (i / (n - 1)) * W
        const y = padT + (1 - (v - minV) / range) * (H - padT - padB)
        return `${x.toFixed(1)},${y.toFixed(1)}`
      }).join(' ')
    },
    // 面积路径
    areaPath() {
      const raw = this.chartData[this.currentPeriod] || []
      const n = raw.length
      if (n === 0) return ''
      const W = 340, H = 140, padT = 10, padB = 10
      const minV = Math.min(...raw)
      const maxV = Math.max(...raw)
      const range = maxV - minV || 1
      const pts = raw.map((v, i) => {
        const x = (i / (n - 1)) * W
        const y = padT + (1 - (v - minV) / range) * (H - padT - padB)
        return `${x.toFixed(1)},${y.toFixed(1)}`
      })
      return `M ${pts[0]} L ${pts.join(' L ')} L ${W},${H} L 0,${H} Z`
    },
    // 最后一个数据点坐标
    lastPoint() {
      const raw = this.chartData[this.currentPeriod] || []
      const n = raw.length
      if (n === 0) return { x: 0, y: 0 }
      const W = 340, H = 140, padT = 10, padB = 10
      const minV = Math.min(...raw)
      const maxV = Math.max(...raw)
      const range = maxV - minV || 1
      const v = raw[n - 1]
      return {
        x: W,
        y: padT + (1 - (v - minV) / range) * (H - padT - padB)
      }
    },
    // 图表底部时间标签
    chartLabels() {
      const map = {
        '7d': ['6天前', '5天前', '4天前', '3天前', '2天前', '昨日', '今日'],
        '30d': ['30天前', '20天前', '10天前', '今日'],
        '90d': ['90天前', '60天前', '30天前', '今日']
      }
      return map[this.currentPeriod] || []
    },
    // 是否可以运行
    canRun() {
      return this.selectedApiId !== null &&
        this.investAmount !== '' &&
        parseFloat(this.investAmount) >= this.strategy.minInvest
    }
  },
  onLoad(options) {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    if (options && options.id) {
      this.loadStrategy(options.id)
    }
    // 读取本地已绑的 API 列表
    this.apiList = Storage.get('apiList', [])
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    toggleFav() {
      this.isFav = !this.isFav
      uni.showToast({ title: this.isFav ? '已收藏' : '已取消收藏', icon: 'none' })
    },
    // ── 从真实接口加载策略详情 ─────────────────────────────
    async loadStrategy(id) {
      this.loading = true
      try {
        const raw = await api.strategies.publicDetail(id)
        this.strategy = adaptDetail(raw)
        // marketType 含"合约"则预设合约交易类型
        this.tradeType = (raw.marketType || '').includes('合约') ? 'futures' : 'spot'
        this.stopLoss = raw.defaultStopLoss ? String(raw.defaultStopLoss) : '10'
        this.investAmount = raw.params && raw.params.minInvestment
          ? String(raw.params.minInvestment)
          : '100'
      } catch (e) {
        console.error('策略详情加载失败', e)
        uni.showToast({ title: '加载失败，请返回重试', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    goAddApi() {
      uni.navigateTo({ url: '/pages/profile/strategy/add-api' })
    },
    onRun() {
      if (!this.canRun) return
      const api = this.apiList.find(a => a.id === this.selectedApiId)
      const tradeTypeLabel = this.tradeType === 'futures' ? '合约' : '现货'
      uni.showModal({
        title: '确认运行策略',
        content: `策略：${this.strategy.name}\nAPI：${api.name}\n类型：${tradeTypeLabel}\n投入：${this.investAmount} USDT`,
        confirmText: '确认运行',
        confirmColor: '#1890ff',
        success: (res) => {
          if (res.confirm) {
            // ===== 写入本地我的策略列表 =====
            const myList = Storage.get('myStrategyList', [])
            const exists = myList.find(s => s.id === this.strategy.id)
            if (!exists) {
              myList.unshift({
                id: this.strategy.id,
                name: this.strategy.name,
                icon: this.strategy.icon,
                status: 'running',
                apiName: api.name,
                exchange: api.exchange,
                type: tradeTypeLabel,
                totalReturn: parseFloat(this.strategy.profit),
                todayReturn: 0,
                invest: parseFloat(this.investAmount),
                days: 0,
                curve: [30, 30, 32, 31, 33, 32, 34]
              })
              Storage.set('myStrategyList', myList)
            }
            // 记录运行中策略ID（策略广场显示"运行中"状态）
            const runningIds = Storage.get('runningStrategyIds', [])
            if (!runningIds.includes(this.strategy.id)) {
              runningIds.push(this.strategy.id)
              Storage.set('runningStrategyIds', runningIds)
            }
            // =================================
            uni.showToast({ title: '策略已启动', icon: 'success' })
            setTimeout(() => {
              uni.switchTab({ url: '/pages/myStrategy/myStrategy' })
            }, 1200)
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
}

/* 顶部导航 */
.status-bar { background: #fff; }
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  border-bottom: 1rpx solid #e8e8e8;
}
.back-btn {
  width: 64rpx; height: 64rpx;
  display: flex; align-items: center; justify-content: center;
  background: #f0f0f0;
  border-radius: 50%;
}
.back-icon { font-size: 44rpx; color: #333; line-height: 1; margin-top: -4rpx; }
.header-title { font-size: 34rpx; font-weight: 700; color: #333; }
.fav-btn {
  width: 64rpx; height: 64rpx;
  display: flex; align-items: center; justify-content: center;
  background: #f0f0f0;
  border-radius: 50%;
}
.fav-icon { font-size: 36rpx; color: #1890ff; }

/* 滚动区 */
.scroll-body { flex: 1; }

/* 信息卡 */
.info-card {
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  margin: 0;
  padding: 30rpx 30rpx 0;
}
.info-top {
  display: flex;
  align-items: flex-start;
  margin-bottom: 30rpx;
  gap: 20rpx;
}
.strategy-icon-wrap {
  width: 88rpx; height: 88rpx;
  background: rgba(255,255,255,0.2);
  border-radius: 20rpx;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.strategy-icon { font-size: 48rpx; }
.info-meta { flex: 1; }
.strategy-name { font-size: 34rpx; font-weight: 700; color: #fff; display: block; margin-bottom: 14rpx; }
.tag-row { display: flex; flex-wrap: wrap; gap: 10rpx; }
.tag { padding: 6rpx 18rpx; background: rgba(255,255,255,0.15); border-radius: 8rpx; }
.tag text { font-size: 22rpx; color: rgba(255,255,255,0.9); }
.exchange-tag { padding: 6rpx 18rpx; background: rgba(255,255,255,0.2); border-radius: 8rpx; border: 1rpx solid rgba(255,255,255,0.3); }
.exchange-tag text { font-size: 22rpx; color: #fff; }
.profit-block { text-align: right; flex-shrink: 0; }
.profit-big { font-size: 40rpx; font-weight: 700; color: #fff; display: block; }
.profit-sub { font-size: 22rpx; color: rgba(255,255,255,0.8); display: block; }

.stats-row {
  display: flex;
  background: rgba(255,255,255,0.1);
  border-radius: 16rpx 16rpx 0 0;
  padding: 24rpx 0;
}
.stat-block { flex: 1; text-align: center; }
.stat-val { font-size: 30rpx; font-weight: 700; color: #fff; display: block; margin-bottom: 8rpx; }
.stat-val.warn { color: #ffccc7; }
.stat-key { font-size: 22rpx; color: rgba(255,255,255,0.8); display: block; }
.stat-divider { width: 1rpx; background: rgba(255,255,255,0.2); }

/* 通用卡片 */
.section-card {
  background: #fff;
  margin: 16rpx 20rpx;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}
.section-title { font-size: 30rpx; font-weight: 700; color: #333; }
.fold-icon { font-size: 24rpx; color: #999; }

/* 周期 tab */
.period-tabs { display: flex; background: #f0f0f0; border-radius: 16rpx; padding: 4rpx; }
.period-item { padding: 10rpx 24rpx; border-radius: 12rpx; font-size: 24rpx; color: #666; }
.period-item.active { background: #fff; color: #1890ff; font-weight: 600; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.1); }

/* 图表 */
.chart-wrap { width: 100%; }
.chart-labels {
  display: flex;
  justify-content: space-between;
  margin-top: 8rpx;
  padding: 0 4rpx;
}
.chart-label { font-size: 20rpx; color: #999; }

/* 策略说明 */
.desc-content { margin-top: 4rpx; }
.desc-text { font-size: 26rpx; color: #666; line-height: 1.7; display: block; margin-bottom: 20rpx; }
.param-list { background: #f9f9f9; border-radius: 12rpx; overflow: hidden; }
.param-item {
  display: flex;
  justify-content: space-between;
  padding: 18rpx 24rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.param-item:last-child { border-bottom: none; }
.param-key { font-size: 26rpx; color: #999; }
.param-val { font-size: 26rpx; color: #333; font-weight: 500; }

/* API 选择 */
.no-api-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 0;
  gap: 16rpx;
}
.no-api-icon { font-size: 60rpx; }
.no-api-text { font-size: 28rpx; color: #999; }
.add-api-btn {
  background: #1890ff;
  padding: 18rpx 50rpx;
  border-radius: 30rpx;
  margin-top: 10rpx;
}
.add-api-btn text { font-size: 28rpx; color: #fff; font-weight: 600; }

.api-select-list { display: flex; flex-direction: column; gap: 16rpx; }
.api-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 26rpx;
  border: 2rpx solid #e8e8e8;
  border-radius: 16rpx;
  transition: all 0.2s;
  background: #fff;
}
.api-item.selected {
  border-color: #1890ff;
  background: #f0f8ff;
}
.api-item-left { display: flex; align-items: center; gap: 20rpx; }
.api-exchange-dot { width: 12rpx; height: 12rpx; border-radius: 50%; flex-shrink: 0; }
.api-name { font-size: 28rpx; font-weight: 600; color: #333; display: block; margin-bottom: 6rpx; }
.api-exchange { font-size: 22rpx; color: #999; display: block; }
.api-check {
  width: 44rpx; height: 44rpx;
  background: #1890ff;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
}
.check-icon { font-size: 28rpx; color: #fff; font-weight: 700; }
.add-more-api {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  padding: 24rpx;
  border: 2rpx dashed #e8e8e8;
  border-radius: 16rpx;
  background: #fff;
}
.add-more-icon { font-size: 32rpx; color: #999; }
.add-more-text { font-size: 28rpx; color: #999; }

/* 投入设置 */
.input-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.input-label { font-size: 28rpx; color: #333; flex-shrink: 0; margin-right: 20rpx; }
.input-wrap {
  flex: 1;
  display: flex;
  align-items: center;
  background: #f9f9f9;
  border-radius: 12rpx;
  padding: 16rpx 20rpx;
}
.amount-input {
  flex: 1;
  font-size: 30rpx;
  color: #333;
  background: transparent;
}
.input-unit { font-size: 26rpx; color: #999; flex-shrink: 0; margin-left: 10rpx; }
.min-invest-tip { margin-top: 10rpx; padding-left: 4rpx; }
.min-invest-tip text { font-size: 22rpx; color: #1890ff; }


/* 底部运行栏 */
.bottom-bar {
  position: fixed;
  bottom: 0; left: 0; right: 0;
  background: #fff;
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.08);
  gap: 20rpx;
}
.run-info { flex: 1; }
.run-label { font-size: 24rpx; color: #999; display: block; }
.run-amount { font-size: 34rpx; font-weight: 700; color: #333; display: block; }
.run-btn {
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  padding: 28rpx 60rpx;
  border-radius: 40rpx;
}
.run-btn.disabled { background: #ccc; }
.run-btn-text { font-size: 30rpx; font-weight: 700; color: #fff; }

/* 交易类型选择 */
.trade-type-row {
  display: flex; align-items: center; justify-content: space-between; margin-bottom: 8rpx;
}
.type-options { display: flex; gap: 16rpx; }
.type-item {
  padding: 14rpx 36rpx; border-radius: 12rpx;
  border: 2rpx solid #e8e8e8;
  font-size: 26rpx; color: #666; background: #fff;
}
.type-item.active { border-color: #1890ff; background: #e6f7ff; color: #1890ff; font-weight: 600; }
.futures-type.active { border-color: #fa8c16; background: #fff7e6; color: #fa8c16; }
.type-readonly { display: flex; align-items: center; }
.type-tag-text { padding: 8rpx 20rpx; border-radius: 8rpx; font-size: 24rpx; }
.tag-futures { background: rgba(245,108,108,0.12); color: #f56c6c; }
.tag-spot { background: rgba(24,144,255,0.12); color: #1890ff; }
</style>
