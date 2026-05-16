<template>
  <view class="page">
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">账单详情</text>
      <view style="width:64rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-body">

      <!-- 区块1：状态头部 -->
      <view class="status-card">
        <view class="status-icon-wrap" :class="'icon-' + detail.category">
          <text class="status-icon">{{ detail.icon }}</text>
        </view>
        <text class="status-title">{{ detail.title }}</text>
        <text class="status-amount" :class="detail.type === 'consume' ? 'amount-out' : 'amount-in'">
          {{ detail.type === 'consume' ? '-' : '+' }}{{ detail.amount }}
        </text>
        <view class="status-badge" :class="'badge-' + detail.status">
          <text class="status-badge-text">{{ statusLabel }}</text>
        </view>
      </view>

      <!-- 区块2：基本信息 -->
      <view class="info-card">
        <view class="info-row">
          <text class="info-label">交易时间</text>
          <text class="info-val">{{ detail.time }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">交易类型</text>
          <text class="info-val">{{ categoryLabel }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">商品说明</text>
          <text class="info-val">{{ detail.title }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">订单编号</text>
          <view class="info-copy-row" @click="copyText(detail.orderId)">
            <text class="info-val">{{ detail.orderId }}</text>
            <text class="copy-btn">复制</text>
          </view>
        </view>
        <view class="info-row">
          <text class="info-label">支付方式</text>
          <text class="info-val">{{ detail.payMethod }}</text>
        </view>
      </view>

      <!-- 区块3a：订阅扩展信息 -->
      <view class="info-card" v-if="detail.category === 'subscribe'">
        <view class="card-section-title"><text>订阅详情</text></view>
        <view class="info-row">
          <text class="info-label">套餐名称</text>
          <text class="info-val">{{ detail.planName }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">订阅周期</text>
          <text class="info-val">{{ detail.periodStart }} ~ {{ detail.periodEnd }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">自动续费</text>
          <view class="info-tag" :class="detail.autoRenew ? 'tag-on' : 'tag-off'">
            <text>{{ detail.autoRenew ? '已开启' : '未开启' }}</text>
          </view>
        </view>
      </view>

      <!-- 区块3b：储值扩展信息 -->
      <view class="info-card" v-if="detail.category === 'recharge'">
        <view class="card-section-title"><text>充值详情</text></view>
        <view class="info-row">
          <text class="info-label">充值网络</text>
          <text class="info-val">{{ detail.network }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">到账地址</text>
          <text class="info-val addr">{{ detail.address }}</text>
        </view>
        <view class="info-row" v-if="detail.txHash">
          <text class="info-label">交易哈希</text>
          <view class="info-copy-row" @click="copyText(detail.txHash)">
            <text class="info-val hash">{{ detail.txHash }}</text>
            <text class="copy-btn">复制</text>
          </view>
        </view>
      </view>

      <!-- 区块3c：奖励扩展信息 -->
      <view class="info-card" v-if="detail.category === 'reward'">
        <view class="card-section-title"><text>奖励详情</text></view>
        <view class="info-row">
          <text class="info-label">奖励来源</text>
          <text class="info-val">{{ detail.rewardSource }}</text>
        </view>
        <view class="info-row" v-if="detail.rewardExpire">
          <text class="info-label">有效期至</text>
          <text class="info-val">{{ detail.rewardExpire }}</text>
        </view>
        <!-- 合作推荐入口 -->
        <view class="collab-banner" @click="goCollabCenter">
          <view class="collab-banner-left">
            <text class="collab-banner-icon">🤝</text>
            <view>
              <text class="collab-banner-title">合作推荐计划</text>
              <text class="collab-banner-desc">推荐好友加入，双方均可获得奖励</text>
            </view>
          </view>
          <text class="collab-banner-arrow">›</text>
        </view>
      </view>

      <!-- 区块4：底部操作按钮 -->
      <view class="action-area">
        <!-- 订阅 -->
        <template v-if="detail.category === 'subscribe'">
          <view class="action-btn primary" @click="goCollabCenter">
            <text>续费 / 升级套餐</text>
          </view>
          <view class="action-btn secondary" @click="goService">
            <text>联系客服</text>
          </view>
        </template>
        <!-- 储值 -->
        <template v-if="detail.category === 'recharge'">
          <view class="action-btn primary" @click="goRecharge">
            <text>再次充值</text>
          </view>
          <view class="action-btn secondary" @click="goService">
            <text>联系客服</text>
          </view>
        </template>
        <!-- 奖励 -->
        <template v-if="detail.category === 'reward'">
          <view class="action-btn primary collab-btn" @click="goCollabCenter">
            <text class="collab-btn-icon">🤝</text>
            <text>前往合作中心 · 推荐好友</text>
          </view>
          <view class="action-btn secondary" @click="goService">
            <text>联系客服</text>
          </view>
        </template>
      </view>

      <view style="height:60rpx;"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  name: 'BillDetail',
  data() {
    return {
      statusBarHeight: 44,
      detail: {
        icon: '💎',
        title: '个人 Pro 月费',
        amount: '99 USDT',
        type: 'consume',
        status: 'success',
        category: 'subscribe',
        time: '2026-04-01 10:23',
        orderId: 'ORD-20260401-001',
        payMethod: '账户余额',
        planName: '个人 Pro',
        periodStart: '2026-04-01',
        periodEnd: '2026-05-01',
        autoRenew: true,
        // recharge
        network: 'TRC20',
        address: 'T***abc',
        txHash: '',
        // reward
        rewardSource: '新手奖励',
        rewardExpire: '2026-06-01'
      }
    }
  },
  computed: {
    statusLabel() {
      const map = { success: '✅ 交易成功', pending: '⏳ 处理中', failed: '❌ 交易失败' }
      return map[this.detail.status] || '未知'
    },
    categoryLabel() {
      const map = { subscribe: '订阅', recharge: '储值充值', reward: '奖励' }
      return map[this.detail.category] || '其他'
    }
  },
  onLoad(options) {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    if (options.data) {
      try {
        const parsed = JSON.parse(decodeURIComponent(options.data))
        // 补全缺省字段
        this.detail = Object.assign({}, this.detail, parsed)
        // 自动生成订单号（如果没有）
        if (!this.detail.orderId) {
          this.detail.orderId = 'ORD-' + this.detail.time.replace(/\D/g,'').slice(0,12)
        }
        // 支付方式兜底
        if (!this.detail.payMethod) {
          this.detail.payMethod = this.detail.category === 'recharge' ? 'USDT (TRC20)' : '账户余额'
        }
      } catch (e) {
        console.warn('bill-detail parse error', e)
      }
    }
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    copyText(text) {
      if (!text) return
      uni.setClipboardData({
        data: text,
        success: () => uni.showToast({ title: '已复制', icon: 'success' })
      })
    },
    goCollabCenter() {
      uni.navigateTo({ url: '/pages/profile/vip/index' })
    },
    goRecharge() {
      uni.navigateTo({ url: '/pages/profile/vip/index' })
    },
    goService() {
      uni.navigateTo({ url: '/pages/service/message/list' })
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f5ff; }
.status-bar { background: #fff; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 24rpx;
  background: #fff;
  border-bottom: 1rpx solid #e8e8e8;
}
.back-btn { width: 64rpx; height: 64rpx; display: flex; align-items: center; justify-content: center; }
.back-icon { font-size: 48rpx; color: #333; }
.header-title { font-size: 36rpx; font-weight: 700; color: #1890ff; }
.scroll-body { height: calc(100vh - 88rpx - var(--status-bar-height, 20px)); }

/* 状态头部卡片 */
.status-card {
  margin: 24rpx 24rpx 0;
  background: #fff;
  border-radius: 24rpx;
  padding: 48rpx 24rpx 36rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}
.status-icon-wrap {
  width: 112rpx; height: 112rpx;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
}
.icon-subscribe { background: linear-gradient(135deg, #667eea, #764ba2); }
.icon-recharge  { background: linear-gradient(135deg, #43e97b, #38f9d7); }
.icon-reward    { background: linear-gradient(135deg, #f7971e, #ffd200); }
.status-icon { font-size: 52rpx; }
.status-title { font-size: 28rpx; color: #666; }
.status-amount { font-size: 64rpx; font-weight: 700; }
.amount-out { color: #f5222d; }
.amount-in  { color: #52c41a; }
.status-badge {
  border-radius: 30rpx;
  padding: 8rpx 28rpx;
}
.badge-success { background: #f6ffed; border: 1rpx solid #b7eb8f; }
.badge-success .status-badge-text { color: #52c41a; font-size: 24rpx; }
.badge-pending { background: #fffbe6; border: 1rpx solid #ffe58f; }
.badge-pending .status-badge-text { color: #faad14; font-size: 24rpx; }
.badge-failed  { background: #fff2f0; border: 1rpx solid #ffccc7; }
.badge-failed  .status-badge-text { color: #f5222d; font-size: 24rpx; }

/* 信息卡 */
.info-card {
  margin: 16rpx 24rpx 0;
  background: #fff;
  border-radius: 20rpx;
  padding: 8rpx 24rpx;
}
.card-section-title {
  padding: 20rpx 0 8rpx;
  border-bottom: 1rpx solid #f0f0f0;
  margin-bottom: 4rpx;
}
.card-section-title text { font-size: 26rpx; font-weight: 700; color: #1890ff; }
.info-row {
  display: flex; align-items: center; justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}
.info-row:last-child { border-bottom: none; }
.info-label { font-size: 26rpx; color: #999; flex-shrink: 0; }
.info-val { font-size: 26rpx; color: #333; text-align: right; max-width: 420rpx; }
.info-val.addr { font-size: 22rpx; color: #666; }
.info-val.hash { font-size: 22rpx; color: #1890ff; max-width: 380rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.info-copy-row { display: flex; align-items: center; gap: 12rpx; }
.copy-btn {
  font-size: 22rpx; color: #1890ff;
  border: 1rpx solid #91d5ff;
  border-radius: 8rpx;
  padding: 4rpx 14rpx;
  flex-shrink: 0;
}
.info-tag {
  border-radius: 8rpx;
  padding: 4rpx 16rpx;
}
.tag-on  { background: #f6ffed; }
.tag-on  text { font-size: 24rpx; color: #52c41a; }
.tag-off { background: #f5f5f5; }
.tag-off text { font-size: 24rpx; color: #aaa; }

/* 合作推荐 banner */
.collab-banner {
  margin: 20rpx 0 12rpx;
  background: linear-gradient(135deg, #fff7e6, #fffbe6);
  border: 1rpx solid #ffd591;
  border-radius: 16rpx;
  padding: 24rpx 20rpx;
  display: flex; align-items: center; justify-content: space-between;
}
.collab-banner-left { display: flex; align-items: center; gap: 16rpx; }
.collab-banner-icon { font-size: 40rpx; }
.collab-banner-title { font-size: 26rpx; font-weight: 700; color: #d46b08; display: block; margin-bottom: 4rpx; }
.collab-banner-desc  { font-size: 22rpx; color: #ad6800; }
.collab-banner-arrow { font-size: 36rpx; color: #d46b08; }

/* 底部按钮 */
.action-area {
  margin: 32rpx 24rpx 0;
  display: flex; flex-direction: column; gap: 20rpx;
}
.action-btn {
  border-radius: 50rpx;
  padding: 28rpx 0;
  display: flex; align-items: center; justify-content: center; gap: 10rpx;
}
.action-btn.primary {
  background: linear-gradient(135deg, #1890ff, #096dd9);
}
.action-btn.primary text { font-size: 30rpx; font-weight: 700; color: #fff; }
.action-btn.secondary {
  background: #f5f5f5;
  border: 1rpx solid #e8e8e8;
}
.action-btn.secondary text { font-size: 28rpx; color: #666; }
.action-btn.collab-btn {
  background: linear-gradient(135deg, #f7971e, #ffd200);
}
.action-btn.collab-btn text { color: #fff; }
.collab-btn-icon { font-size: 30rpx; }
</style>
