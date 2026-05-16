<template>
  <view class="page">
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">电子账单</text>
      <view style="width:60rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-wrap">

      <!-- 概览卡 -->
      <view class="overview-card">
        <view class="ov-row">
          <view class="ov-item">
            <text class="ov-val up">+{{ overview.totalProfit }}</text>
            <text class="ov-label">累计收益(USDT)</text>
          </view>
          <view class="ov-divider"></view>
          <view class="ov-item">
            <text class="ov-val">{{ overview.totalTrades }}</text>
            <text class="ov-label">总交易笔数</text>
          </view>
          <view class="ov-divider"></view>
          <view class="ov-item">
            <text class="ov-val warn">{{ overview.stopCount }}</text>
            <text class="ov-label">止损次数</text>
          </view>
        </view>
        <view class="ov-bottom">
          <view class="ov-sub">
            <text class="ov-sub-label">本月收益</text>
            <text class="ov-sub-val up">+{{ overview.monthProfit }} USDT</text>
          </view>
          <view class="ov-sub">
            <text class="ov-sub-label">胜率</text>
            <text class="ov-sub-val up">{{ overview.winRate }}%</text>
          </view>
        </view>
      </view>

      <!-- 账单功能入口 -->
      <view class="section-title-bar">
        <text class="section-title">账单明细</text>
      </view>

      <view class="menu-card">
        <view class="menu-item" @click="goPage('/pages/profile/assets/profit-detail')">
          <view class="menu-icon-wrap" style="background:#f6ffed;">
            <text class="menu-icon">📈</text>
          </view>
          <view class="menu-content">
            <text class="menu-name">收益明细</text>
            <text class="menu-desc">查看每笔策略收益详情</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>

        <view class="menu-item" @click="goPage('/pages/profile/assets/stoploss')">
          <view class="menu-icon-wrap" style="background:#fff1f0;">
            <text class="menu-icon">🛡️</text>
          </view>
          <view class="menu-content">
            <text class="menu-name">止损记录</text>
            <text class="menu-desc">止损停止的策略收益历史</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>
      </view>

      <!-- 合作中心记录 -->
      <view class="section-title-bar" style="margin-top:24rpx;">
        <text class="section-title">订阅与充值</text>
        <view class="section-right-btns">
          <view class="sec-action-btn" @click="goPage('/pages/profile/assets/recharge-history')">
            <text class="sec-action-icon">📋</text>
            <text class="sec-action-text">查看历史</text>
          </view>
          <text class="section-more" @click="goPage('/pages/profile/vip/index')">合作中心 ›</text>
        </view>
      </view>

      <view class="vip-history-card">
        <!-- 当前订阅状态 -->
        <view class="vip-status-row" :class="'vip-plan-' + currentPlan">
          <view class="vip-icon-wrap" :class="'vip-icon-' + currentPlan">
            <text class="vip-icon">{{ currentPlanIcon }}</text>
          </view>
          <view class="vip-info">
            <text class="vip-name">{{ currentPlanName }}</text>
            <text class="vip-expire">{{ currentPlanExpire }}</text>
          </view>
          <view class="vip-renew-btn" :class="'vip-btn-' + currentPlan" @click="goPage('/pages/profile/vip/index')">
            <text>{{ currentPlanBtn }}</text>
          </view>
        </view>

        <!-- 筛选标签 -->
        <view class="filter-tabs">
          <view
            class="filter-tab" :class="{ active: activeFilter === 'all' }"
            @click="activeFilter = 'all'"
          ><text>全部</text></view>
          <view
            class="filter-tab" :class="{ active: activeFilter === 'subscribe' }"
            @click="activeFilter = 'subscribe'"
          ><text>订阅</text></view>
          <view
            class="filter-tab" :class="{ active: activeFilter === 'recharge' }"
            @click="activeFilter = 'recharge'"
          ><text>储值</text></view>
          <view
            class="filter-tab" :class="{ active: activeFilter === 'reward' }"
            @click="activeFilter = 'reward'"
          ><text>奖励</text></view>
        </view>

        <!-- 记录列表 -->
        <view class="history-list">
          <view
            class="history-item"
            v-for="(item, i) in filteredHistory"
            :key="i"
            @click="goBillDetail(item)"
            hover-class="history-item-hover"
          >
            <view class="hi-left">
              <view class="hi-icon-wrap" :class="'hi-type-' + item.type">
                <text class="hi-icon">{{ item.icon }}</text>
              </view>
              <view class="hi-info">
                <text class="hi-title">{{ item.title }}</text>
                <text class="hi-time">{{ item.time }}</text>
              </view>
            </view>
            <view class="hi-right">
              <view class="hi-right-main">
                <text class="hi-amount" :class="item.type === 'consume' ? 'hi-consume' : 'hi-income'">
                  {{ item.type === 'consume' ? '-' : '+' }}{{ item.amount }}
                </text>
                <view class="hi-status-badge" :class="'hi-s-' + item.status">
                  <text>{{ getStatusLabel(item.status) }}</text>
                </view>
              </view>
              <text class="hi-arrow">›</text>
            </view>
          </view>
          <view class="empty-hint" v-if="filteredHistory.length === 0">
            <text>暂无相关记录</text>
          </view>
        </view>
      </view>

      <view style="height: 50rpx;"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  name: 'Bills',
  data() {
    return {
      statusBarHeight: 44,
      activeFilter: 'all',
      currentPlan: 'personal_pro',
      overview: {
        totalProfit: '3,420.50',
        totalTrades: 128,
        stopCount: 5,
        monthProfit: '1,240.00',
        winRate: 62.5
      },
      rechargeHistory: [
        {
          icon: '💎', title: '个人 Pro 月费',
          time: '2026-04-01 10:23',
          amount: '99 USDT',
          type: 'consume', status: 'success', category: 'subscribe'
        },
        {
          icon: '💎', title: '个人 Pro 年费（8折）',
          time: '2026-01-01 10:23',
          amount: '799 USDT',
          type: 'consume', status: 'success', category: 'subscribe'
        },
        {
          icon: '💰', title: '账户储值',
          time: '2025-12-15 14:38',
          amount: '500 USDT',
          type: 'income', status: 'success', category: 'recharge'
        },
        {
          icon: '🎁', title: '7天 Pro 体验',
          time: '2025-12-01 00:00',
          amount: '0 USDT',
          type: 'income', status: 'success', category: 'reward'
        },
        {
          icon: '💎', title: '个人 Pro 月费',
          time: '2025-11-01 09:10',
          amount: '99 USDT',
          type: 'consume', status: 'success', category: 'subscribe'
        },
        {
          icon: '💰', title: '账户储值',
          time: '2025-10-20 16:45',
          amount: '200 USDT',
          type: 'income', status: 'success', category: 'recharge'
        },
        {
          icon: '🎁', title: '新手奖励',
          time: '2025-10-01 00:00',
          amount: '10 USDT',
          type: 'income', status: 'success', category: 'reward'
        },
        {
          icon: '💰', title: '账户储值',
          time: '2025-09-05 11:20',
          amount: '100 USDT',
          type: 'income', status: 'pending', category: 'recharge'
        }
      ]
    }
  },
  computed: {
    currentPlanIcon() {
      return { free: '🆓', personal_pro: '💎', institution: '🏢' }[this.currentPlan] || '🆓'
    },
    currentPlanName() {
      return { free: '免费版', personal_pro: '个人 Pro', institution: '机构定制' }[this.currentPlan] || '免费版'
    },
    currentPlanExpire() {
      if (this.currentPlan === 'free') return '基础权益可用'
      if (this.currentPlan === 'institution') return '合同有效期至 2027-01-01'
      return '到期时间：2026-12-31'
    },
    currentPlanBtn() {
      return { free: '升级', personal_pro: '续费', institution: '管理' }[this.currentPlan] || '升级'
    },
    filteredHistory() {
      if (this.activeFilter === 'all') return this.rechargeHistory
      return this.rechargeHistory.filter(item => item.category === this.activeFilter)
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
  },
  methods: {
    goBack() { uni.navigateBack() },
    goPage(path) { uni.navigateTo({ url: path }) },
    goBillDetail(item) {
      const data = encodeURIComponent(JSON.stringify(item))
      uni.navigateTo({ url: `/pages/profile/assets/bill-detail?data=${data}` })
    },
    getStatusLabel(status) {
      return { success: '成功', pending: '待确认', failed: '失败' }[status] || status
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; color: #333; }
.status-bar { background: #ffffff; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 30rpx; background: #ffffff; border-bottom: 1rpx solid #e8e8e8;
}
.back-btn { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.back-icon { font-size: 52rpx; color: #1890ff; line-height: 1; }
.header-title { font-size: 34rpx; font-weight: 700; color: #333; }
.scroll-wrap { height: calc(100vh - 120rpx); }

/* 概览卡 */
.overview-card {
  margin: 20rpx 30rpx;
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 24rpx; padding: 30rpx;
}
.ov-row { display: flex; align-items: center; margin-bottom: 24rpx; }
.ov-item { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8rpx; }
.ov-divider { width: 1rpx; height: 50rpx; background: rgba(255,255,255,0.3); flex-shrink: 0; }
.ov-val { font-size: 34rpx; font-weight: 700; color: #fff; }
.ov-val.up { color: #fff; }
.ov-val.warn { color: #fff; }
.ov-label { font-size: 22rpx; color: rgba(255,255,255,0.8); }
.ov-bottom {
  display: flex; border-top: 1rpx solid rgba(255,255,255,0.2); padding-top: 20rpx;
}
.ov-sub { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 6rpx; }
.ov-sub-label { font-size: 22rpx; color: rgba(255,255,255,0.7); }
.ov-sub-val { font-size: 26rpx; font-weight: 600; color: #fff; }
.ov-sub-val.rank { color: #ffd200; }

/* 标题栏 */
.section-title-bar {
  display: flex; justify-content: space-between; align-items: center;
  padding: 24rpx 30rpx 12rpx;
}
.section-title { font-size: 28rpx; font-weight: 700; color: #333; }
.section-more { font-size: 26rpx; color: #1890ff; }
.section-right-btns {
  display: flex; align-items: center; gap: 20rpx;
}
.sec-action-btn {
  display: flex; align-items: center; gap: 8rpx;
  padding: 10rpx 22rpx; border-radius: 28rpx;
  background: #e6f7ff; border: 1rpx solid #bae7ff;
}
.sec-action-icon { font-size: 24rpx; }
.sec-action-text { font-size: 24rpx; color: #1890ff; font-weight: 500; }

/* 功能菜单卡 */
.menu-card {
  margin: 0 30rpx;
  background: #ffffff; border-radius: 20rpx;
  overflow: hidden; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.menu-item {
  display: flex; align-items: center; gap: 24rpx;
  padding: 28rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.menu-item:last-child { border-bottom: none; }
.menu-icon-wrap {
  width: 72rpx; height: 72rpx; border-radius: 18rpx;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.menu-icon { font-size: 36rpx; }
.menu-content { flex: 1; }
.menu-name { font-size: 28rpx; font-weight: 600; color: #333; display: block; margin-bottom: 6rpx; }
.menu-desc { font-size: 22rpx; color: #999; display: block; }
.menu-arrow { font-size: 36rpx; color: #ccc; }

/* VIP历史卡 */
.vip-history-card {
  margin: 0 30rpx;
  background: #ffffff; border-radius: 20rpx;
  padding: 0 0 10rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
  overflow: hidden;
}
/* 强制 personal_pro 状态行背景与整体蓝白一致 */
.vip-plan-free { background: linear-gradient(135deg, #f5f5f5, #fafafa); }
.vip-plan-personal_pro { background: linear-gradient(135deg, #1890ff 0%, #40a9ff 50%, #e6f7ff 100%); }
.vip-plan-institution { background: linear-gradient(135deg, #722ed1, #9254de 60%, #f0e6ff 100%); }
.vip-status-row {
  display: flex; align-items: center; gap: 20rpx;
  padding: 28rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.vip-plan-free { background: linear-gradient(135deg, #f5f5f5, #fafafa); }
.vip-plan-personal_pro { background: linear-gradient(135deg, #e6f7ff, #f0f9ff); }
.vip-plan-institution { background: linear-gradient(135deg, #f0e6ff, #f9f0ff); }
.vip-icon-wrap {
  width: 72rpx; height: 72rpx; border-radius: 18rpx;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.vip-icon-free { background: linear-gradient(135deg, #d9d9d9, #bfbfbf); }
.vip-icon-personal_pro { background: linear-gradient(135deg, #1890ff, #40a9ff); }
.vip-icon-institution { background: linear-gradient(135deg, #722ed1, #9254de); }
.vip-icon { font-size: 38rpx; }
.vip-info { flex: 1; }
.vip-name { font-size: 30rpx; font-weight: 700; color: #333; display: block; margin-bottom: 6rpx; }
.vip-expire { font-size: 22rpx; color: #999; display: block; }
.vip-renew-btn {
  border-radius: 30rpx; padding: 14rpx 34rpx;
}
.vip-renew-btn text { font-size: 26rpx; color: #fff; font-weight: 600; }
.vip-btn-free { background: linear-gradient(135deg, #1890ff, #40a9ff); }
.vip-btn-personal_pro { background: linear-gradient(135deg, #1890ff, #40a9ff); }
.vip-btn-institution { background: linear-gradient(135deg, #722ed1, #9254de); }

/* 筛选标签 */
.filter-tabs {
  display: flex; gap: 0; padding: 16rpx 30rpx;
  border-bottom: 1rpx solid #f5f5f5;
}
.filter-tab {
  padding: 10rpx 24rpx; border-radius: 24rpx;
  margin-right: 16rpx;
  background: #f5f5f5;
}
.filter-tab text { font-size: 24rpx; color: #666; }
.filter-tab.active { background: #e6f7ff; }
.filter-tab.active text { color: #1890ff; font-weight: 600; }

/* 充值历史 */
.history-list { padding: 0 0 10rpx; }
.history-item {
  display: flex; align-items: center; gap: 20rpx;
  padding: 24rpx 30rpx;
  border-bottom: 1rpx solid #f5f5f5;
  background: #fff;
}
.history-item:last-child { border-bottom: none; }
.history-item-hover { background: #f5f9ff !important; }
.hi-left { display: flex; align-items: center; gap: 20rpx; flex: 1; min-width: 0; }
.hi-right { display: flex; align-items: center; gap: 12rpx; flex-shrink: 0; }
.hi-right-main { display: flex; flex-direction: column; align-items: flex-end; gap: 8rpx; }
.hi-arrow { font-size: 36rpx; color: #ccc; line-height: 1; margin-left: 4rpx; }
.history-list { padding: 0 30rpx; }
.history-header { padding: 20rpx 0 10rpx; }
.h-label { font-size: 24rpx; color: #999; }
.history-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 0; border-bottom: 1rpx solid #f5f5f5;
}
.history-item:last-child { border-bottom: none; }
.hi-left { display: flex; align-items: center; gap: 20rpx; }
.hi-icon-wrap {
  width: 64rpx; height: 64rpx; border-radius: 16rpx;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.hi-type-consume { background: #fff7e6; }
.hi-type-income { background: #f6ffed; }
.hi-icon { font-size: 32rpx; }
.hi-info { }
.hi-title { font-size: 28rpx; color: #333; font-weight: 500; display: block; margin-bottom: 6rpx; }
.hi-time { font-size: 22rpx; color: #999; display: block; }
.hi-right { text-align: right; }
.hi-amount { font-size: 28rpx; font-weight: 700; display: block; margin-bottom: 8rpx; }
.hi-income { color: #52c41a; }
.hi-consume { color: #ff4d4f; }
.hi-status-badge {
  display: inline-block; padding: 4rpx 14rpx; border-radius: 16rpx;
  font-size: 20rpx;
}
.hi-s-success { background: #f6ffed; color: #52c41a; }
.hi-s-pending { background: #fff7e6; color: #faad14; }
.hi-s-failed { background: #fff1f0; color: #ff4d4f; }
.empty-hint {
  padding: 60rpx 0; text-align: center;
}
.empty-hint text { font-size: 26rpx; color: #ccc; }
</style>
