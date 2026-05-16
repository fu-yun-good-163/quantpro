<template>
  <view class="history-page">
    <!-- 顶部导航 -->
    <view class="header">
      <view class="header-left" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">历史对话</text>
      <view class="header-right">
        <text class="clear-btn" @click="clearAllHistory">清空</text>
      </view>
    </view>

    <!-- 搜索框 -->
    <view class="search-bar">
      <text class="search-icon">🔍</text>
      <input 
        class="search-input" 
        v-model="searchText"
        placeholder="搜索历史对话..."
      />
    </view>

    <!-- 历史对话列表 -->
    <scroll-view scroll-y class="history-list">
      <view 
        v-for="(group, groupIndex) in historyGroups" 
        :key="groupIndex"
        class="history-group"
      >
        <view class="group-title">{{ group.date }}</view>
        <view 
          v-for="(item, index) in group.items" 
          :key="index"
          class="history-item"
          @click="goChatDetail(item.id)"
        >
          <view class="item-left">
            <image class="item-avatar" :src="item.avatar" mode="aspectFill"/>
            <view class="item-info">
              <text class="item-title">{{ item.title }}</text>
              <text class="item-last-msg">{{ item.lastMsg }}</text>
            </view>
          </view>
          <view class="item-right">
            <text class="item-time">{{ item.time }}</text>
            <view v-if="item.msgCount > 0" class="msg-count">
              <text>{{ item.msgCount }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-if="historyGroups.length === 0" class="empty-state">
        <text class="empty-icon">📝</text>
        <text class="empty-text">暂无历史对话</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      searchText: '',
      historyGroups: [
        {
          date: '今天',
          items: [
            {
              id: '1',
              title: 'QuantPro智能客服',
              avatar: 'https://api.dicebear.com/7.x/bottts/svg?seed=service',
              lastMsg: '感谢您的咨询，祝您交易愉快！',
              time: '10:30',
              msgCount: 12
            },
            {
              id: '2',
              title: '交易规则咨询',
              avatar: 'https://api.dicebear.com/7.x/bottts/svg?seed=trade',
              lastMsg: '关于策略暂停的问题已为您解答',
              time: '09:15',
              msgCount: 5
            }
          ]
        },
        {
          date: '昨天',
          items: [
            {
              id: '3',
              title: '账户安全',
              avatar: 'https://api.dicebear.com/7.x/bottts/svg?seed=security',
              lastMsg: '感谢您的反馈，我们会持续优化',
              time: '18:20',
              msgCount: 8
            }
          ]
        },
        {
          date: '更早',
          items: [
            {
              id: '4',
              title: 'QuantPro智能客服',
              avatar: 'https://api.dicebear.com/7.x/bottts/svg?seed=service',
              lastMsg: '您好，请问有什么可以帮助您的？',
              time: '3天前',
              msgCount: 3
            },
            {
              id: '5',
              title: '提现问题',
              avatar: 'https://api.dicebear.com/7.x/bottts/svg?seed=withdraw',
              lastMsg: '提现已到账，请注意查收',
              time: '5天前',
              msgCount: 15
            }
          ]
        }
      ]
    }
  },
  computed: {
    filteredHistoryGroups() {
      if (!this.searchText) {
        return this.historyGroups
      }
      
      const searchLower = this.searchText.toLowerCase()
      const filtered = []
      
      this.historyGroups.forEach(group => {
        const items = group.items.filter(item => 
          item.title.toLowerCase().includes(searchLower) ||
          item.lastMsg.toLowerCase().includes(searchLower)
        )
        if (items.length > 0) {
          filtered.push({
            date: group.date,
            items: items
          })
        }
      })
      
      return filtered
    }
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    goChatDetail(id) {
      uni.navigateTo({
        url: `/pages/service/service/chat?id=${id}`
      })
    },
    clearAllHistory() {
      uni.showModal({
        title: '清空历史',
        content: '确定要清空所有历史对话吗？',
        success: (res) => {
          if (res.confirm) {
            this.historyGroups = []
            uni.showToast({
              title: '已清空',
              icon: 'success'
            })
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.history-page {
  min-height: 100vh;
  background: #f5f7fa;
}

/* 顶部导航 */
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background: #fff;
  border-bottom: 1rpx solid #e8e8e8;
}

.header-left {
  width: 60rpx;
}

.back-icon {
  font-size: 60rpx;
  color: #333;
}

.header-title {
  font-size: 32rpx;
  color: #333;
  font-weight: 600;
}

.header-right {
  width: 60rpx;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.clear-btn {
  font-size: 26rpx;
  color: #1890ff;
}

/* 搜索框 */
.search-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin: 20rpx 30rpx;
  padding: 20rpx 24rpx;
  background: #fff;
  border-radius: 40rpx;
  border: 1rpx solid #e8e8e8;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06);
}

.search-icon {
  font-size: 32rpx;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.search-input::placeholder {
  color: #999;
}

/* 历史列表 */
.history-list {
  height: calc(100vh - 180rpx);
  padding: 0 30rpx;
}

.history-group {
  margin-bottom: 30rpx;
}

.group-title {
  font-size: 24rpx;
  color: #999;
  padding: 10rpx 0 16rpx;
}

.history-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
  background: #fff;
  border-radius: 20rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06);
}

.item-left {
  display: flex;
  align-items: center;
  gap: 20rpx;
  flex: 1;
}

.item-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
}

.item-title {
  font-size: 28rpx;
  color: #333;
  font-weight: 600;
  display: block;
  margin-bottom: 6rpx;
}

.item-last-msg {
  font-size: 24rpx;
  color: #666;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8rpx;
}

.item-time {
  font-size: 22rpx;
  color: #999;
}

.msg-count {
  min-width: 36rpx;
  height: 36rpx;
  padding: 0 8rpx;
  background: #ff4d4f;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.msg-count text {
  font-size: 20rpx;
  color: #fff;
  font-weight: 700;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
  background: #fff;
  margin: 20rpx;
  border-radius: 20rpx;
  padding: 100rpx 0;
}

.empty-icon {
  font-size: 120rpx;
  opacity: 0.3;
  margin-bottom: 20rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
}
</style>
