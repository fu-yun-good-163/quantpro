<template>
  <view class="page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">新增API接口</text>
      <view style="width:64rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-body">

      <!-- 安全提示 -->
      <view class="tip-card">
        <view class="tip-icon-wrap">
          <text class="tip-icon">🔒</text>
        </view>
        <view class="tip-content">
          <text class="tip-title">API 安全说明</text>
          <text class="tip-desc">请仅授权「读取」和「交易」权限，勿开启「提现」权限。密钥加密存储，永不泄露。</text>
        </view>
      </view>

      <!-- 选择交易所 -->
      <view class="section-card">
        <text class="section-label">选择交易所</text>
        <view class="exchange-list">
          <view
            class="exchange-item"
            v-for="ex in exchanges"
            :key="ex.key"
            :class="{selected: selectedExchange === ex.key}"
            @click="selectedExchange = ex.key"
          >
            <!-- 左侧：logo + 名称 + 标签 -->
            <view class="exchange-left">
              <view class="exchange-logo-wrap" :style="{background: ex.bgColor}">
                <text class="exchange-logo">{{ ex.logo }}</text>
              </view>
              <view class="exchange-info">
                <text class="exchange-name">{{ ex.name }}</text>
                <text class="exchange-tag">{{ ex.tag }}</text>
              </view>
            </view>
            <!-- 右侧：注册链接 + 选中标记 -->
            <view class="exchange-right">
              <view
                v-if="ex.registerUrl"
                class="register-btn"
                @click.stop="openRegister(ex)"
              >
                <text class="register-btn-text">去注册</text>
              </view>
              <view class="exchange-check" v-if="selectedExchange === ex.key">
                <text class="check-icon">✓</text>
              </view>
            </view>
          </view>

        </view>
      </view>

      <!-- 备注名 -->
      <view class="section-card">
        <text class="section-label">备注名称</text>
        <view class="input-wrap">
          <input
            class="input-field"
            v-model="remarkName"
            placeholder="如：OKX主账户（选填）"
            placeholder-style="color:#555"
            maxlength="20"
          />
          <text class="input-count">{{ remarkName.length }}/20</text>
        </view>
      </view>

      <!-- API Key -->
      <view class="section-card">
        <view class="label-row">
          <text class="section-label">API Key</text>
          <text class="required-star">*</text>
        </view>
        <view class="input-wrap">
          <input
            class="input-field"
            v-model="apiKey"
            placeholder="请粘贴您的 API Key"
            placeholder-style="color:#555"
          />
          <view class="paste-btn" @click="pasteField('apiKey')">
            <text class="paste-text">粘贴</text>
          </view>
        </view>
        <view class="field-error" v-if="errors.apiKey">
          <text class="error-text">{{ errors.apiKey }}</text>
        </view>
      </view>

      <!-- Secret Key -->
      <view class="section-card">
        <view class="label-row">
          <text class="section-label">Secret Key</text>
          <text class="required-star">*</text>
        </view>
        <view class="input-wrap">
          <input
            class="input-field"
            :password="!showSecret"
            v-model="secretKey"
            placeholder="请粘贴您的 Secret Key"
            placeholder-style="color:#555"
          />
          <view class="eye-btn" @click="showSecret = !showSecret">
            <text class="eye-icon">{{ showSecret ? '🙈' : '👁' }}</text>
          </view>
        </view>
        <view class="field-error" v-if="errors.secretKey">
          <text class="error-text">{{ errors.secretKey }}</text>
        </view>
      </view>

      <!-- Passphrase（仅OKX需要） -->
      <view class="section-card" v-if="selectedExchange === 'okx'">
        <view class="label-row">
          <text class="section-label">Passphrase</text>
          <text class="required-star">*</text>
          <text class="label-tip">（OKX 特有）</text>
        </view>
        <view class="input-wrap">
          <input
            class="input-field"
            :password="!showPass"
            v-model="passphrase"
            placeholder="请输入 Passphrase"
            placeholder-style="color:#555"
          />
          <view class="eye-btn" @click="showPass = !showPass">
            <text class="eye-icon">{{ showPass ? '🙈' : '👁' }}</text>
          </view>
        </view>
        <view class="field-error" v-if="errors.passphrase">
          <text class="error-text">{{ errors.passphrase }}</text>
        </view>
      </view>

      <!-- 如何获取API的引导 -->
      <view class="guide-card" @click="onGuideClick">
        <text class="guide-icon">📖</text>
        <view class="guide-text-wrap">
          <text class="guide-title">如何获取 {{ currentExchangeName }} API？</text>
          <text class="guide-desc">点击查看图文教程，3分钟完成配置</text>
        </view>
        <text class="guide-arrow">›</text>
      </view>

      <view style="height:180rpx;"></view>
    </scroll-view>

    <!-- 底部按钮 -->
    <view class="bottom-bar">
      <view class="verify-btn" @click="onVerify" v-if="!verifyLoading">
        <text>🔍 验证连接</text>
      </view>
      <view class="verify-btn loading-btn" v-else>
        <text>验证中...</text>
      </view>
      <view
        class="save-btn"
        :class="{disabled: !canSave}"
        @click="onSave"
      >
        <text>保存</text>
      </view>
    </view>

    <!-- 验证成功弹窗 -->
    <view class="modal-mask" v-if="showSuccessModal" @click="showSuccessModal = false">
      <view class="modal-dialog" @click.stop>
        <view class="success-icon-wrap">
          <text class="success-icon">✅</text>
        </view>
        <text class="dialog-title">连接验证成功</text>
        <text class="dialog-desc">API 连接正常，权限验证通过，可以开始运行策略了</text>
        <view class="dialog-btns">
          <view class="dialog-btn cancel" @click="showSuccessModal = false"><text>继续添加</text></view>
          <view class="dialog-btn confirm" @click="onSaveAfterVerify"><text>保存</text></view>
        </view>
      </view>
    </view>

  </view>
</template>

<script>
import Validator from '@/utils/validator.js'
import api from '@/utils/api.js'

export default {
  name: 'AddApi',
  data() {
    return {
      statusBarHeight: 44,
      selectedExchange: 'okx',
      accountType: 'spot',
      remarkName: '',
      apiKey: '',
      secretKey: '',
      passphrase: '',
      showSecret: false,
      showPass: false,
      verifyLoading: false,
      isVerified: false,
      showSuccessModal: false,
      errors: {
        apiKey: '',
        secretKey: '',
        passphrase: ''
      },
      exchanges: [
        {
          key: 'okx',
          name: 'OKX 欧易',
          logo: '🟠',
          tag: '国内友好 · 合约首选',
          bgColor: 'rgba(255,102,0,0.12)',
          registerUrl: 'https://www.promooboost.com/join/VIP108'
        },
        {
          key: 'binance',
          name: 'Binance 币安',
          logo: '🟡',
          tag: '全球最大 · 流动性强',
          bgColor: 'rgba(243,186,47,0.15)',
          registerUrl: 'https://www.bsmkweb.cc/register?ref=BN000008'
        }
      ],
      accountTypes: [
        { key: 'spot', label: '现货账户' },
        { key: 'contract', label: '合约账户' },
        { key: 'unified', label: '统一账户' }
      ]
    }
  },
  computed: {
    currentExchangeName() {
      const ex = this.exchanges.find(e => e.key === this.selectedExchange)
      return ex ? ex.name : ''
    },
    canSave() {
      const base = this.apiKey.trim() !== '' && this.secretKey.trim() !== ''
      if (this.selectedExchange === 'okx') {
        return base && this.passphrase.trim() !== ''
      }
      return base
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    openRegister(ex) {
      if (!ex.registerUrl) return
      // 统一使用复制链接方式，避免部分域名被墙导致跳转失败
      uni.setClipboardData({
        data: ex.registerUrl,
        success: function() {
          uni.showToast({ title: '链接已复制，请在浏览器打开', icon: 'none', duration: 2500 })
        },
        fail: function() {
          // 复制失败时降级为弹窗显示链接
          uni.showModal({
            title: ex.name + ' 注册链接',
            content: ex.registerUrl,
            showCancel: false,
            confirmText: '知道了'
          })
        }
      })
    },
    pasteField(field) {
      uni.getClipboardData({
        success: (res) => {
          this[field] = res.data || ''
          uni.showToast({ title: '已粘贴', icon: 'none' })
        },
        fail: () => {
          uni.showToast({ title: '无法读取剪贴板', icon: 'none' })
        }
      })
    },
    onGuideClick() {
      uni.showToast({ title: '即将打开教程', icon: 'none' })
    },

    validate() {
      this.errors = { apiKey: '', secretKey: '', passphrase: '' }
      let valid = true

      // 使用 Validator 工具进行更严格的验证
      if (!Validator.isValidApiKey(this.apiKey)) {
        this.errors.apiKey = 'API Key 格式不正确（至少16位）'
        valid = false
      }
      if (!Validator.isValidSecretKey(this.secretKey)) {
        this.errors.secretKey = 'Secret Key 格式不正确（至少20位）'
        valid = false
      }
      if (this.selectedExchange === 'okx' && !Validator.isValidPassphrase(this.passphrase)) {
        this.errors.passphrase = 'Passphrase 不能为空（至少6位）'
        valid = false
      }
      return valid
    },
    async onVerify() {
      if (!this.validate()) return
      this.verifyLoading = true
      try {
        const params = {
          exchange: this.selectedExchange,
          apiKey: this.apiKey.trim(),
          secretKey: this.secretKey.trim(),
        }
        if (this.selectedExchange === 'okx') {
          params.passphrase = this.passphrase.trim()
        }
        await api.apiKeys.verify(params)
        this.isVerified = true
        this.showSuccessModal = true
      } catch (err) {
        this.isVerified = false
        // 错误 toast 已在 request.js 统一处理
      } finally {
        this.verifyLoading = false
      }
    },
    onSaveAfterVerify() {
      this.showSuccessModal = false
      this.doSave()
    },
    onSave() {
      if (!this.canSave) return
      if (!this.isVerified) {
        uni.showModal({
          title: '未验证连接',
          content: '建议先验证API连接是否正常，是否直接保存？',
          confirmText: '直接保存',
          confirmColor: '#f0b429',
          success: (res) => {
            if (res.confirm) this.doSave()
          }
        })
        return
      }
      this.doSave()
    },
    async doSave() {
      const ex = this.exchanges.find(e => e.key === this.selectedExchange)
      const type = this.accountTypes.find(t => t.key === this.accountType)
      const name = this.remarkName || `${ex.name}-${type.label}`

      try {
        // 先获取当前已有的API列表
        const existingAccounts = uni.getStorageSync('api_accounts') || []

        await api.apiKeys.add({
          exchange: this.selectedExchange,
          exchangeName: ex.name,
          accountType: this.accountType,
          accountTypeLabel: type.label,
          remarkName: name,
          apiKey: this.apiKey.trim(),
          secretKey: this.secretKey.trim(),
          passphrase: this.selectedExchange === 'okx' ? this.passphrase.trim() : undefined,
        })

        // 保存成功后，重新获取最新的API列表并同步到本地存储
        try {
          const newList = await api.apiKeys.list()
          const finalList = (newList && newList.length > 0) ? newList : existingAccounts
          uni.setStorageSync('api_accounts', finalList)
          console.log('API账户已更新并同步到本地存储，共', finalList.length, '个')
        } catch (err) {
          // 如果获取列表失败，使用现有列表 + 新增的账户
          const newAccount = {
            id: Date.now().toString(),
            name: name,
            exchange: ex.name,
            accountType: type.label,
            logo: this.getExchangeLogo(this.selectedExchange),
            color: this.getExchangeColor(this.selectedExchange),
            enabled: true,
            apiKey: this.apiKey.trim(),
            runningStrategies: []
          }
          const updatedList = [...existingAccounts, newAccount]
          uni.setStorageSync('api_accounts', updatedList)
          console.log('使用缓存更新，API账户已同步到本地存储，共', updatedList.length, '个')
        }

        uni.showToast({ title: `"${name}" 已保存`, icon: 'success' })
        setTimeout(() => {
          uni.navigateBack()
        }, 800)
      } catch (err) {
        // 错误 toast 已在 request.js 统一处理
      }
    },
    getExchangeLogo(key) {
      const logoMap = {
        binance: '🟡',
        okx: '🟠'
      }
      return logoMap[key] || '⚪'
    },
    getExchangeColor(key) {
      const colorMap = {
        binance: '#F3BA2F',
        okx: '#FF6600'
      }
      return colorMap[key] || '#666666'
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%); color: #333; display: flex; flex-direction: column; }
.status-bar { background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%); }

/* 顶部导航 */
.header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 30rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
}
.back-btn {
  width: 64rpx; height: 64rpx;
  display: flex; align-items: center; justify-content: center;
  background: #f5f5f5; border-radius: 50%;
}
.back-icon { font-size: 44rpx; color: #1890ff; line-height: 1; margin-top: -4rpx; }
.header-title { font-size: 34rpx; font-weight: 700; color: #333; }

.scroll-body { flex: 1; padding: 0 30rpx; }

/* 安全提示 */
.tip-card {
  display: flex; align-items: flex-start; gap: 20rpx;
  background: rgba(24,144,255,0.08);
  border: 1rpx solid rgba(24,144,255,0.2);
  border-radius: 16rpx;
  padding: 24rpx;
  margin: 24rpx 0;
}
.tip-icon-wrap { flex-shrink: 0; }
.tip-icon { font-size: 36rpx; }
.tip-content { flex: 1; }
.tip-title { font-size: 26rpx; font-weight: 600; color: #1890ff; display: block; margin-bottom: 8rpx; }
.tip-desc { font-size: 22rpx; color: #666; line-height: 1.6; display: block; }

/* 通用卡片 */
.section-card {
  background: #ffffff;
  border: 1rpx solid #e8e8e8;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
}
.section-label { font-size: 26rpx; color: #666; display: block; margin-bottom: 20rpx; }
.label-row { display: flex; align-items: center; gap: 6rpx; margin-bottom: 20rpx; }
.required-star { font-size: 28rpx; color: #ff4d4f; }
.label-tip { font-size: 22rpx; color: #999; }

/* 交易所列表 */
.exchange-list { display: flex; flex-direction: column; gap: 16rpx; }
.exchange-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 22rpx 24rpx;
  background: #fafafa;
  border: 2rpx solid #e8e8e8;
  border-radius: 14rpx;
}
.exchange-item.selected {
  border-color: #1890ff;
  background: rgba(24,144,255,0.06);
}
.exchange-left {
  display: flex; align-items: center; gap: 20rpx; flex: 1;
}
.exchange-logo-wrap {
  width: 72rpx; height: 72rpx; border-radius: 16rpx;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.exchange-logo { font-size: 36rpx; }
.exchange-info { display: flex; flex-direction: column; gap: 6rpx; }
.exchange-name { font-size: 28rpx; color: #333; font-weight: 600; }
.exchange-tag { font-size: 20rpx; color: #999; }
.exchange-right {
  display: flex; align-items: center; gap: 16rpx; flex-shrink: 0;
}
.register-btn {
  padding: 10rpx 24rpx;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 30rpx;
}
.register-btn-text { font-size: 22rpx; color: #fff; font-weight: 600; }
.exchange-check {
  width: 40rpx; height: 40rpx;
  background: #1890ff; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
}
.check-icon { font-size: 24rpx; color: #fff; font-weight: 700; }

/* 账户类型 */
.type-tabs { display: flex; gap: 16rpx; }
.type-item {
  flex: 1; padding: 18rpx 0;
  border-radius: 12rpx;
  border: 2rpx solid #e8e8e8;
  text-align: center;
  font-size: 24rpx; color: #666;
}
.type-item.active {
  border-color: #1890ff;
  background: rgba(24,144,255,0.1);
  color: #1890ff; font-weight: 600;
}

/* 输入框 */
.input-wrap {
  display: flex; align-items: center;
  background: #fafafa;
  border: 1rpx solid #e8e8e8;
  border-radius: 12rpx;
  padding: 20rpx 24rpx;
}
.input-field {
  flex: 1; font-size: 28rpx; color: #333; background: transparent;
}
.input-count { font-size: 22rpx; color: #999; flex-shrink: 0; margin-left: 10rpx; }
.paste-btn {
  flex-shrink: 0; margin-left: 16rpx;
  background: rgba(24,144,255,0.15);
  border-radius: 8rpx; padding: 8rpx 18rpx;
}
.paste-text { font-size: 22rpx; color: #1890ff; }
.eye-btn { flex-shrink: 0; margin-left: 16rpx; padding: 8rpx; }
.eye-icon { font-size: 30rpx; }
.field-error { margin-top: 10rpx; }
.error-text { font-size: 22rpx; color: #ff4d4f; }

/* 教程引导 */
.guide-card {
  display: flex; align-items: center; gap: 20rpx;
  background: rgba(24,144,255,0.08);
  border: 1rpx solid rgba(24,144,255,0.2);
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}
.guide-icon { font-size: 36rpx; flex-shrink: 0; }
.guide-text-wrap { flex: 1; }
.guide-title { font-size: 26rpx; color: #1890ff; font-weight: 600; display: block; margin-bottom: 6rpx; }
.guide-desc { font-size: 22rpx; color: #666; display: block; }
.guide-arrow { font-size: 36rpx; color: #1890ff; flex-shrink: 0; }

/* 底部按钮 */
.bottom-bar {
  position: fixed; bottom: 0; left: 0; right: 0;
  background: #ffffff;
  display: flex; align-items: center; gap: 20rpx;
  padding: 20rpx 30rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.1);
  border-top: 1rpx solid #e8e8e8;
}
.verify-btn {
  flex: 1; padding: 28rpx 0; border-radius: 14rpx;
  background: #f5f5f5;
  border: 1rpx solid #e8e8e8;
  text-align: center;
}
.verify-btn text { font-size: 28rpx; color: #1890ff; font-weight: 600; }
.loading-btn { opacity: 0.6; }
.save-btn {
  flex: 1; padding: 28rpx 0; border-radius: 14rpx;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  text-align: center;
}
.save-btn text { font-size: 28rpx; color: #fff; font-weight: 700; }
.save-btn.disabled { background: #e8e8e8; }
.save-btn.disabled text { color: #999; }

/* 弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.6); z-index: 999;
  display: flex; align-items: center; justify-content: center;
}
.modal-dialog {
  width: 580rpx; background: #ffffff; border-radius: 24rpx;
  padding: 50rpx 40rpx 40rpx;
}
.success-icon-wrap { text-align: center; margin-bottom: 16rpx; }
.success-icon { font-size: 64rpx; }
.dialog-title { display: block; font-size: 32rpx; font-weight: 700; color: #333; text-align: center; margin-bottom: 16rpx; }
.dialog-desc { display: block; font-size: 26rpx; color: #666; text-align: center; margin-bottom: 40rpx; line-height: 1.6; }
.dialog-btns { display: flex; gap: 20rpx; }
.dialog-btn { flex: 1; padding: 26rpx 0; border-radius: 14rpx; text-align: center; font-size: 28rpx; font-weight: 600; }
.dialog-btn text { display: block; }
.dialog-btn.cancel { background: #f5f5f5; border: 1rpx solid #e8e8e8; }
.dialog-btn.cancel text { color: #666; }
.dialog-btn.confirm { background: linear-gradient(135deg, #1890ff, #40a9ff); }
.dialog-btn.confirm text { color: #fff; font-weight: 700; }
</style>
