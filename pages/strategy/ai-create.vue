<template>
  <view class="page">
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="nav-bar">
      <view class="nav-back" @click="goBack">
        <text class="nav-back-icon">‹</text>
      </view>
      <text class="nav-title">AI 策略生成</text>
      <view class="nav-right-placeholder"></view>
    </view>

    <!-- Step 指示器 -->
    <view class="step-bar">
      <view class="step-item" :class="{active: step >= 1, done: step > 1}">
        <view class="step-dot"><text class="step-num">{{ step > 1 ? '✓' : '1' }}</text></view>
        <text class="step-label">填写需求</text>
      </view>
      <view class="step-line" :class="{active: step > 1}"></view>
      <view class="step-item" :class="{active: step >= 2, done: step > 2}">
        <view class="step-dot"><text class="step-num">{{ step > 2 ? '✓' : '2' }}</text></view>
        <text class="step-label">AI 生成中</text>
      </view>
      <view class="step-line" :class="{active: step > 2}"></view>
      <view class="step-item" :class="{active: step >= 3}">
        <view class="step-dot"><text class="step-num">3</text></view>
        <text class="step-label">策略结果</text>
      </view>
    </view>

    <scroll-view scroll-y class="scroll-body" :style="{height: scrollH + 'px'}">

      <!-- ===== Step 1: 表单 ===== -->
      <view v-if="step === 1" class="content-area">

        <!-- 顶部说明卡 -->
        <view class="intro-card">
          <view class="intro-icon-wrap">
            <text class="intro-icon">🤖</text>
          </view>
          <view class="intro-text">
            <text class="intro-title">AI 量化策略生成器</text>
            <text class="intro-sub">描述你的交易想法，OpenCraw 大模型为你定制专属量化策略</text>
          </view>
        </view>

        <!-- 交易对选择 -->
        <view class="form-section">
          <text class="form-label">交易标的</text>
          <view class="coin-grid">
            <view
              v-for="coin in coinOptions"
              :key="coin"
              class="coin-tag"
              :class="{selected: selectedCoins.includes(coin)}"
              @click="toggleCoin(coin)"
            >
              <text class="coin-tag-text">{{ coin }}</text>
            </view>
            <!-- 添加自定义交易对按钮 -->
            <view
              v-if="!showAddCoinInput"
              class="coin-tag add-coin-btn"
              @click="showAddCoinInput = true"
            >
              <text class="coin-tag-text">+ 添加</text>
            </view>
            <!-- 自定义交易对输入框 -->
            <view v-if="showAddCoinInput" class="coin-tag-input-wrap">
              <input
                class="coin-tag-input"
                v-model="newCoinSymbol"
                placeholder="如：DOGE/USDT"
                @confirm="addCustomCoin"
                @blur="hideAddCoinInput"
                maxlength="20"
                focus
              />
            </view>
          </view>
          <text class="form-hint">最多选 3 个交易对</text>
        </view>

        <!-- 策略风格 -->
        <view class="form-section">
          <text class="form-label">策略风格</text>
          <view class="radio-list">
            <view
              v-for="s in styleOptions"
              :key="s.key"
              class="radio-item"
              :class="{selected: form.style === s.key}"
              @click="form.style = s.key"
            >
              <view class="radio-dot" :class="{selected: form.style === s.key}"></view>
              <view class="radio-content">
                <text class="radio-label">{{ s.name }}</text>
                <text class="radio-desc">{{ s.desc }}</text>
              </view>
              <text class="radio-tag" :style="{color: s.color, borderColor: s.color + '55', background: s.color + '15'}">{{ s.tag }}</text>
            </view>
          </view>
        </view>

        <!-- 风险等级 -->
        <view class="form-section">
          <text class="form-label">风险承受能力</text>
          <view class="risk-tabs">
            <view
              v-for="r in riskOptions"
              :key="r.key"
              class="risk-tab"
              :class="{selected: form.risk === r.key}"
              :style="form.risk === r.key ? {background: r.color, borderColor: r.color} : {}"
              @click="form.risk = r.key"
            >
              <text class="risk-tab-icon">{{ r.icon }}</text>
              <text class="risk-tab-text">{{ r.name }}</text>
            </view>
          </view>
        </view>

        <!-- 投入资金 -->
        <view class="form-section">
          <text class="form-label">预计投入资金（USDT）</text>
          <view class="amount-presets">
            <view
              v-for="amt in amountPresets"
              :key="amt"
              class="amount-preset"
              :class="{selected: form.amount === amt}"
              @click="form.amount = amt; customAmount = ''"
            >
              <text>{{ amt.toLocaleString() }}</text>
            </view>
          </view>
          <view class="amount-custom-wrap">
            <text class="amount-custom-label">自定义：</text>
            <input
              class="amount-input"
              type="digit"
              v-model="customAmount"
              placeholder="输入金额"
              placeholder-style="color:#555"
              @input="onCustomAmount"
            />
            <text class="amount-unit">USDT</text>
          </view>
        </view>

        <!-- 附加说明 -->
        <view class="form-section">
          <text class="form-label">补充说明（选填）</text>
          <textarea
            class="remark-input"
            v-model="form.remark"
            placeholder="例如：偏好做多、不做杠杆、避开凌晨交易时段..."
            placeholder-style="color:#444"
            maxlength="200"
            :auto-height="false"
          />
          <text class="char-count">{{ form.remark.length }}/200</text>
        </view>

        <!-- 生成按钮 -->
        <view class="generate-btn" :class="{disabled: !canGenerate}" @click="onGenerate">
          <text class="generate-icon">⚡</text>
          <text class="generate-text">AI 生成策略</text>
        </view>
        <text class="generate-note">通常需要 5~10 秒，请耐心等待</text>

      </view>

      <!-- ===== Step 2: 生成中 ===== -->
      <view v-if="step === 2" class="generating-area">
        <view class="gen-animation-wrap">
          <view class="gen-ring gen-ring-1"></view>
          <view class="gen-ring gen-ring-2"></view>
          <view class="gen-ring gen-ring-3"></view>
          <view class="gen-center">
            <text class="gen-center-icon">🤖</text>
          </view>
        </view>

        <text class="gen-title">OpenCraw 正在分析...</text>

        <!-- 流式打字输出 -->
        <view class="gen-log-card">
          <text class="gen-log-text">{{ genLog }}</text>
          <text class="cursor-blink">▌</text>
        </view>

        <!-- 进度条 -->
        <view class="gen-progress-wrap">
          <view class="gen-progress-bar">
            <view class="gen-progress-fill" :style="{width: genProgress + '%'}"></view>
          </view>
          <text class="gen-progress-text">{{ genProgress }}%</text>
        </view>

        <!-- 步骤列表 -->
        <view class="gen-steps">
          <view v-for="(s, i) in genSteps" :key="i" class="gen-step-item">
            <text class="gen-step-icon">{{ s.done ? '✅' : (s.doing ? '⏳' : '⬜') }}</text>
            <text class="gen-step-text" :class="{done: s.done, doing: s.doing}">{{ s.text }}</text>
          </view>
        </view>
      </view>

      <!-- ===== Step 3: 结果卡片 ===== -->
      <view v-if="step === 3" class="result-area">

        <!-- 结果头部 -->
        <view class="result-header">
          <view class="result-success-icon">✅</view>
          <text class="result-title">策略生成完成</text>
          <text class="result-sub">AI 已为你定制专属量化策略，点击下方运行即可启动</text>
        </view>

        <!-- 策略信息卡 -->
        <view class="strategy-card">
          <view class="sc-top">
            <view class="sc-tag-row">
              <view class="sc-type-tag">
                <text>{{ result.typeLabel }}</text>
              </view>
              <view class="sc-ai-badge">
                <text class="sc-ai-icon">🤖</text>
                <text class="sc-ai-text">AI 生成</text>
              </view>
            </view>
            <text class="sc-name">{{ result.name }}</text>
            <text class="sc-desc">{{ result.desc }}</text>
          </view>

          <!-- 核心指标 -->
          <view class="sc-metrics">
            <view class="sc-metric-item">
              <text class="sc-metric-val gain">{{ result.expectedReturn }}</text>
              <text class="sc-metric-label">预期月化</text>
            </view>
            <view class="sc-metric-divider"></view>
            <view class="sc-metric-item">
              <text class="sc-metric-val">{{ result.winRate }}</text>
              <text class="sc-metric-label">回测胜率</text>
            </view>
            <view class="sc-metric-divider"></view>
            <view class="sc-metric-item">
              <text class="sc-metric-val loss">{{ result.maxDrawdown }}</text>
              <text class="sc-metric-label">最大回撤</text>
            </view>
            <view class="sc-metric-divider"></view>
            <view class="sc-metric-item">
              <text class="sc-metric-val">{{ result.sharpe }}</text>
              <text class="sc-metric-label">夏普比率</text>
            </view>
          </view>

          <!-- 策略参数 -->
          <view class="sc-params">
            <text class="sc-params-title">策略参数</text>
            <view class="sc-param-grid">
              <view v-for="(p, i) in result.params" :key="i" class="sc-param-item">
                <text class="sc-param-key">{{ p.key }}</text>
                <text class="sc-param-val">{{ p.val }}</text>
              </view>
            </view>
          </view>

          <!-- 策略逻辑说明 -->
          <view class="sc-logic">
            <text class="sc-logic-title">策略逻辑</text>
            <text class="sc-logic-text">{{ result.logic }}</text>
          </view>

          <!-- 风险提示 -->
          <view class="sc-risk-tip">
            <text class="sc-risk-icon">⚠️</text>
            <text class="sc-risk-text">{{ result.riskTip }}</text>
          </view>
        </view>

        <!-- 回测曲线 -->
        <view class="backtest-section">
          <view class="backtest-header">
            <text class="backtest-title">近90日回测净值曲线</text>
            <view class="backtest-badge">
              <text>模拟回测</text>
            </view>
          </view>
          <view class="backtest-chart">
            <svg :width="btChartW" :height="btChartH" :viewBox="`0 0 ${btChartW} ${btChartH}`">
              <defs>
                <linearGradient id="btGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stop-color="#f0b429" stop-opacity="0.3"/>
                  <stop offset="100%" stop-color="#f0b429" stop-opacity="0"/>
                </linearGradient>
              </defs>
              <polygon :points="btFillPoints" fill="url(#btGrad)"/>
              <polyline :points="btLinePoints" fill="none" stroke="#f0b429" stroke-width="2.5" stroke-linejoin="round" stroke-linecap="round"/>
              <line v-for="(y, i) in btGridYs" :key="i" :x1="btPad" :y1="y" :x2="btChartW - 8" :y2="y"
                stroke="rgba(255,255,255,0.05)" stroke-width="1"/>
            </svg>
          </view>
        </view>

        <!-- 操作按钮 -->
        <view class="result-actions">
          <view class="action-btn-run" @click="onRun">
            <text class="action-icon">▶</text>
            <text class="action-text">立即运行此策略</text>
          </view>
          <view class="action-btn-row">
            <view class="action-btn-sec" @click="onRegenerate">
              <text>重新生成</text>
            </view>
            <view class="action-btn-sec" @click="onSave">
              <text>收藏策略</text>
            </view>
          </view>
        </view>

      </view>

    </scroll-view>

    <!-- API 选择 & 运行弹窗 -->
    <view v-if="showRunModal" class="modal-mask" @click.self="showRunModal = false">
      <view class="modal-panel">
        <text class="modal-title">选择 API 并启动</text>

        <text class="modal-section-label">选择交易所 API</text>
        <view class="api-list">
          <view
            v-for="api in mockApis"
            :key="api.id"
            class="api-item"
            :class="{selected: selectedApi === api.id}"
            @click="selectedApi = api.id"
          >
            <view class="api-item-left">
              <view class="api-dot" :style="{background: api.color}"></view>
              <view>
                <text class="api-name">{{ api.name }}</text>
                <text class="api-key-text">{{ api.keyMask }}</text>
              </view>
            </view>
            <view class="api-radio" :class="{checked: selectedApi === api.id}">
              <view v-if="selectedApi === api.id" class="api-radio-inner"></view>
            </view>
          </view>
        </view>

        <text class="modal-section-label">投入资金</text>
        <view class="invest-row">
          <input class="invest-input" type="digit" v-model="investAmount" placeholder="输入金额"/>
          <text class="invest-unit">USDT</text>
        </view>

        <view class="modal-confirm-btn" @click="onConfirmRun">
          <text>确认运行</text>
        </view>
        <view class="modal-cancel-btn" @click="showRunModal = false">
          <text>取消</text>
        </view>
      </view>
    </view>

  </view>
</template>

<script>
const GEN_LOGS = [
  '正在解析交易需求...',
  '分析历史行情数据（BTC 近 365 日）...',
  '匹配最优策略模型...',
  '运行参数优化（遗传算法 x 1200 代）...',
  '回测验证 —— 准确率 91.3%...',
  '生成策略参数与风险评估...',
  '策略生成完成 ✓'
]

const GEN_STEPS_INIT = [
  { text: '解析交易需求', done: false, doing: false },
  { text: '行情数据分析', done: false, doing: false },
  { text: '策略模型匹配', done: false, doing: false },
  { text: '参数优化回测', done: false, doing: false },
  { text: '风险评估', done: false, doing: false },
  { text: '生成策略报告', done: false, doing: false }
]

export default {
  name: 'AiCreate',
  data() {
    return {
      statusBarHeight: 44,
      scrollH: 600,
      step: 1, // 1=表单 2=生成中 3=结果

      // 表单数据
      coinOptions: ['BTC/USDT', 'ETH/USDT', 'SOL/USDT', 'BNB/USDT', 'DOGE/USDT', 'XRP/USDT'],
      selectedCoins: ['BTC/USDT'],
      styleOptions: [
        { key: 'trend', name: '趋势跟踪', desc: '捕捉中长期趋势，适合震荡少的行情', tag: '稳健', color: '#4d9bff' },
        { key: 'grid', name: '网格交易', desc: '区间震荡反复买低卖高，适合横盘行情', tag: '高频', color: '#f0b429' },
        { key: 'momentum', name: '动量策略', desc: '追涨杀跌，捕捉短期爆发行情', tag: '激进', color: '#ff6b35' },
        { key: 'mean_rev', name: '均值回归', desc: '偏离均值时反向操作，统计套利思路', tag: '量化', color: '#7c5cff' }
      ],
      riskOptions: [
        { key: 'low', name: '保守', icon: '🛡️', color: '#4d9bff' },
        { key: 'mid', name: '均衡', icon: '⚖️', color: '#f0b429' },
        { key: 'high', name: '激进', icon: '🔥', color: '#ff4d4f' }
      ],
      amountPresets: [500, 1000, 3000, 5000],
      form: {
        style: 'trend',
        risk: 'mid',
        amount: 1000,
        remark: ''
      },
      customAmount: '',
      showAddCoinInput: false,
      newCoinSymbol: '',

      // 生成阶段
      genLog: '',
      genProgress: 0,
      genSteps: JSON.parse(JSON.stringify(GEN_STEPS_INIT)),
      genTimer: null,

      // 结果
      result: null,
      btChartW: 640, btChartH: 140,
      btPad: 8,
      btData: [],

      // 运行弹窗
      showRunModal: false,
      selectedApi: 'api1',
      investAmount: '1000',
      mockApis: [
        { id: 'api1', name: 'Binance 主账户', keyMask: 'aK8x...3f9z', color: '#f0b429' },
        { id: 'api2', name: 'OKX 现货', keyMask: 'oKu2...7g1h', color: '#4d9bff' },
        { id: 'api3', name: 'Bybit 合约', keyMask: 'bY5p...2c4w', color: '#7c5cff' }
      ]
    }
  },

  computed: {
    canGenerate() {
      return this.selectedCoins.length > 0 && this.form.style && this.form.risk && (this.form.amount > 0 || Number(this.customAmount) > 0)
    },
    btMinVal() { return this.btData.length ? Math.min(...this.btData) * 0.98 : 0 },
    btMaxVal() { return this.btData.length ? Math.max(...this.btData) * 1.01 : 1 },
    btLinePoints() {
      if (!this.btData.length) return ''
      const n = this.btData.length
      const w = this.btChartW - this.btPad * 2
      const h = this.btChartH - 16
      return this.btData.map((v, i) => {
        const x = this.btPad + w * i / (n - 1)
        const y = 8 + h - h * (v - this.btMinVal) / (this.btMaxVal - this.btMinVal)
        return `${x},${y}`
      }).join(' ')
    },
    btFillPoints() {
      if (!this.btData.length) return ''
      const n = this.btData.length
      const w = this.btChartW - this.btPad * 2
      const h = this.btChartH - 16
      const pts = this.btData.map((v, i) => {
        const x = this.btPad + w * i / (n - 1)
        const y = 8 + h - h * (v - this.btMinVal) / (this.btMaxVal - this.btMinVal)
        return `${x},${y}`
      }).join(' ')
      const lastX = this.btPad + w
      const bottom = 8 + h
      return `${this.btPad},${bottom} ${pts} ${lastX},${bottom}`
    },
    btGridYs() {
      const h = this.btChartH - 16
      return [8, 8 + h / 2, 8 + h]
    }
  },

  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    const ratio = info.windowWidth / 750
    this.scrollH = info.windowHeight - (this.statusBarHeight + 44 + 60) * ratio
    this.btChartW = Math.round((750 - 80) * ratio)
    this.btChartH = Math.round(140 * ratio)
    this.btPad = Math.round(8 * ratio)
  },

  beforeDestroy() {
    if (this.genTimer) clearInterval(this.genTimer)
  },

  methods: {
    goBack() { uni.navigateBack() },

    toggleCoin(coin) {
      const idx = this.selectedCoins.indexOf(coin)
      if (idx >= 0) {
        this.selectedCoins.splice(idx, 1)
      } else {
        if (this.selectedCoins.length >= 3) {
          uni.showToast({ title: '最多选 3 个', icon: 'none' })
          return
        }
        this.selectedCoins.push(coin)
      }
    },

    onCustomAmount(e) {
      const val = Number(e.detail.value)
      if (!isNaN(val) && val > 0) {
        this.form.amount = val
      }
    },

    addCustomCoin() {
      const symbol = this.newCoinSymbol.trim().toUpperCase()
      if (!symbol) {
        uni.showToast({ title: '请输入交易对', icon: 'none' })
        return
      }
      if (!symbol.includes('/')) {
        uni.showToast({ title: '格式错误，如：DOGE/USDT', icon: 'none' })
        return
      }
      if (this.coinOptions.includes(symbol)) {
        uni.showToast({ title: '该交易对已存在', icon: 'none' })
        return
      }

      this.coinOptions.push(symbol)
      this.selectedCoins.push(symbol)
      this.newCoinSymbol = ''
      this.showAddCoinInput = false
      uni.showToast({ title: '添加成功', icon: 'success' })
    },

    hideAddCoinInput() {
      setTimeout(() => {
        this.showAddCoinInput = false
        this.newCoinSymbol = ''
      }, 200)
    },

    onGenerate() {
      if (!this.canGenerate) return
      this.step = 2
      this.genLog = ''
      this.genProgress = 0
      this.genSteps = JSON.parse(JSON.stringify(GEN_STEPS_INIT))

      let logIdx = 0
      let stepIdx = 0
      let charIdx = 0
      const totalDuration = 8000
      const progressTick = 80

      // 进度条
      const progressTimer = setInterval(() => {
        if (this.genProgress < 95) {
          this.genProgress = Math.min(95, this.genProgress + Math.random() * 3)
        }
      }, progressTick)

      // 步骤推进
      const stepTimer = setInterval(() => {
        if (stepIdx < this.genSteps.length) {
          if (stepIdx > 0) {
            this.genSteps[stepIdx - 1].done = true
            this.genSteps[stepIdx - 1].doing = false
          }
          this.genSteps[stepIdx].doing = true
          stepIdx++
        }
      }, totalDuration / this.genSteps.length)

      // 流式打字
      const target = GEN_LOGS.join('\n')
      const typeTimer = setInterval(() => {
        if (charIdx < target.length) {
          this.genLog = target.substring(0, charIdx + 1)
          charIdx++
        }
      }, totalDuration / target.length)

      // 完成
      setTimeout(() => {
        clearInterval(progressTimer)
        clearInterval(stepTimer)
        clearInterval(typeTimer)
        this.genSteps.forEach(s => { s.done = true; s.doing = false })
        this.genProgress = 100
        this.genLog = target

        setTimeout(() => {
          this.buildResult()
          this.step = 3
        }, 400)
      }, totalDuration)
    },

    buildResult() {
      const styleMap = {
        trend: { name: 'AI趋势跟踪-BTC精英版', typeLabel: '趋势跟踪', return: '+18.3%', winRate: '67.2%', drawdown: '-8.4%', sharpe: '2.31' },
        grid: { name: 'AI网格套利-BTC震荡版', typeLabel: '网格交易', return: '+12.7%', winRate: '81.5%', drawdown: '-4.1%', sharpe: '3.08' },
        momentum: { name: 'AI动量爆破-高频版', typeLabel: '动量策略', return: '+26.9%', winRate: '54.3%', drawdown: '-15.2%', sharpe: '1.72' },
        mean_rev: { name: 'AI均值回归-统计套利版', typeLabel: '均值回归', return: '+14.1%', winRate: '72.8%', drawdown: '-6.3%', sharpe: '2.67' }
      }
      const s = styleMap[this.form.style]
      const coins = this.selectedCoins.join('/')

      this.result = {
        name: s.name,
        typeLabel: s.typeLabel,
        desc: `基于 ${coins} 历史行情，结合 RSI、MACD、布林带多维指标共振，${this.form.risk === 'low' ? '保守仓位控制' : this.form.risk === 'high' ? '激进仓位追涨' : '均衡仓位管理'}，自动识别趋势方向执行买卖信号。`,
        expectedReturn: s.return,
        winRate: s.winRate,
        maxDrawdown: s.drawdown,
        sharpe: s.sharpe,
        params: [
          { key: '交易对', val: coins },
          { key: '时间周期', val: '1H' },
          { key: '止损比例', val: this.form.risk === 'low' ? '3%' : this.form.risk === 'high' ? '8%' : '5%' },
          { key: '止盈比例', val: this.form.risk === 'low' ? '6%' : this.form.risk === 'high' ? '20%' : '12%' },
          { key: '单笔仓位', val: this.form.risk === 'high' ? '30%' : '15%' },
          { key: '最大持仓', val: '3 单' }
        ],
        logic: `当 RSI(14) 从超卖区域（<30）向上穿越 + MACD 金叉 + 价格站上 EMA20 三条件同时满足时开多仓；RSI 超买区域（>70）或价格跌破 EMA20 时平仓。交易时段优先选择亚欧盘重叠段（UTC 8:00-16:00），规避流动性差的深夜时段。`,
        riskTip: '以上数据基于历史回测，不代表未来收益。市场存在不可预测风险，请量力而为，切勿超额投入。'
      }

      this.investAmount = String(this.form.amount)

      // 构造回测曲线（90个点）
      let v = 10000
      const data = [v]
      for (let i = 1; i < 90; i++) {
        const delta = (Math.random() - 0.42) * 300
        v = Math.max(8000, v + delta)
        data.push(v)
      }
      // 末尾稍微拉高，符合「正收益」感觉
      data[89] = data[0] * (1 + parseFloat(s.return) / 100)
      this.btData = data
    },

    onRegenerate() {
      this.step = 1
      this.result = null
      this.btData = []
    },

    onSave() {
      uni.showToast({ title: '已收藏到策略库', icon: 'success' })
    },

    onRun() {
      this.showRunModal = true
    },

    onConfirmRun() {
      if (!this.selectedApi) {
        uni.showToast({ title: '请选择 API', icon: 'none' })
        return
      }
      const amount = Number(this.investAmount)
      if (!amount || amount < 100) {
        uni.showToast({ title: '最低投入 100 USDT', icon: 'none' })
        return
      }
      this.showRunModal = false
      uni.showLoading({ title: '启动中...' })
      setTimeout(() => {
        uni.hideLoading()
        uni.showToast({ title: '策略已启动！', icon: 'success' })
        setTimeout(() => {
          uni.switchTab({ url: '/pages/myStrategy/myStrategy' })
        }, 1200)
      }, 1500)
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; color: #333; }
.status-bar { background: #fff; }

/* 导航 */
.nav-bar {
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 30rpx; height: 88rpx;
  background: #fff; border-bottom: 1rpx solid #e8e8e8;
}
.nav-back { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.nav-back-icon { font-size: 50rpx; color: #333; line-height: 1; }
.nav-title { font-size: 34rpx; font-weight: 700; color: #333; }
.nav-right-placeholder { width: 60rpx; }

/* Step 指示器 */
.step-bar {
  display: flex; align-items: center; justify-content: center;
  padding: 20rpx 40rpx 30rpx; gap: 0;
  background: #fff;
}
.step-item { display: flex; flex-direction: column; align-items: center; gap: 10rpx; }
.step-dot {
  width: 52rpx; height: 52rpx; border-radius: 50%;
  background: #f0f0f0;
  border: 2rpx solid #d9d9d9;
  display: flex; align-items: center; justify-content: center;
  transition: all 0.3s;
}
.step-item.active .step-dot { background: #1890ff; border-color: #1890ff; }
.step-item.done .step-dot { background: #52c41a; border-color: #52c41a; }
.step-num { font-size: 22rpx; font-weight: 700; color: #999; }
.step-item.active .step-num, .step-item.done .step-num { color: #fff; }
.step-label { font-size: 20rpx; color: #666; }
.step-item.active .step-label { color: #1890ff; font-weight: 600; }
.step-line {
  flex: 1; height: 2rpx; background: #e8e8e8;
  margin: 0 12rpx; margin-bottom: 28rpx; min-width: 60rpx;
}
.step-line.active { background: #1890ff; }

/* 滚动区 */
.scroll-body { background: #f5f7fa; }

/* ---- Step 1 表单 ---- */
.content-area { padding: 0 30rpx 60rpx; }

.intro-card {
  display: flex; align-items: center; gap: 24rpx;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border: 1rpx solid rgba(24,144,255,0.3);
  border-radius: 20rpx; padding: 28rpx;
  margin-bottom: 30rpx;
}
.intro-icon-wrap {
  width: 80rpx; height: 80rpx; border-radius: 20rpx;
  background: rgba(255,255,255,0.2);
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.intro-icon { font-size: 40rpx; }
.intro-text { flex: 1; }
.intro-title { font-size: 28rpx; font-weight: 700; color: #fff; display: block; margin-bottom: 8rpx; }
.intro-sub { font-size: 22rpx; color: rgba(255,255,255,0.9); line-height: 1.5; }

.form-section { margin-bottom: 36rpx; }
.form-label { font-size: 26rpx; font-weight: 600; color: #333; display: block; margin-bottom: 16rpx; }
.form-hint { font-size: 22rpx; color: #999; margin-top: 10rpx; display: block; }

/* 交易对 */
.coin-grid { display: flex; flex-wrap: wrap; gap: 16rpx; }
.coin-tag {
  padding: 14rpx 28rpx; border-radius: 30rpx;
  border: 1rpx solid #e8e8e8;
  background: #fff;
}
.coin-tag.selected { background: #e6f7ff; border-color: #1890ff; }
.coin-tag-text { font-size: 24rpx; color: #666; }
.coin-tag.selected .coin-tag-text { color: #1890ff; font-weight: 600; }
.coin-tag.add-coin-btn {
  border-style: dashed;
  border-color: #1890ff;
  background: transparent;
}
.coin-tag.add-coin-btn .coin-tag-text {
  color: #1890ff;
}
.coin-tag-input-wrap {
  padding: 14rpx 28rpx;
  border-radius: 30rpx;
  border: 1rpx solid #1890ff;
  background: #fff;
}
.coin-tag-input {
  width: 180rpx;
  font-size: 24rpx;
  color: #333;
  background: transparent;
}

/* 策略风格 */
.radio-list { display: flex; flex-direction: column; gap: 16rpx; }
.radio-item {
  display: flex; align-items: center; gap: 20rpx;
  background: #fff; border: 1rpx solid #e8e8e8;
  border-radius: 16rpx; padding: 24rpx;
}
.radio-item.selected { border-color: #1890ff; background: #f0f8ff; }
.radio-dot {
  width: 36rpx; height: 36rpx; border-radius: 50%;
  border: 2rpx solid #d9d9d9; flex-shrink: 0;
  background: transparent;
}
.radio-dot.selected { background: #1890ff; border-color: #1890ff; }
.radio-content { flex: 1; }
.radio-label { font-size: 28rpx; font-weight: 600; color: #333; display: block; margin-bottom: 6rpx; }
.radio-desc { font-size: 22rpx; color: #999; }
.radio-tag {
  padding: 6rpx 16rpx; border-radius: 8rpx; border: 1rpx solid;
  font-size: 20rpx; flex-shrink: 0;
}

/* 风险等级 */
.risk-tabs { display: flex; gap: 16rpx; }
.risk-tab {
  flex: 1; display: flex; flex-direction: column; align-items: center; gap: 10rpx;
  padding: 24rpx 0; border-radius: 16rpx;
  border: 1rpx solid #e8e8e8; background: #fff;
}
.risk-tab-icon { font-size: 40rpx; }
.risk-tab-text { font-size: 24rpx; color: #666; }
.risk-tab.selected .risk-tab-text { color: #333; font-weight: 700; }

/* 金额 */
.amount-presets { display: flex; gap: 16rpx; margin-bottom: 16rpx; }
.amount-preset {
  flex: 1; padding: 20rpx 0; text-align: center;
  border-radius: 12rpx; border: 1rpx solid #e8e8e8;
  font-size: 26rpx; color: #666; background: #fff;
}
.amount-preset.selected { background: #e6f7ff; border-color: #1890ff; color: #1890ff; font-weight: 700; }
.amount-custom-wrap {
  display: flex; align-items: center; gap: 16rpx;
  background: #fff; border: 1rpx solid #e8e8e8;
  border-radius: 12rpx; padding: 20rpx 24rpx;
}
.amount-custom-label { font-size: 26rpx; color: #999; flex-shrink: 0; }
.amount-input { flex: 1; font-size: 28rpx; color: #333; background: transparent; }
.amount-unit { font-size: 24rpx; color: #999; flex-shrink: 0; }

/* 备注 */
.remark-input {
  width: 100%; min-height: 160rpx; background: #fff;
  border: 1rpx solid #e8e8e8; border-radius: 16rpx;
  padding: 24rpx; font-size: 26rpx; color: #333; box-sizing: border-box;
}
.char-count { font-size: 22rpx; color: #999; text-align: right; display: block; margin-top: 8rpx; }

/* 生成按钮 */
.generate-btn {
  display: flex; align-items: center; justify-content: center; gap: 16rpx;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 18rpx; padding: 36rpx 0; margin-top: 10rpx;
}
.generate-btn.disabled { opacity: 0.4; }
.generate-icon { font-size: 36rpx; }
.generate-text { font-size: 34rpx; font-weight: 700; color: #fff; }
.generate-note { font-size: 22rpx; color: #999; text-align: center; display: block; margin-top: 16rpx; }

/* ---- Step 2 生成中 ---- */
.generating-area { padding: 60rpx 40rpx; display: flex; flex-direction: column; align-items: center; }
.gen-animation-wrap {
  position: relative; width: 200rpx; height: 200rpx;
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 40rpx;
}
.gen-ring {
  position: absolute; border-radius: 50%;
  border: 2rpx solid rgba(24,144,255,0.3);
  animation: ringPulse 2s ease-in-out infinite;
}
.gen-ring-1 { width: 200rpx; height: 200rpx; animation-delay: 0s; }
.gen-ring-2 { width: 160rpx; height: 160rpx; animation-delay: 0.3s; border-color: rgba(24,144,255,0.5); }
.gen-ring-3 { width: 120rpx; height: 120rpx; animation-delay: 0.6s; border-color: rgba(24,144,255,0.7); }
@keyframes ringPulse {
  0%, 100% { transform: scale(1); opacity: 0.6; }
  50% { transform: scale(1.08); opacity: 1; }
}
.gen-center {
  width: 80rpx; height: 80rpx; background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 50%; display: flex; align-items: center; justify-content: center;
}
.gen-center-icon { font-size: 40rpx; }

.gen-title { font-size: 32rpx; font-weight: 700; color: #333; margin-bottom: 30rpx; }

.gen-log-card {
  width: 100%; background: #fff; border: 1rpx solid #e8e8e8;
  border-radius: 16rpx; padding: 24rpx; margin-bottom: 30rpx; min-height: 160rpx;
}
.gen-log-text { font-size: 22rpx; color: #666; line-height: 1.8; white-space: pre-line; font-family: monospace; }
.cursor-blink { font-size: 26rpx; color: #1890ff; animation: blink 0.8s step-start infinite; }
@keyframes blink { 0%, 100% { opacity: 1; } 50% { opacity: 0; } }

.gen-progress-wrap { width: 100%; display: flex; align-items: center; gap: 20rpx; margin-bottom: 30rpx; }
.gen-progress-bar { flex: 1; height: 8rpx; background: #f0f0f0; border-radius: 4rpx; overflow: hidden; }
.gen-progress-fill { height: 100%; background: linear-gradient(90deg, #1890ff, #40a9ff); border-radius: 4rpx; transition: width 0.3s; }
.gen-progress-text { font-size: 24rpx; color: #1890ff; font-weight: 700; flex-shrink: 0; }

.gen-steps { width: 100%; display: flex; flex-direction: column; gap: 20rpx; }
.gen-step-item { display: flex; align-items: center; gap: 20rpx; }
.gen-step-icon { font-size: 28rpx; flex-shrink: 0; }
.gen-step-text { font-size: 26rpx; color: #666; }
.gen-step-text.doing { color: #1890ff; font-weight: 600; }
.gen-step-text.done { color: #52c41a; }

/* ---- Step 3 结果 ---- */
.result-area { padding: 0 30rpx 80rpx; }
.result-header { display: flex; flex-direction: column; align-items: center; padding: 30rpx 0 36rpx; }
.result-success-icon { font-size: 80rpx; margin-bottom: 16rpx; }
.result-title { font-size: 36rpx; font-weight: 800; color: #333; margin-bottom: 12rpx; }
.result-sub { font-size: 24rpx; color: #999; text-align: center; }

.strategy-card {
  background: #fff; border: 1rpx solid #e8e8e8;
  border-radius: 24rpx; overflow: hidden; margin-bottom: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.sc-top { padding: 28rpx 28rpx 0; }
.sc-tag-row { display: flex; align-items: center; gap: 16rpx; margin-bottom: 16rpx; }
.sc-type-tag {
  background: #e6f7ff; border: 1rpx solid rgba(24,144,255,0.3);
  border-radius: 8rpx; padding: 6rpx 18rpx;
  font-size: 22rpx; color: #1890ff;
}
.sc-ai-badge {
  display: flex; align-items: center; gap: 8rpx;
  background: rgba(124,92,255,0.1); border: 1rpx solid rgba(124,92,255,0.3);
  border-radius: 8rpx; padding: 6rpx 16rpx;
}
.sc-ai-icon { font-size: 22rpx; }
.sc-ai-text { font-size: 22rpx; color: #7c5cff; }
.sc-name { font-size: 32rpx; font-weight: 800; color: #333; display: block; margin-bottom: 12rpx; }
.sc-desc { font-size: 24rpx; color: #999; line-height: 1.6; display: block; padding-bottom: 24rpx; border-bottom: 1rpx solid #f0f0f0; }

.sc-metrics {
  display: flex; align-items: center;
  padding: 24rpx 28rpx; border-bottom: 1rpx solid #f0f0f0;
}
.sc-metric-item { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8rpx; }
.sc-metric-val { font-size: 30rpx; font-weight: 800; color: #333; }
.sc-metric-val.gain { color: #52c41a; }
.sc-metric-val.loss { color: #ff4d4f; }
.sc-metric-label { font-size: 20rpx; color: #999; }
.sc-metric-divider { width: 1rpx; height: 50rpx; background: #e8e8e8; }

.sc-params { padding: 24rpx 28rpx; border-bottom: 1rpx solid #f0f0f0; }
.sc-params-title { font-size: 24rpx; font-weight: 600; color: #999; display: block; margin-bottom: 16rpx; }
.sc-param-grid { display: flex; flex-wrap: wrap; gap: 16rpx; }
.sc-param-item {
  background: #f9f9f9; border-radius: 10rpx;
  padding: 12rpx 20rpx; display: flex; gap: 12rpx; align-items: center;
}
.sc-param-key { font-size: 22rpx; color: #999; }
.sc-param-val { font-size: 22rpx; color: #1890ff; font-weight: 600; }

.sc-logic { padding: 24rpx 28rpx; border-bottom: 1rpx solid #f0f0f0; }
.sc-logic-title { font-size: 24rpx; font-weight: 600; color: #999; display: block; margin-bottom: 12rpx; }
.sc-logic-text { font-size: 24rpx; color: #666; line-height: 1.7; }

.sc-risk-tip {
  display: flex; align-items: flex-start; gap: 12rpx;
  padding: 20rpx 28rpx; background: #fff7e6;
}
.sc-risk-icon { font-size: 26rpx; flex-shrink: 0; }
.sc-risk-text { font-size: 22rpx; color: #fa8c16; line-height: 1.6; }

/* 回测 */
.backtest-section { background: #fff; border-radius: 24rpx; padding: 28rpx; margin-bottom: 30rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.backtest-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20rpx; }
.backtest-title { font-size: 26rpx; font-weight: 600; color: #333; }
.backtest-badge {
  background: #e6f7ff; border: 1rpx solid rgba(24,144,255,0.3);
  border-radius: 8rpx; padding: 6rpx 18rpx; font-size: 20rpx; color: #1890ff;
}
.backtest-chart { background: #f9f9f9; border-radius: 16rpx; overflow: hidden; }

/* 操作按钮 */
.result-actions { display: flex; flex-direction: column; gap: 16rpx; }
.action-btn-run {
  display: flex; align-items: center; justify-content: center; gap: 16rpx;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 18rpx; padding: 36rpx 0;
}
.action-icon { font-size: 32rpx; color: #fff; }
.action-text { font-size: 34rpx; font-weight: 700; color: #fff; }
.action-btn-row { display: flex; gap: 16rpx; }
.action-btn-sec {
  flex: 1; padding: 28rpx 0; text-align: center;
  border-radius: 16rpx; border: 1rpx solid #e8e8e8;
  font-size: 28rpx; color: #666; background: #fff;
}

/* 运行弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.6); display: flex; align-items: flex-end; z-index: 999;
}
.modal-panel {
  width: 100%; background: #fff; border-radius: 32rpx 32rpx 0 0;
  padding: 40rpx 40rpx 60rpx;
}
.modal-title { font-size: 34rpx; font-weight: 700; color: #333; display: block; margin-bottom: 30rpx; text-align: center; }
.modal-section-label { font-size: 24rpx; color: #999; display: block; margin-bottom: 16rpx; }
.api-list { display: flex; flex-direction: column; gap: 14rpx; margin-bottom: 28rpx; }
.api-item {
  display: flex; align-items: center; justify-content: space-between;
  background: #f9f9f9; border: 1rpx solid #e8e8e8;
  border-radius: 16rpx; padding: 24rpx;
}
.api-item.selected { border-color: #1890ff; background: #f0f8ff; }
.api-item-left { display: flex; align-items: center; gap: 16rpx; }
.api-dot { width: 12rpx; height: 12rpx; border-radius: 50%; }
.api-name { font-size: 26rpx; color: #333; font-weight: 600; display: block; margin-bottom: 6rpx; }
.api-key-text { font-size: 22rpx; color: #999; font-family: monospace; }
.api-radio {
  width: 40rpx; height: 40rpx; border-radius: 50%;
  border: 2rpx solid #d9d9d9;
  display: flex; align-items: center; justify-content: center;
}
.api-radio.checked { border-color: #1890ff; }
.api-radio-inner { width: 22rpx; height: 22rpx; border-radius: 50%; background: #1890ff; }
.invest-row {
  display: flex; align-items: center; gap: 16rpx;
  background: #f9f9f9; border: 1rpx solid #e8e8e8;
  border-radius: 14rpx; padding: 22rpx 24rpx; margin-bottom: 30rpx;
}
.invest-input { flex: 1; font-size: 30rpx; color: #333; background: transparent; }
.invest-unit { font-size: 26rpx; color: #999; flex-shrink: 0; }
.modal-confirm-btn {
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 16rpx; padding: 32rpx 0; text-align: center;
  font-size: 30rpx; font-weight: 700; color: #fff; margin-bottom: 16rpx;
}
.modal-cancel-btn { padding: 20rpx 0; text-align: center; font-size: 28rpx; color: #999; }
</style>
