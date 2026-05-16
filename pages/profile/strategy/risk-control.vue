<template>
  <view class="page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">异常保护</text>
      <view class="save-btn" @click="saveSettings">
        <text class="save-text">保存</text>
      </view>
    </view>

    <scroll-view scroll-y class="scroll-wrap">

      <!-- 顶部提示横条 -->
      <view class="risk-tip">
        <text class="tip-icon">🛡️</text>
        <text class="tip-text">异常保护将在服务器、API 或行情出现意外中断时自动触发，保障策略安全运行。</text>
      </view>

      <!-- 服务可用性说明卡片 -->
      <view class="notice-card">
        <view class="notice-head">
          <text class="notice-icon">📡</text>
          <text class="notice-title">服务可用性说明</text>
        </view>
        <view class="notice-body">
          <view class="notice-item">
            <text class="notice-dot warn">●</text>
            <text class="notice-line">平台依赖交易所 API 实时联通，若 API 出现延迟或断联，策略将<text class="em">暂停下单</text>，但已持仓订单<text class="em">不会强制平仓</text></text>
          </view>
          <view class="notice-item">
            <text class="notice-dot warn">●</text>
            <text class="notice-line">服务器维护或意外宕机时，策略执行将中断。恢复后系统自动重连并继续运行，<text class="em">无需手动重启</text></text>
          </view>
          <view class="notice-item">
            <text class="notice-dot warn">●</text>
            <text class="notice-line">断联期间不产生新信号，<text class="em">不会乱单</text>；重连后按最新行情重新评估</text>
          </view>
          <view class="notice-item">
            <text class="notice-dot info">●</text>
            <text class="notice-line">如需获取断联通知，请确保已开启「消息推送」权限</text>
          </view>
        </view>
      </view>

      <!-- 异常保护开关列表 -->
      <view class="section-card">
        <view class="section-head">
          <text class="sec-title">异常保护项</text>
          <text class="sec-desc">以下保护项检测到异常时自动触发，建议全部开启</text>
        </view>
        <view class="protect-list">
          <view
            class="protect-item"
            v-for="item in protectOptions"
            :key="item.key"
            @click="item.on = !item.on"
          >
            <view class="protect-left">
              <view class="protect-icon-wrap" :class="item.on ? 'active' : 'off'">
                <text class="protect-icon">{{ item.icon }}</text>
              </view>
              <view class="protect-info">
                <text class="protect-name">{{ item.name }}</text>
                <text class="protect-desc">{{ item.desc }}</text>
              </view>
            </view>
            <view class="switch" :class="{ on: item.on }">
              <view class="switch-ball"></view>
            </view>
          </view>
        </view>
      </view>

      <!-- 异常处理说明 -->
      <view class="section-card">
        <view class="section-head">
          <text class="sec-title">异常触发后的处理流程</text>
          <text class="sec-desc">平台在检测到异常后的标准响应步骤</text>
        </view>
        <view class="flow-list">
          <view class="flow-step" v-for="(step, idx) in flowSteps" :key="idx">
            <view class="flow-num-wrap">
              <text class="flow-num">{{ idx + 1 }}</text>
              <view class="flow-line" v-if="idx < flowSteps.length - 1"></view>
            </view>
            <view class="flow-content">
              <text class="flow-title">{{ step.title }}</text>
              <text class="flow-desc">{{ step.desc }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 断联状态提示 -->
      <view class="section-card">
        <view class="section-head">
          <text class="sec-title">常见断联原因与建议</text>
        </view>
        <view class="faq-list">
          <view class="faq-item" v-for="(faq, idx) in faqItems" :key="idx">
            <view class="faq-q-row">
              <text class="faq-q-icon">Q</text>
              <text class="faq-q">{{ faq.q }}</text>
            </view>
            <view class="faq-a-row">
              <text class="faq-a-icon">A</text>
              <text class="faq-a">{{ faq.a }}</text>
            </view>
          </view>
        </view>
      </view>

      <view style="height: 40rpx;"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  name: 'RiskControl',
  data() {
    return {
      statusBarHeight: 44,
      protectOptions: [
        {
          key: 'api_disconnect',
          icon: '🔌',
          name: 'API 断联保护',
          desc: '交易所 API 连接中断超 30 秒，自动暂停策略下单，保留现有持仓',
          on: true
        },
        {
          key: 'server_down',
          icon: '🖥',
          name: '服务器异常保护',
          desc: '检测到服务端响应超时或重启时，策略执行挂起，恢复后自动续跑',
          on: true
        },
        {
          key: 'flash',
          icon: '⚡',
          name: '行情闪崩保护',
          desc: '价格 1 分钟内下跌超 5%，自动暂停当前策略开仓，防止追跌',
          on: true
        },
        {
          key: 'exchange_error',
          icon: '🏦',
          name: '交易所返回异常',
          desc: 'API 返回频繁错误或限流时，暂停策略并推送告警通知',
          on: true
        },
        {
          key: 'balance_warn',
          icon: '💰',
          name: '余额不足告警',
          desc: '账户可用余额低于最小下单金额时发出警告，策略继续但跳过该信号',
          on: true
        },
        {
          key: 'reconnect_notify',
          icon: '🔔',
          name: '断联恢复推送',
          desc: '服务或 API 恢复连接后，发送消息通知用户策略已自动续跑',
          on: true
        }
      ],
      flowSteps: [
        {
          title: '检测到异常信号',
          desc: '系统持续心跳检测 API 连通性、服务器响应及行情数据流，异常时立即捕获'
        },
        {
          title: '暂停新建仓位',
          desc: '立即停止产生新的开仓/加仓信号，已提交的委托不会被撤销'
        },
        {
          title: '保留现有持仓',
          desc: '断联期间不强制平仓，以防止在流动性差时产生滑点损失'
        },
        {
          title: '推送告警通知',
          desc: '通过站内消息通知用户，告知异常类型和当前持仓状态'
        },
        {
          title: '自动重连与恢复',
          desc: '服务恢复后系统自动重连，策略按最新行情继续运行，并推送恢复通知'
        }
      ],
      faqItems: [
        {
          q: '交易所 API 密钥失效怎么办？',
          a: '请前往「API 管理」重新绑定或更新密钥。密钥失效期间策略将自动暂停，重绑后恢复。'
        },
        {
          q: '平台服务器维护时持仓有风险吗？',
          a: '维护期间已有持仓由交易所持有，不受平台影响。新信号暂停执行，维护完成后自动续跑。'
        },
        {
          q: '行情数据延迟会导致错单吗？',
          a: '系统检测到行情超过 60 秒未更新时会暂停策略，避免基于过期数据下单，不会产生错单。'
        },
        {
          q: '我该如何确认策略已恢复运行？',
          a: '可查看「我的策略」中的运行状态，或等待站内消息推送的「恢复通知」确认。'
        }
      ]
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
  },
  methods: {
    goBack() { uni.navigateBack() },
    saveSettings() {
      uni.showLoading({ title: '保存中...' })
      setTimeout(() => {
        uni.hideLoading()
        uni.showToast({ title: '保护设置已保存', icon: 'success' })
        setTimeout(() => uni.navigateBack(), 800)
      }, 800)
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; color: #333; }
.status-bar { background: #f5f7fa; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20rpx 30rpx; background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
}
.back-btn { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.back-icon { font-size: 52rpx; color: #1890ff; line-height: 1; }
.header-title { font-size: 34rpx; font-weight: 700; color: #333; }
.save-btn { padding: 12rpx 28rpx; background: #1890ff; border-radius: 30rpx; }
.save-text { font-size: 26rpx; font-weight: 700; color: #fff; }
.scroll-wrap { height: calc(100vh - 120rpx); }

/* 顶部提示 */
.risk-tip {
  display: flex; align-items: flex-start; gap: 16rpx;
  margin: 16rpx 30rpx 20rpx;
  background: rgba(24,144,255,0.07);
  border: 1rpx solid rgba(24,144,255,0.2);
  border-radius: 16rpx; padding: 20rpx 24rpx;
}
.tip-icon { font-size: 30rpx; flex-shrink: 0; }
.tip-text { font-size: 24rpx; color: #1890ff; line-height: 1.7; }

/* 服务说明卡 */
.notice-card {
  margin: 0 30rpx 24rpx;
  background: #fffbe6;
  border: 1rpx solid #ffe58f;
  border-radius: 20rpx;
  overflow: hidden;
}
.notice-head {
  display: flex; align-items: center; gap: 12rpx;
  padding: 22rpx 30rpx;
  border-bottom: 1rpx solid #ffe58f;
}
.notice-icon { font-size: 30rpx; }
.notice-title { font-size: 28rpx; font-weight: 700; color: #d48806; }
.notice-body { padding: 16rpx 30rpx 24rpx; display: flex; flex-direction: column; gap: 14rpx; }
.notice-item { display: flex; align-items: flex-start; gap: 12rpx; }
.notice-dot { font-size: 18rpx; line-height: 1.8; flex-shrink: 0; }
.notice-dot.warn { color: #faad14; }
.notice-dot.info { color: #1890ff; }
.notice-line { font-size: 24rpx; color: #7c5a00; line-height: 1.7; flex: 1; }
.notice-line .em { color: #d48806; font-weight: 700; }

/* 卡片 */
.section-card {
  margin: 0 30rpx 24rpx;
  background: #ffffff;
  border: 1rpx solid #e8e8e8;
  border-radius: 24rpx;
  overflow: hidden;
}
.section-head {
  padding: 28rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.sec-title { font-size: 30rpx; font-weight: 700; color: #333; display: block; }
.sec-desc { font-size: 22rpx; color: #666; display: block; margin-top: 6rpx; }

/* 保护项列表 */
.protect-list { }
.protect-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 24rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.protect-item:last-child { border-bottom: none; }
.protect-left { display: flex; align-items: center; gap: 20rpx; flex: 1; }
.protect-icon-wrap {
  width: 72rpx; height: 72rpx; border-radius: 18rpx; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
}
.protect-icon-wrap.active { background: rgba(24,144,255,0.1); }
.protect-icon-wrap.off { background: #f5f5f5; }
.protect-icon { font-size: 34rpx; }
.protect-info { flex: 1; }
.protect-name { font-size: 28rpx; color: #333; font-weight: 600; display: block; }
.protect-desc { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; line-height: 1.5; }

/* 开关 */
.switch {
  width: 90rpx; height: 50rpx;
  background: #e8e8e8;
  border-radius: 25rpx;
  position: relative;
  transition: background 0.3s;
  flex-shrink: 0;
}
.switch.on { background: #1890ff; }
.switch-ball {
  position: absolute; top: 5rpx; left: 5rpx;
  width: 40rpx; height: 40rpx;
  background: #fff;
  border-radius: 50%;
  transition: left 0.3s;
}
.switch.on .switch-ball { left: 45rpx; }

/* 处理流程 */
.flow-list { padding: 20rpx 30rpx 30rpx; }
.flow-step { display: flex; align-items: flex-start; gap: 20rpx; margin-bottom: 0; }
.flow-num-wrap { display: flex; flex-direction: column; align-items: center; flex-shrink: 0; }
.flow-num {
  width: 48rpx; height: 48rpx; border-radius: 50%;
  background: linear-gradient(135deg, #1890ff, #096dd9);
  color: #fff; font-size: 24rpx; font-weight: 700;
  display: flex; align-items: center; justify-content: center;
}
.flow-line { width: 2rpx; flex: 1; min-height: 36rpx; background: #e8e8e8; margin: 6rpx 0; }
.flow-content { flex: 1; padding-bottom: 30rpx; }
.flow-step:last-child .flow-content { padding-bottom: 0; }
.flow-title { font-size: 28rpx; font-weight: 700; color: #333; display: block; margin-bottom: 6rpx; padding-top: 8rpx; }
.flow-desc { font-size: 24rpx; color: #666; line-height: 1.6; display: block; }

/* FAQ */
.faq-list { padding: 10rpx 30rpx 30rpx; }
.faq-item { margin-bottom: 28rpx; }
.faq-item:last-child { margin-bottom: 0; }
.faq-q-row { display: flex; align-items: flex-start; gap: 12rpx; margin-bottom: 10rpx; }
.faq-q-icon {
  width: 36rpx; height: 36rpx; border-radius: 8rpx;
  background: #ff9c3a; color: #fff; font-size: 20rpx; font-weight: 700;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.faq-q { font-size: 26rpx; font-weight: 600; color: #333; flex: 1; line-height: 1.5; }
.faq-a-row { display: flex; align-items: flex-start; gap: 12rpx; }
.faq-a-icon {
  width: 36rpx; height: 36rpx; border-radius: 8rpx;
  background: #52c41a; color: #fff; font-size: 20rpx; font-weight: 700;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.faq-a { font-size: 24rpx; color: #666; flex: 1; line-height: 1.6; }
</style>
