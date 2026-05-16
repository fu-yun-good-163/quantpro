<template>
  <view class="page">
    <!-- 头像编辑 -->
    <view class="avatar-section">
      <view class="avatar-wrapper">
        <image class="avatar" :src="userInfo.avatar || '/static/default-avatar.png'" mode="aspectFill"></image>
        <view class="edit-badge" @click="handleEditAvatar">
          <text>📷</text>
        </view>
      </view>
      <text class="avatar-tip">点击更换头像</text>
    </view>

    <!-- 基本信息 -->
    <view class="setting-section">
      <view class="section-title">基本信息</view>
      <view class="setting-list">
        <view class="setting-item" @click="handleEditNickname">
          <view class="setting-label">昵称</view>
          <view class="setting-value">
            <text class="value-text">{{userInfo.nickname}}</text>
            <text class="arrow">›</text>
          </view>
        </view>
        <view class="setting-item">
          <view class="setting-label">UID</view>
          <view class="setting-value">
            <text class="value-text uid">{{userInfo.uid}}</text>
            <text class="copy-btn" @click.stop="copyUid">复制</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 订阅信息 -->
    <view class="setting-section">
      <view class="section-title">订阅信息</view>
      <view class="vip-card" @click="goPage('/pages/profile/vip/index')">
        <view class="vip-header">
          <view class="vip-level">
            <text class="level-icon">💎</text>
            <text class="level-text">{{ levelName }}</text>
          </view>
          <view class="vip-expire">
            <text v-if="userInfo.expireDate">到期 {{userInfo.expireDate}}</text>
            <text class="renew-tag">管理</text>
          </view>
        </view>
        <view class="vip-benefits">
          <text class="benefit-tag" v-for="(benefit, idx) in vipBenefits" :key="idx">{{benefit}}</text>
        </view>
      </view>
    </view>

    <!-- 交易设置 -->
    <view class="setting-section">
      <view class="section-title">交易设置</view>
      <view class="setting-list">
        <view class="setting-item">
          <view class="setting-label">
            <text>一键暂停</text>
            <text class="sub-label">暂停后停止所有自动交易</text>
          </view>
          <view class="setting-value">
            <switch :checked="userInfo.isPaused" color="#f0b429" @change="handlePauseChange"/>
          </view>
        </view>
        <view class="setting-item" @click="goPage('/pages/profile/strategy/risk-control')">
          <view class="setting-label">风险预警</view>
          <view class="setting-value">
            <text class="value-text">{{userInfo.riskLevel}}</text>
            <text class="arrow">›</text>
          </view>
        </view>
        <view class="setting-item" @click="openPwdDialog('trade')">
          <view class="setting-label">交易密码</view>
          <view class="setting-value">
            <text class="value-text">{{userInfo.hasTradePwd ? '已设置' : '未设置'}}</text>
            <text class="arrow">›</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 通知设置 -->
    <view class="setting-section">
      <view class="section-title">通知设置</view>
      <view class="setting-list">
        <view class="setting-item">
          <view class="setting-label">推送通知</view>
          <view class="setting-value">
            <switch :checked="userInfo.pushEnabled" color="#f0b429" @change="handlePushChange"/>
          </view>
        </view>
        <view class="setting-item">
          <view class="setting-label">短信通知</view>
          <view class="setting-value">
            <switch :checked="userInfo.smsEnabled" color="#f0b429" @change="handleSmsChange"/>
          </view>
        </view>
      </view>
    </view>

    <!-- 账户安全 -->
    <view class="setting-section">
      <view class="section-title">账户安全</view>
      <view class="setting-list">
        <view class="setting-item" @click="openPwdDialog('login')">
          <view class="setting-label">修改登录密码</view>
          <view class="setting-value">
            <text class="arrow">›</text>
          </view>
        </view>
        <view class="setting-item" @click="handleBindEmail">
          <view class="setting-label">绑定邮箱</view>
          <view class="setting-value">
            <text class="value-text" :class="{'bound': userInfo.email}">{{userInfo.email || '未绑定'}}</text>
            <text class="arrow">›</text>
          </view>
        </view>
        <view class="setting-item" @click="handleRealNameAuth">
          <view class="setting-label">实名认证</view>
          <view class="setting-value">
            <text class="value-text" :class="{'verified': userInfo.isVerified}">{{userInfo.isVerified ? '已认证' : '未认证'}}</text>
            <text class="arrow">›</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-section">
      <view class="logout-btn" @click="showLogoutConfirm = true">
        <text>退出登录</text>
      </view>
    </view>

    <!-- 密码弹窗 -->
    <view class="modal-mask" v-if="showPwdDialog" @click="closePwdDialog">
      <view class="custom-dialog" @click.stop>
        <!-- 交易密码 -->
        <template v-if="pwdDialogType === 'trade'">
          <view class="dialog-title">{{userInfo.hasTradePwd ? '修改交易密码' : '设置交易密码'}}</view>
          <input v-if="userInfo.hasTradePwd" v-model="tradePwdForm.oldPwd" type="password" placeholder="请输入原密码" maxlength="6" class="dialog-input"/>
          <input v-model="tradePwdForm.newPwd" type="password" placeholder="请输入新密码（6位数字）" maxlength="6" class="dialog-input"/>
          <input v-model="tradePwdForm.confirmPwd" type="password" placeholder="请再次输入新密码" maxlength="6" class="dialog-input"/>
        </template>
        
        <!-- 登录密码 -->
        <template v-if="pwdDialogType === 'login'">
          <view class="dialog-title">修改登录密码</view>
          <input v-model="changePwdForm.oldPwd" type="password" placeholder="请输入原密码" class="dialog-input"/>
          <input v-model="changePwdForm.newPwd" type="password" placeholder="请输入新密码（6-20位）" class="dialog-input"/>
          <input v-model="changePwdForm.confirmPwd" type="password" placeholder="请再次输入新密码" class="dialog-input"/>
        </template>

        <view class="dialog-btns">
          <text class="btn-cancel" @click="closePwdDialog">取消</text>
          <text class="btn-confirm" @click="handlePwdConfirm">确定</text>
        </view>
      </view>
    </view>

    <!-- 昵称修改弹窗 -->
    <view class="modal-mask" v-if="showNicknameDialog" @click="closeNicknameDialog">
      <view class="custom-dialog" @click.stop>
        <view class="dialog-title">修改昵称</view>
        <input v-model="tempNickname" type="text" placeholder="请输入新昵称（2-20字符）" maxlength="20" class="dialog-input"/>
        <view class="dialog-btns">
          <text class="btn-cancel" @click="closeNicknameDialog">取消</text>
          <text class="btn-confirm" @click="handleNicknameConfirm">确定</text>
        </view>
      </view>
    </view>

    <!-- 头像选择弹窗 -->
    <view class="modal-mask avatar-mask" v-if="showAvatarDialog" @click="showAvatarDialog = false">
      <view class="avatar-popup" @click.stop>
        <view class="popup-title">选择头像</view>
        <view class="avatar-options">
          <view class="avatar-option" @click="handleChooseFromAlbum">
            <text class="option-icon">🖼️</text>
            <text class="option-text">从相册选择</text>
          </view>
          <view class="avatar-option" @click="handleTakePhoto">
            <text class="option-icon">📷</text>
            <text class="option-text">拍照</text>
          </view>
        </view>
        <view class="popup-cancel" @click="showAvatarDialog = false">取消</view>
      </view>
    </view>

    <!-- 退出确认弹窗 -->
    <view class="modal-mask" v-if="showLogoutConfirm" @click="showLogoutConfirm = false">
      <view class="custom-dialog" @click.stop>
        <text class="dialog-title">退出登录</text>
        <text class="dialog-desc">确定要退出当前账号吗？</text>
        <view class="dialog-btns">
          <text class="btn-cancel" @click="showLogoutConfirm = false">取消</text>
          <text class="btn-confirm-danger" @click="handleLogout">退出</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      pwdDialogType: '',
      showPwdDialog: false,
      showNicknameDialog: false,
      showAvatarDialog: false,
      showLogoutConfirm: false,
      tempNickname: '',
      tradePwdForm: { oldPwd: '', newPwd: '', confirmPwd: '' },
      changePwdForm: { oldPwd: '', newPwd: '', confirmPwd: '' },
      userInfo: {
        avatar: '/static/default-avatar.png',
        nickname: '量化交易者',
        phone: '138****8888',
        uid: '1000001',
        vipLevel: 1,
        planType: 'personal_pro',
        expireDate: '2026-12-31',
        isPaused: false,
        riskLevel: '中等',
        hasTradePwd: true,
        pushEnabled: true,
        smsEnabled: false,
        email: '',
        isVerified: true
      },
      vipBenefits: ['策略跟随', '实时预警', '专属客服', '收益分析']
    }
  },
  computed: {
    levelName() {
      const map = { free: '免费版', personal_pro: '个人 Pro', institution: '机构定制' }
      return map[this.userInfo.planType] || '免费版'
    }
  },
  methods: {
    goPage(url) {
      uni.navigateTo({ url })
    },
    copyUid() {
      uni.setClipboardData({
        data: this.userInfo.uid,
        success: () => uni.showToast({ title: 'UID已复制', icon: 'success' })
      })
    },
    // 密码弹窗
    openPwdDialog(type) {
      this.showAvatarDialog = false
      this.showNicknameDialog = false
      this.pwdDialogType = type
      this.showPwdDialog = true
    },
    closePwdDialog() {
      this.showPwdDialog = false
      this.tradePwdForm = { oldPwd: '', newPwd: '', confirmPwd: '' }
      this.changePwdForm = { oldPwd: '', newPwd: '', confirmPwd: '' }
    },
    handlePwdConfirm() {
      if (this.pwdDialogType === 'trade') {
        this.handleTradePwdConfirm()
      } else {
        this.handleChangePwdConfirm()
      }
    },
    // 昵称弹窗
    handleEditNickname() {
      this.tempNickname = this.userInfo.nickname
      this.showPwdDialog = false
      this.showAvatarDialog = false
      this.showNicknameDialog = true
    },
    closeNicknameDialog() {
      this.showNicknameDialog = false
      this.tempNickname = ''
    },
    handleNicknameConfirm() {
      if (!this.tempNickname.trim() || this.tempNickname.trim().length < 2) {
        uni.showToast({ title: '昵称至少2个字符', icon: 'none' })
        return
      }
      this.userInfo.nickname = this.tempNickname.trim()
      this.closeNicknameDialog()
      uni.showToast({ title: '修改成功', icon: 'success' })
    },
    // 头像弹窗
    handleEditAvatar() {
      this.showPwdDialog = false
      this.showNicknameDialog = false
      this.showAvatarDialog = true
    },
    handleChooseFromAlbum() {
      uni.chooseImage({
        count: 1,
        sourceType: ['album'],
        success: (res) => {
          this.userInfo.avatar = res.tempFilePaths[0]
          this.showAvatarDialog = false
        }
      })
    },
    handleTakePhoto() {
      uni.chooseImage({
        count: 1,
        sourceType: ['camera'],
        success: (res) => {
          this.userInfo.avatar = res.tempFilePaths[0]
          this.showAvatarDialog = false
        }
      })
    },
    // 密码确认
    handleTradePwdConfirm() {
      const { oldPwd, newPwd, confirmPwd } = this.tradePwdForm
      if (this.userInfo.hasTradePwd && !oldPwd) {
        uni.showToast({ title: '请输入原密码', icon: 'none' })
        return
      }
      if (!newPwd || newPwd.length !== 6) {
        uni.showToast({ title: '密码须为6位数字', icon: 'none' })
        return
      }
      if (newPwd !== confirmPwd) {
        uni.showToast({ title: '两次密码不一致', icon: 'none' })
        return
      }
      this.userInfo.hasTradePwd = true
      this.closePwdDialog()
      uni.showToast({ title: '设置成功', icon: 'success' })
    },
    handleChangePwdConfirm() {
      const { oldPwd, newPwd, confirmPwd } = this.changePwdForm
      if (!oldPwd) {
        uni.showToast({ title: '请输入原密码', icon: 'none' })
        return
      }
      if (!newPwd || newPwd.length < 6) {
        uni.showToast({ title: '密码至少6位', icon: 'none' })
        return
      }
      if (newPwd !== confirmPwd) {
        uni.showToast({ title: '两次密码不一致', icon: 'none' })
        return
      }
      this.closePwdDialog()
      uni.showToast({ title: '修改成功', icon: 'success' })
    },
    // 其他设置
    handlePauseChange(e) {
      this.userInfo.isPaused = e.detail.value
      uni.showToast({ title: this.userInfo.isPaused ? '已暂停所有策略' : '已恢复策略交易', icon: 'success' })
    },
    handlePushChange(e) {
      this.userInfo.pushEnabled = e.detail.value
      uni.showToast({ title: this.userInfo.pushEnabled ? '已开启推送' : '已关闭推送', icon: 'success' })
    },
    handleSmsChange(e) {
      this.userInfo.smsEnabled = e.detail.value
      uni.showToast({ title: this.userInfo.smsEnabled ? '已开启短信' : '已关闭短信', icon: 'success' })
    },
    handleBindEmail() {
      if (this.userInfo.email) {
        uni.showModal({ title: '提示', content: '已绑定邮箱，是否更换？' })
      } else {
        uni.showToast({ title: '跳转绑定邮箱', icon: 'none' })
      }
    },
    handleRealNameAuth() {
      uni.showToast({ title: this.userInfo.isVerified ? '已完成实名认证' : '跳转实名认证', icon: 'none' })
    },
    handleLogout() {
      uni.showToast({ title: '已退出登录', icon: 'success' })
      setTimeout(() => uni.reLaunch({ url: '/pages/account/login' }), 1500)
    }
  }
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: linear-gradient(180deg, #e6f7ff 0%, #f5f7fa 100%);
  padding-bottom: 40rpx;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 0 40rpx;

  .avatar-wrapper {
    position: relative;
    margin-bottom: 20rpx;

    .avatar {
      width: 160rpx;
      height: 160rpx;
      border-radius: 80rpx;
      border: 4rpx solid #f0b429;
    }

    .edit-badge {
      position: absolute;
      bottom: 0;
      right: 0;
      width: 50rpx;
      height: 50rpx;
      background: linear-gradient(135deg, #f0b429 0%, #ffa500 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28rpx;
      border: 3rpx solid #fff;
    }
  }

  .avatar-tip {
    font-size: 26rpx;
    color: #999;
  }
}

.setting-section {
  margin: 30rpx;

  .section-title {
    font-size: 26rpx;
    color: #999;
    margin-bottom: 16rpx;
  }

  .setting-list {
    background: #ffffff;
    border-radius: 16rpx;
    overflow: hidden;
    box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
  }

  .setting-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 30rpx;
    border-bottom: 1px solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }

    .setting-label {
      font-size: 30rpx;
      color: #333;

      .sub-label {
        display: block;
        font-size: 22rpx;
        color: #999;
        margin-top: 6rpx;
      }
    }

    .setting-value {
      display: flex;
      align-items: center;
      gap: 16rpx;

      .value-text {
        font-size: 28rpx;
        color: #666;

        &.verified, &.bound {
          color: #52c41a;
        }

        &.uid {
          font-family: monospace;
        }
      }

      .copy-btn {
        font-size: 24rpx;
        color: #1890ff;
        background: #e6f7ff;
        padding: 6rpx 16rpx;
        border-radius: 8rpx;
      }

      .arrow {
        font-size: 32rpx;
        color: #ccc;
      }
    }
  }
}

.vip-card {
  background: linear-gradient(135deg, rgba(240, 180, 41, 0.2) 0%, rgba(255, 165, 0, 0.1) 100%);
  border-radius: 20rpx;
  padding: 30rpx;
  border: 1px solid rgba(240, 180, 41, 0.3);

  .vip-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;

    .vip-level {
      display: flex;
      align-items: center;
      gap: 12rpx;

      .level-icon {
        font-size: 40rpx;
      }

      .level-text {
        font-size: 36rpx;
        font-weight: bold;
        color: #f0b429;
      }
    }

    .vip-expire {
      display: flex;
      align-items: center;
      gap: 16rpx;
      font-size: 26rpx;
      color: #666;

      .renew-tag {
        background: linear-gradient(135deg, #f0b429 0%, #ffa500 100%);
        color: #1a1a2e;
        padding: 6rpx 16rpx;
        border-radius: 20rpx;
        font-size: 24rpx;
        font-weight: bold;
      }
    }
  }

  .vip-progress {
    margin-bottom: 20rpx;

    .progress-bar {
      height: 8rpx;
      background: rgba(0, 0, 0, 0.08);
      border-radius: 4rpx;
      margin-bottom: 12rpx;

      .progress-fill {
        height: 100%;
        background: linear-gradient(90deg, #f0b429 0%, #ffa500 100%);
        border-radius: 4rpx;
        transition: width 0.3s;
      }
    }

    .progress-text {
      font-size: 24rpx;
      color: #999;
    }
  }

  .vip-benefits {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;

    .benefit-tag {
      font-size: 22rpx;
      color: #f0b429;
      background: rgba(240, 180, 41, 0.15);
      padding: 8rpx 16rpx;
      border-radius: 8rpx;
    }
  }
}

.logout-section {
  margin: 60rpx 30rpx;

  .logout-btn {
    text-align: center;
    padding: 30rpx;
    background: #fff1f0;
    border-radius: 16rpx;
    border: 1px solid #ffa39e;

    text {
      font-size: 32rpx;
      color: #ff4d4f;
    }
  }
}

.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5); z-index: 999;
  display: flex; align-items: center; justify-content: center;
}
.modal-mask.avatar-mask {
  align-items: flex-end;
}

.custom-dialog {
  background: #fff;
  border-radius: 20rpx;
  padding: 40rpx;
  width: 560rpx;
  margin: 0 auto;
  box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.12);

  .dialog-title {
    text-align: center;
    font-size: 34rpx;
    color: #333;
    margin-bottom: 30rpx;
    font-weight: bold;
  }

  .dialog-desc {
    display: block;
    text-align: center;
    font-size: 28rpx;
    color: #666;
    margin-bottom: 30rpx;
    line-height: 1.6;
  }

  .dialog-input {
    width: 100%;
    height: 80rpx;
    padding: 0 20rpx;
    border: 1px solid #e8e8e8;
    border-radius: 12rpx;
    background: #f5f7fa;
    color: #333;
    font-size: 28rpx;
    margin-bottom: 20rpx;
    box-sizing: border-box;

    &::placeholder {
      color: #bbb;
    }
  }

  .dialog-btns {
    display: flex;
    justify-content: space-between;
    margin-top: 10rpx;

    .btn-cancel, .btn-confirm, .btn-confirm-danger {
      flex: 1;
      text-align: center;
      padding: 24rpx 0;
      font-size: 30rpx;
      border-radius: 12rpx;
    }

    .btn-cancel {
      color: #666;
      margin-right: 20rpx;
      background: #f5f5f5;
    }

    .btn-confirm {
      background: linear-gradient(135deg, #f0b429 0%, #ffa500 100%);
      color: #fff;
      font-weight: bold;
    }

    .btn-confirm-danger {
      background: #ff4d4f;
      color: #fff;
      font-weight: bold;
    }
  }
}

.avatar-popup {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 30rpx 30rpx 0 0;
  padding: 40rpx 30rpx;
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));

  .popup-title {
    text-align: center;
    font-size: 32rpx;
    color: #333;
    margin-bottom: 30rpx;
    font-weight: bold;
  }

  .avatar-options {
    display: flex;
    flex-direction: column;
    gap: 20rpx;
    margin-bottom: 30rpx;

    .avatar-option {
      display: flex;
      align-items: center;
      gap: 20rpx;
      padding: 30rpx;
      background: #f5f5f5;
      border-radius: 16rpx;

      .option-icon {
        font-size: 48rpx;
      }

      .option-text {
        font-size: 30rpx;
        color: #333;
      }
    }
  }

  .popup-cancel {
    text-align: center;
    padding: 30rpx;
    background: #f5f5f5;
    border-radius: 16rpx;
    font-size: 32rpx;
    color: #666;
  }
}
</style>
