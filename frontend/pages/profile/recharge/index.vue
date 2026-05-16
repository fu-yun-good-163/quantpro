<template>
  <view class="recharge-page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">储值中心</text>
      <view style="width:60rpx;"></view>
    </view>

    <scroll-view scroll-y class="scroll-content">

      <!-- Tab 切换 -->
      <view class="tab-bar">
        <view class="tab-item" :class="{active: activeTab === 'recharge'}" @click="activeTab = 'recharge'">
          <text>充值</text>
        </view>
        <view class="tab-item" :class="{active: activeTab === 'withdraw'}" @click="activeTab = 'withdraw'">
          <text>提现</text>
        </view>
      </view>

      <!-- 余额卡片（两个 Tab 都显示） -->
      <view class="balance-card">
        <text class="balance-label">账户余额</text>
        <text class="balance-val">{{ balance }} USDT</text>
        <text class="balance-cny">≈ ¥{{ balanceCny }}</text>
        <view class="balance-hint" v-if="activeTab === 'withdraw'">
          <text class="hint-icon">💡</text>
          <text class="hint-text">可提现余额：{{ balance }} USDT（未消费部分）</text>
        </view>
      </view>

      <!-- ==================== 充值 Tab ==================== -->
      <block v-if="activeTab === 'recharge'">

        <!-- 充值方式 -->
        <view class="section">
          <view class="section-title">充值方式</view>
          <view class="network-list">
            <view class="network-item" :class="{active: selectedNetwork === item.network}" v-for="item in networks" :key="item.network" @click="selectedNetwork = item.network">
              <view class="network-icon-wrap" :style="{background: item.color}">
                <text class="network-icon">{{ item.icon }}</text>
              </view>
              <view class="network-info">
                <text class="network-name">{{ item.name }}</text>
                <text class="network-desc">{{ item.desc }}</text>
              </view>
              <view class="network-check" v-if="selectedNetwork === item.network">
                <text>✓</text>
              </view>
            </view>
          </view>
        </view>

        <!-- 充值地址 -->
        <view class="section" v-if="selectedNetwork">
          <view class="section-title">充值地址</view>
          <view class="address-box">
            <view class="qr-placeholder">
              <text class="qr-icon">📱</text>
              <text class="qr-text">二维码区域</text>
            </view>
            <view class="address-row">
              <text class="address-text">{{ depositAddress }}</text>
              <view class="copy-btn" @click="copyAddress">
                <text>复制</text>
              </view>
            </view>
            <view class="tips-row">
              <text class="tips-icon">⚠️</text>
              <text class="tips-text">仅支持 {{ selectedNetwork }} 网络充值，切勿充值其他网络资产</text>
            </view>
          </view>
        </view>

        <!-- 充值金额 -->
        <view class="section">
          <view class="section-title">充值金额</view>
          <view class="amount-input">
            <input class="amount-input-inner" type="digit" v-model="amount" placeholder="请输入充值金额" @input="onAmountInput" />
            <text class="amount-unit">USDT</text>
          </view>
          <view class="quick-amounts">
            <view class="quick-btn" v-for="val in quickAmounts" :key="val" @click="amount = val">
              <text>{{ val }} USDT</text>
            </view>
          </view>
          <view class="fee-row">
            <text class="fee-label">手续费</text>
            <text class="fee-val">{{ fee }} USDT</text>
          </view>
          <view class="total-row">
            <text class="total-label">实际到账</text>
            <text class="total-val">{{ actualArrival }} USDT</text>
          </view>
        </view>

        <!-- 充值记录 -->
        <view class="section">
          <view class="section-title">充值记录</view>
          <view class="record-list">
            <view class="record-item" v-for="(item, idx) in rechargeRecords" :key="'r' + idx">
              <view class="record-left">
                <view class="record-network">
                  <text class="record-icon">{{ getNetworkIcon(item.network) }}</text>
                  <text class="record-name">{{ getNetworkName(item.network) }}</text>
                </view>
                <text class="record-time">{{ item.time }}</text>
              </view>
              <view class="record-right">
                <text class="record-amount">+{{ item.amount }} USDT</text>
                <view class="record-status" :class="item.status">
                  <text>{{ getStatusText(item.status) }}</text>
                </view>
              </view>
            </view>
            <view class="empty-records" v-if="rechargeRecords.length === 0">
              <text class="empty-icon">📭</text>
              <text class="empty-text">暂无充值记录</text>
            </view>
          </view>
        </view>
      </block>

      <!-- ==================== 提现 Tab ==================== -->
      <block v-if="activeTab === 'withdraw'">

        <!-- 提现表单 -->
        <view class="section">
          <view class="section-title">提现信息</view>

          <!-- 提现地址 -->
          <view class="form-group">
            <text class="form-label">提现地址 <text class="required">*</text></text>
            <view class="address-input-row">
              <input class="form-input" type="text" v-model="withdrawAddress" placeholder="请输入 USDT 提现地址" placeholder-class="ph-color" />
              <view class="paste-btn" @click="pasteAddress">
                <text>粘贴</text>
              </view>
            </view>
          </view>

          <!-- 提现网络 -->
          <view class="form-group">
            <text class="form-label">提现网络 <text class="required">*</text></text>
            <view class="network-select">
              <view class="nw-option" v-for="item in networks" :key="item.network" :class="{active: withdrawNetwork === item.network}" @click="withdrawNetwork = item.network">
                <text class="nw-icon">{{ item.icon }}</text>
                <text class="nw-name">{{ item.name }}</text>
              </view>
            </view>
          </view>

          <!-- 提现金额 -->
          <view class="form-group">
            <text class="form-label">提现金额 <text class="required">*</text></text>
            <view class="amount-input">
              <input class="amount-input-inner" type="digit" v-model="withdrawAmount" placeholder="请输入提现金额" />
              <text class="amount-unit">USDT</text>
            </view>
            <view class="balance-hint-row">
              <text>可用余额：{{ balance }} USDT</text>
              <text class="max-btn" @click="withdrawAmount = balance">全部提现</text>
            </view>
          </view>

          <!-- 手续费 & 实际到账 -->
          <view class="fee-row">
            <text class="fee-label">手续费（{{ (withdrawFeeRate * 100).toFixed(1) }}%）</text>
            <text class="fee-val">{{ withdrawFee }} USDT</text>
          </view>
          <view class="total-row">
            <text class="total-label">实际到账</text>
            <text class="total-val">{{ withdrawActual }} USDT</text>
          </view>
          <view class="min-notice">
            <text class="notice-icon">ℹ️</text>
            <text class="notice-text">最低提现金额 10 USDT，预计到账时间 10~30 分钟</text>
          </view>
        </view>

        <!-- 提现记录 -->
        <view class="section">
          <view class="section-title">提现记录</view>
          <view class="record-list">
            <view class="record-item" v-for="(item, idx) in withdrawRecords" :key="'w' + idx">
              <view class="record-left">
                <view class="record-network">
                  <text class="record-icon">{{ getNetworkIcon(item.network) }}</text>
                  <text class="record-name">{{ item.amount }} USDT</text>
                </view>
                <text class="record-time">{{ item.time }}</text>
              </view>
              <view class="record-right">
                <text class="record-amount out">-{{ item.actual }} USDT</text>
                <view class="record-status" :class="item.status">
                  <text>{{ getWithdrawStatusText(item.status) }}</text>
                </view>
              </view>
            </view>
            <view class="empty-records" v-if="withdrawRecords.length === 0">
              <text class="empty-icon">📭</text>
              <text class="empty-text">暂无提现记录</text>
            </view>
          </view>
        </view>
      </block>

      <view style="height: 40rpx;"></view>
    </scroll-view>

    <!-- 底部按钮 -->
    <view class="bottom-bar">
      <view class="submit-btn" v-if="activeTab === 'recharge'" @click="doRecharge">
        <text>确认充值</text>
      </view>
      <view class="submit-btn withdraw-btn" v-if="activeTab === 'withdraw'" :class="{disabled: !canWithdraw}" @click="doWithdraw">
        <text>提交提现申请</text>
      </view>
    </view>

    <!-- 充值成功弹窗 -->
    <view class="modal-mask" v-if="showRechargeModal" @click="showRechargeModal = false">
      <view class="success-dialog" @click.stop>
        <text class="success-icon">✓</text>
        <text class="success-title">充值提交成功</text>
        <text class="success-desc">预计 {{ confirmTime }} 分钟到账，请耐心等待</text>
        <view class="success-btn" @click="showRechargeModal = false">
          <text>知道了</text>
        </view>
      </view>
    </view>

    <!-- 提现申请成功弹窗 -->
    <view class="modal-mask" v-if="showWithdrawModal" @click="showWithdrawModal = false">
      <view class="success-dialog" @click.stop>
        <text class="success-icon withdraw">✓</text>
        <text class="success-title">提现申请已提交</text>
        <text class="success-desc">我们预计在 24 小时内处理您的提现申请，请耐心等待</text>
        <view class="success-btn" @click="showWithdrawModal = false">
          <text>知道了</text>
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
      activeTab: 'recharge', // 'recharge' | 'withdraw'
      balance: '12580.00',
      // ===== 充值 =====
      selectedNetwork: 'TRC20',
      networks: [
        { network: 'TRC20', name: 'TRC20 (波场)', desc: '手续费低，到账快', icon: '🔵', color: 'linear-gradient(135deg,#ff4757,#ff6b81)' }
      ],
      depositAddress: 'TJgPv6fB8pGZ9hRZ8nM3WQ2kL5qP7tA6V',
      amount: '',
      quickAmounts: ['100', '500', '1000', '3000', '5000'],
      feeRate: 0,
      confirmTime: 10,
      rechargeRecords: [
        { network: 'TRC20', amount: '1000.00', time: '2026-03-20 15:32:15', status: 'success' }
      ],
      showRechargeModal: false,
      // ===== 提现 =====
      withdrawAddress: '',
      withdrawNetwork: 'TRC20',
      withdrawAmount: '',
      withdrawFeeRate: 0.01, // 1% 手续费
      withdrawRecords: [
        { network: 'TRC20', amount: '500.00', actual: '495.00', time: '2026-03-18 10:20:00', status: 'done' }
      ],
      showWithdrawModal: false
    }
  },
  computed: {
    balanceCny() {
      const rate = 7.2
      return (parseFloat(this.balance) * rate).toFixed(2)
    },
    // 充值
    fee() {
      if (!this.amount) return '0.00'
      return (parseFloat(this.amount) * this.feeRate).toFixed(2)
    },
    actualArrival() {
      if (!this.amount) return '0.00'
      return (parseFloat(this.amount) - parseFloat(this.fee)).toFixed(2)
    },
    // 提现
    withdrawFee() {
      if (!this.withdrawAmount) return '0.00'
      return (parseFloat(this.withdrawAmount) * this.withdrawFeeRate).toFixed(2)
    },
    withdrawActual() {
      if (!this.withdrawAmount) return '0.00'
      const amt = parseFloat(this.withdrawAmount)
      if (isNaN(amt)) return '0.00'
      const fee = amt * this.withdrawFeeRate
      const actual = Math.max(0, amt - fee)
      return actual.toFixed(2)
    },
    canWithdraw() {
      const amt = parseFloat(this.withdrawAmount)
      return this.withdrawAddress && amt >= 10 && amt <= parseFloat(this.balance)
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
        uni.switchTab({ url: '/pages/profile/profile' })
      }
    },
    // ===== 充值方法 =====
    onAmountInput() {},
    copyAddress() {
      uni.setClipboardData({
        data: this.depositAddress,
        success: () => {
          uni.showToast({ title: '地址已复制', icon: 'success' })
        }
      })
    },
    doRecharge() {
      if (!this.amount || parseFloat(this.amount) <= 0) {
        uni.showToast({ title: '请输入充值金额', icon: 'none' })
        return
      }
      this.showRechargeModal = true
    },
    getNetworkIcon(network) {
      const n = this.networks.find(x => x.network === network)
      return n ? n.icon : '📦'
    },
    getNetworkName(network) {
      const n = this.networks.find(x => x.network === network)
      return n ? n.name : network
    },
    getStatusText(status) {
      const map = { success: '充值成功', pending: '确认中', failed: '充值失败' }
      return map[status] || status
    },
    // ===== 提现方法 =====
    pasteAddress() {
      uni.getClipboardData({
        success: (res) => {
          this.withdrawAddress = res.data
        }
      })
    },
    doWithdraw() {
      if (!this.canWithdraw) {
        if (!this.withdrawAddress) {
          uni.showToast({ title: '请输入提现地址', icon: 'none' })
          return
        }
        const amt = parseFloat(this.withdrawAmount)
        if (amt < 10) {
          uni.showToast({ title: '最低提现金额为 10 USDT', icon: 'none' })
          return
        }
        if (amt > parseFloat(this.balance)) {
          uni.showToast({ title: '余额不足', icon: 'none' })
          return
        }
        return
      }
      // TODO: 调用后端提现申请接口
      this.showWithdrawModal = true
    },
    getWithdrawStatusText(status) {
      const map = { review: '审核中', done: '已通过', rejected: '已拒绝' }
      return map[status] || status
    }
  }
}
</script>

<style scoped>
.recharge-page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx; }
.status-bar { background: #fff; }
.header { background: #fff; padding: 20rpx 30rpx; display: flex; align-items: center; justify-content: space-between; border-bottom: 1rpx solid #e8e8e8; }
.header-title { font-size: 38rpx; font-weight: 700; color: #333; flex: 1; text-align: center; }
.back-btn { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.back-icon { font-size: 48rpx; color: #333; font-weight: 300; }
.scroll-content { height: calc(100vh - 180rpx); }

/* Tab 栏 */
.tab-bar {
  display: flex; margin: 20rpx 30rpx 0;
  background: #fff; border-radius: 16rpx; padding: 6rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.tab-item {
  flex: 1; text-align: center; padding: 20rpx 0; border-radius: 12rpx;
  transition: all 0.3s;
}
.tab-item text { font-size: 28rpx; color: #999; font-weight: 600; }
.tab-item.active { background: linear-gradient(135deg, #f0b429, #ff9a00); }
.tab-item.active text { color: #fff; }

/* 余额卡 */
.balance-card {
  margin: 20rpx 30rpx;
  background: linear-gradient(135deg, #1e2a4a, #2a1e4a);
  border-radius: 24rpx; padding: 40rpx 30rpx;
  display: flex; flex-direction: column; align-items: center; gap: 10rpx;
  border: 1rpx solid rgba(240,180,41,0.2);
}
.balance-label { font-size: 24rpx; color: rgba(255,255,255,0.7); }
.balance-val { font-size: 52rpx; font-weight: 700; color: #f0b429; }
.balance-cny { font-size: 24rpx; color: rgba(255,255,255,0.5); }
.balance-hint {
  margin-top: 12rpx; display: flex; align-items: center; gap: 8rpx;
  background: rgba(255,255,255,0.08); border-radius: 12rpx; padding: 12rpx 20rpx;
}
.hint-icon { font-size: 24rpx; }
.hint-text { font-size: 22rpx; color: rgba(255,255,255,0.6); }

/* 通用区 */
.section { margin: 0 30rpx 30rpx; }
.section-title { font-size: 28rpx; font-weight: 700; color: #333; margin-bottom: 20rpx; }

/* 网络列表 */
.network-list { display: flex; flex-direction: column; gap: 16rpx; }
.network-item {
  display: flex; align-items: center; gap: 20rpx;
  background: #fff; border-radius: 16rpx; padding: 24rpx 20rpx;
  border: 2rpx solid #eee;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.network-item.active { border-color: #f0b429; background: #fffdf0; }
.network-icon-wrap {
  width: 60rpx; height: 60rpx; border-radius: 16rpx;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.network-icon { font-size: 32rpx; }
.network-info { flex: 1; }
.network-name { font-size: 28rpx; color: #333; font-weight: 600; display: block; }
.network-desc { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.network-check {
  width: 40rpx; height: 40rpx; background: #f0b429; border-radius: 50%;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.network-check text { font-size: 24rpx; color: #000; font-weight: 700; }

/* 充值地址 */
.address-box { background: #fff; border-radius: 16rpx; padding: 30rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.qr-placeholder {
  height: 260rpx; border-radius: 16rpx; background: #f5f7fa;
  display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 12rpx; margin-bottom: 24rpx;
}
.qr-icon { font-size: 60rpx; }
.qr-text { font-size: 24rpx; color: #999; }
.address-row {
  display: flex; align-items: center; gap: 16rpx;
  background: #f5f7fa; border-radius: 12rpx; padding: 20rpx;
}
.address-text {
  flex: 1; font-size: 22rpx; color: #555;
  word-break: break-all; font-family: monospace;
}
.copy-btn {
  padding: 12rpx 24rpx; background: #f0b429; border-radius: 8rpx; flex-shrink: 0;
}
.copy-btn text { font-size: 24rpx; color: #000; font-weight: 600; }
.tips-row {
  display: flex; align-items: center; gap: 10rpx; margin-top: 20rpx;
}
.tips-icon { font-size: 28rpx; }
.tips-text { font-size: 22rpx; color: #fa8c16; line-height: 1.5; }

/* 金额输入 */
.amount-input {
  display: flex; align-items: center;
  background: #fff; border-radius: 16rpx; padding: 24rpx 30rpx; margin-bottom: 20rpx;
  border: 1rpx solid #e8e8e8; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.04);
}
.amount-input-inner { flex: 1; font-size: 32rpx; color: #333; }
.ph-color { color: #aaa; }
.amount-unit { font-size: 28rpx; color: #999; flex-shrink: 0; }
.quick-amounts { display: flex; flex-wrap: wrap; gap: 12rpx; margin-bottom: 20rpx; }
.quick-btn {
  padding: 14rpx 24rpx; background: rgba(240,180,41,0.08); border: 1rpx solid rgba(240,180,41,0.35);
  border-radius: 12rpx;
}
.quick-btn text { font-size: 24rpx; color: #d48806; }
.fee-row, .total-row {
  display: flex; justify-content: space-between; align-items: center;
  padding: 16rpx 0;
}
.fee-label, .total-label { font-size: 24rpx; color: #999; }
.fee-val { font-size: 26rpx; color: #666; }
.total-val { font-size: 30rpx; font-weight: 700; color: #52c41a; }

/* 表单（提现） */
.form-group { margin-bottom: 36rpx; }
.form-label { font-size: 26rpx; color: #333; font-weight: 600; display: block; margin-bottom: 16rpx; line-height: 1.4; }
.required { color: #ff4d4f; }
.form-input {
  width: 100%; height: 88rpx; padding: 0 24rpx; border-radius: 12rpx;
  background: #f5f7fa; border: 2rpx solid #eee; font-size: 28rpx; color: #333;
  box-sizing: border-box; line-height: 88rpx;
}
.address-input-row { display: flex; gap: 12rpx; align-items: center; }
.address-input-row .form-input { flex: 1; }
.paste-btn {
  padding: 0 24rpx; height: 88rpx; display: flex; align-items: center; justify-content: center;
  background: #f0f0f0; border-radius: 12rpx; flex-shrink: 0;
}
.paste-btn text { font-size: 24rpx; color: #666; }
.balance-hint-row { display: flex; justify-content: space-between; align-items: center; margin-top: 12rpx; }
.balance-hint-row text { font-size: 22rpx; color: #999; }
.max-btn { color: #1890ff; font-weight: 600; }
.min-notice {
  display: flex; align-items: center; gap: 8rpx; margin-top: 16rpx;
  background: #fffbe6; border-radius: 12rpx; padding: 16rpx 20rpx;
}
.notice-icon { font-size: 24rpx; }
.notice-text { font-size: 22rpx; color: #ad6800; line-height: 1.5; }

/* 提现网络选择 */
.network-select { display: flex; gap: 16rpx; }
.nw-option {
  flex: 1; padding: 20rpx 0; border-radius: 12rpx; text-align: center;
  background: #f5f7fa; border: 2rpx solid #eee;
}
.nw-option.active { background: #fffdf0; border-color: #f0b429; }
.nw-icon { font-size: 28rpx; }
.nw-name { font-size: 22rpx; color: #666; margin-left: 6rpx; }

/* 记录 */
.record-list { background: #fff; border-radius: 16rpx; overflow: hidden; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.record-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 24rpx 30rpx; border-bottom: 1rpx solid #f0f0f0;
}
.record-item:last-child { border-bottom: none; }
.record-left { display: flex; flex-direction: column; gap: 6rpx; }
.record-network { display: flex; align-items: center; gap: 8rpx; }
.record-icon { font-size: 28rpx; }
.record-name { font-size: 24rpx; color: #333; }
.record-time { font-size: 20rpx; color: #999; }
.record-right { display: flex; flex-direction: column; align-items: flex-end; gap: 6rpx; }
.record-amount { font-size: 28rpx; font-weight: 700; color: #52c41a; }
.record-amount.out { color: #ff4d4f; }
.record-status { padding: 4rpx 12rpx; border-radius: 8rpx; font-size: 20rpx; }
.record-status.success { background: rgba(82,196,26,0.12); color: #389e0d; }
.record-status.pending { background: rgba(250,173,20,0.12); color: #d48806; }
.record-status.failed { background: rgba(255,77,79,0.12); color: #cf1322; }
.record-status.review { background: rgba(24,144,255,0.12); color: #096dd9; }
.record-status.done { background: rgba(82,196,26,0.12); color: #389e0d; }
.record-status.rejected { background: rgba(255,77,79,0.12); color: #cf1322; }

/* 空记录 */
.empty-records { padding: 60rpx 40rpx; display: flex; flex-direction: column; align-items: center; gap: 16rpx; }
.empty-icon { font-size: 80rpx; }
.empty-text { font-size: 26rpx; color: #999; }

/* 底部栏 */
.bottom-bar {
  position: fixed; bottom: 0; left: 0; right: 0;
  background: #fff; padding: 20rpx 30rpx; border-top: 1rpx solid #e8e8e8;
}
.submit-btn {
  padding: 28rpx 0; background: linear-gradient(135deg, #f0b429, #ff9a00);
  border-radius: 30rpx; text-align: center;
}
.submit-btn text { font-size: 32rpx; color: #fff; font-weight: 700; }
.withdraw-btn { background: linear-gradient(135deg, #1890ff, #096dd9); }
.withdraw-btn.disabled { background: #d9d9d9; }
.withdraw-btn.disabled text { color: #fff; opacity: 0.6; }

/* 弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5); z-index: 999;
  display: flex; align-items: center; justify-content: center;
}
.success-dialog {
  width: 480rpx; background: #fff; border-radius: 24rpx;
  padding: 60rpx 40rpx 50rpx; text-align: center;
  box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.12);
}
.success-icon {
  width: 80rpx; height: 80rpx; background: #52c41a; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 48rpx; color: #fff; margin: 0 auto 24rpx;
}
.success-icon.withdraw { background: #1890ff; }
.success-title { font-size: 32rpx; font-weight: 700; color: #333; display: block; margin-bottom: 12rpx; }
.success-desc { font-size: 24rpx; color: #888; display: block; margin-bottom: 40rpx; line-height: 1.5; }
.success-btn {
  padding: 24rpx 0; background: linear-gradient(135deg, #f0b429, #ff9a00);
  border-radius: 16rpx; text-align: center;
}
.success-btn text { font-size: 28rpx; color: #fff; font-weight: 700; }
</style>
