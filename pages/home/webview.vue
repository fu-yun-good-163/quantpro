<template>
  <view class="page">
    <!-- 状态栏占位 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>
    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">{{ pageTitle }}</text>
      <view style="width:64rpx;"></view>
    </view>
    <!-- web-view 内嵌网页 -->
    <web-view :src="webUrl" class="webview-body"></web-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      statusBarHeight: 20,
      webUrl: '',
      pageTitle: '注册'
    }
  },
  onLoad(options) {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    if (options.url) {
      this.webUrl = decodeURIComponent(options.url)
    }
    if (options.title) {
      this.pageTitle = decodeURIComponent(options.title)
    }
  },
  methods: {
    goBack() {
      uni.navigateBack()
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #fff;
}
.status-bar { background: #ffffff; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 24rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
  flex-shrink: 0;
}
.back-btn {
  width: 64rpx; height: 64rpx;
  display: flex; align-items: center; justify-content: center;
}
.back-icon { font-size: 48rpx; color: #333; line-height: 1; }
.header-title { font-size: 34rpx; font-weight: 700; color: #1890ff; }
.webview-body {
  flex: 1;
  width: 100%;
}
</style>
