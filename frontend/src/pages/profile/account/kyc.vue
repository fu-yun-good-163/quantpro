<template>
  <view class="page">
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <view class="nav-bar">
      <view class="nav-back" @click="goBack">
        <text class="nav-back-icon">‹</text>
      </view>
      <text class="nav-title">实名认证</text>
      <view class="nav-right-placeholder"></view>
    </view>

    <view class="scroll-body">

      <view v-if="isApproved" class="passed-area">
        <view class="passed-icon-wrap">
          <text class="passed-icon">✅</text>
        </view>
        <text class="passed-title">实名认证已通过</text>
        <text class="passed-sub">认证时间：{{ formatTime(authInfo.authSubmittedAt) }}</text>
        <view class="passed-info-card">
          <view class="passed-info-row">
            <text class="passed-info-key">真实姓名</text>
            <text class="passed-info-val">{{ maskName(authInfo.realName) }}</text>
          </view>
          <view class="passed-info-row">
            <text class="passed-info-key">证件号码</text>
            <text class="passed-info-val">{{ maskIdCard(authInfo.idCard) }}</text>
          </view>
        </view>
      </view>

      <view v-else-if="isPending" class="reviewing-area">
        <view class="reviewing-icon-wrap">
          <text class="reviewing-icon">⏳</text>
        </view>
        <text class="reviewing-title">认证审核中</text>
        <text class="reviewing-sub">提交时间：{{ formatTime(authInfo.authSubmittedAt) }}</text>
        <text class="reviewing-desc">预计 1~24 小时内完成审核，审核结果将通过消息通知你</text>
        <view class="reviewing-steps">
          <view class="review-step">
            <view class="review-step-dot done">
              <text class="review-dot-icon">✓</text>
            </view>
            <view class="review-step-content">
              <text class="review-step-title done">提交成功</text>
              <text class="review-step-desc">资料已上传至审核系统</text>
            </view>
          </view>
          <view class="review-step">
            <view class="review-step-dot active">
              <view class="review-dot-loading"></view>
            </view>
            <view class="review-step-content">
              <text class="review-step-title active">人工审核</text>
              <text class="review-step-desc">管理员正在核查真实性</text>
            </view>
          </view>
          <view class="review-step">
            <view class="review-step-dot"></view>
            <view class="review-step-content">
              <text class="review-step-title">审核完成</text>
              <text class="review-step-desc">结果将通过消息推送</text>
            </view>
          </view>
        </view>
      </view>

      <view v-else class="form-area">
        <view v-if="isRejected" class="reject-banner">
          <text class="reject-icon">⚠️</text>
          <view class="reject-content">
            <text class="reject-title">审核未通过</text>
            <text class="reject-text">{{ authInfo.authRejectReason || '认证信息不符合要求，请修改后重新提交' }}</text>
          </view>
        </view>

        <view v-if="showNetError" class="net-error-banner">
          <text class="net-error-icon">📡</text>
          <text class="net-error-text">{{ netErrorMsg }}</text>
          <text class="net-error-retry" @click="loadAuthInfo(true)">重试</text>
        </view>

        <view class="tip-card">
          <text class="tip-title">{{ isRejected ? '请修改信息后重新提交' : '请填写真实身份信息' }}</text>
          <text class="tip-desc">请确保填写的姓名和身份证号码与您的证件一致，信息将用于身份验证</text>
        </view>

        <view class="form-card" :key="'kyc-form-' + authStatus">
          <view class="form-item">
            <text class="form-label">真实姓名</text>
            <!-- #ifdef H5 -->
            <input
              class="form-input native-input"
              type="text"
              v-model="form.realName"
              @input="markFormDirty"
              placeholder="请输入证件上的真实姓名"
              :disabled="submitting"
            />
            <!-- #endif -->
            <!-- #ifndef H5 -->
            <input
              class="form-input"
              type="text"
              v-model="form.realName"
              @input="markFormDirty"
              placeholder="请输入证件上的真实姓名"
              placeholder-style="color:#999"
              :disabled="submitting"
            />
            <!-- #endif -->
          </view>

          <view class="form-item">
            <text class="form-label">身份证号码</text>
            <!-- #ifdef H5 -->
            <input
              class="form-input native-input"
              type="text"
              v-model="form.idCard"
              @input="markFormDirty"
              placeholder="请输入18位身份证号码"
              maxlength="18"
              :disabled="submitting"
            />
            <!-- #endif -->
            <!-- #ifndef H5 -->
            <input
              class="form-input"
              type="text"
              v-model="form.idCard"
              @input="markFormDirty"
              placeholder="请输入18位身份证号码"
              placeholder-style="color:#999"
              :disabled="submitting"
              maxlength="18"
            />
            <!-- #endif -->
          </view>
        </view>

        <view v-if="errorMsg" class="error-banner">
          <text class="error-icon">⚠️</text>
          <text class="error-text">{{ errorMsg }}</text>
        </view>

        <view class="submit-btn" :class="{disabled: !canSubmit || submitting}" @click="onSubmit">
          <text class="submit-text">{{ submitBtnText }}</text>
        </view>

        <view class="privacy-notice">
          <text class="privacy-icon">🔒</text>
          <text class="privacy-text">你的证件信息经过加密存储，仅用于法规合规目的，不用于任何商业用途</text>
        </view>
      </view>

    </view>

  </view>
</template>

<script>
import api from '@/utils/api.js'
import Auth from '@/utils/auth.js'

export default {
  name: 'KYC',
  data() {
    return {
      statusBarHeight: 44,
      authStatus: 0,
      authInfo: {
        realName: '',
        idCard: '',
        authRejectReason: '',
        authSubmittedAt: ''
      },
      form: {
        realName: '',
        idCard: ''
      },
      errorMsg: '',
      submitting: false,
      loading: false,
      showNetError: false,
      netErrorMsg: '',
      formDirty: false,
      authInfoLoaded: false
    }
  },

  computed: {
    isApproved() {
      return this.authStatus === 2
    },
    isPending() {
      return this.authStatus === 1
    },
    isRejected() {
      return this.authStatus === 3
    },
    canSubmit() {
      if (!this.form.realName || !this.form.idCard) return false
      if (!this.validateIdCard(this.form.idCard)) return false
      return true
    },
    submitBtnText() {
      if (this.submitting) return '提交中...'
      return this.isRejected ? '重新提交认证' : '提交认证'
    }
  },

  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    if (!Auth.isLoggedIn()) {
      uni.showToast({ title: '请先登录', icon: 'none' })
      setTimeout(() => Auth.redirectToLogin(), 800)
      return
    }
    this.loadAuthInfo()
  },

  methods: {
    goBack() { uni.navigateBack() },

    markFormDirty() {
      this.formDirty = true
    },

    normalizeAuthStatus(status) {
      const n = Number(status)
      return Number.isFinite(n) ? n : 0
    },

    isMaskedIdCard(idCard) {
      return typeof idCard === 'string' && idCard.includes('*')
    },

    syncFormFromAuth() {
      // 用户已开始编辑时，不要用接口数据覆盖输入框
      if (this.formDirty) return
      // 未提交或已驳回：展示可编辑表单并回填上次提交内容
      if (this.authStatus !== 0 && this.authStatus !== 3) return
      this.form.realName = this.authInfo.realName || ''
      const idCard = this.authInfo.idCard || ''
      this.form.idCard = this.isMaskedIdCard(idCard) ? '' : idCard
    },

    async loadAuthInfo(force = false) {
      if (this.loading) return
      if (this.formDirty && !force) return
      this.loading = true
      try {
        const data = await api.kyc.getInfo()
        this.authStatus = this.normalizeAuthStatus(data.authStatus)
        this.authInfo = {
          realName: data.realName || '',
          idCard: data.idCard || '',
          authRejectReason: data.authRejectReason || '',
          authSubmittedAt: data.authSubmittedAt || ''
        }
        this.authInfoLoaded = true
        this.syncFormFromAuth()
      } catch (e) {
        console.error('加载认证信息失败', e)
        if (e?.code === 401) {
          return
        }
        this.authStatus = 0
        this.netErrorMsg = e?.message || '网络请求失败，请稍后重试'
        this.showNetError = true
        setTimeout(() => {
          this.showNetError = false
        }, 3000)
      } finally {
        this.loading = false
      }
    },

    validateIdCard(idCard) {
      const reg = /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/
      return reg.test(idCard)
    },

    async onSubmit() {
      if (!this.canSubmit) {
        if (!this.form.realName) {
          this.errorMsg = '请输入真实姓名'
        } else if (!this.validateIdCard(this.form.idCard)) {
          this.errorMsg = '请输入正确的18位身份证号码'
        }
        return
      }
      this.submitting = true
      this.errorMsg = ''
      const wasRejected = this.isRejected
      this.formDirty = false
      try {
        await api.kyc.submit({
          realName: this.form.realName.trim(),
          idCard: this.form.idCard.trim()
        })
        uni.showToast({ title: wasRejected ? '已重新提交，等待审核' : '已提交，等待审核', icon: 'success' })
        this.authStatus = 1
        this.authInfo.authRejectReason = ''
        this.authInfo.authSubmittedAt = new Date().toISOString()
        this.authInfo.realName = this.form.realName
        this.authInfo.idCard = this.form.idCard
      } catch (e) {
        console.error('提交认证失败', e)
      } finally {
        this.submitting = false
      }
    },

    maskName(name) {
      if (!name) return ''
      if (name.length <= 1) return name
      return name.charAt(0) + '*'.repeat(name.length - 1)
    },

    maskIdCard(idCard) {
      if (!idCard || idCard.length < 8) return idCard
      return idCard.substring(0, 3) + '***********' + idCard.substring(idCard.length - 4)
    },

    formatTime(timeStr) {
      if (!timeStr) return ''
      try {
        const date = new Date(timeStr)
        const y = date.getFullYear()
        const m = String(date.getMonth() + 1).padStart(2, '0')
        const d = String(date.getDate()).padStart(2, '0')
        const h = String(date.getHours()).padStart(2, '0')
        const min = String(date.getMinutes()).padStart(2, '0')
        return `${y}-${m}-${d} ${h}:${min}`
      } catch (e) {
        return timeStr
      }
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%); color: #333; display: flex; flex-direction: column; }
.status-bar { background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%); }

.nav-bar {
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 30rpx; height: 88rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
}
.nav-back { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.nav-back-icon { font-size: 50rpx; color: #1890ff; line-height: 1; }
.nav-title { font-size: 34rpx; font-weight: 700; color: #333; }
.nav-right-placeholder { width: 60rpx; }

.scroll-body { flex: 1; background: transparent; overflow-y: auto; -webkit-overflow-scrolling: touch; }
.ph-color { color: #999; }

.passed-area { padding: 60rpx 40rpx; display: flex; flex-direction: column; align-items: center; }
.passed-icon-wrap { font-size: 100rpx; margin-bottom: 24rpx; }
.passed-title { font-size: 36rpx; font-weight: 800; color: #333; margin-bottom: 10rpx; }
.passed-sub { font-size: 24rpx; color: #999; margin-bottom: 40rpx; }
.passed-info-card {
  width: 100%; background: #ffffff; border: 1rpx solid #e8e8e8; border-radius: 20rpx;
  padding: 28rpx;
}
.passed-info-row {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16rpx 0; border-bottom: 1rpx solid #f0f0f0;
}
.passed-info-row:last-child { border-bottom: none; }
.passed-info-key { font-size: 26rpx; color: #999; }
.passed-info-val { font-size: 26rpx; color: #333; font-weight: 600; }

.reviewing-area { padding: 60rpx 40rpx; display: flex; flex-direction: column; align-items: center; }
.reviewing-icon-wrap { font-size: 80rpx; margin-bottom: 24rpx; }
.reviewing-title { font-size: 36rpx; font-weight: 800; color: #333; margin-bottom: 12rpx; }
.reviewing-sub { font-size: 24rpx; color: #999; margin-bottom: 8rpx; }
.reviewing-desc { font-size: 24rpx; color: #999; text-align: center; margin-bottom: 40rpx; line-height: 1.6; }
.reviewing-steps { width: 100%; display: flex; flex-direction: column; gap: 0; }
.review-step { display: flex; gap: 20rpx; padding-bottom: 30rpx; position: relative; }
.review-step:not(:last-child)::after {
  content: ''; position: absolute; left: 18rpx; top: 40rpx;
  width: 2rpx; height: calc(100% - 10rpx); background: #e8e8e8;
}
.review-step-dot {
  width: 40rpx; height: 40rpx; border-radius: 50%; flex-shrink: 0;
  background: #fafafa; border: 2rpx solid #e8e8e8;
  display: flex; align-items: center; justify-content: center; z-index: 1;
}
.review-step-dot.done { background: #52c41a; border-color: #52c41a; }
.review-step-dot.active { background: #1890ff; border-color: #1890ff; }
.review-dot-icon { font-size: 22rpx; color: #fff; font-weight: 700; }
.review-dot-loading { width: 16rpx; height: 16rpx; border-radius: 50%; background: #fff; animation: dotPulse 1s ease-in-out infinite; }
@keyframes dotPulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.4; } }
.review-step-content { flex: 1; padding-top: 4rpx; }
.review-step-title { font-size: 26rpx; color: #999; font-weight: 600; display: block; margin-bottom: 6rpx; }
.review-step-title.done { color: #52c41a; }
.review-step-title.active { color: #1890ff; }
.review-step-desc { font-size: 22rpx; color: #999; }

.form-area { padding: 24rpx 30rpx 80rpx; }

.reject-banner {
  display: flex; align-items: flex-start; gap: 12rpx;
  background: rgba(255,77,79,0.08); border: 1rpx solid rgba(255,77,79,0.2);
  border-radius: 12rpx; padding: 16rpx 20rpx; margin-bottom: 24rpx;
}
.reject-icon { font-size: 26rpx; flex-shrink: 0; margin-top: 4rpx; }
.reject-content { flex: 1; }
.reject-title { font-size: 28rpx; font-weight: 600; color: #ff4d4f; display: block; margin-bottom: 8rpx; }
.reject-text { font-size: 24rpx; color: #ff4d4f; line-height: 1.5; display: block; }

.net-error-banner {
  display: flex; align-items: center; justify-content: space-between;
  background: rgba(24,144,255,0.08); border: 1rpx solid rgba(24,144,255,0.2);
  border-radius: 12rpx; padding: 16rpx 20rpx; margin-bottom: 24rpx;
}
.net-error-icon { font-size: 26rpx; flex-shrink: 0; }
.net-error-text { font-size: 24rpx; color: #1890ff; flex: 1; margin-left: 12rpx; line-height: 1.5; }
.net-error-retry { font-size: 24rpx; color: #1890ff; font-weight: 600; padding: 8rpx 16rpx; background: rgba(24,144,255,0.15); border-radius: 8rpx; }

.tip-card {
  background: rgba(24,144,255,0.06); border: 1rpx solid rgba(24,144,255,0.2);
  border-radius: 16rpx; padding: 24rpx; margin-bottom: 24rpx;
}
.tip-title { font-size: 28rpx; font-weight: 600; color: #1890ff; display: block; margin-bottom: 8rpx; }
.tip-desc { font-size: 24rpx; color: #666; line-height: 1.6; }

.form-card {
  background: #ffffff; border: 1rpx solid #e8e8e8;
  border-radius: 20rpx; padding: 24rpx; margin-bottom: 24rpx;
}
.form-item { margin-bottom: 24rpx; }
.form-item:last-child { margin-bottom: 0; }
.form-label { font-size: 26rpx; color: #666; display: block; margin-bottom: 12rpx; font-weight: 500; }
.form-input {
  width: 100%; background: #fafafa; border: 1rpx solid #e8e8e8;
  border-radius: 14rpx; padding: 22rpx 24rpx; font-size: 28rpx; color: #333;
  box-sizing: border-box;
  pointer-events: auto;
  -webkit-user-select: text;
  user-select: text;
}
.form-input:disabled { background: #f5f5f5; color: #999; }
.form-card, .form-item { pointer-events: auto; }
.native-input {
  display: block;
  height: 88rpx;
  line-height: 88rpx;
  outline: none;
  -webkit-appearance: none;
}
.native-input::placeholder { color: #999; }

.error-banner {
  display: flex; align-items: flex-start; gap: 12rpx;
  background: rgba(255,77,79,0.08); border: 1rpx solid rgba(255,77,79,0.2);
  border-radius: 12rpx; padding: 16rpx 20rpx; margin-bottom: 20rpx;
}
.error-icon { font-size: 26rpx; flex-shrink: 0; }
.error-text { font-size: 24rpx; color: #ff4d4f; line-height: 1.5; }

.submit-btn {
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 16rpx; padding: 36rpx 0; text-align: center; margin-bottom: 20rpx;
}
.submit-btn.disabled { opacity: 0.4; }
.submit-text { font-size: 32rpx; font-weight: 700; color: #fff; }

.privacy-notice {
  display: flex; align-items: flex-start; gap: 14rpx;
  background: rgba(24,144,255,0.08); border: 1rpx solid rgba(24,144,255,0.2);
  border-radius: 14rpx; padding: 20rpx 24rpx;
}
.privacy-icon { font-size: 26rpx; flex-shrink: 0; }
.privacy-text { font-size: 22rpx; color: #666; line-height: 1.6; }
</style>
