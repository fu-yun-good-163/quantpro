<template>
  <view class="guide-page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部跳过按钮 -->
    <view class="skip-bar">
      <view class="skip-btn" @click="skipGuide">
        <text>跳过</text>
      </view>
    </view>

    <!-- 轮播引导 -->
    <swiper class="guide-swiper" circular :indicator-dots="false" @change="onSwiperChange">
      <!-- Step 1 -->
      <swiper-item>
        <view class="guide-slide">
          <text class="slide-icon">🚀</text>
          <text class="slide-title">欢迎使用 QuantPro</text>
          <text class="slide-desc">专业的智能量化交易平台，让投资更简单</text>
          <view class="slide-features">
            <view class="feature-row">
              <text class="feature-icon">✓</text>
              <text class="feature-text">申请合作 · 成为交易员</text>
            </view>
            <view class="feature-row">
              <text class="feature-icon">✓</text>
              <text class="feature-text">多策略并行自动运行</text>
            </view>
            <view class="feature-row">
              <text class="feature-icon">✓</text>
              <text class="feature-text">7x24小时自动交易</text>
            </view>
          </view>
        </view>
      </swiper-item>

      <!-- Step 2 -->
      <swiper-item>
        <view class="guide-slide">
          <text class="slide-icon">🔑</text>
          <text class="slide-title">绑定交易所API</text>
          <text class="slide-desc">安全连接你的交易所账户，开始自动交易</text>
          <view class="api-preview">
            <view class="api-card">
              <view class="api-header">
                <text class="api-title">支持交易所</text>
              </view>
              <view class="api-list">
                <text class="api-item">OKX</text>
                <text class="api-item">Binance</text>
                <text class="api-item">Bybit</text>
                <text class="api-item">Gate.io</text>
              </view>
            </view>
          </view>
        </view>
      </swiper-item>

      <!-- Step 3 -->
      <swiper-item>
        <view class="guide-slide">
          <text class="slide-icon">📊</text>
          <text class="slide-title">选择优质策略</text>
          <text class="slide-desc">从策略广场选择适合你的策略，一键开始运行</text>
          <view class="strategy-preview">
            <view class="strategy-card-preview">
              <view class="preview-header">
                <text class="preview-name">黄金趋势策略</text>
                <text class="preview-rate">+8.32%</text>
              </view>
              <view class="preview-meta">
                <text class="preview-label">胜率 73%</text>
                <text class="preview-label">运行 1.2K</text>
              </view>
            </view>
          </view>
        </view>
      </swiper-item>

      <!-- Step 4 -->
      <swiper-item>
        <view class="guide-slide">
          <text class="slide-icon">💰</text>
          <text class="slide-title">开始自动赚钱</text>
          <text class="slide-desc">设置好策略后，系统将自动执行交易，你可以躺赚收益</text>
          <view class="profit-preview">
            <view class="profit-card">
              <text class="profit-label">预期月收益</text>
              <text class="profit-val">+8% ~ 15%</text>
              <text class="profit-desc">历史数据仅供参考，投资有风险</text>
            </view>
          </view>
          <!-- 最后一页显示按钮 -->
          <view class="start-btn" @click="startUsing">
            <text>立即开始</text>
          </view>
        </view>
      </swiper-item>
    </swiper>

    <!-- 指示器 -->
    <view class="indicator-wrap">
      <view class="indicator-dot" v-for="(item, idx) in 4" :key="idx" :class="{active: currentStep === idx}"></view>
    </view>

    <!-- 底部操作 -->
    <view class="bottom-bar" v-if="currentStep < 3">
      <view class="bottom-btn secondary" @click="prevStep" v-if="currentStep > 0">
        <text>上一步</text>
      </view>
      <view class="bottom-btn primary" @click="nextStep">
        <text>下一步</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      statusBarHeight: 44,
      currentStep: 0
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
  },
  methods: {
    onSwiperChange(e) {
      this.currentStep = e.detail.current
    },
    prevStep() {
      if (this.currentStep > 0) {
        this.currentStep--
      }
    },
    nextStep() {
      if (this.currentStep < 3) {
        this.currentStep++
      }
    },
    skipGuide() {
      uni.switchTab({ url: '/pages/home/home' })
    },
    startUsing() {
      uni.switchTab({ url: '/pages/home/home' })
      // 可以在这里记录已完成引导
      uni.setStorageSync('guideCompleted', true)
    }
  }
}
</script>

<style scoped>
.guide-page {
  min-height: 100vh; background: #1a1a2e; position: relative;
}
.status-bar { background: #1a1a2e; }
.skip-bar {
  position: absolute; top: 44px; right: 30rpx; z-index: 10;
}
.skip-btn {
  padding: 12rpx 28rpx; background: rgba(255,255,255,0.1);
  border-radius: 30rpx; border: 1rpx solid rgba(255,255,255,0.2);
}
.skip-btn text { font-size: 24rpx; color: #ccc; }

/* 轮播 */
.guide-swiper {
  height: calc(100vh - 200rpx); padding-top: 80rpx;
}

/* 每一页 */
.guide-slide {
  display: flex; flex-direction: column; align-items: center;
  padding: 40rpx 30rpx; gap: 30rpx;
}
.slide-icon { font-size: 140rpx; }
.slide-title {
  font-size: 44rpx; font-weight: 700; color: #fff;
  text-align: center;
}
.slide-desc {
  font-size: 26rpx; color: #aaa; text-align: center;
  line-height: 1.6; max-width: 560rpx;
}

/* 功能列表 */
.slide-features {
  width: 100%; display: flex; flex-direction: column; gap: 20rpx;
}
.feature-row {
  display: flex; align-items: center; gap: 16rpx;
  background: #252545; padding: 24rpx 30rpx; border-radius: 16rpx;
}
.feature-icon {
  width: 40rpx; height: 40rpx; background: #52c41a; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 22rpx; color: #fff;
}
.feature-text { font-size: 26rpx; color: #e8e8e8; }

/* API 预览 */
.api-preview { width: 100%; }
.api-card {
  background: #252545; border-radius: 20rpx; padding: 30rpx;
  border: 1rpx solid rgba(240,180,41,0.2);
}
.api-header { padding-bottom: 20rpx; border-bottom: 1rpx solid rgba(255,255,255,0.05); }
.api-title { font-size: 26rpx; color: #f0b429; font-weight: 600; }
.api-list {
  display: flex; justify-content: space-around; padding-top: 24rpx;
}
.api-item {
  padding: 16rpx 32rpx; background: rgba(240,180,41,0.1);
  border-radius: 12rpx; font-size: 24rpx; color: #f0b429;
}

/* 策略预览 */
.strategy-preview { width: 100%; }
.strategy-card-preview {
  background: #252545; border-radius: 20rpx; padding: 30rpx;
  border: 1rpx solid rgba(240,180,41,0.2);
}
.preview-header {
  display: flex; justify-content: space-between; align-items: center;
  padding-bottom: 20rpx; border-bottom: 1rpx solid rgba(255,255,255,0.05);
}
.preview-name { font-size: 28rpx; color: #fff; font-weight: 600; }
.preview-rate { font-size: 32rpx; color: #52c41a; font-weight: 700; }
.preview-meta {
  display: flex; gap: 30rpx; padding-top: 20rpx;
}
.preview-label { font-size: 22rpx; color: #888; }

/* 收益预览 */
.profit-preview { width: 100%; }
.profit-card {
  display: flex; flex-direction: column; align-items: center; gap: 12rpx;
  background: linear-gradient(135deg, rgba(240,180,41,0.15), rgba(240,180,41,0.05));
  border-radius: 20rpx; padding: 50rpx 30rpx;
  border: 1rpx solid rgba(240,180,41,0.3);
}
.profit-label { font-size: 24rpx; color: #aaa; }
.profit-val { font-size: 48rpx; font-weight: 700; color: #f0b429; }
.profit-desc { font-size: 20rpx; color: #888; }

/* 开始按钮 */
.start-btn {
  margin-top: 20rpx; padding: 28rpx 120rpx; background: linear-gradient(135deg, #f0b429, #ff9a00);
  border-radius: 50rpx;
}
.start-btn text { font-size: 32rpx; color: #000; font-weight: 700; }

/* 指示器 */
.indicator-wrap {
  display: flex; justify-content: center; gap: 12rpx;
  padding-bottom: 20rpx;
}
.indicator-dot {
  width: 12rpx; height: 12rpx; background: rgba(255,255,255,0.2);
  border-radius: 50%;
}
.indicator-dot.active { width: 32rpx; background: #f0b429; border-radius: 6rpx; }

/* 底部操作 */
.bottom-bar {
  position: fixed; bottom: 0; left: 0; right: 0;
  display: flex; gap: 20rpx; padding: 30rpx;
  background: #1a1a2e; border-top: 1rpx solid rgba(255,255,255,0.1);
}
.bottom-btn {
  flex: 1; padding: 28rpx 0; border-radius: 50rpx; text-align: center;
}
.bottom-btn text { font-size: 30rpx; font-weight: 600; }
.bottom-btn.secondary {
  background: rgba(255,255,255,0.08); border: 1rpx solid rgba(255,255,255,0.15);
}
.bottom-btn.secondary text { color: #ccc; }
.bottom-btn.primary {
  background: linear-gradient(135deg, #f0b429, #ff9a00);
}
.bottom-btn.primary text { color: #000; }
</style>
