<template>
  <view class="page">
    <!-- 状态栏占位 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">交易所注册</text>
      <view style="width:64rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-body">

      <!-- 顶部提示 -->
      <view class="tip-card">
        <view class="tip-icon-wrap">
          <text class="tip-icon">🌐</text>
        </view>
        <view class="tip-content">
          <text class="tip-title">注册交易所账户</text>
          <text class="tip-desc">选择一个交易所完成注册，绑定 API 后即可运行策略功能。</text>
        </view>
      </view>

      <!-- 推荐交易所 -->
      <view class="section-card">
        <view class="section-header">
          <text class="section-label">推荐交易所</text>
          <view class="badge-hot"><text class="badge-text">🔥</text></view>
        </view>

        <view
          class="exchange-row"
          v-for="ex in hotExchanges"
          :key="ex.key"
          @click="openRegister(ex)"
        >
          <view class="ex-logo-wrap" :style="{background: ex.bgColor}">
            <text class="ex-logo">{{ ex.logo }}</text>
          </view>
          <view class="ex-info">
            <view class="ex-name-row">
              <text class="ex-name">{{ ex.name }}</text>
              <view class="ex-tag" v-if="ex.tag">
                <text class="ex-tag-text">{{ ex.tag }}</text>
              </view>
            </view>
            <text class="ex-desc">{{ ex.desc }}</text>
            <view class="ex-stats">
              <text class="ex-stat-item">日交易量 {{ ex.volume }}</text>
              <text class="ex-stat-dot">·</text>
              <text class="ex-stat-item">{{ ex.users }} 用户</text>
            </view>
          </view>
          <view class="register-btn">
            <text class="register-btn-text">注册</text>
          </view>
        </view>
      </view>

      <!-- 注册流程说明 -->
      <view class="section-card">
        <text class="section-label">注册流程</text>
        <view class="step-list">
          <view class="step-item" v-for="(step, idx) in steps" :key="idx">
            <view class="step-num-wrap">
              <text class="step-num">{{ idx + 1 }}</text>
            </view>
            <view class="step-content">
              <text class="step-title">{{ step.title }}</text>
              <text class="step-desc">{{ step.desc }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 底部提示 -->
      <view class="bottom-tip">
        <text class="bottom-tip-text">⚠️ 请通过官方渠道注册，谨防仿冒网站。注册后请在「API管理」页面绑定 API 密钥。</text>
      </view>

      <view style="height:40rpx;"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      statusBarHeight: 20,
      hotExchanges: [
        {
          key: 'binance',
          name: '币安 Binance',
          logo: '🟡',
          bgColor: '#FFF8E1',
          tag: '全球第一',
          desc: '全球最大加密货币交易所，流动性极佳',
          volume: '$76B',
          users: '1.8亿',
          url: 'https://www.bsmkweb.cc/register?ref=BN000008'
        },
        {
          key: 'okx',
          name: 'OKX 欧易',
          logo: '🟠',
          bgColor: '#FFF3E0',
          tag: '国内友好',
          desc: '支持多种法币充值，适合国内用户',
          volume: '$18B',
          users: '5000万',
          url: 'https://www.promooboost.com/join/VIP108'
        }
      ],
      steps: [
        {
          title: '选择交易所',
          desc: '根据自身需求选择合适的交易所，点击「注册」按钮跳转至官网'
        },
        {
          title: '完成注册与实名',
          desc: '填写邮箱/手机号，设置密码，完成 KYC 实名认证'
        },
        {
          title: '创建 API 密钥',
          desc: '在交易所「账户安全」中创建 API，仅授权读取和交易权限'
        },
        {
          title: '绑定到 QuantPro',
          desc: '在「API管理」页面填入 API Key 和 Secret，即可开始量化交易'
        }
      ]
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
      if (!ex.url) {
        uni.showToast({ title: '暂无注册链接', icon: 'none' })
        return
      }
      // #ifdef H5
      window.open(ex.url, '_blank')
      // #endif
      // #ifdef MP-WEIXIN
      // 微信小程序：跳转到 webview 页承载外部链接
      uni.navigateTo({
        url: `/pages/home/webview?url=${encodeURIComponent(ex.url)}&title=${encodeURIComponent(ex.name)}`
      })
      // #endif
      // #ifndef H5
      // #ifndef MP-WEIXIN
      // App 或其他平台：直接用系统浏览器打开
      // eslint-disable-next-line no-undef
      plus.runtime.openURL(ex.url)
      // #endif
      // #endif
    }
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f0f5ff;
}

/* 顶部导航 */
.status-bar { background: #ffffff; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 24rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
}
.back-btn {
  width: 64rpx; height: 64rpx;
  display: flex; align-items: center; justify-content: center;
}
.back-icon { font-size: 48rpx; color: #333; line-height: 1; }
.header-title { font-size: 36rpx; font-weight: 700; color: #1890ff; }

/* 滚动区域 */
.scroll-body { height: calc(100vh - 88rpx - var(--status-bar-height, 20px)); }

/* 顶部提示卡 */
.tip-card {
  margin: 24rpx 24rpx 0;
  background: linear-gradient(135deg, #e6f7ff, #f0f9ff);
  border: 1rpx solid #91d5ff;
  border-radius: 20rpx;
  padding: 28rpx 24rpx;
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
}
.tip-icon-wrap {
  width: 72rpx; height: 72rpx;
  background: #fff;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.tip-icon { font-size: 36rpx; }
.tip-content { flex: 1; }
.tip-title { font-size: 28rpx; font-weight: 700; color: #1890ff; display: block; margin-bottom: 8rpx; }
.tip-desc { font-size: 24rpx; color: #666; line-height: 1.6; }

/* 通用卡片 */
.section-card {
  margin: 20rpx 24rpx 0;
  background: #ffffff;
  border-radius: 20rpx;
  padding: 28rpx 24rpx;
}
.section-header {
  display: flex; align-items: center; gap: 16rpx;
  margin-bottom: 24rpx;
}
.section-label {
  font-size: 30rpx; font-weight: 700; color: #333;
  display: block; margin-bottom: 24rpx;
}
.section-header .section-label { margin-bottom: 0; }
.badge-hot {
  background: linear-gradient(135deg, #ff7e5f, #feb47b);
  border-radius: 20rpx;
  padding: 4rpx 16rpx;
}
.badge-text { font-size: 22rpx; color: #fff; }

/* 热门交易所列表 */
.exchange-row {
  display: flex; align-items: center; gap: 20rpx;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}
.exchange-row:last-child { border-bottom: none; }

.ex-logo-wrap {
  width: 88rpx; height: 88rpx;
  border-radius: 20rpx;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.ex-logo { font-size: 44rpx; }

.ex-info { flex: 1; min-width: 0; }
.ex-name-row { display: flex; align-items: center; gap: 12rpx; margin-bottom: 6rpx; }
.ex-name { font-size: 28rpx; font-weight: 700; color: #222; }
.ex-tag {
  background: linear-gradient(135deg, #1890ff, #36cfc9);
  border-radius: 8rpx;
  padding: 2rpx 10rpx;
}
.ex-tag-text { font-size: 20rpx; color: #fff; }
.ex-desc { font-size: 22rpx; color: #999; display: block; margin-bottom: 8rpx; }
.ex-stats { display: flex; align-items: center; gap: 8rpx; }
.ex-stat-item { font-size: 22rpx; color: #aaa; }
.ex-stat-dot { font-size: 22rpx; color: #ddd; }

.register-btn {
  background: linear-gradient(135deg, #1890ff, #096dd9);
  border-radius: 30rpx;
  padding: 16rpx 28rpx;
  flex-shrink: 0;
}
.register-btn-text { font-size: 26rpx; color: #fff; font-weight: 600; }

/* 注册流程 */
.step-list { display: flex; flex-direction: column; gap: 24rpx; }
.step-item { display: flex; align-items: flex-start; gap: 20rpx; }
.step-num-wrap {
  width: 52rpx; height: 52rpx; border-radius: 50%;
  background: linear-gradient(135deg, #1890ff, #36cfc9);
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.step-num { font-size: 26rpx; color: #fff; font-weight: 700; }
.step-content { flex: 1; padding-top: 4rpx; }
.step-title { font-size: 28rpx; font-weight: 700; color: #333; display: block; margin-bottom: 6rpx; }
.step-desc { font-size: 24rpx; color: #888; line-height: 1.6; }

/* 底部提示 */
.bottom-tip {
  margin: 20rpx 24rpx 0;
  background: #fffbe6;
  border: 1rpx solid #ffe58f;
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
}
.bottom-tip-text { font-size: 22rpx; color: #886b00; line-height: 1.7; }
</style>
