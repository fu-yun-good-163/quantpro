<template>
  <view class="history-page">
    <view class="header">
      <view class="header-left" @tap="goBack">
        <text class="back-icon">←</text>
        <text class="header-title">历史记录</text>
      </view>
    </view>

    <scroll-view scroll-y class="scroll-content">
      <view class="content-wrapper">

        <view v-if="historyList.length === 0" class="empty-state">
          <text class="empty-icon">📜</text>
          <text class="empty-text">暂无历史记录</text>
        </view>

        <view v-for="(item, index) in historyList" :key="index" class="history-item" @click="showItemDetail(item)">
          <view class="item-header">
            <text class="item-time">{{ item.time }}</text>
            <text class="item-status" :class="item.status === 'success' ? 'success' : 'error'">
              {{ item.status === 'success' ? '成功' : '失败' }}
            </text>
          </view>
          <view class="item-content">
            <text class="item-symbol">{{ item.symbol }}</text>
            <text class="item-amount">{{ item.amount }} USDT</text>
            <text class="item-leverage">{{ item.leverage }}x</text>
          </view>
          <view class="item-model">
            <text class="model-label">AI模型：</text>
            <text class="model-value">{{ item.model }}</text>
          </view>
        </view>

      </view>
    </scroll-view>

    <!-- 详情弹窗 -->
    <view v-if="showDetail" class="detail-modal" @click="closeDetail">
      <view class="detail-content" @click.stop>
        <view class="detail-header">
          <text class="detail-title">策略详情</text>
          <text class="detail-close" @click="closeDetail">✕</text>
        </view>
        <view class="detail-body">
          <view class="detail-row">
            <text class="detail-label">交易标的</text>
            <text class="detail-value">{{ selectedItem?.symbol }}</text>
          </view>
          <view class="detail-row">
            <text class="detail-label">金额</text>
            <text class="detail-value">{{ selectedItem?.amount }} USDT</text>
          </view>
          <view class="detail-row">
            <text class="detail-label">杠杆</text>
            <text class="detail-value">{{ selectedItem?.leverage }}x</text>
          </view>
          <view class="detail-row">
            <text class="detail-label">AI模型</text>
            <text class="detail-value">{{ selectedItem?.model }}</text>
          </view>
          <view class="detail-row">
            <text class="detail-label">状态</text>
            <text class="detail-value" :class="selectedItem?.status === 'success' ? 'status-success' : 'status-error'">
              {{ selectedItem?.status === 'success' ? '成功' : '失败' }}
            </text>
          </view>
          <view class="detail-row">
            <text class="detail-label">执行时间</text>
            <text class="detail-value">{{ selectedItem?.time }}</text>
          </view>
          <view class="detail-divider"></view>
          <view class="detail-prompt">
            <text class="prompt-label">AI决策提示：</text>
            <text class="prompt-text">{{ selectedItem?.prompt || '该交易基于市场趋势分析，建议...' }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      showDetail: false,
      selectedItem: null,
      historyList: [
        {
          time: '2026-04-07 13:30:25',
          status: 'success',
          symbol: 'BTC/USDT',
          amount: 100,
          leverage: 3,
          model: 'DeepSeek Chat',
          prompt: 'BTC/USDT在4小时级别呈现上涨趋势，RSI指标显示超买，建议在当前价位设置止损保护。技术面支撑位在65000美元，阻力位在68000美元。'
        },
        {
          time: '2026-04-07 12:45:18',
          status: 'success',
          symbol: 'ETH/USDT',
          amount: 200,
          leverage: 5,
          model: 'GPT-4o',
          prompt: 'ETH/USDT突破关键阻力位，成交量放大。MACD金叉信号明确，建议跟进做多，目标位3500美元，止损位3200美元。'
        },
        {
          time: '2026-04-07 11:20:00',
          status: 'error',
          symbol: 'SOL/USDT',
          amount: 50,
          leverage: 10,
          model: 'Claude-3 Opus',
          prompt: 'SOL/USDT波动过大，市场不确定性较高，建议暂缓入场。当前价位缺乏明确方向，等待更多确认信号。'
        }
      ]
    }
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },

    showItemDetail(item) {
      this.selectedItem = item
      this.showDetail = true
    },

    closeDetail() {
      this.showDetail = false
    }
  }
}
</script>

<style scoped>
.history-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.header {
  background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
  padding: 20rpx 30rpx;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.back-icon {
  font-size: 40rpx;
  color: #333;
}

.header-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
}

.scroll-content {
  height: calc(100vh - 120rpx);
}

.content-wrapper {
  padding: 20rpx 30rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;
  gap: 20rpx;
}

.empty-icon {
  font-size: 120rpx;
  opacity: 0.5;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
}

.history-item {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.item-time {
  font-size: 24rpx;
  color: #999;
}

.item-status {
  font-size: 22rpx;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  font-weight: 600;
}

.item-status.success {
  background: #f0f9ff;
  color: #1890ff;
}

.item-status.error {
  background: #fff1f0;
  color: #ff4d4f;
}

.item-content {
  display: flex;
  gap: 16rpx;
  margin-bottom: 12rpx;
  padding-bottom: 12rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.item-symbol {
  font-size: 28rpx;
  font-weight: 700;
  color: #333;
}

.item-amount,
.item-leverage {
  font-size: 24rpx;
  color: #666;
}

.item-model {
  font-size: 24rpx;
  color: #999;
}

.model-label {
  color: #999;
}

.model-value {
  color: #333;
  font-weight: 500;
}

/* 历史项可点击提示 */
.history-item {
  cursor: pointer;
  transition: all 0.3s;
}

.history-item:active {
  transform: scale(0.98);
  background: #fafafa;
}

/* 详情弹窗 */
.detail-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 10000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30rpx;
}

.detail-content {
  background: #fff;
  border-radius: 20rpx;
  width: 100%;
  max-width: 600rpx;
  max-height: 80vh;
  overflow-y: auto;
  animation: slideUp 0.3s ease-out;
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.detail-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #333;
}

.detail-close {
  font-size: 40rpx;
  color: #999;
  padding: 10rpx;
  cursor: pointer;
}

.detail-body {
  padding: 30rpx;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.detail-label {
  font-size: 26rpx;
  color: #666;
}

.detail-value {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
  text-align: right;
}

.detail-value.status-success {
  color: #52c41a;
}

.detail-value.status-error {
  color: #ff4d4f;
}

.detail-divider {
  height: 1rpx;
  background: #f0f0f0;
  margin: 20rpx 0;
}

.detail-prompt {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.prompt-label {
  font-size: 24rpx;
  color: #999;
  font-weight: 500;
}

.prompt-text {
  font-size: 26rpx;
  color: #666;
  line-height: 1.8;
  background: #f9f9f9;
  padding: 20rpx;
  border-radius: 12rpx;
}
</style>
