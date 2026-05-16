<template>
  <view class="notice-container">
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">消息中心</text>
      <view class="read-all" @click="readAll">
        <text>全部已读</text>
      </view>
    </view>

    <!-- 分类 Tab -->
    <view class="tabs">
      <view
        class="tab-item"
        v-for="tab in tabs"
        :key="tab.id"
        :class="{active: currentTab === tab.id}"
        @click="currentTab = tab.id"
      >
        <text>{{tab.name}}</text>
        <view class="tab-dot" v-if="tab.unread"></view>
      </view>
    </view>

    <scroll-view scroll-y class="scroll-content">
      <view class="notice-list">
        <view
          class="notice-item"
          v-for="item in filteredList"
          :key="item.id"
          :class="{unread: !item.read}"
          @click="onNoticeClick(item)"
        >
          <view class="notice-icon-wrap" :style="{background: item.iconBg}">
            <text class="notice-icon">{{item.icon}}</text>
          </view>
          <view class="notice-content">
            <view class="notice-top">
              <text class="notice-title">{{item.title}}</text>
              <view class="unread-dot" v-if="!item.read"></view>
            </view>
            <text class="notice-desc">{{item.desc}}</text>
            <text class="notice-time">{{item.time}}</text>
          </view>
        </view>
      </view>
      <view class="no-more"><text>— 没有更多了 —</text></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      statusBarHeight: 44,
      currentTab: 'all',
      tabs: [
        { id: 'all',    name: '全部',     unread: true },
        { id: 'log',    name: '系统日志', unread: true },
        { id: 'notice', name: '官方通知', unread: false }
      ],
      notices: [
        // ===== 系统日志 =====
        {
          id: 1, type: 'log', read: false,
          icon: '✅', iconBg: 'rgba(82,196,26,0.15)',
          title: 'BTC网格策略已成功挂单',
          desc: '策略执行成功，共挂单 × 12，当前运行正常。',
          time: '10:32:15'
        },
        {
          id: 2, type: 'log', read: false,
          icon: 'ℹ️', iconBg: 'rgba(24,144,255,0.15)',
          title: 'ETH趋势策略信号触发',
          desc: '信号已触发，系统正在准备下单，请稍候。',
          time: '10:28:03'
        },
        {
          id: 3, type: 'log', read: false,
          icon: '⚠️', iconBg: 'rgba(250,173,20,0.15)',
          title: 'SOL策略资金不足已暂停',
          desc: '账户可用余额不足，SOL策略已自动暂停执行。',
          time: '10:15:44'
        },
        {
          id: 4, type: 'log', read: true,
          icon: '✅', iconBg: 'rgba(82,196,26,0.15)',
          title: '系统连接正常，API验证通过',
          desc: '已成功连接交易所，API密钥验证有效。',
          time: '09:58:21'
        },
        // ===== 官方通知 =====
        {
          id: 5, type: 'notice', read: false,
          icon: '📢', iconBg: 'rgba(240,180,41,0.15)',
          title: '平台升级公告',
          desc: 'QuantPro v2.0 将于本周六凌晨2:00进行系统升级，预计维护2小时，请提前做好安排。',
          time: '10分钟前'
        },
        {
          id: 6, type: 'notice', read: false,
          icon: '🔑', iconBg: 'rgba(24,144,255,0.15)',
          title: 'API密钥即将到期提醒',
          desc: '您在OKX绑定的API密钥将于3天后到期，请及时更新以免影响策略运行。',
          time: '1小时前'
        },
        {
          id: 7, type: 'notice', read: true,
          icon: '🎁', iconBg: 'rgba(114,46,209,0.15)',
          title: '限时活动：邀请好友得USDT',
          desc: '即日起至月底，每成功邀请1位好友注册并运行策略，双方各得10 USDT奖励。',
          time: '昨天'
        },
        {
          id: 8, type: 'notice', read: true,
          icon: '🚀', iconBg: 'rgba(82,196,26,0.15)',
          title: '新交易员入驻：优质策略招募中',
          desc: '平台持续招募优质交易员，有好的量化策略欢迎申请合作，共享收益！',
          time: '3天前'
        }
      ]
    }
  },
  computed: {
    filteredList() {
      if (this.currentTab === 'all') return this.notices
      return this.notices.filter(n => n.type === this.currentTab)
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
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
    readAll() {
      this.notices.forEach(n => n.read = true)
      this.tabs.forEach(t => t.unread = false)
      uni.showToast({ title: '已全部标为已读', icon: 'none' })
    },
    onNoticeClick(item) {
      item.read = true
      uni.showModal({
        title: item.title,
        content: item.desc,
        showCancel: false
      })
    }
  }
}
</script>

<style scoped>
.notice-container { min-height: 100vh; background: #f5f7fa; }
.status-bar { background: #fff; }

.header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 30rpx; background: #fff;
  border-bottom: 1rpx solid #e8e8e8;
}
.back-btn { width: 60rpx; height: 60rpx; display: flex; align-items: center; }
.back-icon { font-size: 60rpx; color: #333; line-height: 1; }
.header-title { font-size: 34rpx; font-weight: 700; color: #333; }
.read-all {
  min-width: 100rpx;
  text-align: right;
}
.read-all text { font-size: 26rpx; color: #1890ff; }

.tabs {
  display: flex; background: #fff;
  padding: 0 20rpx; border-bottom: 1rpx solid #e8e8e8;
}
.tab-item {
  padding: 20rpx 30rpx; font-size: 26rpx; color: #666;
  position: relative; display: flex; align-items: center; gap: 6rpx;
}
.tab-item.active { color: #1890ff; }
.tab-item.active::after {
  content: ''; position: absolute; bottom: 0; left: 50%;
  transform: translateX(-50%); width: 40rpx; height: 4rpx;
  background: #1890ff; border-radius: 2rpx;
}
.tab-dot {
  width: 12rpx; height: 12rpx; background: #ff4d4f;
  border-radius: 50%; margin-top: -16rpx;
}

.scroll-content { height: calc(100vh - 220rpx); background: #f5f7fa; }
.notice-list { padding: 20rpx; }

.notice-item {
  display: flex; align-items: flex-start; gap: 20rpx;
  background: #fff; border-radius: 20rpx; padding: 28rpx;
  margin-bottom: 16rpx; border: 1rpx solid #e8e8e8;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.notice-item.unread { border-color: #1890ff; }

.notice-icon-wrap {
  width: 80rpx; height: 80rpx; border-radius: 20rpx; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
}
.notice-icon { font-size: 38rpx; }

.notice-content { flex: 1; }
.notice-top {
  display: flex; align-items: center;
  justify-content: space-between; margin-bottom: 10rpx;
}
.notice-title { font-size: 28rpx; font-weight: 600; color: #333; flex: 1; }
.unread-dot { width: 14rpx; height: 14rpx; background: #ff4d4f; border-radius: 50%; flex-shrink: 0; }
.notice-desc { font-size: 24rpx; color: #999; line-height: 1.6; display: block; margin-bottom: 12rpx; }
.notice-time { font-size: 22rpx; color: #999; display: block; }

.no-more { text-align: center; padding: 40rpx; }
.no-more text { font-size: 24rpx; color: #999; }
</style>
