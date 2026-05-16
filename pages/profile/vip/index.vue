<template>
  <view class="partner-page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">合作中心</text>
      <view style="width:60rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-content">
      <!-- 顶部会员卡片 -->
      <view class="member-card" :class="'level-' + currentLevel">
        <view class="card-bg"></view>
        <view class="card-content">
          <view class="card-badge">
            <text class="card-icon">{{ currentLevel >= 2 ? '💎' : currentLevel === 1 ? '⭐' : trialActive ? '🎁' : '🔓' }}</text>
            <text class="card-text">{{ trialActive ? '免费试用中' : levelNames[currentLevel] }}</text>
          </view>
          <text class="card-expire" v-if="trialActive">剩余 {{ trialDaysLeft }} 天（免费试用）</text>
          <text class="card-expire" v-else-if="currentLevel >= 1">有效期至 {{ expireDate }}</text>
          <view class="card-progress" v-if="trialActive && trialDaysLeft > 0">
            <view class="progress-bar">
              <view class="progress-fill" :style="{width: trialProgress + '%'}"></view>
            </view>
            <text class="progress-text">剩余 {{ trialDaysLeft }} 天</text>
          </view>
          <view class="card-progress" v-else-if="currentLevel >= 1 && remainDays > 0">
            <view class="progress-bar">
              <view class="progress-fill" :style="{width: progressPercent + '%'}"></view>
            </view>
            <text class="progress-text">剩余 {{ remainDays }} 天</text>
          </view>
        </view>
      </view>

      <!-- 免费试用入口（未订阅且未使用试用时显示） -->
      <view class="trial-section" v-if="!trialActive && currentLevel === 0">
        <view class="trial-card" @click="activateTrial">
          <view class="trial-left">
            <text class="trial-icon">🎁</text>
            <view class="trial-info">
              <text class="trial-title">免费试用 7 天</text>
              <text class="trial-desc">可运行 1 个策略 · 0 资金 · 无需绑定支付方式</text>
            </view>
          </view>
          <view class="trial-btn">
            <text>立即激活</text>
          </view>
        </view>
      </view>

      <!-- 试用已用完提示 -->
      <view class="trial-expired-hint" v-if="trialUsed && !trialActive && currentLevel === 0">
        <text class="hint-icon">ℹ️</text>
        <text class="hint-text">免费试用已结束，订阅个人版可继续使用</text>
      </view>

      <!-- 版本切换 tab -->
      <view class="version-tabs">
        <view class="version-tab" :class="{active: activeTab === 'personal'}" @click="activeTab = 'personal'">
          <text>个人版</text>
        </view>
        <view class="version-tab" :class="{active: activeTab === 'institution'}" @click="activeTab = 'institution'">
          <text>机构版</text>
        </view>
      </view>

      <!-- ===== 个人版 ===== -->
      <view class="plans-section" v-if="activeTab === 'personal'">
        <view class="section-desc">适合个人投资者，按时长订阅，策略数量按需加购</view>

        <!-- 基础套餐卡 -->
        <view class="plan-card highlight" :class="{active: currentLevel === 1}">
          <view class="recommend-badge"><text>推荐</text></view>
          <view class="plan-header">
            <text class="plan-name">个人版</text>
            <view class="plan-tag" v-if="currentLevel === 1"><text>当前</text></view>
          </view>

          <!-- 核心价格 -->
          <view class="plan-price-row">
            <text class="plan-price">99</text>
            <text class="plan-unit">USDT</text>
            <text class="plan-period">/ 30天</text>
          </view>
          <text class="plan-base-hint">含 1 个策略运行名额 · 有效期 30 天</text>

          <view class="plan-divider"></view>

          <!-- 套餐权益 -->
          <view class="plan-features">
            <view class="plan-feature"><text class="check-icon highlight">✓</text><text>策略运行：1 个（基础）</text></view>
            <view class="plan-feature"><text class="check-icon highlight">✓</text><text>运行时长：30 天</text></view>
            <view class="plan-feature"><text class="check-icon highlight">✓</text><text>异常保护自动续跑</text></view>
            <view class="plan-feature"><text class="check-icon highlight">✓</text><text>绑定交易所 API</text></view>
            <view class="plan-feature"><text class="check-icon highlight">✓</text><text>在线客服支持</text></view>
          </view>

          <view class="plan-divider"></view>

          <!-- 加购策略数 -->
          <view class="addon-title-row">
            <text class="addon-title">📦 加购策略名额</text>
            <text class="addon-sub">每多 1 个运行名额 +10 USDT</text>
          </view>
          <view class="addon-row">
            <view class="addon-stepper">
              <view class="step-btn" @click="decreaseAddon">
                <text class="step-text">−</text>
              </view>
              <text class="step-val">{{ addonCount }}</text>
              <view class="step-btn plus" @click="increaseAddon">
                <text class="step-text">+</text>
              </view>
            </view>
            <view class="addon-price-wrap">
              <text class="addon-total-label">合计：</text>
              <text class="addon-total-price">{{ totalPrice }} USDT</text>
            </view>
          </view>
          <text class="addon-desc">共 {{ 1 + addonCount }} 个策略同时运行 · 有效期 30 天</text>

          <view class="plan-btn" :class="{disabled: currentLevel === 1 && addonCount === 0}" @click="onSubscribe('personal')">
            <text>{{ currentLevel === 1 && addonCount === 0 ? '当前套餐' : '立即订阅' }}</text>
          </view>
        </view>

        <!-- 续费/加购说明 -->
        <view class="tips-card">
          <text class="tips-title">📌 订阅说明</text>
          <view class="tip-item"><text class="tip-dot">·</text><text class="tip-line">到期前续费将在原有效期基础上顺延 30 天</text></view>
          <view class="tip-item"><text class="tip-dot">·</text><text class="tip-line">策略名额到期后自动暂停，续费后可恢复运行</text></view>
          <view class="tip-item"><text class="tip-dot">·</text><text class="tip-line">加购的策略名额与订阅周期同步到期</text></view>
          <view class="tip-item"><text class="tip-dot">·</text><text class="tip-line">如需更长时限或更多名额，可联系客服定制</text></view>
        </view>
      </view>

      <!-- ===== 机构版 ===== -->
      <view class="plans-section" v-if="activeTab === 'institution'">
        <view class="section-desc">为专业交易团队和机构提供高并发策略托管与定制化合作</view>
        <view class="pro-card">
          <view class="pro-card-bg"></view>
          <view class="pro-card-content">
            <view class="pro-icon">🏢</view>
            <text class="pro-name">机构版</text>
            <text class="pro-subtitle">定制合同制 · 专属服务</text>

            <view class="pro-requirements">
              <view class="req-item">
                <text class="req-icon">📊</text>
                <view class="req-info">
                  <text class="req-title">适用对象</text>
                  <text class="req-desc">量化团队 / 基金 / 多账户托管</text>
                </view>
              </view>
              <view class="req-item">
                <text class="req-icon">⏱</text>
                <view class="req-info">
                  <text class="req-title">运行时长</text>
                  <text class="req-desc">月度 / 季度 / 年度合同，灵活选择</text>
                </view>
              </view>
              <view class="req-item">
                <text class="req-icon">💰</text>
                <view class="req-info">
                  <text class="req-title">策略名额</text>
                  <text class="req-desc">不限个数，按合同约定统一配置</text>
                </view>
              </view>
            </view>

            <!-- 最低资金档位 -->
            <view class="tier-section">
              <text class="tier-title">💰 合作档位（最低资金要求）</text>
              <view class="tier-cards">
                <view class="tier-card">
                  <text class="tier-icon">🥉</text>
                  <text class="tier-name">起步合作</text>
                  <text class="tier-amount">10,000 USDT 起</text>
                  <text class="tier-desc">适合小型量化团队</text>
                </view>
                <view class="tier-card">
                  <text class="tier-icon">🥈</text>
                  <text class="tier-name">标准合作</text>
                  <text class="tier-amount">50,000 USDT 起</text>
                  <text class="tier-desc">适合中型基金／机构</text>
                </view>
                <view class="tier-card">
                  <text class="tier-icon">🥇</text>
                  <text class="tier-name">高级合作</text>
                  <text class="tier-amount">100,000 USDT 起</text>
                  <text class="tier-desc">适合大型机构／多账户</text>
                </view>
              </view>
            </view>

            <view class="pro-benefits">
              <text class="pro-benefits-title">专属权益</text>
              <view class="benefits-grid">
                <view class="benefit-chip"><text>策略数量不限</text></view>
                <view class="benefit-chip"><text>多账户并行托管</text></view>
                <view class="benefit-chip"><text>定制时长方案</text></view>
                <view class="benefit-chip"><text>1对1 专属顾问</text></view>
                <view class="benefit-chip"><text>优先功能体验</text></view>
                <view class="benefit-chip"><text>私有化部署可选</text></view>
                <view class="benefit-chip"><text>手续费优惠</text></view>
                <view class="benefit-chip"><text>定制模型支持</text></view>
              </view>
            </view>

            <view class="pro-apply-btn" @click="goApply">
              <text>申请合作</text>
            </view>
            <text class="pro-apply-hint">提交申请后，专属顾问将在 24 小时内联系您</text>
          </view>
        </view>
      </view>

      <!-- 订阅记录 -->
      <view class="history-section">
        <view class="section-title-bar">
          <text class="section-title">订阅记录</text>
        </view>
        <view class="history-list" v-if="history.length > 0">
          <view
            class="history-item"
            v-for="(item, idx) in history"
            :key="idx"
            @click="goHistoryDetail(item)"
            hover-class="history-item-hover"
          >
            <view class="history-left">
              <text class="history-plan">{{ item.plan }}</text>
              <text class="history-date">{{ item.date }}</text>
            </view>
            <view class="history-right">
              <text class="history-price">{{ item.price }} USDT</text>
              <view class="history-status" :class="item.status === 'active' ? 'active' : 'expired'">
                <text>{{ item.status === 'active' ? '生效中' : '已过期' }}</text>
              </view>
            </view>
            <text class="history-arrow">›</text>
          </view>
        </view>
        <view class="history-empty" v-else>
          <text>暂无订阅记录</text>
        </view>
      </view>

      <view style="height: 40rpx;"></view>
    </scroll-view>

    <!-- 订阅确认弹窗 -->
    <view class="modal-mask" v-if="showSubscribeModal" @click="showSubscribeModal = false">
      <view class="modal-dialog" @click.stop>
        <text class="dialog-title">确认订阅个人版？</text>
        <view class="dialog-summary">
          <view class="summary-row">
            <text class="sum-label">基础套餐</text>
            <text class="sum-val">99 USDT · 30 天</text>
          </view>
          <view class="summary-row" v-if="addonCount > 0">
            <text class="sum-label">加购策略名额 × {{ addonCount }}</text>
            <text class="sum-val">+{{ addonCount * 10 }} USDT</text>
          </view>
          <view class="summary-divider"></view>
          <view class="summary-row total">
            <text class="sum-label">合计</text>
            <text class="sum-val total">{{ totalPrice }} USDT</text>
          </view>
          <text class="sum-note">共 {{ 1 + addonCount }} 个策略同时运行，有效期 30 天</text>
        </view>
        <view class="dialog-btns">
          <view class="dialog-btn cancel" @click="showSubscribeModal = false"><text>取消</text></view>
          <view class="dialog-btn confirm" @click="doSubscribe"><text>确认支付</text></view>
        </view>
      </view>
    </view>
  </view>
</template>
<script>

export default {
  data() {
    return {
      statusBarHeight: 44,
      activeTab: 'personal',
      currentLevel: 0,
      expireDate: '',
      remainDays: 0,
      levelNames: ['未订阅', '个人版', '机构版'],
      trialActive: false,
      trialDaysLeft: 0,
      trialUsed: false,
      _trialTimer: null,
      addonCount: 0,
      history: [
        { plan: '个人版（2个策略）', date: '2026-11-01', price: '109', status: 'active', period: '2026-11-01 ~ 2026-12-01', autoRenew: true },
        { plan: '个人版（1个策略）', date: '2026-10-01', price: '99', status: 'expired', period: '2026-10-01 ~ 2026-11-01', autoRenew: false }
      ],
      showSubscribeModal: false
    }
  },
  computed: {
    progressPercent() {
      if (this.remainDays <= 0) return 0;
      return Math.round((this.remainDays / 30) * 100);
    },
    trialProgress() {
      if (this.trialDaysLeft <= 0) return 0;
      return Math.round((this.trialDaysLeft / 7) * 100);
    },
    totalPrice() {
      return 99 + this.addonCount * 10;
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync();
    this.statusBarHeight = info.statusBarHeight;
    const trialStart = uni.getStorageSync('trial_start_ts');
    const trialUsed = uni.getStorageSync('trial_used');
    if (trialUsed) {
      this.trialUsed = true;
    }
    if (trialStart) {
      const elapsed = Date.now() - Number(trialStart);
      const msPerDay = 24 * 60 * 60 * 1000;
      const daysLeft = 7 - Math.floor(elapsed / msPerDay);
      if (daysLeft > 0) {
        this.trialActive = true;
        this.trialDaysLeft = daysLeft;
        this.startTrialTimer();
      } else {
        this.trialActive = false;
        this.trialUsed = true;
        uni.setStorageSync('trial_used', true);
        uni.removeStorageSync('trial_start_ts');
      }
    }
  },
  onUnload() {
    if (this._trialTimer) {
      clearInterval(this._trialTimer);
      this._trialTimer = null;
    }
  },
  methods: {
    goBack() {
      const pages = getCurrentPages();
      if (pages.length > 1) {
        uni.navigateBack();
      } else {
        uni.switchTab({ url: '/pages/profile/profile' });
      }
    },
    activateTrial() {
      if (this.trialUsed) {
        uni.showToast({ title: '每位用户仅限试用一次', icon: 'none' });
        return;
      }
      this.trialActive = true;
      this.trialDaysLeft = 7;
      this.trialUsed = true;
      uni.setStorageSync('trial_start_ts', Date.now().toString());
      uni.setStorageSync('trial_used', true);
      this.startTrialTimer();
      uni.showToast({ title: '免费试用已激活，有效期 7 天', icon: 'success' });
    },
    startTrialTimer() {
      if (this._trialTimer) clearInterval(this._trialTimer);
      this._trialTimer = setInterval(() => {
        const start = uni.getStorageSync('trial_start_ts');
        if (!start) {
          clearInterval(this._trialTimer);
          this._trialTimer = null;
          return;
        }
        const elapsed = Date.now() - Number(start);
        const msPerDay = 24 * 60 * 60 * 1000;
        const daysLeft = 7 - Math.floor(elapsed / msPerDay);
        if (daysLeft <= 0) {
          this.trialActive = false;
          this.trialDaysLeft = 0;
          clearInterval(this._trialTimer);
          this._trialTimer = null;
          uni.removeStorageSync('trial_start_ts');
          uni.showToast({ title: '免费试用已结束', icon: 'none' });
        } else {
          this.trialDaysLeft = daysLeft;
        }
      }, 60000);
    },
    increaseAddon() {
      if (this.addonCount >= 19) {
        uni.showToast({ title: '最多可加购 19 个名额，如需更多请联系客服', icon: 'none' });
        return;
      }
      this.addonCount++;
    },
    decreaseAddon() {
      if (this.addonCount > 0) this.addonCount--;
    },
    onSubscribe(type) {
      if (type === 'personal' && this.currentLevel >= 1 && this.addonCount === 0) {
        uni.showToast({ title: '您当前已是该套餐，如需加购策略名额请选择数量', icon: 'none' });
        return;
      }
      this.showSubscribeModal = true;
    },
    doSubscribe() {
      this.showSubscribeModal = false;
      uni.showToast({ title: '支付功能开发中', icon: 'none' });
    },
    goApply() {
      uni.navigateTo({ url: '/pages/profile/vip/apply-pro' });
    },
    goHistoryDetail(item) {
      const billDetailItem = {
        icon: '⭐',
        title: item.plan + ' 订阅',
        time: item.date,
        amount: item.price + ' USDT',
        type: 'consume',
        status: item.status === 'active' ? 'success' : 'expired',
        category: 'subscribe',
        orderId: 'ORD-' + item.date.replace(/-/g, '') + '-' + Math.floor(Math.random() * 1000).toString().padStart(3, '0'),
        period: item.period || '',
        autoRenew: item.autoRenew || false,
        planName: item.plan
      };
      uni.navigateTo({
        url: '/pages/profile/assets/bill-detail?data=' + encodeURIComponent(JSON.stringify(billDetailItem))
      });
    }
  }
}

</script>

<style scoped>
.partner-page { min-height: 100vh; background: #f5f7fa; }
.status-bar { background: #f5f7fa; }
.header { background: #fff; padding: 20rpx 30rpx; display: flex; align-items: center; justify-content: space-between; border-bottom: 1rpx solid #eee; }
.header-title { font-size: 38rpx; font-weight: 700; color: #1a1a2e; flex: 1; text-align: center; }
.back-btn { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.back-icon { font-size: 48rpx; color: #333; font-weight: 300; }

.scroll-content { height: calc(100vh - 100rpx); }

/* 顶部会员卡 */
.member-card {
  margin: 20rpx 30rpx;
  position: relative; overflow: hidden; border-radius: 24rpx;
}
.card-bg {
  position: absolute; top: 0; left: 0; right: 0; bottom: 0;
  background: linear-gradient(135deg, #667eea, #764ba2);
}
.member-card.level-0 .card-bg { background: linear-gradient(135deg, #8c8c8c, #595959); }
.member-card.level-1 .card-bg { background: linear-gradient(135deg, #1890ff, #096dd9); }
.member-card.level-2 .card-bg { background: linear-gradient(135deg, #1e2a4a, #0d1b3e); }
.card-content {
  position: relative; z-index: 1;
  padding: 36rpx 30rpx;
  display: flex; flex-direction: column; align-items: center; gap: 14rpx;
}
.card-badge {
  display: flex; align-items: center; gap: 10rpx;
  padding: 10rpx 28rpx; border-radius: 30rpx;
  background: rgba(255,255,255,0.15); border: 1rpx solid rgba(255,255,255,0.25);
}
.card-icon { font-size: 30rpx; }
.card-text { font-size: 28rpx; font-weight: 700; color: #fff; }
.card-expire { font-size: 24rpx; color: rgba(255,255,255,0.7); }
.card-progress { width: 100%; display: flex; align-items: center; gap: 16rpx; margin-top: 4rpx; }
.progress-bar { flex: 1; height: 8rpx; background: rgba(255,255,255,0.2); border-radius: 4rpx; overflow: hidden; }
.progress-fill { height: 100%; background: rgba(255,255,255,0.9); border-radius: 4rpx; transition: width 0.3s; }
.progress-text { font-size: 22rpx; color: rgba(255,255,255,0.6); white-space: nowrap; }

/* 版本切换 */
.version-tabs {
  display: flex; margin: 0 30rpx 20rpx;
  background: #fff; border-radius: 16rpx; padding: 6rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.version-tab {
  flex: 1; text-align: center; padding: 20rpx 0; border-radius: 12rpx;
  transition: all 0.3s;
}
.version-tab text { font-size: 28rpx; color: #999; font-weight: 600; }
.version-tab.active { background: linear-gradient(135deg, #1890ff, #096dd9); }
.version-tab.active text { color: #fff; }

/* 套餐区域 */
.plans-section { margin: 0 30rpx 30rpx; }
.section-desc { font-size: 24rpx; color: #999; margin-bottom: 20rpx; }
.section-title-bar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20rpx; }
.section-title { font-size: 28rpx; font-weight: 700; color: #1a1a2e; }

.plan-card {
  background: #fff; border-radius: 20rpx; padding: 30rpx;
  border: 2rpx solid #eee; position: relative;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
  margin-bottom: 20rpx;
}
.plan-card.highlight { border-color: rgba(24,144,255,0.4); }
.plan-card.active { border-color: #1890ff; }
.recommend-badge {
  position: absolute; top: 0; right: 30rpx;
  background: linear-gradient(135deg, #ff4d4f, #ff7875);
  color: #fff; font-size: 20rpx; font-weight: 700;
  padding: 8rpx 20rpx; border-radius: 0 0 12rpx 12rpx;
}
.plan-header { display: flex; align-items: center; gap: 12rpx; margin-bottom: 16rpx; }
.plan-name { font-size: 30rpx; font-weight: 700; color: #1a1a2e; }
.plan-tag { background: #e6f7ff; border-radius: 8rpx; padding: 4rpx 14rpx; }
.plan-tag text { font-size: 20rpx; color: #1890ff; font-weight: 600; }
.plan-price-row { display: flex; align-items: baseline; gap: 8rpx; margin-bottom: 8rpx; }
.plan-price { font-size: 52rpx; font-weight: 700; color: #1890ff; }
.plan-unit { font-size: 24rpx; color: #1890ff; font-weight: 600; }
.plan-period { font-size: 24rpx; color: #999; }
.plan-base-hint { font-size: 22rpx; color: #ff9c3a; margin-bottom: 4rpx; display: block; }
.plan-divider { height: 1rpx; background: #f0f0f0; margin: 20rpx 0; }
.plan-features { display: flex; flex-direction: column; gap: 14rpx; }
.plan-feature { display: flex; align-items: center; gap: 12rpx; }
.check-icon { font-size: 24rpx; color: #52c41a; width: 28rpx; text-align: center; }
.check-icon.highlight { color: #1890ff; }
.plan-feature text:last-child { font-size: 26rpx; color: #555; }

/* 加购区域 */
.addon-title-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16rpx; }
.addon-title { font-size: 28rpx; font-weight: 700; color: #333; }
.addon-sub { font-size: 22rpx; color: #ff9c3a; }
.addon-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12rpx; }
.addon-stepper { display: flex; align-items: center; gap: 20rpx; }
.step-btn {
  width: 60rpx; height: 60rpx; border-radius: 50%;
  background: #f0f0f0; display: flex; align-items: center; justify-content: center;
}
.step-btn.plus { background: #e6f7ff; }
.step-text { font-size: 32rpx; color: #333; font-weight: 700; line-height: 1; }
.step-val { font-size: 38rpx; font-weight: 700; color: #1890ff; min-width: 50rpx; text-align: center; }
.addon-price-wrap { display: flex; align-items: baseline; gap: 6rpx; }
.addon-total-label { font-size: 24rpx; color: #666; }
.addon-total-price { font-size: 38rpx; font-weight: 700; color: #1890ff; }
.addon-desc { font-size: 22rpx; color: #999; display: block; margin-bottom: 4rpx; }

.plan-btn {
  margin-top: 24rpx; padding: 22rpx 0; border-radius: 14rpx; text-align: center;
  background: linear-gradient(135deg, #1890ff, #096dd9);
}
.plan-btn text { font-size: 28rpx; color: #fff; font-weight: 700; }
.plan-btn.disabled { background: #e8e8e8; }
.plan-btn.disabled text { color: #bbb; font-weight: normal; }

/* 订阅说明 */
.tips-card {
  background: #fff; border-radius: 16rpx; padding: 26rpx 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.tips-title { font-size: 26rpx; font-weight: 700; color: #333; display: block; margin-bottom: 16rpx; }
.tip-item { display: flex; align-items: flex-start; gap: 10rpx; margin-bottom: 12rpx; }
.tip-dot { font-size: 28rpx; color: #1890ff; line-height: 1.4; flex-shrink: 0; }
.tip-line { font-size: 24rpx; color: #666; line-height: 1.6; flex: 1; }

/* 机构定制卡片 */
.pro-card {
  position: relative; overflow: hidden; border-radius: 24rpx;
  box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.1);
  background: #1a3a6e;
}
.pro-card-bg { display: none; }
.pro-card-content {
  position: relative; z-index: 1;
  padding: 40rpx 30rpx;
  display: flex; flex-direction: column; align-items: center; gap: 20rpx;
}
.pro-icon { font-size: 56rpx; }
.pro-name { font-size: 36rpx; font-weight: 700; color: #fff; }
.pro-subtitle { font-size: 24rpx; color: rgba(255,255,255,0.6); margin-bottom: 8rpx; }
.pro-requirements {
  width: 100%;
  background: rgba(255,255,255,0.08); border-radius: 16rpx;
  padding: 24rpx; display: flex; flex-direction: column; gap: 20rpx;
}
.req-item { display: flex; align-items: center; gap: 16rpx; }
.req-icon { font-size: 32rpx; }
.req-info { display: flex; flex-direction: column; gap: 4rpx; }
.req-title { font-size: 24rpx; color: rgba(255,255,255,0.6); }
.req-desc { font-size: 26rpx; color: #fff; font-weight: 600; }
.tier-section {
  width: 100%;
  margin-top: 8rpx;
  margin-bottom: 8rpx;
}
.tier-title {
  font-size: 26rpx;
  color: rgba(255,255,255,0.6);
  display: block;
  margin-bottom: 16rpx;
}
.tier-cards {
  display: flex;
  gap: 16rpx;
}
.tier-card {
  flex: 1;
  background: rgba(255,255,255,0.08);
  border-radius: 16rpx;
  padding: 24rpx 16rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  border: 1rpx solid rgba(255,255,255,0.12);
}
.tier-icon {
  font-size: 36rpx;
}
.tier-name {
  font-size: 26rpx;
  color: #fff;
  font-weight: 700;
}
.tier-amount {
  font-size: 24rpx;
  color: #ffc53d;
  font-weight: 700;
}
.tier-desc {
  font-size: 20rpx;
  color: rgba(255,255,255,0.5);
  text-align: center;
}
.pro-benefits { width: 100%; margin-top: 8rpx; }
.pro-benefits-title { font-size: 26rpx; color: rgba(255,255,255,0.6); display: block; margin-bottom: 16rpx; }
.benefits-grid { display: flex; flex-wrap: wrap; gap: 12rpx; }
.benefit-chip {
  padding: 12rpx 22rpx; border-radius: 30rpx;
  background: rgba(255,255,255,0.1); border: 1rpx solid rgba(255,255,255,0.15);
}
.benefit-chip text { font-size: 24rpx; color: rgba(255,255,255,0.85); }
.pro-apply-btn {
  margin-top: 12rpx; width: 100%; padding: 26rpx 0; border-radius: 14rpx; text-align: center;
  background: linear-gradient(135deg, #f0b429, #ff9a00);
}
.pro-apply-btn text { font-size: 30rpx; color: #fff; font-weight: 700; }
.pro-apply-hint { font-size: 22rpx; color: rgba(255,255,255,0.4); }

/* 记录区 */
.history-section { margin: 0 30rpx 30rpx; }
.history-list { background: #fff; border-radius: 16rpx; overflow: hidden; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.history-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 24rpx 30rpx; border-bottom: 1rpx solid #f0f0f0;
}
.history-item:last-child { border-bottom: none; }
.history-item-hover { background: #f5f9ff !important; }
.history-arrow { font-size: 36rpx; color: #ccc; flex-shrink: 0; }
.history-left { display: flex; flex-direction: column; gap: 6rpx; }
.history-plan { font-size: 26rpx; color: #333; font-weight: 600; }
.history-date { font-size: 22rpx; color: #999; }
.history-right { display: flex; flex-direction: column; align-items: flex-end; gap: 6rpx; }
.history-price { font-size: 26rpx; color: #1890ff; font-weight: 600; }
.history-status { padding: 4rpx 12rpx; border-radius: 8rpx; font-size: 20rpx; }
.history-status.active { background: rgba(82,196,26,0.12); color: #389e0d; }
.history-status.expired { background: #f5f5f5; color: #aaa; }
.history-empty { background: #fff; border-radius: 16rpx; padding: 60rpx 0; text-align: center; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.history-empty text { font-size: 26rpx; color: #ccc; }

/* 弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5); z-index: 999;
  display: flex; align-items: center; justify-content: center;
}
.modal-dialog {
  width: 580rpx; background: #fff; border-radius: 24rpx;
  padding: 50rpx 40rpx 40rpx;
  box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.12);
}
.dialog-title { display: block; font-size: 32rpx; font-weight: 700; color: #333; text-align: center; margin-bottom: 24rpx; }
.dialog-summary {
  background: #f5f7fa; border-radius: 16rpx; padding: 24rpx; margin-bottom: 28rpx;
}
.summary-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14rpx; }
.summary-row:last-of-type { margin-bottom: 0; }
.summary-row.total { margin-top: 4rpx; }
.sum-label { font-size: 26rpx; color: #666; }
.sum-val { font-size: 26rpx; color: #333; font-weight: 600; }
.sum-val.total { font-size: 32rpx; color: #1890ff; font-weight: 700; }
.summary-divider { height: 1rpx; background: #e8e8e8; margin: 14rpx 0; }
.sum-note { display: block; font-size: 22rpx; color: #999; margin-top: 12rpx; }
/* 免费试用 */
.trial-section { margin: 20rpx 30rpx 0; }
.trial-card {
  display: flex; align-items: center; justify-content: space-between;
  background: linear-gradient(135deg, #1890ff, #096dd9);
  border-radius: 20rpx; padding: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(24,144,255,0.25);
}
.trial-left { display: flex; align-items: center; gap: 20rpx; flex: 1; }
.trial-icon { font-size: 48rpx; flex-shrink: 0; }
.trial-info { display: flex; flex-direction: column; gap: 6rpx; }
.trial-title { font-size: 30rpx; font-weight: 700; color: #fff; }
.trial-desc { font-size: 22rpx; color: rgba(255,255,255,0.75); }
.trial-btn {
  padding: 16rpx 36rpx; background: #fff; border-radius: 30rpx; flex-shrink: 0;
}
.trial-btn text { font-size: 26rpx; color: #1890ff; font-weight: 700; }

/* 试用已结束提示 */
.trial-expired-hint {
  margin: 20rpx 30rpx 0; display: flex; align-items: center; gap: 10rpx;
  background: #fffbe6; border-radius: 12rpx; padding: 20rpx 24rpx;
}
.trial-expired-hint .hint-icon { font-size: 24rpx; }
.trial-expired-hint .hint-text { font-size: 24rpx; color: #ad6800; line-height: 1.5; }

/* 弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5); z-index: 999;
  display: flex; align-items: center; justify-content: center;
}
.modal-dialog {
  width: 580rpx; background: #fff; border-radius: 24rpx;
  padding: 50rpx 40rpx 40rpx;
  display: flex; flex-direction: column; align-items: center; gap: 20rpx;
  box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.12);
}
.dialog-title { display: block; font-size: 32rpx; font-weight: 700; color: #333; text-align: center; margin-bottom: 24rpx; }
.dialog-summary {
  background: #f5f7fa; border-radius: 16rpx; padding: 24rpx; margin-bottom: 28rpx;
  width: 100%; box-sizing: border-box;
}
.summary-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14rpx; }
.summary-row:last-of-type { margin-bottom: 0; }
.summary-row.total { margin-top: 4rpx; }
.sum-label { font-size: 26rpx; color: #666; }
.sum-val { font-size: 26rpx; color: #333; font-weight: 600; }
.sum-val.total { font-size: 32rpx; color: #1890ff; font-weight: 700; }
.summary-divider { height: 1rpx; background: #e8e8e8; margin: 14rpx 0; }
.sum-note { display: block; font-size: 22rpx; color: #999; margin-top: 12rpx; }
.dialog-btns { display: flex; gap: 20rpx; width: 100%; margin-top: 12rpx; }
.dialog-btn { flex: 1; padding: 24rpx 0; border-radius: 14rpx; text-align: center; font-size: 28rpx; font-weight: 600; }
.dialog-btn text { display: block; }
.dialog-btn.cancel { background: #f5f5f5; color: #666; }
.dialog-btn.confirm { background: linear-gradient(135deg, #1890ff, #096dd9); color: #fff; }
</style>