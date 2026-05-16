<template>
  <view class="page">
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 导航栏 -->
    <view class="nav-bar">
      <view class="nav-back" @click="goBack">
        <text class="nav-back-icon">‹</text>
      </view>
      <text class="nav-title">实名认证（KYC）</text>
      <view class="nav-right-placeholder"></view>
    </view>

    <scroll-view scroll-y class="scroll-body" :style="{height: scrollH + 'px'}">

      <!-- 已通过状态 -->
      <view v-if="kycStatus === 'passed'" class="passed-area">
        <view class="passed-icon-wrap">
          <text class="passed-icon">✅</text>
        </view>
        <text class="passed-title">实名认证已通过</text>
        <text class="passed-sub">认证时间：{{ passedInfo.time }}</text>
        <view class="passed-info-card">
          <view class="passed-info-row">
            <text class="passed-info-key">真实姓名</text>
            <text class="passed-info-val">{{ passedInfo.nameMask }}</text>
          </view>
          <view class="passed-info-row">
            <text class="passed-info-key">证件类型</text>
            <text class="passed-info-val">{{ passedInfo.docType }}</text>
          </view>
          <view class="passed-info-row">
            <text class="passed-info-key">证件号码</text>
            <text class="passed-info-val">{{ passedInfo.idMask }}</text>
          </view>
          <view class="passed-info-row">
            <text class="passed-info-key">认证等级</text>
            <view class="passed-level-badge">
              <text>Lv.{{ passedInfo.level }} · {{ passedInfo.levelName }}</text>
            </view>
          </view>
        </view>
        <view class="passed-benefits">
          <text class="passed-benefits-title">认证权益</text>
          <view class="passed-benefit-list">
            <view v-for="(b, i) in kycBenefits" :key="i" class="passed-benefit-item">
              <text class="benefit-icon">{{ b.icon }}</text>
              <text class="benefit-text">{{ b.text }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 待认证状态 -->
      <view v-else class="kyc-area">

        <!-- 等级说明 -->
        <view class="level-cards">
          <view
            v-for="lv in kycLevels"
            :key="lv.level"
            class="level-card"
            :class="{active: currentLevel === lv.level}"
            @click="currentLevel = lv.level"
          >
            <view class="level-card-top">
              <text class="level-num">Lv.{{ lv.level }}</text>
              <text class="level-name">{{ lv.name }}</text>
            </view>
            <text class="level-limit">{{ lv.limit }}</text>
            <view class="level-check" v-if="currentLevel === lv.level">
              <text>✓</text>
            </view>
          </view>
        </view>

        <!-- 当前等级说明 -->
        <view class="level-detail-card">
          <view class="level-detail-header">
            <text class="level-detail-title">Lv.{{ currentLevelData.level }} · {{ currentLevelData.name }}</text>
            <view class="level-detail-badge">
              <text>{{ currentLevelData.badge }}</text>
            </view>
          </view>
          <view class="level-detail-items">
            <view v-for="(item, i) in currentLevelData.details" :key="i" class="level-detail-item">
              <text class="level-detail-icon">{{ item.icon }}</text>
              <text class="level-detail-text">{{ item.text }}</text>
            </view>
          </view>
        </view>

        <!-- 认证步骤 -->
        <view v-if="kycStatus === 'idle'" class="steps-area">

          <!-- Step 1: 选择证件类型 -->
          <view class="step-section">
            <view class="step-title-row">
              <view class="step-num-badge">1</view>
              <text class="step-title">选择证件类型</text>
            </view>
            <view class="doc-types">
              <view
                v-for="doc in docTypes"
                :key="doc.key"
                class="doc-type-item"
                :class="{selected: form.docType === doc.key}"
                @click="form.docType = doc.key"
              >
                <text class="doc-type-icon">{{ doc.icon }}</text>
                <text class="doc-type-name">{{ doc.name }}</text>
                <view v-if="form.docType === doc.key" class="doc-type-check">✓</view>
              </view>
            </view>
          </view>

          <!-- Step 2: 填写信息 -->
          <view class="step-section">
            <view class="step-title-row">
              <view class="step-num-badge">2</view>
              <text class="step-title">填写证件信息</text>
            </view>

            <view class="form-item">
              <text class="form-label">真实姓名</text>
              <input
                class="form-input"
                type="text"
                v-model="form.realName"
                placeholder="请输入证件上的真实姓名"
                placeholder-style="color:#444"
              />
            </view>

            <view class="form-item" v-if="form.docType === 'id_card'">
              <text class="form-label">国家/地区</text>
              <view class="form-select" @click="showCountryPicker = true">
                <text class="form-select-val">{{ form.country || '请选择' }}</text>
                <text class="form-select-arrow">›</text>
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">证件号码</text>
              <input
                class="form-input"
                type="text"
                v-model="form.idNo"
                :placeholder="form.docType === 'passport' ? '请输入护照号码' : '请输入身份证号码'"
                placeholder-style="color:#444"
              />
            </view>
          </view>

          <!-- Step 3: 上传证件 -->
          <view class="step-section">
            <view class="step-title-row">
              <view class="step-num-badge">3</view>
              <text class="step-title">上传证件照片</text>
            </view>
            <text class="step-tip">请上传清晰、无遮挡的证件照，系统将自动识别信息</text>

            <view class="upload-row">
              <view class="upload-card" @click="onUpload('front')">
                <view v-if="!form.frontImg" class="upload-placeholder">
                  <text class="upload-plus">＋</text>
                  <text class="upload-label">{{ form.docType === 'passport' ? '护照首页' : '证件正面' }}</text>
                </view>
                <view v-else class="upload-preview">
                  <text class="upload-done-icon">📄</text>
                  <text class="upload-done-text">已上传</text>
                </view>
              </view>

              <view class="upload-card" v-if="form.docType === 'id_card'" @click="onUpload('back')">
                <view v-if="!form.backImg" class="upload-placeholder">
                  <text class="upload-plus">＋</text>
                  <text class="upload-label">证件背面</text>
                </view>
                <view v-else class="upload-preview">
                  <text class="upload-done-icon">📄</text>
                  <text class="upload-done-text">已上传</text>
                </view>
              </view>
            </view>

            <!-- Lv2 额外需要手持照 -->
            <view v-if="currentLevel === 2" class="upload-card upload-card-full" @click="onUpload('handheld')">
              <view v-if="!form.handheldImg" class="upload-placeholder">
                <text class="upload-plus">＋</text>
                <text class="upload-label">手持证件照（Lv2 必须）</text>
                <text class="upload-sub">手持证件 + 白纸写「QuantPro + 日期」</text>
              </view>
              <view v-else class="upload-preview">
                <text class="upload-done-icon">🤳</text>
                <text class="upload-done-text">手持照已上传</text>
              </view>
            </view>
          </view>

          <!-- Step 4: 活体检测（Lv2） -->
          <view v-if="currentLevel === 2" class="step-section">
            <view class="step-title-row">
              <view class="step-num-badge">4</view>
              <text class="step-title">活体人脸检测（Lv2）</text>
            </view>
            <text class="step-tip">请确保光线充足，正对摄像头，按提示完成动作检测</text>
            <view class="liveness-btn" @click="onLiveness">
              <text class="liveness-icon">😊</text>
              <view class="liveness-text-wrap">
                <text class="liveness-title">{{ livenessStatus === 'done' ? '活体检测已完成' : '开始活体检测' }}</text>
                <text class="liveness-sub">{{ livenessStatus === 'done' ? '✅ 检测通过，点击重新检测' : '需要 30 秒，请准备好' }}</text>
              </view>
              <text class="liveness-arrow">›</text>
            </view>
          </view>

          <!-- 错误提示 -->
          <view v-if="errorMsg" class="error-banner">
            <text class="error-icon">⚠️</text>
            <text class="error-text">{{ errorMsg }}</text>
          </view>

          <!-- 提交按钮 -->
          <view class="submit-btn" :class="{disabled: !canSubmit || submitting}" @click="onSubmit">
            <text class="submit-text">{{ submitting ? '提交中...' : '提交认证' }}</text>
          </view>

          <!-- 隐私说明 -->
          <view class="privacy-notice">
            <text class="privacy-icon">🔒</text>
            <text class="privacy-text">你的证件信息经过加密存储，仅用于法规合规目的，不用于任何商业用途</text>
          </view>

        </view>

        <!-- 审核中状态 -->
        <view v-if="kycStatus === 'reviewing'" class="reviewing-area">
          <view class="reviewing-icon-wrap">
            <text class="reviewing-icon">⏳</text>
          </view>
          <text class="reviewing-title">认证审核中</text>
          <text class="reviewing-sub">预计 1~24 小时内完成审核，审核结果将通过消息通知你</text>
          <view class="reviewing-steps">
            <view v-for="(s, i) in reviewSteps" :key="i" class="review-step">
              <view class="review-step-dot" :class="{done: s.done, active: s.active}">
                <text v-if="s.done" class="review-dot-icon">✓</text>
                <view v-else-if="s.active" class="review-dot-loading"></view>
              </view>
              <view class="review-step-content">
                <text class="review-step-title" :class="{done: s.done, active: s.active}">{{ s.title }}</text>
                <text class="review-step-desc">{{ s.desc }}</text>
              </view>
            </view>
          </view>
          <view class="reviewing-withdraw-btn" @click="kycStatus = 'idle'">
            <text>撤回重新提交</text>
          </view>
        </view>

      </view>

    </scroll-view>

    <!-- 国家选择器（简化） -->
    <view v-if="showCountryPicker" class="modal-mask" @click.self="showCountryPicker = false">
      <view class="country-picker">
        <text class="picker-title">选择国家/地区</text>
        <view class="country-list">
          <view
            v-for="c in countryList"
            :key="c"
            class="country-item"
            :class="{selected: form.country === c}"
            @click="form.country = c; showCountryPicker = false"
          >
            <text class="country-text">{{ c }}</text>
            <text v-if="form.country === c" class="country-check">✓</text>
          </view>
        </view>
      </view>
    </view>

  </view>
</template>

<script>
export default {
  name: 'KYC',
  data() {
    return {
      statusBarHeight: 44,
      scrollH: 600,
      kycStatus: 'idle', // idle | reviewing | passed

      currentLevel: 1,
      kycLevels: [
        {
          level: 1, name: '基础认证', limit: '月提现 50,000 USDT',
          badge: '推荐',
          details: [
            { icon: '✅', text: '身份证 / 护照证件验证' },
            { icon: '✅', text: '月提现上限 50,000 USDT' },
            { icon: '✅', text: '解锁全部交易策略' },
            { icon: '✅', text: '参与量化收益排行榜' }
          ]
        },
        {
          level: 2, name: '高级认证', limit: '月提现 不限额',
          badge: '机构/大户',
          details: [
            { icon: '✅', text: '基础认证全部权益' },
            { icon: '✅', text: '无限额提现' },
            { icon: '✅', text: '手持照 + 活体检测验证' },
            { icon: '✅', text: '专属客服 + 优先通道' },
            { icon: '✅', text: '最高 Pro 等级解锁' }
          ]
        }
      ],

      docTypes: [
        { key: 'id_card', name: '身份证', icon: '🪪' },
        { key: 'passport', name: '护照', icon: '📒' },
        { key: 'driver_license', name: '驾照', icon: '🚗' }
      ],

      form: {
        docType: 'id_card',
        realName: '',
        country: '中国大陆',
        idNo: '',
        frontImg: null,
        backImg: null,
        handheldImg: null
      },

      livenessStatus: 'idle', // idle | done
      errorMsg: '',
      submitting: false,
      showCountryPicker: false,

      countryList: ['中国大陆', '香港', '澳门', '台湾', '美国', '英国', '新加坡', '日本', '韩国', '德国', '加拿大', '澳大利亚'],

      // 审核步骤
      reviewSteps: [
        { title: '提交成功', desc: '资料已上传至审核系统', done: true, active: false },
        { title: '系统初审', desc: 'OCR 自动识别证件信息', done: true, active: false },
        { title: '人工复核', desc: '合规团队核查真实性', done: false, active: true },
        { title: '审核完成', desc: '结果将通过消息推送', done: false, active: false }
      ],

      // 已通过
      passedInfo: {
        time: '2025-12-15 14:30',
        nameMask: '李*明',
        docType: '居民身份证',
        idMask: '110***********4521',
        level: 1,
        levelName: '基础认证'
      },

      kycBenefits: [
        { icon: '💸', text: '月提现上限 50,000 USDT' },
        { icon: '🏆', text: '收益排行榜参与资格' },
        { icon: '🔓', text: '全策略功能解锁' },
        { icon: '🔔', text: '大额交易实名保障' }
      ]
    }
  },

  computed: {
    currentLevelData() {
      return this.kycLevels.find(l => l.level === this.currentLevel) || this.kycLevels[0]
    },
    canSubmit() {
      const f = this.form
      if (!f.realName || !f.idNo || !f.frontImg) return false
      if (f.docType === 'id_card' && !f.backImg) return false
      if (this.currentLevel === 2 && (!f.handheldImg || this.livenessStatus !== 'done')) return false
      return true
    }
  },

  onLoad(options) {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    const ratio = info.windowWidth / 750
    this.scrollH = info.windowHeight - (this.statusBarHeight + 44) * ratio

    // 模拟：来自 settings 页已通过认证
    // this.kycStatus = 'passed'
  },

  methods: {
    goBack() { uni.navigateBack() },

    onUpload(type) {
      uni.showActionSheet({
        itemList: ['拍照', '从相册选择'],
        success: (res) => {
          const src = res.tapIndex === 0 ? 'camera' : 'album'
          // 模拟上传成功
          setTimeout(() => {
            if (type === 'front') this.form.frontImg = 'mock_front.jpg'
            else if (type === 'back') this.form.backImg = 'mock_back.jpg'
            else if (type === 'handheld') this.form.handheldImg = 'mock_handheld.jpg'
            uni.showToast({ title: '上传成功', icon: 'success' })
          }, 800)
        }
      })
    },

    onLiveness() {
      uni.showLoading({ title: '活体检测中...' })
      setTimeout(() => {
        uni.hideLoading()
        this.livenessStatus = 'done'
        uni.showToast({ title: '活体检测通过', icon: 'success' })
      }, 2500)
    },

    onSubmit() {
      if (!this.canSubmit) return
      this.submitting = true
      this.errorMsg = ''
      setTimeout(() => {
        this.submitting = false
        this.kycStatus = 'reviewing'
        uni.showToast({ title: '已提交，等待审核', icon: 'success' })
      }, 2000)
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%); color: #333; }
.status-bar { background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%); }

/* 导航 */
.nav-bar {
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 30rpx; height: 88rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
}
.nav-back { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.nav-back-icon { font-size: 50rpx; color: #1890ff; line-height: 1; }
.nav-title { font-size: 34rpx; font-weight: 700; color: #333; }
.nav-right-placeholder { width: 60rpx; }

.scroll-body { background: transparent; }

/* 已通过 */
.passed-area { padding: 60rpx 40rpx; display: flex; flex-direction: column; align-items: center; }
.passed-icon-wrap { font-size: 100rpx; margin-bottom: 24rpx; }
.passed-title { font-size: 36rpx; font-weight: 800; color: #333; margin-bottom: 10rpx; }
.passed-sub { font-size: 24rpx; color: #999; margin-bottom: 40rpx; }
.passed-info-card {
  width: 100%; background: #ffffff; border: 1rpx solid #e8e8e8; border-radius: 20rpx;
  padding: 28rpx; margin-bottom: 30rpx;
}
.passed-info-row {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16rpx 0; border-bottom: 1rpx solid #f0f0f0;
}
.passed-info-row:last-child { border-bottom: none; }
.passed-info-key { font-size: 26rpx; color: #999; }
.passed-info-val { font-size: 26rpx; color: #333; font-weight: 600; }
.passed-level-badge {
  background: rgba(24,144,255,0.1);
  border: 1rpx solid rgba(24,144,255,0.3); border-radius: 8rpx; padding: 6rpx 18rpx;
  font-size: 22rpx; color: #1890ff;
}
.passed-benefits { width: 100%; }
.passed-benefits-title { font-size: 26rpx; font-weight: 600; color: #666; display: block; margin-bottom: 16rpx; }
.passed-benefit-list { display: flex; flex-direction: column; gap: 14rpx; }
.passed-benefit-item { display: flex; align-items: center; gap: 16rpx; }
.benefit-icon { font-size: 28rpx; }
.benefit-text { font-size: 26rpx; color: #666; }

/* KYC 主区域 */
.kyc-area { padding: 24rpx 30rpx 80rpx; }

/* 等级卡片 */
.level-cards { display: flex; gap: 16rpx; margin-bottom: 24rpx; }
.level-card {
  flex: 1; background: #ffffff; border: 2rpx solid #e8e8e8;
  border-radius: 20rpx; padding: 24rpx; position: relative; overflow: hidden;
}
.level-card.active { border-color: #1890ff; background: rgba(24,144,255,0.06); }
.level-card-top { display: flex; align-items: center; gap: 12rpx; margin-bottom: 10rpx; }
.level-num { font-size: 28rpx; font-weight: 800; color: #1890ff; }
.level-name { font-size: 24rpx; color: #333; font-weight: 600; }
.level-limit { font-size: 20rpx; color: #999; }
.level-check {
  position: absolute; top: 16rpx; right: 16rpx;
  width: 36rpx; height: 36rpx; border-radius: 50%;
  background: #1890ff; display: flex; align-items: center; justify-content: center;
  font-size: 22rpx; color: #fff; font-weight: 700;
}

/* 等级详情卡 */
.level-detail-card {
  background: #ffffff; border: 1rpx solid #e8e8e8; border-radius: 20rpx; padding: 24rpx;
  margin-bottom: 30rpx;
}
.level-detail-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20rpx; }
.level-detail-title { font-size: 28rpx; font-weight: 700; color: #333; }
.level-detail-badge {
  background: rgba(24,144,255,0.1); border: 1rpx solid rgba(24,144,255,0.3);
  border-radius: 8rpx; padding: 6rpx 16rpx; font-size: 22rpx; color: #1890ff;
}
.level-detail-items { display: flex; flex-direction: column; gap: 14rpx; }
.level-detail-item { display: flex; align-items: center; gap: 14rpx; }
.level-detail-icon { font-size: 24rpx; }
.level-detail-text { font-size: 24rpx; color: #666; }

/* 步骤 */
.step-section { margin-bottom: 32rpx; }
.step-title-row { display: flex; align-items: center; gap: 16rpx; margin-bottom: 20rpx; }
.step-num-badge {
  width: 44rpx; height: 44rpx; border-radius: 50%;
  background: #1890ff; color: #fff; font-size: 24rpx; font-weight: 800;
  display: flex; align-items: center; justify-content: center;
}
.step-title { font-size: 28rpx; font-weight: 700; color: #333; }
.step-tip { font-size: 22rpx; color: #999; margin-bottom: 20rpx; display: block; }

/* 证件类型 */
.doc-types { display: flex; gap: 16rpx; }
.doc-type-item {
  flex: 1; display: flex; flex-direction: column; align-items: center; gap: 10rpx;
  background: #fafafa; border: 1rpx solid #e8e8e8;
  border-radius: 16rpx; padding: 20rpx; position: relative;
}
.doc-type-item.selected { background: rgba(24,144,255,0.1); border-color: #1890ff; }
.doc-type-icon { font-size: 40rpx; }
.doc-type-name { font-size: 24rpx; color: #666; }
.doc-type-item.selected .doc-type-name { color: #1890ff; font-weight: 600; }
.doc-type-check {
  position: absolute; top: 10rpx; right: 10rpx;
  font-size: 22rpx; color: #1890ff; font-weight: 700;
}

/* 表单 */
.form-item { margin-bottom: 16rpx; }
.form-label { font-size: 24rpx; color: #999; display: block; margin-bottom: 10rpx; }
.form-input {
  width: 100%; background: #ffffff; border: 1rpx solid #e8e8e8;
  border-radius: 14rpx; padding: 22rpx 24rpx; font-size: 28rpx; color: #333;
  box-sizing: border-box;
}
.form-select {
  display: flex; align-items: center; justify-content: space-between;
  background: #ffffff; border: 1rpx solid #e8e8e8;
  border-radius: 14rpx; padding: 22rpx 24rpx;
}
.form-select-val { font-size: 28rpx; color: #333; }
.form-select-arrow { font-size: 36rpx; color: #999; }

/* 上传 */
.upload-row { display: flex; gap: 16rpx; margin-bottom: 16rpx; }
.upload-card {
  flex: 1; height: 200rpx; background: #ffffff;
  border: 2rpx dashed #e8e8e8;
  border-radius: 16rpx; display: flex; align-items: center; justify-content: center;
}
.upload-card-full { width: 100%; height: 180rpx; }
.upload-placeholder { display: flex; flex-direction: column; align-items: center; gap: 10rpx; }
.upload-plus { font-size: 48rpx; color: #ccc; }
.upload-label { font-size: 22rpx; color: #999; }
.upload-sub { font-size: 20rpx; color: #999; text-align: center; padding: 0 20rpx; }
.upload-preview { display: flex; flex-direction: column; align-items: center; gap: 10rpx; }
.upload-done-icon { font-size: 50rpx; }
.upload-done-text { font-size: 22rpx; color: #52c41a; }

/* 活体检测 */
.liveness-btn {
  display: flex; align-items: center; gap: 20rpx;
  background: #ffffff; border: 1rpx solid #e8e8e8;
  border-radius: 16rpx; padding: 24rpx;
}
.liveness-icon { font-size: 44rpx; flex-shrink: 0; }
.liveness-text-wrap { flex: 1; }
.liveness-title { font-size: 28rpx; font-weight: 600; color: #333; display: block; margin-bottom: 6rpx; }
.liveness-sub { font-size: 22rpx; color: #999; }
.liveness-arrow { font-size: 40rpx; color: #999; }

/* 错误提示 */
.error-banner {
  display: flex; align-items: flex-start; gap: 12rpx;
  background: rgba(255,77,79,0.08); border: 1rpx solid rgba(255,77,79,0.2);
  border-radius: 12rpx; padding: 16rpx 20rpx; margin-bottom: 20rpx;
}
.error-icon { font-size: 26rpx; flex-shrink: 0; }
.error-text { font-size: 24rpx; color: #ff4d4f; line-height: 1.5; }

/* 提交 */
.submit-btn {
  background: linear-gradient(135deg, #1890ff, #40a9ff);
  border-radius: 16rpx; padding: 36rpx 0; text-align: center; margin-bottom: 20rpx;
}
.submit-btn.disabled { opacity: 0.4; }
.submit-text { font-size: 32rpx; font-weight: 700; color: #fff; }

/* 隐私说明 */
.privacy-notice {
  display: flex; align-items: flex-start; gap: 14rpx;
  background: rgba(24,144,255,0.08); border: 1rpx solid rgba(24,144,255,0.2);
  border-radius: 14rpx; padding: 20rpx 24rpx;
}
.privacy-icon { font-size: 26rpx; flex-shrink: 0; }
.privacy-text { font-size: 22rpx; color: #666; line-height: 1.6; }

/* 审核中 */
.reviewing-area { padding: 60rpx 40rpx; display: flex; flex-direction: column; align-items: center; }
.reviewing-icon-wrap { font-size: 80rpx; margin-bottom: 24rpx; }
.reviewing-title { font-size: 36rpx; font-weight: 800; color: #333; margin-bottom: 12rpx; }
.reviewing-sub { font-size: 24rpx; color: #999; text-align: center; margin-bottom: 40rpx; line-height: 1.6; }
.reviewing-steps { width: 100%; display: flex; flex-direction: column; gap: 0; margin-bottom: 40rpx; }
.review-step { display: flex; gap: 20rpx; padding-bottom: 30rpx; position: relative; }
.review-step:not(:last-child)::after {
  content: ''; position: absolute; left: 18rpx; top: 40rpx;
  width: 2rpx; height: calc(100% - 10rpx); background: #e8e8e8;
}
.review-step-dot {
  width: 40rpx; height: 40rpx; border-radius: 50%; flex-shrink: 0;
  background: #fafafa; border: 2rpx solid #e8e8e8;
  display: flex; align-items: center; justify-content: center; z-index: 1;
}
.review-step-dot.done { background: #52c41a; border-color: #52c41a; }
.review-step-dot.active { background: #1890ff; border-color: #1890ff; }
.review-dot-icon { font-size: 22rpx; color: #fff; font-weight: 700; }
.review-dot-loading { width: 16rpx; height: 16rpx; border-radius: 50%; background: #fff; animation: dotPulse 1s ease-in-out infinite; }
@keyframes dotPulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.4; } }
.review-step-content { flex: 1; padding-top: 4rpx; }
.review-step-title { font-size: 26rpx; color: #999; font-weight: 600; display: block; margin-bottom: 6rpx; }
.review-step-title.done { color: #52c41a; }
.review-step-title.active { color: #1890ff; }
.review-step-desc { font-size: 22rpx; color: #999; }
.reviewing-withdraw-btn {
  background: transparent; border: 1rpx solid #e8e8e8;
  border-radius: 14rpx; padding: 24rpx 60rpx;
  font-size: 26rpx; color: #666;
}

/* 国家选择器 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.6); display: flex; align-items: flex-end; z-index: 999;
}
.country-picker {
  width: 100%; background: #ffffff; border-radius: 32rpx 32rpx 0 0;
  padding: 30rpx 0 60rpx; max-height: 70vh;
}
.picker-title { font-size: 30rpx; font-weight: 700; color: #333; text-align: center; display: block; margin-bottom: 20rpx; }
.country-list { overflow-y: auto; max-height: 60vh; }
.country-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 28rpx 40rpx; border-bottom: 1rpx solid #f0f0f0;
}
.country-item.selected { background: rgba(24,144,255,0.08); }
.country-text { font-size: 28rpx; color: #333; }
.country-check { font-size: 28rpx; color: #1890ff; font-weight: 700; }
</style>
