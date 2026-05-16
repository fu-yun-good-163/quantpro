<template>
  <view class="page">
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部关闭 -->
    <view class="top-bar">
      <view class="close-btn" @click="goBack">
        <text class="close-icon">✕</text>
      </view>
    </view>

    <!-- Logo 区 -->
    <view class="logo-area">
      <view class="logo-icon-wrap">
        <text class="logo-icon">📊</text>
      </view>
      <text class="logo-name">QuantPro</text>
      <text class="logo-slogan">专业量化交易平台</text>
    </view>

    <!-- 登录/注册 Tab -->
    <view class="auth-tabs">
      <view class="auth-tab" :class="{active: mode === 'login'}" @click="switchMode('login')">
        <text>登录</text>
      </view>
      <view class="auth-tab" :class="{active: mode === 'register'}" @click="switchMode('register')">
        <text>注册</text>
      </view>
      <view class="tab-line" :style="{left: mode === 'login' ? '0' : '50%'}"></view>
    </view>

    <!-- ===== 邮箱/密码表单 ===== -->
    <view class="form-card">

      <!-- 邮箱 -->
      <view class="form-item">
        <text class="form-icon">✉️</text>
        <input
          class="form-input"
          type="text"
          v-model="email"
          placeholder="请输入邮箱地址"
          placeholder-style="color:#aaa"
        />
      </view>

      <!-- 邮箱验证码（注册时） -->
      <view class="form-item" v-if="mode === 'register'">
        <text class="form-icon">💬</text>
        <input
          class="form-input"
          type="number"
          v-model="emailCode"
          placeholder="请输入邮箱验证码"
          placeholder-style="color:#aaa"
          maxlength="6"
        />
        <view class="send-code-btn" :class="{disabled: counting}" @click="sendEmailCode">
          <text class="send-code-text">{{ counting ? countText : '获取验证码' }}</text>
        </view>
      </view>

      <!-- 密码 -->
      <view class="form-item">
        <text class="form-icon">🔒</text>
        <input
          class="form-input"
          :password="!showPwd"
          v-model="password"
          :placeholder="mode === 'register' ? '请设置密码（8位以上，含字母+数字）' : '请输入密码'"
          placeholder-style="color:#aaa"
        />
        <view class="eye-btn" @click="showPwd = !showPwd">
          <text>{{ showPwd ? '🙈' : '👁' }}</text>
        </view>
      </view>

      <!-- 确认密码（注册时） -->
      <view class="form-item" v-if="mode === 'register'">
        <text class="form-icon">🔒</text>
        <input
          class="form-input"
          password
          v-model="confirmPwd"
          placeholder="再次输入密码"
          placeholder-style="color:#aaa"
        />
      </view>

      <!-- 邀请码（注册选填） -->
      <view class="form-item" v-if="mode === 'register'">
        <text class="form-icon">🎟</text>
        <input
          class="form-input"
          type="text"
          v-model="inviteCode"
          placeholder="邀请码（选填，可获得额外奖励）"
          placeholder-style="color:#aaa"
        />
      </view>

      <!-- 错误提示 -->
      <view class="error-tip" v-if="errorMsg">
        <text class="error-text">⚠ {{ errorMsg }}</text>
      </view>

      <!-- 提交按钮 -->
      <view class="submit-btn" :class="{loading: submitting}" @click="onSubmit">
        <text class="submit-text">{{ submitting ? '处理中...' : (mode === 'login' ? '登录' : '注册') }}</text>
      </view>

      <!-- 忘记密码 -->
      <view v-if="mode === 'login'" class="forgot-wrap" @click="onForgot">
        <text class="forgot-text">忘记密码？</text>
      </view>

    </view>

    <!-- 服务协议 -->
    <view class="agreement-wrap">
      <view class="agree-check" @click="agreed = !agreed">
        <view class="check-box" :class="{checked: agreed}">
          <text v-if="agreed" class="check-mark">✓</text>
        </view>
      </view>
      <text class="agree-text">我已阅读并同意</text>
      <text class="agree-link" @click="openDoc('terms')">《用户协议》</text>
      <text class="agree-text">与</text>
      <text class="agree-link" @click="openDoc('privacy')">《隐私政策》</text>
    </view>

    <!-- ===== 开发演示入口 ===== -->
    <view class="dev-section">
      <view class="dev-divider">
        <view class="dev-line"></view>
        <text class="dev-label">演示账号</text>
        <view class="dev-line"></view>
      </view>
      <view class="dev-accounts">
        <view
          class="dev-account-btn"
          v-for="acc in devAccounts"
          :key="acc.uid"
          @click="devLogin(acc)"
        >
          <text class="dev-acc-avatar">{{ acc.avatar }}</text>
          <view class="dev-acc-info">
            <text class="dev-acc-name">{{ acc.nickname }}</text>
            <text class="dev-acc-email">{{ acc.email }}</text>
          </view>
          <view class="dev-acc-badge" :style="{background: acc.badgeColor}">
            <text class="dev-acc-badge-text">{{ acc.badge }}</text>
          </view>
        </view>
      </view>
    </view>

  </view>
</template>

<script>
import Auth from '@/utils/auth.js'
import Validator from '@/utils/validator.js'
import api from '@/utils/api.js'

export default {
  name: 'Login',
  data() {
    return {
      statusBarHeight: 44,
      mode: 'login',

      email: '',
      emailCode: '',
      password: '',
      confirmPwd: '',
      inviteCode: '',
      showPwd: false,
      agreed: true,
      submitting: false,
      errorMsg: '',

      counting: false,
      countdown: 60,
      countText: '60s',

      // ===== 演示账号（仅用于开发展示，生产可删除） =====
      devAccounts: [
        {
          uid: 'demo_001',
          nickname: '量化达人',
          email: 'vip@quantpro.dev',
          avatar: '👑',
          badge: 'VIP',
          badgeColor: 'linear-gradient(135deg,#1890ff,#40a9ff)',
          isVip: true,
          isAuth: true,
          expireDate: '2026-12-31',
          totalAsset: '128,560',
          profitRate: 18.6,
          rank: 88,
          todayProfit: 320,
          todayRate: 0.25
        },
        {
          uid: 'demo_002',
          nickname: '新手用户',
          email: 'newbie@quantpro.dev',
          avatar: '🙂',
          badge: '普通',
          badgeColor: '#aaa',
          isVip: false,
          isAuth: false,
          expireDate: '',
          totalAsset: '3,200',
          profitRate: 2.1,
          rank: 1204,
          todayProfit: 12,
          todayRate: 0.38
        }
      ]
    }
  },

  onLoad(options) {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    if (options && options.mode === 'register') {
      this.mode = 'register'
    }
  },

  methods: {
    goBack() {
      const pages = getCurrentPages()
      if (pages.length > 1) {
        uni.navigateBack()
      } else {
        uni.switchTab({ url: '/pages/home/home' })
      }
    },

    switchMode(m) {
      this.mode = m
      this.errorMsg = ''
      this.email = ''
      this.password = ''
      this.confirmPwd = ''
      this.emailCode = ''
      this.inviteCode = ''
    },

    async sendEmailCode() {
      if (this.counting) return
      if (!this.email || !Validator.isEmail(this.email)) {
        this.errorMsg = '请先输入正确的邮箱地址'
        return
      }
      this.errorMsg = ''
      try {
        await api.auth.sendEmailCode({ email: this.email, type: this.mode })
        uni.showToast({ title: '验证码已发送', icon: 'success' })
        this.counting = true
        this.countdown = 60
        const timer = setInterval(() => {
          this.countdown--
          this.countText = this.countdown + 's'
          if (this.countdown <= 0) {
            clearInterval(timer)
            this.counting = false
            this.countText = '60s'
          }
        }, 1000)
      } catch (err) {
        // 错误 toast 已在 request.js 统一处理
      }
    },

    validate() {
      this.errorMsg = ''
      if (!this.email || !Validator.isEmail(this.email)) {
        this.errorMsg = '请输入正确的邮箱地址'
        return false
      }
      if (!this.password || this.password.length < 8) {
        this.errorMsg = '密码不少于 8 位'
        return false
      }
      if (this.mode === 'register') {
        if (!Validator.isValidPassword(this.password)) {
          this.errorMsg = '密码至少8位，需同时包含字母和数字'
          return false
        }
        if (this.password !== this.confirmPwd) {
          this.errorMsg = '两次密码不一致'
          return false
        }
        if (!this.emailCode || !Validator.isValidCode(this.emailCode)) {
          this.errorMsg = '请输入正确的邮箱验证码（4-6位数字）'
          return false
        }
      }
      if (!this.agreed) {
        this.errorMsg = '请先同意用户协议和隐私政策'
        return false
      }
      return true
    },

    async onSubmit() {
      if (!this.validate()) return
      this.submitting = true
      try {
        let res
        if (this.mode === 'login') {
          res = await api.auth.login({ email: this.email, password: this.password })
        } else {
          res = await api.auth.register({
            email: this.email,
            password: this.password,
            emailCode: this.emailCode,
            inviteCode: this.inviteCode || undefined,
          })
        }
        // 保存登录态
        Auth.login(res.token, 'email', res.userInfo || null)
        uni.showToast({ title: this.mode === 'login' ? '登录成功' : '注册成功', icon: 'success' })
        setTimeout(() => {
          if (this.mode === 'register') {
            uni.navigateTo({ url: '/pages/profile/account/kyc' })
          } else {
            const pages = getCurrentPages()
            if (pages.length > 1) uni.navigateBack()
            else uni.switchTab({ url: '/pages/profile/profile' })
          }
        }, 800)
      } catch (err) {
        // 错误 toast 已在 request.js 统一处理
      } finally {
        this.submitting = false
      }
    },

    onForgot() {
      uni.showModal({
        title: '重置密码',
        content: '重置链接将发送到你注册的邮箱，请前往邮箱操作',
        confirmText: '发送',
        cancelText: '取消',
        success: async (res) => {
          if (res.confirm) {
            if (!this.email || !Validator.isEmail(this.email)) {
              uni.showToast({ title: '请先填写注册邮箱', icon: 'none' })
              return
            }
            try {
              await api.auth.forgotPassword({ email: this.email })
              uni.showToast({ title: '重置链接已发送', icon: 'success' })
            } catch (err) {
              // 错误 toast 已在 request.js 统一处理
            }
          }
        }
      })
    },

    openDoc(type) {
      uni.showToast({ title: type === 'terms' ? '用户协议' : '隐私政策', icon: 'none' })
    },

    // ===== 演示快速登录 =====
    devLogin(acc) {
      const fakeToken = 'dev_token_' + acc.uid + '_' + Date.now()
      const userInfo = {
        uid: acc.uid,
        nickname: acc.nickname,
        avatar: acc.avatar || '👤',
        isVip: acc.isVip,
        isAuth: acc.isAuth,
        expireDate: acc.expireDate || '',
        totalAsset: acc.totalAsset || '0',
        profitRate: acc.profitRate || 0,
        rank: acc.rank || 0,
        todayProfit: acc.todayProfit || 0,
        todayRate: acc.todayRate || 0
      }
      Auth.login(fakeToken, 'email', userInfo)
      uni.showToast({ title: `已切换：${acc.nickname}`, icon: 'success' })
      setTimeout(() => {
        uni.switchTab({ url: '/pages/profile/profile' })
      }, 800)
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%); color: #333; padding-bottom: 60rpx; }
.status-bar { background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%); }

.top-bar { display: flex; padding: 16rpx 30rpx; }
.close-btn {
  width: 60rpx; height: 60rpx;
  display: flex; align-items: center; justify-content: center;
  background: rgba(255,255,255,0.8); border-radius: 50%;
}
.close-icon { font-size: 28rpx; color: #999; }

/* Logo */
.logo-area { display: flex; flex-direction: column; align-items: center; padding: 32rpx 0 48rpx; }
.logo-icon-wrap {
  width: 120rpx; height: 120rpx;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 30rpx; border: 2rpx solid rgba(24,144,255,0.3);
  display: flex; align-items: center; justify-content: center; margin-bottom: 18rpx;
}
.logo-icon { font-size: 60rpx; }
.logo-name { font-size: 44rpx; font-weight: 800; color: #1890ff; margin-bottom: 8rpx; }
.logo-slogan { font-size: 24rpx; color: #999; }

/* Tab */
.auth-tabs {
  display: flex; position: relative;
  margin: 0 60rpx 36rpx;
  border-bottom: 1rpx solid #e8e8e8;
}
.auth-tab { flex: 1; text-align: center; padding: 20rpx 0; font-size: 30rpx; color: #999; }
.auth-tab.active { color: #333; font-weight: 700; }
.tab-line {
  position: absolute; bottom: -1rpx; width: 50%; height: 4rpx;
  background: linear-gradient(90deg, #1890ff, #40a9ff);
  border-radius: 2rpx; transition: left 0.3s;
}

/* 表单 */
.form-card { padding: 0 40rpx; }
.form-item {
  display: flex; align-items: center;
  background: #ffffff; border: 1rpx solid #e8e8e8;
  border-radius: 16rpx; padding: 24rpx 28rpx;
  margin-bottom: 20rpx; gap: 16rpx;
}
.form-icon { font-size: 28rpx; flex-shrink: 0; }
.form-input { flex: 1; font-size: 30rpx; color: #333; background: transparent; }
.eye-btn { flex-shrink: 0; font-size: 28rpx; padding: 6rpx; }
.send-code-btn {
  flex-shrink: 0; background: rgba(24,144,255,0.12);
  border: 1rpx solid rgba(24,144,255,0.3); border-radius: 10rpx; padding: 10rpx 20rpx;
}
.send-code-btn.disabled { opacity: 0.5; }
.send-code-text { font-size: 22rpx; color: #1890ff; white-space: nowrap; }
.error-tip { margin-bottom: 16rpx; }
.error-text { font-size: 24rpx; color: #ff4d4f; }
.submit-btn {
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 16rpx; padding: 34rpx 0; text-align: center; margin-bottom: 20rpx;
  box-shadow: 0 4rpx 20rpx rgba(24,144,255,0.35);
}
.submit-btn.loading { opacity: 0.7; }
.submit-text { font-size: 32rpx; color: #fff; font-weight: 700; }
.forgot-wrap { text-align: right; padding-right: 4rpx; }
.forgot-text { font-size: 24rpx; color: #999; }

/* 协议 */
.agreement-wrap {
  display: flex; align-items: center; justify-content: center;
  flex-wrap: wrap; gap: 6rpx; padding: 0 40rpx; margin-top: 30rpx;
}
.agree-check { flex-shrink: 0; }
.check-box {
  width: 32rpx; height: 32rpx; border: 2rpx solid #e8e8e8;
  border-radius: 6rpx; display: flex; align-items: center; justify-content: center;
}
.check-box.checked { background: #1890ff; border-color: #1890ff; }
.check-mark { font-size: 22rpx; color: #fff; font-weight: 700; }
.agree-text { font-size: 22rpx; color: #999; }
.agree-link { font-size: 22rpx; color: #1890ff; }

/* 演示账号区 */
.dev-section { margin: 40rpx 40rpx 0; }
.dev-divider {
  display: flex; align-items: center; gap: 16rpx; margin-bottom: 24rpx;
}
.dev-line { flex: 1; height: 1rpx; background: #e8e8e8; }
.dev-label { font-size: 22rpx; color: #bbb; flex-shrink: 0; letter-spacing: 2rpx; }
.dev-accounts { display: flex; flex-direction: column; gap: 16rpx; }
.dev-account-btn {
  display: flex; align-items: center; gap: 20rpx;
  background: #fff; border: 1rpx solid #e8e8e8;
  border-radius: 16rpx; padding: 20rpx 24rpx;
}
.dev-acc-avatar { font-size: 40rpx; flex-shrink: 0; }
.dev-acc-info { flex: 1; }
.dev-acc-name { font-size: 28rpx; color: #333; font-weight: 600; display: block; margin-bottom: 6rpx; }
.dev-acc-email { font-size: 22rpx; color: #aaa; display: block; }
.dev-acc-badge {
  flex-shrink: 0; border-radius: 20rpx; padding: 6rpx 18rpx;
}
.dev-acc-badge-text { font-size: 20rpx; color: #fff; font-weight: 700; }
</style>
