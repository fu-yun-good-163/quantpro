<template>
  <view class="message-list-page">
    <!-- 状态栏占位 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="header-left" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">消息中心</text>
      <view class="header-right">
        <view class="read-all-tag" @click="markAllRead">
          <text class="read-all-tag-text">全部已读</text>
        </view>
      </view>
    </view>

    <scroll-view scroll-y class="scroll-content">
      <view class="page-body">

        <!-- ══════════════════════════════════
             客服入口（固定置顶，单独一行）
             ══════════════════════════════════ -->
        <view class="chat-entry-row" @click="goToChat">
          <view class="chat-avatar-wrap">
            <image class="chat-avatar" src="https://api.dicebear.com/7.x/bottts/svg?seed=service" mode="aspectFill"/>
            <view v-if="chatUnreadCount > 0" class="chat-badge">
              <text>{{ chatUnreadCount > 99 ? '99+' : chatUnreadCount }}</text>
            </view>
          </view>
          <view class="chat-info">
            <view class="chat-row1">
              <text class="chat-name">QuantPro智能客服</text>
              <view class="chat-official-tag"><text>官方</text></view>
              <text class="chat-time">{{ chatLastTime }}</text>
            </view>
            <text class="chat-desc">{{ chatLastMsg }}</text>
          </view>
        </view>

        <!-- 分隔线 -->
        <view class="divider-line">
          <text class="divider-text">系统推送消息</text>
        </view>

        <!-- ══════════════════════════════════
             统一消息流（按时间排列）
             ══════════════════════════════════ -->
        <view class="msg-flow">
          <view
            v-for="(item, index) in sortedMessages"
            :key="item.id"
            class="msg-row"
            :class="{ 'no-border': index === sortedMessages.length - 1 }"
            @click="handleMsgClick(item)"
          >
            <!-- 图标 -->
            <view class="msg-icon-wrap" :style="{background: item.iconBg}">
              <text class="msg-icon">{{ item.icon }}</text>
              <view v-if="item.unread" class="msg-badge-dot"></view>
            </view>
            <!-- 内容 -->
            <view class="msg-content">
              <view class="msg-row1">
                <text class="msg-title" :class="{ 'msg-title-bold': item.unread }">{{ item.title }}</text>
                <text class="msg-time">{{ item.time }}</text>
              </view>
              <text class="msg-desc">{{ item.desc }}</text>
            </view>
          </view>

          <!-- 空状态 -->
          <view v-if="sortedMessages.length === 0" class="empty-state">
            <text class="empty-icon">🔔</text>
            <text class="empty-text">暂无推送消息</text>
          </view>
        </view>

        <view style="height: 60rpx;"></view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import api from '@/utils/api.js'

const READ_NOTICE_KEY = 'read_notice_ids'
const TYPE_ICONS = {
  system: { icon: '📢', iconBg: 'rgba(240,180,41,0.15)' },
  maintenance: { icon: '🔧', iconBg: 'rgba(250,173,20,0.15)' },
  activity: { icon: '🎁', iconBg: 'rgba(114,46,209,0.15)' },
  update: { icon: '🚀', iconBg: 'rgba(82,196,26,0.15)' }
}

export default {
  data() {
    return {
      statusBarHeight: 44,

      // ── 客服对话（顶部固定入口） ──
      chatUnreadCount: 2,
      chatLastTime: '刚刚',
      chatLastMsg: '您好，请问有什么可以帮助您的？',

      // ── 统一消息流（系统通知 + 策略动态混排，按 sortTs 排序） ──
      messages: [
        {
          id: 'log1',
          type: 'log',
          icon: '✅',
          iconBg: 'rgba(82,196,26,0.15)',
          title: 'BTC网格策略已成功挂单',
          desc: '策略执行成功，共挂单 × 12，当前运行正常',
          time: '10:32',
          sortTs: Date.now() - 90 * 60 * 1000,
          unread: false
        },
        {
          id: 'log2',
          type: 'log',
          icon: 'ℹ️',
          iconBg: 'rgba(24,144,255,0.15)',
          title: 'ETH趋势策略信号触发',
          desc: '信号已触发，系统正在准备下单，请稍候',
          time: '10:28',
          sortTs: Date.now() - 94 * 60 * 1000,
          unread: false
        },
        {
          id: 'log3',
          type: 'log',
          icon: '⚠️',
          iconBg: 'rgba(250,173,20,0.15)',
          title: 'SOL策略资金不足已暂停',
          desc: '账户可用余额不足，SOL策略已自动暂停执行',
          time: '10:15',
          sortTs: Date.now() - 107 * 60 * 1000,
          unread: true
        }
      ]
    }
  },
  computed: {
    // 按时间降序排列
    sortedMessages() {
      return [...this.messages].sort((a, b) => b.sortTs - a.sortTs)
    },
    // 总未读数（推送 + 客服）
    totalUnread() {
      const pushUnread = this.messages.filter(i => i.unread).length
      return pushUnread + this.chatUnreadCount
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    this.loadNotices()
  },
  onShow() {
    this.loadNotices()
    // 把最新未读数同步回首页（通过全局状态或 Storage）
    uni.setStorageSync('msg_unread_count', this.totalUnread)
    // 触发首页刷新未读数
    const pages = getCurrentPages()
    const homePage = pages.find(p => p.route && p.route.includes('home/home'))
    if (homePage && homePage.$vm) {
      homePage.$vm.unreadCount = this.totalUnread
    }
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    goToChat() {
      this.chatUnreadCount = 0
      this._syncUnread()
      uni.navigateTo({ url: '/pages/service/service/chat?id=main' })
    },
    getReadNoticeIds() {
      try {
        const raw = uni.getStorageSync(READ_NOTICE_KEY)
        return Array.isArray(raw) ? raw : (raw ? JSON.parse(raw) : [])
      } catch (e) {
        return []
      }
    },
    markNoticeRead(noticeId) {
      if (!noticeId) return
      const ids = this.getReadNoticeIds()
      if (!ids.includes(noticeId)) {
        ids.push(noticeId)
        uni.setStorageSync(READ_NOTICE_KEY, ids)
      }
    },
    formatNoticeTime(timeStr) {
      if (!timeStr) return ''
      const now = Date.now()
      const ts = new Date(timeStr).getTime()
      if (!Number.isFinite(ts)) return ''
      const diff = now - ts
      const minutes = Math.floor(diff / 60000)
      const hours = Math.floor(diff / 3600000)
      const days = Math.floor(diff / 86400000)
      if (minutes < 1) return '刚刚'
      if (minutes < 60) return `${minutes}分钟前`
      if (hours < 24) return `${hours}小时前`
      if (days < 7) return `${days}天前`
      const d = new Date(ts)
      return `${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    },
    async loadNotices() {
      const logs = this.messages.filter(m => m.type === 'log')
      try {
        const data = await api.notices.list()
        const readIds = this.getReadNoticeIds()
        const notices = (data || []).map(n => {
          const typeInfo = TYPE_ICONS[n.type] || TYPE_ICONS.system
          const content = n.content || ''
          return {
            id: `notice_${n.id}`,
            noticeId: n.id,
            type: 'notice',
            icon: typeInfo.icon,
            iconBg: typeInfo.iconBg,
            title: n.title,
            desc: content.length > 60 ? `${content.slice(0, 60)}...` : content,
            fullContent: content,
            time: this.formatNoticeTime(n.publishTime),
            sortTs: n.publishTime ? new Date(n.publishTime).getTime() : 0,
            unread: !readIds.includes(n.id)
          }
        })
        this.messages = [...notices, ...logs]
      } catch (e) {
        console.error('加载公告失败', e)
        this.messages = [...logs]
      }
      this._syncUnread()
    },
    handleMsgClick(item) {
      item.unread = false
      if (item.type === 'notice' && item.noticeId) {
        this.markNoticeRead(item.noticeId)
      }
      this._syncUnread()
      uni.showModal({
        title: item.title,
        content: item.fullContent || item.desc,
        showCancel: false,
        confirmText: '知道了'
      })
    },
    markAllRead() {
      this.messages.forEach(i => {
        i.unread = false
        if (i.type === 'notice' && i.noticeId) {
          this.markNoticeRead(i.noticeId)
        }
      })
      this.chatUnreadCount = 0
      this._syncUnread()
      uni.showToast({ title: '消息已全部已读', icon: 'success' })
    },
    _syncUnread() {
      // 同步未读数到 Storage，首页 onShow 时读取
      uni.setStorageSync('msg_unread_count', this.totalUnread)
      // 同时尝试直接更新首页 vm
      const pages = getCurrentPages()
      const homePage = pages.find(p => p.route && p.route.includes('home/home'))
      if (homePage && homePage.$vm) {
        homePage.$vm.unreadCount = this.totalUnread
      }
    }
  }
}
</script>

<style scoped>
.message-list-page {
  min-height: 100vh;
  background: #f5f7fa;
}

/* ── 顶部导航 ── */
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background: #fff;
  border-bottom: 1rpx solid #e8e8e8;
}
.header-left { width: 60rpx; }
.back-icon { font-size: 60rpx; color: #333; line-height: 1; }
.header-title { font-size: 34rpx; color: #333; font-weight: 600; }
.header-right { width: 130rpx; display: flex; justify-content: flex-end; }

/* 全部已读 tag */
.read-all-tag {
  background: #e6f7ff;
  border: 1rpx solid #91d5ff;
  border-radius: 30rpx;
  padding: 8rpx 20rpx;
  display: flex;
  align-items: center;
}
.read-all-tag-text {
  font-size: 22rpx;
  color: #1890ff;
  font-weight: 500;
  white-space: nowrap;
}

/* ── 滚动区 ── */
.scroll-content { height: calc(100vh - 100rpx); }
.page-body { padding: 0; }

/* ══════════════════════════════════
   客服入口行（类似拼多多聊天列表一行）
   ══════════════════════════════════ */
.chat-entry-row {
  display: flex;
  align-items: center;
  gap: 24rpx;
  background: #fff;
  padding: 28rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.chat-avatar-wrap {
  position: relative;
  flex-shrink: 0;
}
.chat-avatar {
  width: 96rpx;
  height: 96rpx;
  border-radius: 24rpx;
  display: block;
}
.chat-badge {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  min-width: 34rpx;
  height: 34rpx;
  padding: 0 8rpx;
  background: #ff4d4f;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 3rpx solid #fff;
}
.chat-badge text { font-size: 18rpx; color: #fff; font-weight: 700; }

.chat-info { flex: 1; min-width: 0; }
.chat-row1 {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 10rpx;
}
.chat-name { font-size: 30rpx; font-weight: 700; color: #333; }
.chat-official-tag {
  background: #ff4d4f;
  border-radius: 6rpx;
  padding: 2rpx 10rpx;
  flex-shrink: 0;
}
.chat-official-tag text { font-size: 18rpx; color: #fff; font-weight: 600; }
.chat-time {
  font-size: 22rpx;
  color: #999;
  margin-left: auto;
  flex-shrink: 0;
}
.chat-desc {
  font-size: 26rpx;
  color: #999;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ── 分隔线 ── */
.divider-line {
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx 12rpx;
  background: #f5f7fa;
}
.divider-text {
  font-size: 22rpx;
  color: #bbb;
}

/* ══════════════════════════════════
   统一消息流容器
   ══════════════════════════════════ */
.msg-flow {
  background: #fff;
  border-radius: 0;
  overflow: hidden;
}

/* 每条消息行 */
.msg-row {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 26rpx 30rpx;
  border-bottom: 1rpx solid #f5f5f5;
  position: relative;
}
.msg-row.no-border { border-bottom: none; }

/* 消息图标 */
.msg-icon-wrap {
  width: 88rpx;
  height: 88rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  position: relative;
}
.msg-icon { font-size: 40rpx; }

/* 未读红点（角标，叠在图标右上角） */
.msg-badge-dot {
  position: absolute;
  top: 2rpx;
  right: 2rpx;
  width: 18rpx;
  height: 18rpx;
  background: #ff4d4f;
  border-radius: 50%;
  border: 3rpx solid #fff;
}

/* 消息内容 */
.msg-content { flex: 1; min-width: 0; }
.msg-row1 {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8rpx;
}
.msg-title {
  font-size: 28rpx;
  color: #666;
  flex: 1;
  margin-right: 16rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.msg-title-bold {
  color: #222;
  font-weight: 600;
}
.msg-time {
  font-size: 22rpx;
  color: #bbb;
  flex-shrink: 0;
}
.msg-desc {
  font-size: 24rpx;
  color: #aaa;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
  gap: 16rpx;
}
.empty-icon { font-size: 80rpx; }
.empty-text { font-size: 26rpx; color: #bbb; }
</style>
