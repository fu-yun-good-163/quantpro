<template>
  <view class="apply-page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">申请成为交易员</text>
      <view style="width:60rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-content" :style="{height: scrollH + 'px'}" :scroll-top="scrollTop">

      <!-- 顶部 Banner -->
      <view class="banner-card">
        <view class="banner-icon">🏆</view>
        <text class="banner-title">有好策略？欢迎入驻</text>
        <text class="banner-desc">发布您的量化交易策略，让更多人跟随交易，共享收益</text>
        <view class="banner-tags">
          <view class="tag"><text>📈 策略发布</text></view>
          <view class="tag"><text>💰 收益共享</text></view>
          <view class="tag"><text>🌟 专业认证</text></view>
        </view>
      </view>

      <!-- 交易员权益 -->
      <view class="benefits-section">
        <text class="sec-title">✨ 交易员权益</text>
        <view class="benefit-list">
          <view class="benefit-item">
            <text class="benefit-icon">🎖</text>
            <view class="benefit-info">
              <text class="benefit-name">专属认证标识</text>
              <text class="benefit-desc">获得平台"认证交易员"标识，提升可信度</text>
            </view>
          </view>
          <view class="benefit-item">
            <text class="benefit-icon">💸</text>
            <view class="benefit-info">
              <text class="benefit-name">跟单收益分成</text>
              <text class="benefit-desc">跟单用户产生收益后按比例分成</text>
            </view>
          </view>
          <view class="benefit-item">
            <text class="benefit-icon">📊</text>
            <view class="benefit-info">
              <text class="benefit-name">策略数据展示</text>
              <text class="benefit-desc">收益曲线、回撤、胜率等数据公开展示</text>
            </view>
          </view>
          <view class="benefit-item">
            <text class="benefit-icon">🛡</text>
            <view class="benefit-info">
              <text class="benefit-name">优先技术支持</text>
              <text class="benefit-desc">专属客服通道，优先处理策略运行问题</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 申请表单 -->
      <view class="form-section">
        <text class="form-title">填写申请信息</text>

        <!-- 联系人姓名 / 昵称 -->
        <view class="form-group">
          <text class="form-label">姓名 / 昵称 <text class="required">*</text></text>
          <input class="form-input" type="text" v-model="form.name" placeholder="请输入您的姓名或昵称" placeholder-class="ph-color" adjust-position cursor-spacing="60"></input>
        </view>

        <!-- 联系方式 -->
        <view class="form-group">
          <text class="form-label">联系方式 <text class="required">*</text></text>
          <input class="form-input" type="text" v-model="form.contact" placeholder="微信号 / 手机号 / Telegram" placeholder-class="ph-color" adjust-position cursor-spacing="60"></input>
        </view>

        <!-- 策略类型 -->
        <view class="form-group">
          <text class="form-label">策略类型 <text class="required">*</text></text>
          <view class="strategy-options">
            <view class="strategy-chip"
              v-for="item in strategyTypes" :key="item.value"
              :class="{active: selectedTypes.includes(item.value)}"
              @click="toggleType(item.value)">
              <text>{{ item.label }}</text>
            </view>
          </view>
        </view>

        <!-- 主要交易所 -->
        <view class="form-group">
          <text class="form-label">主要交易所</text>
          <view class="exchange-options">
            <view class="exchange-chip"
              v-for="item in exchangeOptions" :key="item"
              :class="{active: selectedExchanges.includes(item)}"
              @click="toggleExchange(item)">
              <text>{{ item }}</text>
            </view>
          </view>
        </view>

        <!-- 历史收益情况 -->
        <view class="form-group">
          <text class="form-label">历史收益情况</text>
          <view class="return-options">
            <view class="return-chip"
              v-for="item in returnOptions" :key="item.value"
              :class="{active: form.returnRange === item.value}"
              @click="form.returnRange = item.value">
              <text>{{ item.label }}</text>
            </view>
          </view>
        </view>

        <!-- 策略说明 -->
        <view class="form-group">
          <text class="form-label">策略简介 <text class="required">*</text></text>
          <textarea class="form-textarea"
            v-model="form.remark"
            placeholder="请简要介绍您的策略逻辑、交易标的、风控方式等，便于我们快速了解"
            maxlength="500"
            placeholder-class="ph-color"
            adjust-position cursor-spacing="60">
          </textarea>
          <text class="char-count">{{ form.remark.length }}/500</text>
        </view>
      </view>

      <!-- 提交按钮 -->
      <view class="submit-area">
        <view class="submit-btn" :class="{disabled: !canSubmit}" @click="onSubmit">
          <text>提交申请</text>
        </view>
        <text class="submit-hint">提交后我们将在 24 小时内与您联系，请保持联系方式畅通</text>
      </view>

      <!-- 底部提示 -->
      <view class="bottom-notice">
        <text class="notice-icon">ℹ️</text>
        <text class="notice-text">您的信息将被严格保密，仅用于合作沟通</text>
      </view>

      <view style="height: 60rpx;"></view>
    </scroll-view>

    <!-- 提交成功弹窗 -->
    <view class="modal-mask" v-if="showSuccessModal" @click="showSuccessModal = false">
      <view class="success-dialog" @click.stop>
        <view class="success-icon-wrap">
          <text class="success-icon">✓</text>
        </view>
        <text class="success-title">申请已提交 🎉</text>
        <text class="success-desc">我们会在 24 小时内通过您填写的联系方式与您联系，期待与您合作！</text>
        <view class="success-btn" @click="goBack">
          <text>返回首页</text>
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
      scrollH: 0,
      scrollTop: 0,
      form: {
        name: '',
        contact: '',
        returnRange: '',
        remark: ''
      },
      selectedTypes: [],
      selectedExchanges: [],
      strategyTypes: [
        { label: '网格交易', value: 'grid' },
        { label: '趋势跟踪', value: 'trend' },
        { label: '套利策略', value: 'arbitrage' },
        { label: '马丁策略', value: 'martin' },
        { label: '均值回归', value: 'mean_reversion' },
        { label: '其他', value: 'other' }
      ],
      exchangeOptions: ['Binance', 'OKX', 'Bybit', 'Gate.io', 'Bitget', '其他'],
      returnOptions: [
        { label: '月化 1-5%', value: '1-5' },
        { label: '月化 5-10%', value: '5-10' },
        { label: '月化 10-20%', value: '10-20' },
        { label: '月化 20%+', value: '20+' }
      ],
      showSuccessModal: false
    }
  },
  computed: {
    canSubmit() {
      return this.form.name && this.form.contact && this.selectedTypes.length > 0 && this.form.remark
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    this.scrollH = info.windowHeight
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    toggleType(val) {
      const idx = this.selectedTypes.indexOf(val)
      if (idx > -1) {
        this.selectedTypes.splice(idx, 1)
      } else {
        this.selectedTypes.push(val)
      }
    },
    toggleExchange(item) {
      const idx = this.selectedExchanges.indexOf(item)
      if (idx > -1) {
        this.selectedExchanges.splice(idx, 1)
      } else {
        this.selectedExchanges.push(item)
      }
    },
    onSubmit() {
      if (!this.canSubmit) {
        uni.showToast({ title: '请填写必填项', icon: 'none' })
        return
      }
      // TODO: 调用后端提交申请接口
      this.showSuccessModal = true
    }
  }
}
</script>

<style scoped>
.apply-page { min-height: 100vh; background: #f5f7fa; }
.status-bar { background: #f5f7fa; }
.header { background: #fff; padding: 20rpx 30rpx; display: flex; align-items: center; justify-content: space-between; border-bottom: 1rpx solid #eee; }
.header-title { font-size: 38rpx; font-weight: 700; color: #1a1a2e; flex: 1; text-align: center; }
.back-btn { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.back-icon { font-size: 48rpx; color: #333; font-weight: 300; }

.scroll-content { height: calc(100vh - 100rpx); }

/* Banner */
.banner-card {
  margin: 20rpx 30rpx; padding: 40rpx 30rpx;
  background: linear-gradient(135deg, #0d1b3e, #1a3a6e);
  border-radius: 20rpx; display: flex; flex-direction: column; align-items: center; gap: 14rpx;
}
.banner-icon { font-size: 56rpx; }
.banner-title { font-size: 34rpx; font-weight: 700; color: #fff; }
.banner-desc { font-size: 24rpx; color: rgba(255,255,255,0.65); text-align: center; line-height: 1.6; }
.banner-tags { display: flex; gap: 16rpx; margin-top: 8rpx; flex-wrap: wrap; justify-content: center; }
.tag { padding: 10rpx 22rpx; background: rgba(255,255,255,0.12); border-radius: 30rpx; }
.tag text { font-size: 22rpx; color: rgba(255,255,255,0.85); }

/* 权益 */
.benefits-section { margin: 0 30rpx 20rpx; background: #fff; border-radius: 20rpx; padding: 30rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.sec-title { font-size: 30rpx; font-weight: 700; color: #1a1a2e; display: block; margin-bottom: 24rpx; }
.benefit-list { display: flex; flex-direction: column; gap: 24rpx; }
.benefit-item { display: flex; align-items: flex-start; gap: 20rpx; }
.benefit-icon { font-size: 36rpx; min-width: 44rpx; }
.benefit-info { flex: 1; }
.benefit-name { font-size: 28rpx; font-weight: 600; color: #333; display: block; margin-bottom: 6rpx; }
.benefit-desc { font-size: 24rpx; color: #999; display: block; line-height: 1.5; }

/* 表单 */
.form-section {
  margin: 0 30rpx; background: #fff; border-radius: 20rpx; padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.form-title { font-size: 30rpx; font-weight: 700; color: #1a1a2e; display: block; margin-bottom: 30rpx; }
.form-group { margin-bottom: 36rpx; }
.form-label { font-size: 26rpx; color: #333; font-weight: 600; display: block; margin-bottom: 16rpx; line-height: 1.4; }
.required { color: #ff4d4f; }
.ph-color { color: #aaa; }
.form-input {
  width: 100%; height: 88rpx; padding: 0 24rpx; border-radius: 12rpx;
  background: #f5f7fa; border: 2rpx solid #eee; font-size: 28rpx; color: #333;
  box-sizing: border-box; line-height: 88rpx;
}
.form-input:focus, .form-textarea:focus { border-color: #1890ff; background: #fff; }
.form-textarea {
  width: 100%; height: 200rpx; padding: 22rpx 24rpx; border-radius: 12rpx;
  background: #f5f7fa; border: 2rpx solid #eee; font-size: 28rpx; color: #333;
  box-sizing: border-box; line-height: 1.6;
}
.char-count { font-size: 22rpx; color: #ccc; text-align: right; display: block; margin-top: 8rpx; }

/* 选择类 */
.strategy-options, .exchange-options, .return-options { display: flex; flex-wrap: wrap; gap: 16rpx; }
.strategy-chip, .exchange-chip, .return-chip {
  padding: 16rpx 26rpx; border-radius: 30rpx;
  background: #f5f7fa; border: 2rpx solid #eee;
}
.strategy-chip text, .exchange-chip text, .return-chip text { font-size: 24rpx; color: #666; }
.strategy-chip.active, .exchange-chip.active, .return-chip.active {
  background: #e6f7ff; border-color: #1890ff;
}
.strategy-chip.active text, .exchange-chip.active text, .return-chip.active text { color: #1890ff; font-weight: 600; }

/* 提交按钮 */
.submit-area { margin: 30rpx 30rpx 0; display: flex; flex-direction: column; align-items: center; gap: 12rpx; }
.submit-btn {
  width: 100%; padding: 26rpx 0; border-radius: 14rpx; text-align: center;
  background: linear-gradient(135deg, #1890ff, #096dd9);
}
.submit-btn text { font-size: 30rpx; color: #fff; font-weight: 700; }
.submit-btn.disabled { background: #d9d9d9; }
.submit-btn.disabled text { color: #fff; opacity: 0.6; }
.submit-hint { font-size: 22rpx; color: #999; text-align: center; line-height: 1.5; }

/* 底部提示 */
.bottom-notice {
  margin: 30rpx 30rpx 0; padding: 20rpx 24rpx;
  background: #fffbe6; border-radius: 12rpx; display: flex; align-items: center; gap: 10rpx;
}
.notice-icon { font-size: 24rpx; }
.notice-text { font-size: 22rpx; color: #ad6800; }

/* 成功弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5); z-index: 999;
  display: flex; align-items: center; justify-content: center;
}
.success-dialog {
  width: 560rpx; background: #fff; border-radius: 24rpx; padding: 50rpx 40rpx 40rpx;
  display: flex; flex-direction: column; align-items: center; gap: 20rpx;
  box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.12);
}
.success-icon-wrap {
  width: 96rpx; height: 96rpx; border-radius: 50%;
  background: linear-gradient(135deg, #52c41a, #389e0d);
  display: flex; align-items: center; justify-content: center;
}
.success-icon { font-size: 48rpx; color: #fff; font-weight: 700; }
.success-title { font-size: 34rpx; font-weight: 700; color: #333; }
.success-desc { font-size: 26rpx; color: #888; text-align: center; line-height: 1.6; }
.success-btn {
  margin-top: 12rpx; width: 100%; padding: 24rpx 0; border-radius: 14rpx; text-align: center;
  background: linear-gradient(135deg, #1890ff, #096dd9);
}
.success-btn text { font-size: 28rpx; color: #fff; font-weight: 700; }
</style>
