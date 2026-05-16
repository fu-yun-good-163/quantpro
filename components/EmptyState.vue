<template>
  <view class="empty-state" :style="customStyle">
    <view class="empty-icon-wrap">
      <text class="empty-icon">{{ icons[type] }}</text>
    </view>
    <text class="empty-title">{{ title || titles[type] }}</text>
    <text class="empty-desc" v-if="desc || descs[type]">{{ desc || descs[type] }}</text>
    <view class="empty-action-btn" v-if="actionText" @click="$emit('action')">
      <text class="empty-action-text">{{ actionText }}</text>
    </view>
    <view class="empty-retry-btn" v-if="type === 'error'" @click="$emit('retry')">
      <text class="empty-retry-text">重新加载</text>
    </view>
  </view>
</template>

<script>
export default {
  name: 'EmptyState',
  props: {
    // 类型: default | error | loading | empty-list | no-data
    type: {
      type: String,
      default: 'default'
    },
    // 自定义标题（优先于 type 对应的默认标题）
    title: String,
    // 自定义描述
    desc: String,
    // 操作按钮文字（有则显示）
    actionText: String,
    // 自定义样式
    customStyle: {
      type: String,
      default: ''
    }
  },
  emits: ['action', 'retry'],
  data() {
    return {
      icons: {
        'default':    '📭',
        'error':      '⚠️',
        'empty-list': '📋',
        'no-data':    '📊',
        'no-api':     '🔑',
        'no-strategy':'💡',
        'no-message': '💬',
        'no-record':  '📝',
      },
      titles: {
        'default':    '暂无内容',
        'error':      '加载失败',
        'empty-list': '列表为空',
        'no-data':    '暂无数据',
        'no-api':     '还没有绑定API',
        'no-strategy':'暂无策略',
        'no-message': '暂无消息',
        'no-record':  '暂无记录',
      },
      descs: {
        'default':    '',
        'error':      '请检查网络后重试',
        'empty-list': '',
        'no-data':    '',
        'no-api':     '添加交易所API后才能运行量化策略',
        'no-strategy':'去策略广场发现优质策略',
        'no-message': '当前没有新消息',
        'no-record':  '还没有相关记录',
      }
    }
  }
}
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 40rpx;
  gap: 16rpx;
}
.empty-icon-wrap {
  width: 120rpx;
  height: 120rpx;
  background: #f5f5f5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8rpx;
}
.empty-icon { font-size: 56rpx; }
.empty-title {
  font-size: 30rpx;
  color: #333;
  font-weight: 600;
}
.empty-desc {
  font-size: 26rpx;
  color: #aaa;
  text-align: center;
  line-height: 1.5;
}
.empty-action-btn {
  margin-top: 16rpx;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 40rpx;
  padding: 22rpx 60rpx;
}
.empty-action-text {
  font-size: 28rpx;
  color: #fff;
  font-weight: 700;
}
.empty-retry-btn {
  margin-top: 16rpx;
  border: 1rpx solid #e8e8e8;
  border-radius: 40rpx;
  padding: 18rpx 50rpx;
}
.empty-retry-text {
  font-size: 26rpx;
  color: #666;
}
</style>
