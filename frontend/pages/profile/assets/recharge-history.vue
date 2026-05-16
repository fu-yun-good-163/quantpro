<template>
  <view class="page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">充值与订阅历史</text>
      <view style="width: 60rpx;"></view>
    </view>

    <!-- 汇总栏 -->
    <view class="stat-bar">
      <view class="stat-item">
        <text class="stat-val">{{ filteredList.length }}</text>
        <text class="stat-label">记录数</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-val up">+{{ totalRecharge }}</text>
        <text class="stat-label">总充值(USDT)</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-val down">-{{ totalConsume }}</text>
        <text class="stat-label">总支出(USDT)</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <view class="filter-trigger" :class="{active: showFilter}" @click="showFilter = !showFilter">
          <text class="ft-icon">🔽</text>
          <text class="ft-text">筛选</text>
          <view class="ft-badge" v-if="hasActiveFilter"></view>
        </view>
      </view>
    </view>

    <!-- 筛选下拉面板 -->
    <view class="filter-panel" :class="{open: showFilter}">
      <view class="fp-overlay" @click="showFilter = false"></view>
      <view class="fp-body">
        <!-- 类型筛选 -->
        <view class="fp-section">
          <text class="fp-label">类型</text>
          <view class="fp-tags">
            <view class="fp-tag" :class="{active: activeFilter === 'all'}" @click="activeFilter = 'all'">
              <text>全部</text>
            </view>
            <view class="fp-tag" :class="{active: activeFilter === 'subscribe'}" @click="activeFilter = 'subscribe'">
              <text>订阅</text>
            </view>
            <view class="fp-tag" :class="{active: activeFilter === 'recharge'}" @click="activeFilter = 'recharge'">
              <text>储值</text>
            </view>
            <view class="fp-tag" :class="{active: activeFilter === 'reward'}" @click="activeFilter = 'reward'">
              <text>奖励</text>
            </view>
          </view>
        </view>
        <!-- 日期筛选 -->
        <view class="fp-section">
          <text class="fp-label">时间范围</text>
          <view class="fp-date-row">
            <picker mode="date" :value="startDate" @change="onStartDateChange" fields="month">
              <view class="fp-date-btn">
                <text>{{ startDateLabel }}起</text>
                <text class="fp-date-arrow">▾</text>
              </view>
            </picker>
            <text class="fp-date-sep">至</text>
            <picker mode="date" :value="endDate" @change="onEndDateChange" fields="month">
              <view class="fp-date-btn">
                <text>{{ endDateLabel }}止</text>
                <text class="fp-date-arrow">▾</text>
              </view>
            </picker>
          </view>
        </view>
        <!-- 重置按钮 -->
        <view class="fp-footer">
          <view class="fp-reset" @click="resetFilter">
            <text>重置</text>
          </view>
          <view class="fp-confirm" @click="showFilter = false">
            <text>确定</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 记录列表 -->
    <scroll-view scroll-y class="list-scroll" @scrolltolower="onLoadMore">
      <block v-for="(group, gi) in groupedRecords" :key="gi">
        <view class="date-group-title">
          <text>{{ group.date }}</text>
        </view>
        <view v-for="(item, i) in group.items" :key="gi + '-' + i" class="record-card" @click="goRecordDetail(item)" hover-class="record-card-hover">
          <view class="rc-left">
            <view class="rc-icon-wrap" :class="'icon-type-' + item.category">
              <text class="rc-icon">{{ item.icon }}</text>
            </view>
            <view class="rc-info">
              <text class="rc-name">{{ item.title }}</text>
              <text class="rc-desc">{{ item.desc }}</text>
            </view>
          </view>
          <view class="rc-right">
            <text class="rc-amount" :class="item.type === 'income' ? 'up' : 'down'">
              {{ item.type === 'income' ? '+' : '-' }}{{ item.amount }}
            </text>
            <view class="rc-status" :class="'status-' + item.status">
              <text>{{ item.statusText }}</text>
            </view>
            <text class="rc-time">{{ item.time }}</text>
            <text class="rc-arrow">›</text>
          </view>
        </view>
      </block>

      <!-- 加载更多 -->
      <view class="load-more" v-if="hasMore">
        <text>上拉加载更多</text>
      </view>
      <view class="load-more" v-else-if="filteredList.length > 0">
        <text>— 已显示全部 —</text>
      </view>

      <!-- 空状态 -->
      <view class="empty-wrap" v-if="filteredList.length === 0">
        <text class="empty-icon">📋</text>
        <text class="empty-text">暂无相关记录</text>
      </view>

      <view style="height: 40rpx;"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  name: 'RechargeHistory',
  data() {
    return {
      statusBarHeight: 44,
      showFilter: false,
      activeFilter: 'all',
      startDate: '2025-07',
      endDate: '2026-04',
      displayCount: 20,
      hasMore: true,
      recordList: [
        { icon: '💎', title: '个人 Pro 月费', desc: '订阅 · 自动续费', time: '10:23', amount: '99', type: 'consume', status: 'success', statusText: '已完成', category: 'subscribe', date: '2026-04' },
        { icon: '💎', title: '个人 Pro 月费', desc: '订阅 · 自动续费', time: '10:23', amount: '99', type: 'consume', status: 'success', statusText: '已完成', category: 'subscribe', date: '2026-03' },
        { icon: '💰', title: '账户储值', desc: '充值 · USDT-TRC20', time: '14:38', amount: '500', type: 'income', status: 'success', statusText: '已完成', category: 'recharge', date: '2026-03' },
        { icon: '💎', title: '个人 Pro 月费', desc: '订阅 · 自动续费', time: '09:10', amount: '99', type: 'consume', status: 'success', statusText: '已完成', category: 'subscribe', date: '2026-02' },
        { icon: '💰', title: '账户储值', desc: '充值 · USDT-TRC20', time: '16:45', amount: '200', type: 'income', status: 'success', statusText: '已完成', category: 'recharge', date: '2026-02' },
        { icon: '💎', title: '个人 Pro 年费（8折）', desc: '订阅 · 年度套餐', time: '10:23', amount: '799', type: 'consume', status: 'success', statusText: '已完成', category: 'subscribe', date: '2026-01' },
        { icon: '🎁', title: '7天 Pro 体验', desc: '奖励 · 新春活动', time: '00:00', amount: '0', type: 'income', status: 'success', statusText: '已到账', category: 'reward', date: '2025-12' },
        { icon: '💎', title: '个人 Pro 月费', desc: '订阅 · 自动续费', time: '09:10', amount: '99', type: 'consume', status: 'success', statusText: '已完成', category: 'subscribe', date: '2025-12' },
        { icon: '💰', title: '账户储值', desc: '充值 · USDT-TRC20', time: '14:38', amount: '500', type: 'income', status: 'success', statusText: '已完成', category: 'recharge', date: '2025-12' },
        { icon: '💎', title: '个人 Pro 月费', desc: '订阅 · 自动续费', time: '09:10', amount: '99', type: 'consume', status: 'success', statusText: '已完成', category: 'subscribe', date: '2025-11' },
        { icon: '💰', title: '账户储值', desc: '充值 · USDT-ERC20', time: '16:45', amount: '200', type: 'income', status: 'success', statusText: '已完成', category: 'recharge', date: '2025-11' },
        { icon: '🎁', title: '邀请奖励', desc: '奖励 · 邀请好友', time: '12:00', amount: '20', type: 'income', status: 'success', statusText: '已到账', category: 'reward', date: '2025-11' },
        { icon: '💎', title: '个人 Pro 月费', desc: '订阅 · 自动续费', time: '09:10', amount: '99', type: 'consume', status: 'success', statusText: '已完成', category: 'subscribe', date: '2025-10' },
        { icon: '💰', title: '账户储值', desc: '充值 · USDT-TRC20', time: '11:20', amount: '100', type: 'income', status: 'pending', statusText: '确认中', category: 'recharge', date: '2025-10' },
        { icon: '🎁', title: '新手奖励', desc: '奖励 · 注册赠送', time: '00:00', amount: '10', type: 'income', status: 'success', statusText: '已到账', category: 'reward', date: '2025-10' },
        { icon: '💎', title: '个人 Pro 月费', desc: '订阅 · 自动续费', time: '09:10', amount: '99', type: 'consume', status: 'success', statusText: '已完成', category: 'subscribe', date: '2025-09' },
        { icon: '💎', title: '个人 Pro 月费', desc: '订阅 · 自动续费', time: '09:10', amount: '99', type: 'consume', status: 'failed', statusText: '已失败', category: 'subscribe', date: '2025-09' },
        { icon: '💰', title: '账户储值', desc: '充值 · USDT-TRC20', time: '15:30', amount: '300', type: 'income', status: 'success', statusText: '已完成', category: 'recharge', date: '2025-08' },
        { icon: '💎', title: '个人 Pro 月费', desc: '订阅 · 自动续费', time: '09:10', amount: '99', type: 'consume', status: 'success', statusText: '已完成', category: 'subscribe', date: '2025-08' },
        { icon: '🎁', title: '活动奖励', desc: '奖励 · 双十一返利', time: '00:00', amount: '30', type: 'income', status: 'success', statusText: '已到账', category: 'reward', date: '2025-07' }
      ]
    }
  },
  computed: {
    startDateLabel() {
      return this.startDate ? this.startDate.substring(0, 7) : ''
    },
    endDateLabel() {
      return this.endDate ? this.endDate.substring(0, 7) : ''
    },
    hasActiveFilter() {
      return this.activeFilter !== 'all'
    },
    filteredList() {
      let list = this.recordList
      if (this.activeFilter !== 'all') {
        list = list.filter(item => item.category === this.activeFilter)
      }
      if (this.startDate) {
        list = list.filter(item => item.date >= this.startDate.substring(0, 7))
      }
      if (this.endDate) {
        list = list.filter(item => item.date <= this.endDate.substring(0, 7))
      }
      return list
    },
    displayList() {
      return this.filteredList.slice(0, this.displayCount)
    },
    groupedRecords() {
      const groups = []
      const map = {}
      this.displayList.forEach(item => {
        if (!map[item.date]) {
          map[item.date] = { date: item.date, items: [] }
          groups.push(map[item.date])
        }
        map[item.date].items.push(item)
      })
      return groups
    },
    totalRecharge() {
      return this.filteredList
        .filter(r => r.type === 'income' && r.status === 'success')
        .reduce((s, r) => s + parseFloat(r.amount), 0)
        .toFixed(0)
    },
    totalConsume() {
      return this.filteredList
        .filter(r => r.type === 'consume' && r.status === 'success')
        .reduce((s, r) => s + parseFloat(r.amount), 0)
        .toFixed(0)
    }
  },
  watch: {
    activeFilter() {
      this.displayCount = 20
      this.hasMore = true
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
  },
  methods: {
    goBack() { uni.navigateBack() },
    goPage(path) { uni.navigateTo({ url: path }) },
    goRecordDetail(item) {
      const detailItem = {
        icon: item.icon || '💎',
        title: item.title,
        time: item.time,
        amount: item.amount + ' USDT',
        type: item.type,
        status: item.status === 'success' ? 'success' : (item.status === 'failed' ? 'failed' : 'pending'),
        category: item.category,
        orderId: item.orderId || '',
        period: item.period || '',
        autoRenew: item.autoRenew || false,
        planName: item.planName || item.title,
        network: item.network || '',
        address: item.address || '',
        txHash: item.txHash || '',
        rewardSource: item.rewardSource || '',
        rewardExpire: item.rewardExpire || ''
      }
      uni.navigateTo({
        url: '/pages/profile/assets/bill-detail?data=' + encodeURIComponent(JSON.stringify(detailItem))
      })
    },
    resetFilter() {
      this.activeFilter = 'all'
      this.startDate = '2025-07'
      this.endDate = '2026-04'
      this.displayCount = 20
      this.hasMore = true
    },
    onStartDateChange(e) {
      this.startDate = e.detail.value
      this.displayCount = 20
      this.hasMore = true
    },
    onEndDateChange(e) {
      this.endDate = e.detail.value
      this.displayCount = 20
      this.hasMore = true
    },
    onLoadMore() {
      if (this.displayCount >= this.filteredList.length) {
        this.hasMore = false
        return
      }
      this.displayCount += 10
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

/* 汇总栏 */
.stat-bar {
  display: flex; align-items: center;
  padding: 24rpx 20rpx; background: #ffffff;
  border-bottom: 1rpx solid #f0f0f0;
}
.stat-item { flex: 1; display: flex; flex-direction: column; align-items: center; }
.stat-val { font-size: 28rpx; font-weight: 700; color: #333; }
.stat-label { font-size: 20rpx; color: #999; margin-top: 6rpx; }
.stat-divider { width: 1rpx; height: 50rpx; background: #e8e8e8; }
.up { color: #52c41a; }
.down { color: #ff4d4f; }

/* 筛选按钮 */
.filter-trigger {
  display: flex; align-items: center; gap: 4rpx;
  padding: 8rpx 18rpx; border-radius: 24rpx;
  background: #f0f0f0; position: relative;
}
.filter-trigger.active { background: #e6f7ff; }
.filter-trigger.active .ft-text { color: #1890ff; }
.ft-icon { font-size: 20rpx; }
.ft-text { font-size: 22rpx; color: #666; }
.ft-badge {
  position: absolute; top: -4rpx; right: -4rpx;
  width: 14rpx; height: 14rpx; border-radius: 50%;
  background: #ff4d4f;
}

/* 筛选下拉面板 */
.filter-panel { position: relative; z-index: 100; }
.fp-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  z-index: 1; display: none;
}
.filter-panel.open .fp-overlay { display: block; }
.fp-body {
  position: absolute; top: 0; left: 0; right: 0;
  background: #ffffff; border-radius: 0 0 24rpx 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(0,0,0,0.1);
  padding: 24rpx 30rpx; z-index: 2;
  transform: translateY(-100%); opacity: 0;
  transition: all 0.25s ease;
  pointer-events: none;
}
.filter-panel.open .fp-body {
  transform: translateY(0); opacity: 1;
  pointer-events: auto;
}
.fp-section { margin-bottom: 24rpx; }
.fp-label { font-size: 26rpx; font-weight: 600; color: #333; display: block; margin-bottom: 16rpx; }
.fp-tags { display: flex; gap: 16rpx; flex-wrap: wrap; }
.fp-tag {
  padding: 14rpx 32rpx; border-radius: 28rpx;
  background: #f5f5f5; border: 1rpx solid #e8e8e8;
}
.fp-tag text { font-size: 26rpx; color: #666; }
.fp-tag.active { background: #e6f7ff; border-color: #91d5ff; }
.fp-tag.active text { color: #1890ff; font-weight: 600; }

/* 面板日期行 */
.fp-date-row { display: flex; align-items: center; gap: 16rpx; }
.fp-date-btn {
  flex: 1; display: flex; align-items: center; justify-content: space-between;
  padding: 16rpx 24rpx; border-radius: 16rpx;
  background: #f5f5f5; border: 1rpx solid #e8e8e8;
}
.fp-date-btn text { font-size: 26rpx; color: #333; }
.fp-date-arrow { color: #999; font-size: 24rpx; }
.fp-date-sep { font-size: 26rpx; color: #999; flex-shrink: 0; }

/* 面板底部 */
.fp-footer { display: flex; gap: 20rpx; padding-top: 8rpx; }
.fp-reset {
  flex: 1; text-align: center; padding: 18rpx 0; border-radius: 28rpx;
  background: #f5f5f5; border: 1rpx solid #e8e8e8;
}
.fp-reset text { font-size: 28rpx; color: #666; }
.fp-confirm {
  flex: 1; text-align: center; padding: 18rpx 0; border-radius: 28rpx;
  background: #1890ff;
}
.fp-confirm text { font-size: 28rpx; color: #ffffff; font-weight: 600; }

/* 列表 */
.list-scroll { height: calc(100vh - 280rpx); padding: 0 30rpx; }

/* 日期分组 */
.date-group-title { padding: 24rpx 0 8rpx; }
.date-group-title text { font-size: 24rpx; color: #999; font-weight: 600; }

/* 记录卡 */
.record-card {
  display: flex; align-items: center; justify-content: space-between;
  background: #ffffff; border-radius: 16rpx;
  padding: 24rpx; margin-top: 12rpx;
  border: 1rpx solid #e8e8e8;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.04);
}
.rc-left { display: flex; align-items: center; gap: 16rpx; flex: 1; min-width: 0; }
.rc-icon-wrap {
  width: 64rpx; height: 64rpx; border-radius: 16rpx;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.icon-type-subscribe { background: #e6f7ff; }
.icon-type-recharge { background: #f6ffed; }
.icon-type-reward { background: #fff7e6; }
.rc-icon { font-size: 32rpx; }
.rc-info { flex: 1; min-width: 0; }
.rc-name { font-size: 28rpx; font-weight: 600; color: #333; display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.rc-desc { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.rc-right { text-align: right; flex-shrink: 0; margin-left: 16rpx; }
.rc-amount { font-size: 28rpx; font-weight: 700; display: block; }
.rc-status { display: inline-block; padding: 4rpx 14rpx; border-radius: 16rpx; margin-top: 8rpx; }
.rc-status text { font-size: 20rpx; }
.status-success { background: #f6ffed; }
.status-success text { color: #52c41a; }
.status-pending { background: #fff7e6; }
.status-pending text { color: #faad14; }
.status-failed { background: #fff1f0; }
.status-failed text { color: #ff4d4f; }
.rc-time { font-size: 20rpx; color: #ccc; display: block; margin-top: 4rpx; }
.rc-arrow { font-size: 36rpx; color: #ccc; line-height: 1; margin-left: 8rpx; }
.record-card-hover { background: #f5f9ff !important; }

/* 加载更多 */
.load-more { padding: 30rpx 0; text-align: center; }
.load-more text { font-size: 24rpx; color: #ccc; }

/* 空状态 */
.empty-wrap { padding: 120rpx 0; text-align: center; }
.empty-icon { font-size: 64rpx; display: block; margin-bottom: 16rpx; }
.empty-text { font-size: 26rpx; color: #ccc; }
</style>
