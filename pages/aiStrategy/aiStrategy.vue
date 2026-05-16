<template>
  <view class="ai-page">
    <!-- 顶部标题区：与首页完全一致 -->
    <view class="header">
      <view class="long-area">
        <text class="logo-text">AI交易</text>
        <text class="logo-sub">No.10</text>
      </view>
      <view class="header-right">
        <!-- 历史图标 -->
        <view class="history-icon" @click="goToHistoryPage">
          <text class="history-emoji">📜</text>
          <text class="history-badge">{{ historyCount }}</text>
        </view>
      </view>
    </view>

    <scroll-view scroll-y class="scroll-content">
      <view class="content-wrapper">

        <!-- API 账户下拉 -->
        <view class="dropdown-section">
          <view class="dropdown-label">API 账户</view>
          <picker mode="selector" :range="apiAccounts" range-key="name" @change="onApiAccountChange">
            <view class="dropdown-trigger api-trigger">
              <view class="api-trigger-left">
                <text class="dropdown-value">{{ selectedApiAccountName || '请选择API账户' }}</text>
                <text class="dropdown-arrow">▾</text>
              </view>
              <text class="api-manage-btn" @click.stop="goToApiManage">管理</text>
            </view>
          </picker>
        </view>

        <!-- API 账户为空时的引导卡片 -->
        <view class="api-empty-guide" v-if="apiAccounts.length === 0">
          <view class="guide-icon-wrap">
            <text class="guide-icon">🔑</text>
          </view>
          <view class="guide-content">
            <text class="guide-title">还没有绑定 API 账户</text>
            <text class="guide-desc">添加交易所 API 后才能运行 AI 交易策略</text>
          </view>
          <view class="guide-btn" @click="goToApiManage">
            <text class="guide-btn-text">立即绑定</text>
          </view>
        </view>

        <!-- 交易标的 + 仓位设置 并列 -->
        <view class="row-section">
          <!-- 交易标的（下拉 + 输入框） -->
          <view class="row-item symbol-section">
            <view class="dropdown-label">交易标的</view>

            <!-- 方式A：下拉选择 -->
            <view v-if="!showCustomSymbolInput">
              <picker mode="selector" :range="marketSymbols" @change="onSymbolSelect">
                <view class="dropdown-trigger compact">
                  <text class="dropdown-value">{{ selectedSymbol || '选择币种' }}</text>
                  <text class="dropdown-arrow">▾</text>
                </view>
              </picker>
            </view>

            <!-- 方式B：自定义输入（完全独立的view） -->
            <view v-else style="width: 100%;">
              <textarea
                class="symbol-input"
                v-model="customSymbol"
                placeholder="输入币对，如 BTC/USDT"
                placeholder-class="input-placeholder"
                :auto-height="true"
                :maxlength="20"
                @blur="onCustomSymbolBlur"
                @input="testInput"
                confirm-type="done"
                style="background: #fff; border: 1rpx solid #e8e8e8; border-radius: 12rpx; padding: 20rpx 24rpx; font-size: 26rpx; width: 100%; box-sizing: border-box; min-height: 80rpx;"
              />
              <view class="back-to-picker" @click="backToPicker" style="font-size: 22rpx; color: #1890ff; text-align: center; margin-top: 10rpx; padding: 8rpx; background: #f0f7ff; border-radius: 8rpx;">返回选择</view>
            </view>

            <view class="fetch-btn" :class="{disabled: !canPlaceOrder}" @click="placeOrder">下单</view>
            <!-- 行情条 -->
            <view class="quote-bar" v-if="currentPrice !== '--'">
              <text class="quote-symbol">{{ selectedSymbol || customSymbol }}</text>
              <text class="quote-price">{{ currentPrice }}</text>
              <text class="quote-change" :class="priceChange >= 0 ? 'change-up' : 'change-down'">
                {{ priceChange >= 0 ? '+' : '' }}{{ priceChange }}%
              </text>
            </view>
          </view>

          <!-- 仓位设置（2个表单并列） -->
          <view class="row-item position-section">
            <view class="dropdown-label">仓位设置</view>

            <!-- 金额选择 -->
            <view v-if="!showCustomAmountInput">
              <picker mode="selector" :range="amountOptions" range-key="label" @change="onAmountChange">
                <view class="dropdown-trigger compact">
                  <text class="dropdown-value">{{ selectedAmountLabel }}</text>
                  <text class="dropdown-arrow">▾</text>
                </view>
              </picker>
            </view>

            <!-- 自定义金额输入 -->
            <view v-else style="width: 100%;">
              <textarea
                class="custom-input"
                v-model="customAmount"
                placeholder="金额"
                placeholder-class="input-placeholder"
                :auto-height="true"
                :maxlength="10"
                confirm-type="done"
                type="number"
                style="background: #fff; border: 1rpx solid #e8e8e8; border-radius: 12rpx; padding: 18rpx 24rpx; font-size: 24rpx; width: 100%; box-sizing: border-box; min-height: 70rpx;"
              />
              <view class="back-to-picker" @click="backToAmountPicker" style="font-size: 22rpx; color: #1890ff; text-align: center; margin-top: 10rpx; padding: 8rpx; background: #f0f7ff; border-radius: 8rpx;">返回选择</view>
            </view>

            <!-- 杠杆选择 -->
            <view v-if="!showCustomLeverageInput">
              <picker mode="selector" :range="dynamicLeverageOptions" range-key="label" @change="onLeverageChange">
                <view class="dropdown-trigger compact">
                  <text class="dropdown-value">{{ selectedLeverageLabel }}</text>
                  <text class="dropdown-arrow">▾</text>
                </view>
              </picker>
              <text style="font-size: 18rpx; color: #999; margin-top: 6rpx; display: block;">
                最大杠杆: {{ currentMaxLeverage }}x
              </text>
            </view>

            <!-- 自定义杠杆输入 -->
            <view v-else style="width: 100%;">
              <textarea
                class="custom-input"
                v-model="customLeverage"
                placeholder="杠杆"
                placeholder-class="input-placeholder"
                :auto-height="true"
                :maxlength="5"
                confirm-type="done"
                type="number"
                style="background: #fff; border: 1rpx solid #e8e8e8; border-radius: 12rpx; padding: 18rpx 24rpx; font-size: 24rpx; width: 100%; box-sizing: border-box; min-height: 70rpx;"
              />
              <view class="back-to-picker" @click="backToLeveragePicker" style="font-size: 22rpx; color: #1890ff; text-align: center; margin-top: 10rpx; padding: 8rpx; background: #f0f7ff; border-radius: 8rpx;">返回选择</view>
            </view>
          </view>
        </view>

        <!-- AI 模型下拉 -->
        <view class="dropdown-section">
          <view class="dropdown-label">AI 模型</view>
          <picker mode="selector" :range="aiModels" range-key="name" @change="onModelChange">
            <view class="dropdown-trigger">
              <text class="dropdown-value">{{ selectedModelName }}</text>
              <text class="dropdown-arrow">▾</text>
            </view>
          </picker>
        </view>

        <!-- 风控模式（浮动解释） -->
        <view class="dropdown-section">
          <view class="dropdown-label">
            <text>风控模式</text>
            <text class="label-tip" @click="showRiskTip = !showRiskTip">? 说明</text>
          </view>
          <picker mode="selector" :range="riskModes" range-key="name" @change="onRiskModeChange">
            <view class="dropdown-trigger">
              <text class="dropdown-value">{{ selectedRiskModeName }}</text>
              <text class="dropdown-arrow">▾</text>
            </view>
          </picker>
          <!-- 浮动说明 -->
          <view class="float-tip" v-if="showRiskTip">
            <text class="float-tip-text">
              <text class="tip-title">自动模式：</text>AI自动执行交易决策，无需人工干预。
              <text class="tip-title">手动模式：</text>AI生成决策建议，需人工确认后执行。
              <text class="tip-title">半自动：</text>AI在特定条件下自动执行，超出阈值时需人工确认。
            </text>
            <text class="float-tip-close" @click="showRiskTip = false">✕</text>
          </view>
        </view>

        <!-- 交易风格（浮动解释） -->
        <view class="dropdown-section">
          <view class="dropdown-label">
            <text>交易风格</text>
            <text class="label-tip" @click="showStyleTip = !showStyleTip">? 说明</text>
          </view>
          <picker mode="selector" :range="tradeStyles" range-key="name" @change="onStyleChange">
            <view class="dropdown-trigger">
              <text class="dropdown-value">{{ selectedStyleName }}</text>
              <text class="dropdown-arrow">▾</text>
            </view>
          </picker>
          <!-- 浮动说明 -->
          <view class="float-tip" v-if="showStyleTip">
            <text class="float-tip-text">
              <text class="tip-title">稳健型：</text>低风险偏好，注重资金安全，单笔盈利目标 2-5%，严格止损。
              <text class="tip-title">平衡型：</text>中等风险偏好，在风险可控前提下追求较高收益，盈亏比约 2:1。
              <text class="tip-title">激进型：</text>高风险高收益，追求短期爆发性收益，单笔盈利目标 5-10%，需谨慎使用。
            </text>
            <text class="float-tip-close" @click="showStyleTip = false">✕</text>
          </view>
        </view>

        <!-- 触发 BOT 按钮 -->
        <view class="trigger-btn" :class="{'trigger-btn-running': botStatus === 'running'}" @click="toggleBot">
          <text class="trigger-btn-text">{{ botStatus === 'running' ? '停止 BOT' : '启动 BOT' }}</text>
        </view>

        <!-- 运行状态面板 -->
        <view class="status-panel" v-if="botStatus === 'running'">
          <view class="status-panel-header">
            <text class="status-panel-title">运行中</text>
            <text class="status-panel-time">已运行 {{ runTime }}</text>
          </view>
          <view class="status-panel-row">
            <text class="status-label">当前标的：</text>
            <text class="status-value">{{ selectedSymbol || customSymbol || '--' }}</text>
          </view>
          <view class="status-panel-row">
            <text class="status-label">生成次数：</text>
            <text class="status-value">{{ generateCount }} 次</text>
          </view>
        </view>

      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      botId: 'No.10',
      botStatus: 'stopped',
      runTime: '00:00:00',
      generateCount: 0,
      historyCount: 8,

      // API 账户
      apiAccounts: [],
      selectedApiAccountId: '',

      // 市场币种（与首页一致的50个 + 自定义）
      marketSymbols: [
        'BTC/USDT','ETH/USDT','BNB/USDT','SOL/USDT','XRP/USDT',
        'DOGE/USDT','ADA/USDT','AVAX/USDT','SHIB/USDT','DOT/USDT',
        'LINK/USDT','MATIC/USDT','LTC/USDT','UNI/USDT','ATOM/USDT',
        'XLM/USDT','ETC/USDT','VET/USDT','FIL/USDT','TRX/USDT',
        'APT/USDT','ARB/USDT','OP/USDT','NEAR/USDT','INJ/USDT',
        'SUI/USDT','RUNE/USDT','STX/USDT','ORDI/USDT','WLD/USDT',
        '自定义填写'
      ],
      selectedSymbol: '',
      customSymbol: '',
      currentPrice: '--',
      priceChange: 0,

      // 币种杠杆限制映射
      symbolLeverageLimit: {
        'BTC/USDT': 100,
        'ETH/USDT': 100,
        'BNB/USDT': 75,
        'SOL/USDT': 50,
        'XRP/USDT': 50,
        'DOGE/USDT': 50,
        'ADA/USDT': 50,
        'AVAX/USDT': 50,
        'SHIB/USDT': 20,
        'DOT/USDT': 50,
        'LINK/USDT': 50,
        'MATIC/USDT': 50,
        'LTC/USDT': 50,
        'UNI/USDT': 50,
        'ATOM/USDT': 50,
        'XLM/USDT': 30,
        'ETC/USDT': 50,
        'VET/USDT': 30,
        'FIL/USDT': 30,
        'TRX/USDT': 30,
        'APT/USDT': 50,
        'ARB/USDT': 50,
        'OP/USDT': 50,
        'NEAR/USDT': 50,
        'INJ/USDT': 50,
        'SUI/USDT': 50,
        'RUNE/USDT': 50,
        'STX/USDT': 50,
        'ORDI/USDT': 20,
        'WLD/USDT': 50
      },
      currentMaxLeverage: 100, // 当前币种的最大杠杆

      // 仓位设置
      amountOptions: [
        { value: 50, label: '50 USDT' },
        { value: 100, label: '100 USDT' },
        { value: 200, label: '200 USDT' },
        { value: 500, label: '500 USDT' },
        { value: 1000, label: '1000 USDT' },
        { value: 'custom', label: '自定义填写' },
      ],
      selectedAmount: 100,

      leverageOptions: [
        { value: 1, label: '1x' },
        { value: 3, label: '3x' },
        { value: 5, label: '5x' },
        { value: 10, label: '10x' },
        { value: 20, label: '20x' },
        { value: 'custom', label: '自定义填写' },
      ],
      selectedLeverage: 3,
      customAmount: '',
      customLeverage: '',

      // AI 模型
      aiModels: [
        { value: 'deepseek-chat', name: 'DeepSeek Chat' },
        { value: 'gpt-4o', name: 'GPT-4o' },
        { value: 'gpt-4-turbo', name: 'GPT-4 Turbo' },
        { value: 'claude-3-opus', name: 'Claude-3 Opus' },
        { value: 'qwen-max', name: 'Qwen Max' },
      ],
      selectedModel: 'deepseek-chat',

      // 风控模式
      riskModes: [
        { value: 'auto', name: '自动模式' },
        { value: 'manual', name: '手动模式' },
        { value: 'semi-auto', name: '半自动' },
      ],
      selectedRiskMode: 'auto',

      // 交易风格
      tradeStyles: [
        { value: 'stable', name: '稳健型' },
        { value: 'balanced', name: '平衡型' },
        { value: 'aggressive', name: '激进型' },
      ],
      selectedStyle: 'balanced',

      // 浮动解释开关
      showRiskTip: false,
      showStyleTip: false,

      // 自定义输入显示开关
      showCustomSymbolInput: false,
      showCustomAmountInput: false,
      showCustomLeverageInput: false,
    }
  },
  computed: {
    selectedApiAccountName() {
      const acc = this.apiAccounts.find(a => a.id === this.selectedApiAccountId)
      return acc ? acc.name : ''
    },
    selectedModelName() {
      const model = this.aiModels.find(m => m.value === this.selectedModel)
      return model ? model.name : ''
    },
    selectedRiskModeName() {
      const mode = this.riskModes.find(m => m.value === this.selectedRiskMode)
      return mode ? mode.name : ''
    },
    selectedStyleName() {
      const style = this.tradeStyles.find(s => s.value === this.selectedStyle)
      return style ? style.name : ''
    },
    selectedAmountLabel() {
      if (this.selectedAmount === 'custom') {
        return this.customAmount ? `${this.customAmount} USDT` : '自定义金额'
      }
      const opt = this.amountOptions.find(o => o.value === this.selectedAmount)
      return opt ? opt.label : '100 USDT'
    },
    selectedLeverageLabel() {
      if (this.selectedLeverage === 'custom') {
        return this.customLeverage ? `${this.customLeverage}x` : '自定义杠杆'
      }
      const opt = this.leverageOptions.find(o => o.value === this.selectedLeverage)
      return opt ? opt.label : '3x'
    },

    // 动态生成杠杆选项（根据当前币种限制）
    dynamicLeverageOptions() {
      const baseOptions = [
        { value: 1, label: '1x' },
        { value: 3, label: '3x' },
        { value: 5, label: '5x' },
        { value: 10, label: '10x' },
        { value: 20, label: '20x' },
        { value: 'custom', label: '自定义填写' },
      ]

      // 根据当前最大杠杆过滤选项
      return baseOptions.filter(opt => {
        if (opt.value === 'custom') return true
        if (opt.value <= this.currentMaxLeverage) return true
        // 如果是50倍，且当前限制在20-50之间，添加50倍选项
        if (opt.value === 50 && this.currentMaxLeverage >= 50) return true
        // 如果是100倍，且当前限制是100，添加100倍选项
        if (opt.value === 100 && this.currentMaxLeverage >= 100) return true
        return false
      })
    },
    // 是否可以下单
    canPlaceOrder() {
      return this.apiAccounts.length > 0 && this.selectedApiAccountId
    },
  },
  onLoad() {
    this.loadApiAccounts()
  },
  onShow() {
    // 每次显示页面时重新加载API账户，确保数据是最新的
    this.loadApiAccounts()
  },
  methods: {
    loadApiAccounts() {
      const accounts = uni.getStorageSync('api_accounts') || []
      this.apiAccounts = accounts

      // 检查当前选中的账户ID是否还存在
      const currentExists = accounts.some(acc => acc.id === this.selectedApiAccountId)

      // 如果当前选中的账户不存在了，或者还没选中过，则默认选中第一个
      if (!currentExists || !this.selectedApiAccountId) {
        if (accounts.length > 0) {
          this.selectedApiAccountId = accounts[0].id
        } else {
          this.selectedApiAccountId = ''
        }
      }

      console.log('已加载API账户:', accounts.length, '个，当前选中:', this.selectedApiAccountId)
    },

    goToApiManage() {
      uni.navigateTo({
        url: '/pages/profile/strategy/api-manage'
      })
    },

    onApiAccountChange(e) {
      this.selectedApiAccountId = this.apiAccounts[e.detail.value].id
    },

    onSymbolSelect(e) {
      const value = this.marketSymbols[e.detail.value]
      if (value === '自定义填写') {
        this.selectedSymbol = ''
        this.customSymbol = ''
        this.showCustomSymbolInput = true
        this.currentMaxLeverage = 100 // 自定义币种默认最大100倍
      } else {
        this.selectedSymbol = value
        this.customSymbol = ''
        this.showCustomSymbolInput = false
        // 更新当前币种的最大杠杆
        this.currentMaxLeverage = this.symbolLeverageLimit[value] || 100
        // 如果当前选择的杠杆超过限制，自动调整
        if (this.selectedLeverage !== 'custom' && this.selectedLeverage > this.currentMaxLeverage) {
          this.selectedLeverage = this.currentMaxLeverage
          uni.showToast({
            title: `该币种最大杠杆为${this.currentMaxLeverage}x`,
            icon: 'none'
          })
        }
        this.fetchSymbolPrice()
      }
    },

    backToPicker() {
      this.showCustomSymbolInput = false
      this.customSymbol = ''
    },

    onCustomSymbolBlur() {
      const symbol = this.customSymbol.trim().toUpperCase()
      // 验证币种格式（必须是 XXX/USDT 或 XXX/USD 格式）
      if (symbol && !symbol.includes('/')) {
        uni.showToast({
          title: '格式错误，应为 BTC/USDT',
          icon: 'none',
          duration: 2000
        })
        this.customSymbol = ''
        return
      }

      if (symbol && symbol.includes('/')) {
        const parts = symbol.split('/')
        if (parts.length !== 2 || parts[0].length < 2 || parts[1].length < 2) {
          uni.showToast({
            title: '币种格式错误',
            icon: 'none',
            duration: 2000
          })
          this.customSymbol = ''
          return
        }
        // 自定义币种默认最大100倍杠杆
        this.currentMaxLeverage = 100
        this.fetchSymbolPrice()
      }
    },

    backToAmountPicker() {
      this.showCustomAmountInput = false
      this.customAmount = ''
    },

    backToLeveragePicker() {
      this.showCustomLeverageInput = false
      this.customLeverage = ''
    },

    onCustomSymbolConfirm() {
      if (this.customSymbol.trim()) {
        this.selectedSymbol = ''
        this.fetchSymbolPrice()
      }
    },

    fetchSymbolPrice() {
      const sym = (this.selectedSymbol || this.customSymbol).trim().toUpperCase()
      if (!sym || !sym.includes('/')) {
        uni.showToast({ title: '格式如 BTC/USDT', icon: 'none' })
        return
      }
      // 模拟拉取价格
      this.currentPrice = '--'
      this.priceChange = 0
      setTimeout(() => {
        this.currentPrice = (Math.random() * 1000 + 100).toFixed(2)
        this.priceChange = parseFloat((Math.random() * 6 - 3).toFixed(2))
        uni.showToast({ title: '行情已更新', icon: 'success' })
      }, 500)
    },

    onAmountChange(e) {
      const value = this.amountOptions[e.detail.value].value
      this.selectedAmount = value
      if (value === 'custom') {
        this.customAmount = ''
        this.showCustomAmountInput = true
      } else {
        this.showCustomAmountInput = false
      }
    },

    onLeverageChange(e) {
      const value = this.leverageOptions[e.detail.value].value

      // 验证预定义选项是否超过当前币种的最大杠杆
      if (value !== 'custom' && value > this.currentMaxLeverage) {
        uni.showToast({
          title: `该币种最大杠杆为${this.currentMaxLeverage}x`,
          icon: 'none',
          duration: 2000
        })
        return // 不修改杠杆值
      }

      this.selectedLeverage = value
      if (value === 'custom') {
        this.customLeverage = ''
        this.showCustomLeverageInput = true
      } else {
        this.showCustomLeverageInput = false
      }
    },

    onModelChange(e) {
      this.selectedModel = this.aiModels[e.detail.value].value
    },

    onRiskModeChange(e) {
      this.selectedRiskMode = this.riskModes[e.detail.value].value
    },

    onStyleChange(e) {
      this.selectedStyle = this.tradeStyles[e.detail.value].value
    },

    toggleBot() {
      if (this.botStatus === 'stopped') {
        this.startBot()
      } else {
        this.stopBot()
      }
    },

    startBot() {
      if (!this.selectedApiAccountId) {
        uni.showToast({ title: '请先选择API账户', icon: 'none' })
        return
      }
      if (!this.selectedSymbol && !this.customSymbol) {
        uni.showToast({ title: '请选择或输入交易标的', icon: 'none' })
        return
      }
      this.botStatus = 'running'
      this.generateCount = 0
      uni.showToast({ title: 'BOT已启动', icon: 'success' })
    },

    stopBot() {
      this.botStatus = 'stopped'
      uni.showToast({ title: 'BOT已停止', icon: 'success' })
    },

    goToHistoryPage() {
      uni.navigateTo({
        url: '/pages/aiStrategy/promptHistory'
      })
    },

    placeOrder() {
      // 验证必填项
      const symbol = (this.selectedSymbol || this.customSymbol).trim().toUpperCase()
      if (!symbol) {
        uni.showToast({ title: '请选择交易标的', icon: 'none' })
        return
      }

      // 验证币种格式
      if (!symbol.includes('/')) {
        uni.showToast({ title: '币种格式错误，应为 BTC/USDT', icon: 'none' })
        return
      }

      if (!this.selectedApiAccountId) {
        uni.showToast({ title: '请选择API账户', icon: 'none' })
        return
      }

      // 获取实际金额和杠杆
      const amount = this.selectedAmount === 'custom' ? this.customAmount : this.selectedAmount
      const leverage = this.selectedLeverage === 'custom' ? this.customLeverage : this.selectedLeverage

      if (!amount || amount <= 0) {
        uni.showToast({ title: '请输入有效金额', icon: 'none' })
        return
      }

      if (!leverage || leverage <= 0) {
        uni.showToast({ title: '请输入有效杠杆', icon: 'none' })
        return
      }

      // 验证杠杆是否超过限制
      const leverageNum = parseFloat(leverage)
      if (leverageNum > this.currentMaxLeverage) {
        uni.showToast({
          title: `${symbol}最大杠杆为${this.currentMaxLeverage}x`,
          icon: 'none',
          duration: 2000
        })
        return
      }

      // 模拟下单
      uni.showToast({
        title: `下单成功：${symbol} ${amount} USDT × ${leverage}x`,
        icon: 'success',
        duration: 2000
      })

      // TODO: 调用后端下单接口
    },
  },
}
</script>

<style scoped>
/* ───────── 页面基础 ───────── */
.ai-page {
  min-height: 100vh;
  background: #f5f7fa;
  color: #333;
}

/* ───────── 顶部标题区（与首页完全一致） ───────── */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 30rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
  position: relative;
  z-index: 9999;
}
.long-area { flex: 1; }
.header-right {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  pointer-events: auto !important;
  position: relative;
  z-index: 9999;
}
.logo-text {
  font-size: 40rpx;
  font-weight: 700;
  color: #1890ff;
}
.logo-sub {
  font-size: 22rpx;
  color: #999;
  margin-left: 10rpx;
  font-family: 'Courier New', monospace;
}

/* 历史图标（可点击） */
.history-icon {
  width: 80rpx;
  height: 80rpx;
  background: #f0f0f0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  cursor: pointer;
  z-index: 9999;
  pointer-events: auto !important;
  flex-shrink: 0;
}
.history-emoji {
  font-size: 36rpx;
  line-height: 1;
}
.history-badge {
  position: absolute;
  top: -5rpx;
  right: -5rpx;
  background: #ff4d4f;
  color: #fff;
  font-size: 18rpx;
  font-weight: 700;
  min-width: 32rpx;
  height: 32rpx;
  line-height: 32rpx;
  border-radius: 16rpx;
  text-align: center;
  padding: 0 6rpx;
  box-sizing: border-box;
}

.scroll-content {
  height: calc(100vh - 130rpx);
}

.content-wrapper {
  padding: 20rpx 30rpx;
  pointer-events: auto;
}

/* ───────── 下拉菜单式功能区 ───────── */
.dropdown-section {
  margin-bottom: 24rpx;
  position: relative;
}
.dropdown-label {
  font-size: 22rpx;
  color: #666;
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 12rpx;
  font-weight: 500;
}
.label-tip {
  font-size: 18rpx;
  color: #999;
  background: #f0f0f0;
  padding: 2rpx 10rpx;
  border-radius: 10rpx;
}
.dropdown-trigger {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border: 1rpx solid #e8e8e8;
  border-radius: 12rpx;
  padding: 24rpx 28rpx;
}
.dropdown-trigger.compact {
  padding: 20rpx 24rpx;
}
.api-trigger {
  justify-content: space-between;
  align-items: center;
}
.api-trigger-left {
  flex: 1;
  display: flex;
  align-items: center;
  min-width: 0;
}
.api-manage-btn {
  font-size: 24rpx;
  color: #1890ff;
  padding: 12rpx 20rpx;
  background: #f0f7ff;
  border-radius: 20rpx;
  margin-left: 20rpx;
  flex-shrink: 0;
  white-space: nowrap;
  flex-basis: 20%;
  text-align: center;
}
.api-empty-guide {
  margin: 20rpx 30rpx;
  background: linear-gradient(135deg, #fff7e6, #fffbf0);
  border: 1rpx solid #ffd591;
  border-radius: 20rpx;
  padding: 30rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}
.guide-icon-wrap {
  width: 80rpx;
  height: 80rpx;
  background: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
}
.guide-icon {
  font-size: 40rpx;
}
.guide-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #333;
  display: block;
  margin-bottom: 10rpx;
}
.guide-desc {
  font-size: 24rpx;
  color: #666;
  display: block;
  margin-bottom: 24rpx;
}
.guide-btn {
  background: linear-gradient(135deg, #f0b429, #ff9a00);
  padding: 16rpx 40rpx;
  border-radius: 30rpx;
}
.guide-btn-text {
  color: #fff;
  font-size: 26rpx;
  font-weight: 600;
}
.dropdown-value {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.dropdown-placeholder {
  color: #999;
}
.dropdown-arrow {
  font-size: 20rpx;
  color: #999;
}

/* 浮动说明 */
.float-tip {
  background: #f9f9f9;
  border-left: 6rpx solid #1890ff;
  border-radius: 12rpx;
  padding: 20rpx 24rpx;
  margin-top: 12rpx;
  position: relative;
}
.float-tip-text {
  font-size: 22rpx;
  color: #666;
  line-height: 1.8;
  white-space: pre-wrap;
}
.tip-title {
  font-weight: 700;
  color: #1890ff;
}
.float-tip-close {
  position: absolute;
  top: 12rpx;
  right: 12rpx;
  font-size: 24rpx;
  color: #999;
  padding: 8rpx;
}

/* ───────── 并列行（交易标的 + 仓位设置） ───────── */
.row-section {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
}
.row-item {
  flex: 1;
}

/* 交易标的区 */
.symbol-section {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}
.symbol-input,
.custom-input {
  background: #fff;
  border: 1rpx solid #e8e8e8;
  border-radius: 12rpx;
  padding: 20rpx 24rpx;
  font-size: 26rpx;
  color: #333;
  width: 100%;
  box-sizing: border-box;
}

.custom-input-wrapper {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  z-index: 9999;
  position: relative;
}

/* 隐藏picker时的样式 */
picker {
  display: block;
}

picker[hidden],
picker[style*="display: none"] {
  display: none !important;
}
.custom-input {
  font-size: 24rpx;
  padding: 18rpx 24rpx;
}
.input-placeholder {
  color: #999;
}
.back-to-picker {
  font-size: 22rpx;
  color: #1890ff;
  text-align: center;
  margin-top: 10rpx;
  padding: 8rpx;
  background: #f0f7ff;
  border-radius: 8rpx;
}
.fetch-btn {
  padding: 20rpx;
  background: #1890ff;
  color: #fff;
  border-radius: 12rpx;
  font-size: 24rpx;
  font-weight: 600;
  text-align: center;
}
.fetch-btn.disabled {
  background: #d9d9d9;
  color: #999;
}

/* 仓位设置区 */
.position-section {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

/* 行情条 */
.quote-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #f0f7ff;
  border-radius: 10rpx;
  padding: 14rpx 16rpx;
  margin-top: 8rpx;
}
.quote-symbol {
  font-size: 22rpx;
  font-weight: 700;
  color: #1890ff;
}
.quote-price {
  font-size: 26rpx;
  font-weight: 700;
  color: #333;
}
.quote-change {
  font-size: 20rpx;
  font-weight: 600;
}
.change-up {
  color: #ff4d4f;
}
.change-down {
  color: #52c41a;
}

/* ───────── 触发 BOT 按钮 ───────── */
.trigger-btn {
  background: #1890ff;
  border-radius: 14rpx;
  padding: 28rpx;
  margin-top: 16rpx;
  text-align: center;
  box-shadow: 0 4rpx 12rpx rgba(24, 144, 255, 0.25);
}
.trigger-btn-running {
  background: #ff4d4f;
  box-shadow: 0 4rpx 12rpx rgba(255, 77, 79, 0.25);
}
.trigger-btn-text {
  font-size: 28rpx;
  font-weight: 700;
  color: #fff;
}

/* ───────── 运行状态面板 ───────── */
.status-panel {
  background: #fff;
  border: 1rpx solid #e8e8e8;
  border-radius: 14rpx;
  padding: 24rpx;
  margin-top: 20rpx;
}
.status-panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
  padding-bottom: 12rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.status-panel-title {
  font-size: 26rpx;
  font-weight: 700;
  color: #52c41a;
}
.status-panel-time {
  font-size: 22rpx;
  color: #999;
}
.status-panel-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}
.status-label {
  font-size: 22rpx;
  color: #666;
}
.status-value {
  font-size: 22rpx;
  font-weight: 600;
  color: #333;
}
</style>
