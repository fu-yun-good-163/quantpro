<template>
  <view class="detail-page">
    <!-- 顶部导航 -->
    <view class="header">
      <view class="header-left" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">{{ title }}</text>
      <view class="header-right"></view>
    </view>

    <!-- 详情内容 -->
    <scroll-view scroll-y class="scroll-content">
      <view class="detail-card">
        <view class="detail-icon-wrap" :style="{background: iconBg}">
          <text class="detail-icon">{{ icon }}</text>
        </view>
        <text class="detail-title">{{ title }}</text>
        <text class="detail-time">{{ time }}</text>
        <view class="detail-divider"></view>
        <text class="detail-content">{{ content }}</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      id: '',
      type: '',
      title: '',
      icon: '',
      iconBg: '',
      time: '',
      content: ''
    }
  },
  onLoad(options) {
    this.id = options.id
    this.type = options.type
    
    // 根据ID加载详情数据
    this.loadDetail()
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    loadDetail() {
      // 模拟数据
      const notices = {
        'notice1': {
          title: '平台升级公告',
          icon: '📢',
          iconBg: 'rgba(240,180,41,0.15)',
          time: '2024-01-15 10:30',
          content: 'QuantPro v2.0 将于本周六凌晨2:00进行系统升级，预计维护2小时，请提前做好安排。\n\n升级内容：\n1. 全新UI界面\n2. 优化策略执行性能\n3. 新增多交易所支持\n4. 修复已知问题\n\n给您带来的不便，敬请谅解。'
        },
        'notice2': {
          title: 'API密钥即将到期提醒',
          icon: '🔑',
          iconBg: 'rgba(24,144,255,0.15)',
          time: '2024-01-15 09:15',
          content: '您在OKX绑定的API密钥将于3天后到期，请及时更新以免影响策略运行。\n\n更新步骤：\n1. 登录OKX官网\n2. 进入API管理页面\n3. 创建新的API密钥\n4. 在QuantPro中更新API配置'
        },
        'notice3': {
          title: '限时活动：邀请好友得USDT',
          icon: '🎁',
          iconBg: 'rgba(114,46,209,0.15)',
          time: '2024-01-14 18:00',
          content: '即日起至月底，每成功邀请1位好友注册并运行策略，双方各得10 USDT奖励。\n\n活动规则：\n1. 好友通过您的邀请码注册\n2. 好友完成实名认证\n3. 好友运行任意策略满7天\n4. 奖励自动发放到账户'
        }
      }
      
      const logs = {
        'log1': {
          title: 'BTC网格策略已成功挂单',
          icon: '✅',
          iconBg: 'rgba(82,196,26,0.15)',
          time: '2024-01-15 10:32:15',
          content: '策略执行成功，共挂单 × 12，当前运行正常。\n\n挂单详情：\n- 买入单：6笔\n- 卖出单：6笔\n- 价格区间：42000 - 48000 USDT\n- 网格数量：12格'
        },
        'log2': {
          title: 'ETH趋势策略信号触发',
          icon: 'ℹ️',
          iconBg: 'rgba(24,144,255,0.15)',
          time: '2024-01-15 10:28:03',
          content: '信号已触发，系统正在准备下单，请稍候。\n\n信号详情：\n- 信号类型：买入\n- 触发价格：2450 USDT\n- 建议仓位：20%'
        },
        'log3': {
          title: 'SOL策略资金不足已暂停',
          icon: '⚠️',
          iconBg: 'rgba(250,173,20,0.15)',
          time: '2024-01-15 10:15:44',
          content: '账户可用余额不足，SOL策略已自动暂停执行。\n\n当前状态：\n- 所需保证金：500 USDT\n- 账户余额：320 USDT\n- 差额：180 USDT\n\n请及时充值或调整策略参数。'
        }
      }
      
      const data = this.type === 'notice' ? notices[this.id] : logs[this.id]
      if (data) {
        this.title = data.title
        this.icon = data.icon
        this.iconBg = data.iconBg
        this.time = data.time
        this.content = data.content
      }
    }
  }
}
</script>

<style scoped>
.detail-page {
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
  font-size: 34rpx;
  color: #333;
  font-weight: 600;
}

.header-right {
  width: 60rpx;
}

/* 滚动内容 */
.scroll-content {
  height: calc(100vh - 100rpx);
  padding: 30rpx;
}

/* 详情卡片 */
.detail-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}

.detail-icon-wrap {
  width: 120rpx;
  height: 120rpx;
  border-radius: 30rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 30rpx;
}

.detail-icon {
  font-size: 60rpx;
}

.detail-title {
  font-size: 36rpx;
  color: #333;
  font-weight: 600;
  text-align: center;
  display: block;
  margin-bottom: 16rpx;
}

.detail-time {
  font-size: 26rpx;
  color: #999;
  text-align: center;
  display: block;
}

.detail-divider {
  height: 1rpx;
  background: #e8e8e8;
  margin: 30rpx 0;
}

.detail-content {
  font-size: 30rpx;
  color: #666;
  line-height: 1.8;
  display: block;
  white-space: pre-wrap;
}
</style>
