<template>
  <view class="about-page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">关于我们</text>
      <view style="width:60rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-content">
      <!-- Logo区 -->
      <view class="logo-section">
        <view class="logo-wrap">
          <text class="logo-icon">📊</text>
        </view>
        <text class="app-name">QuantPro</text>
        <text class="app-slogan">智能量化，让投资更简单</text>
        <view class="version-badge">
          <text>v1.0.0</text>
        </view>
      </view>

      <!-- 简介 -->
      <view class="intro-card">
        <view class="intro-title">
          <text>📖 平台简介</text>
        </view>
        <text class="intro-text">
          QuantPro 是专业的智能量化交易平台，提供申请合作成为交易员、7x24小时自动交易等功能。我们致力于为用户提供安全、稳定、高效的量化交易体验。
        </text>
      </view>

      <!-- 核心功能 -->
      <view class="features-section">
        <view class="section-title">
          <text>✨ 核心功能</text>
        </view>
        <view class="feature-list">
          <view class="feature-item">
            <view class="feature-icon-wrap" style="background: linear-gradient(135deg,#f093fb,#f5576c);">
              <text class="feature-icon">📊</text>
            </view>
            <view class="feature-info">
              <text class="feature-name">多策略运行</text>
              <text class="feature-desc">支持多个量化策略同时并行自动执行</text>
            </view>
          </view>
          <view class="feature-item">
            <view class="feature-icon-wrap" style="background: linear-gradient(135deg,#4facfe,#00f2fe);">
              <text class="feature-icon">📈</text>
            </view>
            <view class="feature-info">
              <text class="feature-name">申请合作</text>
              <text class="feature-desc">申请成为交易员，发布策略共享收益</text>
            </view>
          </view>
          <view class="feature-item">
            <view class="feature-icon-wrap" style="background: linear-gradient(135deg,#43e97b,#38f9d7);">
              <text class="feature-icon">🔐</text>
            </view>
            <view class="feature-info">
              <text class="feature-name">安全可靠</text>
              <text class="feature-desc">只读API权限，资金绝对安全</text>
            </view>
          </view>
          <view class="feature-item">
            <view class="feature-icon-wrap" style="background: linear-gradient(135deg,#faad14,#d48806);">
              <text class="feature-icon">⚡</text>
            </view>
            <view class="feature-info">
              <text class="feature-name">全天候运行</text>
              <text class="feature-desc">7x24小时不间断自动交易</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 联系方式 -->
      <view class="contact-section">
        <view class="section-title">
          <text>📞 联系我们</text>
        </view>
        <view class="contact-list">
          <view class="contact-item" @click="copyEmail">
            <view class="contact-icon">
              <text>📧</text>
            </view>
            <view class="contact-info">
              <text class="contact-label">官方邮箱</text>
              <text class="contact-val">support@quantpro.io</text>
            </view>
            <text class="contact-arrow">›</text>
          </view>
          <view class="contact-item" @click="goContact">
            <view class="contact-icon">
              <text>💬</text>
            </view>
            <view class="contact-info">
              <text class="contact-label">在线客服</text>
              <text class="contact-val">7x24小时服务</text>
            </view>
            <text class="contact-arrow">›</text>
          </view>
          <view class="contact-item" @click="openWebsite">
            <view class="contact-icon">
              <text>🌐</text>
            </view>
            <view class="contact-info">
              <text class="contact-label">官方网站</text>
              <text class="contact-val">www.quantpro.io</text>
            </view>
            <text class="contact-arrow">›</text>
          </view>
        </view>
      </view>

      <!-- 法律链接 -->
      <view class="legal-section">
        <view class="legal-item" @click="openAgreement">
          <text>用户协议</text>
          <text class="legal-arrow">›</text>
        </view>
        <view class="legal-item" @click="openPrivacy">
          <text>隐私政策</text>
          <text class="legal-arrow">›</text>
        </view>
      </view>

      <view style="height: 60rpx;"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      statusBarHeight: 44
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
    copyEmail() {
      uni.setClipboardData({
        data: 'support@quantpro.io',
        success: () => {
          uni.showToast({ title: '邮箱已复制', icon: 'success' })
        }
      })
    },
    goContact() {
      uni.navigateTo({ url: '/pages/service/service/chat' })
    },
    openWebsite() {
      uni.showToast({ title: '即将跳转官网', icon: 'none' })
    },
    openAgreement() {
      uni.showToast({ title: '用户协议开发中', icon: 'none' })
    },
    openPrivacy() {
      uni.showToast({ title: '隐私政策开发中', icon: 'none' })
    }
  }
}
</script>

<style scoped>
.about-page { min-height: 100vh; background: #f5f7fa; }
.status-bar { background: #f5f7fa; }
.header { background: #fff; padding: 20rpx 30rpx; display: flex; align-items: center; justify-content: space-between; border-bottom: 1rpx solid #eee; }
.header-title { font-size: 38rpx; font-weight: 700; color: #333; flex: 1; text-align: center; }
.back-btn { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.back-icon { font-size: 48rpx; color: #333; font-weight: 300; }
.scroll-content { height: calc(100vh - 120rpx); }

/* Logo区 */
.logo-section {
  display: flex; flex-direction: column; align-items: center;
  padding: 60rpx 30rpx 40rpx; gap: 16rpx;
}
.logo-wrap {
  width: 140rpx; height: 140rpx; background: linear-gradient(135deg, #f0b429, #ff9a00);
  border-radius: 40rpx; display: flex; align-items: center; justify-content: center;
  box-shadow: 0 8rpx 30rpx rgba(240,180,41,0.3);
}
.logo-icon { font-size: 70rpx; }
.app-name { font-size: 42rpx; font-weight: 700; color: #1a1a2e; }
.app-slogan { font-size: 24rpx; color: #999; }
.version-badge {
  padding: 8rpx 24rpx; background: #f0f0f0;
  border-radius: 20rpx; border: 1rpx solid #e8e8e8;
}
.version-badge text { font-size: 20rpx; color: #aaa; }

/* 简介卡 */
.intro-card {
  margin: 0 30rpx 30rpx; background: #fff; border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.intro-title { font-size: 26rpx; color: #f0b429; font-weight: 600; margin-bottom: 16rpx; }
.intro-text { font-size: 24rpx; color: #666; line-height: 1.7; }

/* 功能区 */
.features-section { margin: 0 30rpx 30rpx; }
.section-title { font-size: 28rpx; font-weight: 700; color: #1a1a2e; margin-bottom: 20rpx; }
.feature-list { display: flex; flex-direction: column; gap: 16rpx; }
.feature-item {
  display: flex; align-items: center; gap: 20rpx;
  background: #fff; border-radius: 16rpx; padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.feature-icon-wrap {
  width: 60rpx; height: 60rpx; border-radius: 16rpx;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.feature-icon { font-size: 32rpx; }
.feature-info { flex: 1; display: flex; flex-direction: column; gap: 6rpx; }
.feature-name { font-size: 26rpx; color: #333; font-weight: 600; }
.feature-desc { font-size: 22rpx; color: #999; }

/* 联系区 */
.contact-section { margin: 0 30rpx 30rpx; }
.contact-list { display: flex; flex-direction: column; gap: 16rpx; }
.contact-item {
  display: flex; align-items: center; gap: 20rpx;
  background: #fff; border-radius: 16rpx; padding: 24rpx 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.contact-icon {
  width: 48rpx; height: 48rpx; background: rgba(240,180,41,0.1);
  border-radius: 12rpx; display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.contact-icon text { font-size: 28rpx; }
.contact-info { flex: 1; display: flex; flex-direction: column; gap: 4rpx; }
.contact-label { font-size: 22rpx; color: #999; }
.contact-val { font-size: 26rpx; color: #333; font-weight: 600; }
.contact-arrow { font-size: 36rpx; color: #ccc; }

/* 法律区 */
.legal-section { margin: 0 30rpx 30rpx; }
.legal-item {
  display: flex; justify-content: space-between; align-items: center;
  background: #fff; border-radius: 16rpx; padding: 26rpx 30rpx;
  margin-bottom: 12rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.legal-item text:first-child { font-size: 26rpx; color: #333; }
.legal-arrow { font-size: 32rpx; color: #ccc; }
.legal-item:last-child { margin-bottom: 0; }
</style>
