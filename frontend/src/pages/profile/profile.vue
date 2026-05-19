<template>
  <view class="profile-page">
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部栏：左边"我的" + 右边客服 -->
    <view class="top-bar">
      <text class="top-title">我的</text>
      <view class="service-btn" @click="goPage('/pages/service/message/list')">
        <text class="service-icon">🎧</text>
        <text class="service-text">客服</text>
      </view>
    </view>

    <!-- ===== 已登录 ===== -->
    <block v-if="isLogin">

      <!-- 用户信息区：整块点击进账号设置 -->
      <view class="user-header" @click="goPage('/pages/profile/account/settings')">
        <view class="avatar-wrap">
          <image v-if="userInfo.avatar && userInfo.avatar.startsWith('http')" class="avatar" :src="userInfo.avatar" mode="aspectFill"/>
          <text v-else class="avatar-emoji">{{ userInfo.avatar || '👤' }}</text>
          <view class="avatar-edit"><text class="avatar-edit-icon">📷</text></view>
        </view>
        <view class="user-info">
          <view class="user-name-row">
            <text class="user-name">{{userInfo.nickname}}</text>
            <view class="tag pro-tag" v-if="userInfo.isVip"><text>Pro</text></view>
            <view class="tag auth-tag" v-if="userInfo.authStatus === 2"><text>已认证</text></view>
          </view>
          <text class="user-uid">UID：{{userInfo.uid}}</text>
          <text class="user-expire" v-if="userInfo.isVip">Pro 到期：{{userInfo.expireDate}}</text>
        </view>
        <text class="user-arrow">›</text>
      </view>

      <!-- 资产概览卡片 -->
      <view class="asset-card">
        <view class="asset-row">
          <view class="asset-item" @click="goPage('/pages/profile/assets/profit-detail')">
            <text class="asset-val">¥{{userInfo.totalAsset}}</text>
            <text class="asset-label">总资产</text>
          </view>
          <view class="asset-divider"></view>
          <view class="asset-item" @click="goPage('/pages/profile/assets/profit-detail')">
            <text class="asset-val" :class="userInfo.profitRate >= 0 ? 'up' : 'down'">
              {{userInfo.profitRate >= 0 ? '+' : ''}}{{userInfo.profitRate}}%
            </text>
            <text class="asset-label">总收益率</text>
          </view>
          <view class="asset-divider"></view>
          <view class="asset-item" @click="goPage('/pages/profile/assets/trade-records')">
            <text class="asset-val">{{ userInfo.tradeCount || 0 }}</text>
            <text class="asset-label">交易记录</text>
          </view>
        </view>
        <view class="asset-today">
          <text class="asset-today-label">今日盈亏</text>
          <text class="asset-today-val" :class="userInfo.todayProfit >= 0 ? 'up' : 'down'">
            {{userInfo.todayProfit >= 0 ? '+' : ''}}¥{{userInfo.todayProfit}}
            （{{userInfo.todayRate >= 0 ? '+' : ''}}{{userInfo.todayRate}}%）
          </text>
        </view>
        <view class="asset-btns">
          <view class="asset-btn primary" @click="goPage('/pages/profile/assets/profit-detail')">
            <text>📊 查看明细</text>
          </view>
          <view class="asset-btn danger" @click="showPauseModal = true">
            <text>⏸️ 一键暂停</text>
          </view>
        </view>
      </view>

      <!-- 新手任务横条（完成前显示） -->
      <view class="onboarding-bar" v-if="showOnboarding" @click="goPage('/pages/profile/onboarding/tasks')">
        <text class="onboarding-icon">⚡</text>
        <view class="onboarding-info">
          <text class="onboarding-title">新手任务</text>
          <text class="onboarding-desc">完成 {{onboardingDone}}/{{onboardingTotal}}，领取奖励</text>
        </view>
        <view class="onboarding-progress">
          <view class="onboarding-bar-bg">
            <view class="onboarding-bar-fill" :style="{width: (onboardingDone/onboardingTotal*100) + '%'}"></view>
          </view>
        </view>
        <text class="onboarding-arrow">›</text>
      </view>

      <!-- 分组功能列表 -->
      <view class="menu-section" v-for="group in menuGroups" :key="group.title">
        <view class="section-header">
          <text class="section-title">{{group.title}}</text>
        </view>
        <view class="menu-list">
          <view
            class="menu-row"
            v-for="item in group.items"
            :key="item.name"
            @click="onMenuClick(item)"
          >
            <view class="menu-icon-wrap" :style="{background: item.color}">
              <text class="menu-icon-text">{{item.icon}}</text>
            </view>
            <view class="menu-content">
              <text class="menu-title" :class="item.danger ? 'danger-text' : ''">{{item.name}}</text>
              <text class="menu-desc" v-if="item.desc">{{item.desc}}</text>
            </view>
            <text v-if="item.version" class="menu-version">{{item.version}}</text>
            <text v-else class="menu-arrow">›</text>
          </view>
        </view>
      </view>

    </block>

    <!-- ===== 未登录 ===== -->
    <block v-else>
      <view class="no-login-area">
        <view class="no-login-avatar">
          <text class="no-login-icon">👤</text>
        </view>
        <text class="no-login-tip">登录后解锁全部功能</text>
        <view class="login-btn" @click="goPage('/pages/profile/account/login')">
          <text class="login-btn-text">立即登录 / 注册</text>
        </view>
      </view>
      <!-- 未登录置灰列表 -->
      <view class="menu-section" v-for="group in menuGroups" :key="group.title">
        <view class="section-header">
          <text class="section-title">{{group.title}}</text>
        </view>
        <view class="menu-list">
          <view class="menu-row disabled-row" v-for="item in group.items" :key="item.name" @click="tipLogin">
            <view class="menu-icon-wrap" :style="{background: item.color, opacity: 0.3}">
              <text class="menu-icon-text">{{item.icon}}</text>
            </view>
            <view class="menu-content">
              <text class="menu-title" style="color:#555">{{item.name}}</text>
            </view>
            <text class="menu-arrow" style="color:#333">›</text>
          </view>
        </view>
      </view>
    </block>

    <!-- 一键暂停确认弹窗 -->
    <view class="modal-mask" v-if="showPauseModal" @click="showPauseModal = false">
      <view class="modal-dialog" @click.stop>
        <text class="dialog-title">确认暂停所有策略？</text>
        <text class="dialog-desc">暂停后所有跟随策略将停止自动交易，当前持仓不受影响</text>
        <view class="dialog-btns">
          <view class="dialog-btn cancel" @click="showPauseModal = false"><text>取消</text></view>
          <view class="dialog-btn confirm-warn" @click="doPause"><text>确认暂停</text></view>
        </view>
      </view>
    </view>

    <!-- 退出登录确认弹窗 -->
    <view class="modal-mask" v-if="showLogoutModal" @click="showLogoutModal = false">
      <view class="modal-dialog" @click.stop>
        <text class="dialog-title">确认退出登录？</text>
        <text class="dialog-desc">退出后需重新登录才能使用核心功能</text>
        <view class="dialog-btns">
          <view class="dialog-btn cancel" @click="showLogoutModal = false"><text>取消</text></view>
          <view class="dialog-btn confirm" @click="doLogout"><text>退出</text></view>
        </view>
      </view>
    </view>

  </view>
</template>

<script>
import Auth from '@/utils/auth.js'

export default {
  data() {
    return {
      statusBarHeight: 44,
      isLogin: false,  // 默认未登录，onShow 时从 Auth 读取真实状态
      showPauseModal: false,
      showLogoutModal: false,
      showOnboarding: true,
      onboardingDone: 2,
      onboardingTotal: 5,
      userInfo: {
        avatar: 'https://api.dicebear.com/7.x/adventurer/svg?seed=quantpro',
        nickname: 'QuantPro用户',
        uid: '10086001',
        isVip: true,
        authStatus: 2,
        expireDate: '2026-12-31',
        totalAsset: '128,560',
        profitRate: 18.6,
        strategyCount: 5,
        todayProfit: 320,
        todayRate: 0.25
      },
      menuGroups: []
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
    this.initMenuGroups()
  },
  // 每次切换到该页面时都重新检查登录状态
  onShow() {
    this.isLogin = Auth.isLoggedIn()
    // 完整替换用户信息，不用合并，避免残留旧数据
    const cachedUser = Auth.getUserInfo()
    if (cachedUser) {
      this.userInfo = cachedUser
    } else {
      this.isLogin = false
    }
    this.updateAuthDesc()
  },
  methods: {
    getAuthDesc() {
      const status = this.userInfo.authStatus
      if (status === 2) return '已通过认证'
      if (status === 1) return '审核中'
      if (status === 3) return '认证未通过'
      return '未认证，点击去认证'
    },
    initMenuGroups() {
      this.menuGroups = [
        {
          title: '策略管理',
          items: [
            {
              name: 'API 管理',
              icon: '🔑',
              color: 'linear-gradient(135deg,#f093fb,#f5576c)',
              path: '/pages/profile/strategy/api-manage',
              desc: `已绑定 3 个交易所`
            },
            {
              name: '异常保护',
              icon: '🛡️',
              color: 'linear-gradient(135deg,#52c41a,#389e0d)',
              path: '/pages/profile/strategy/risk-control',
              desc: '服务异常自动保护'
            }
          ]
        },
        {
          title: '资产账单',
          items: [
            {
              name: '电子账单',
              icon: '📋',
              color: 'linear-gradient(135deg,#fa709a,#fee140)',
              path: '/pages/profile/assets/bills',
              desc: '收益明细 · 交易记录 · 充值历史'
            }
          ]
        },
        {
          title: '合作',
          items: [
            {
              name: '合作中心',
              icon: '🤝',
              color: 'linear-gradient(135deg,#1890ff,#096dd9)',
              path: '/pages/profile/vip/index',
              desc: '升级套餐 · 机构定制'
            }
          ]
        },
        {
          title: '账户安全',
          items: [
            {
              name: '实名认证',
              icon: '🪪',
              color: 'linear-gradient(135deg,#13c2c2,#08979c)',
              path: '/pages/profile/account/kyc',
              desc: ''
            },
            {
              name: '账户设置',
              icon: '⚙️',
              color: 'linear-gradient(135deg,#722ed1,#531dab)',
              path: '/pages/profile/account/settings',
              desc: '修改密码 · 通知设置'
            }
          ]
        },
        {
          title: '帮助',
          items: [
            {
              name: '帮助中心',
              icon: '❓',
              color: 'linear-gradient(135deg,#a18cd1,#fbc2eb)',
              path: '/pages/profile/system/faq'
            },
            {
              name: '关于我们',
              icon: 'ℹ️',
              color: 'linear-gradient(135deg,#373b44,#4286f4)',
              path: '/pages/profile/system/about',
              version: 'v1.0.0'
            },
            {
              name: '退出登录',
              icon: '🚪',
              color: 'linear-gradient(135deg,#ff4d4f,#cf1322)',
              danger: true,
              path: null
            }
          ]
        }
      ]
      this.updateAuthDesc()
    },
    updateAuthDesc() {
      const authGroup = this.menuGroups.find(g => g.title === '账户安全')
      if (authGroup) {
        const authItem = authGroup.items.find(i => i.name === '实名认证')
        if (authItem) {
          authItem.desc = this.getAuthDesc()
        }
      }
    },
    onMenuClick(item) {
      if (!item.path) {
        // path 为 null 的特殊项：退出登录
        this.showLogoutModal = true
        return
      }
      this.goPage(item.path)
    },
    goPage(path) {
      uni.navigateTo({ url: path })
    },
    handleLogin() {
      uni.navigateTo({
        url: '/pages/profile/account/login',
        fail: () => {
          uni.showToast({ title: '页面跳转失败', icon: 'none' })
        }
      })
    },
    tipLogin() {
      uni.showToast({ title: '请先登录', icon: 'none' })
    },
    doPause() {
      this.showPauseModal = false
      uni.showToast({ title: '已暂停所有策略', icon: 'success' })
    },
    doLogout() {
      Auth.logout()
      this.isLogin = false
      this.showLogoutModal = false
      uni.showToast({ title: '已退出登录', icon: 'success' })
    }
  }
}
</script>

<style scoped>
.profile-page { min-height: 100vh; background: #f5f7fa; color: #333; padding-bottom: 60rpx; }
.status-bar { background: #ffffff; }

/* 顶部栏 */
.top-bar {
  display: flex; justify-content: space-between; align-items: center;
  padding: 20rpx 30rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #e8e8e8;
}
.top-title {
  font-size: 40rpx; font-weight: 700; color: #1890ff;
}
.service-btn {
  display: flex; align-items: center; gap: 8rpx;
  background: #ffffff;
  border: 1rpx solid #e8e8e8;
  border-radius: 30rpx; padding: 12rpx 24rpx;
}
.service-icon { font-size: 28rpx; }
.service-text { font-size: 24rpx; color: #666; }

/* 用户信息区 */
.user-header {
  display: flex; align-items: center; gap: 24rpx;
  padding: 24rpx 30rpx 28rpx;
  background: linear-gradient(180deg, #ffffff, #f8f9fa);
  border-bottom: 1rpx solid #e8e8e8;
}
.avatar-wrap { position: relative; flex-shrink: 0; }
.avatar { width: 120rpx; height: 120rpx; border-radius: 50%; border: 3rpx solid #1890ff; display: block; }
.avatar-emoji { width: 120rpx; height: 120rpx; border-radius: 50%; border: 3rpx solid #1890ff; display: flex; align-items: center; justify-content: center; font-size: 64rpx; background: #f0f5ff; }
.avatar-edit {
  position: absolute; bottom: 0; right: 0;
  width: 36rpx; height: 36rpx; background: #1890ff;
  border-radius: 50%; display: flex; align-items: center; justify-content: center;
}
.avatar-edit-icon { font-size: 20rpx; }
.user-info { flex: 1; }
.user-name-row { display: flex; align-items: center; gap: 12rpx; margin-bottom: 8rpx; }
.user-name { font-size: 34rpx; font-weight: 700; color: #333; }
.tag { padding: 4rpx 14rpx; border-radius: 20rpx; }
.pro-tag { background: linear-gradient(135deg,#1890ff,#40a9ff); }
.pro-tag text { font-size: 20rpx; color: #fff; font-weight: 700; }
.auth-tag { background: #f6ffed; border: 1rpx solid #b7eb8f; }
.auth-tag text { font-size: 20rpx; color: #52c41a; }
.user-uid { font-size: 24rpx; color: #999; display: block; margin-bottom: 4rpx; }
.user-expire { font-size: 22rpx; color: #1890ff; display: block; }
.user-arrow { font-size: 40rpx; color: #ccc; flex-shrink: 0; }

/* 资产卡片 */
.asset-card {
  margin: 0 30rpx 24rpx;
  background: #ffffff;
  border-radius: 24rpx;
  padding: 30rpx;
  border: 1rpx solid #e8e8e8;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.asset-row { display: flex; align-items: center; margin-bottom: 20rpx; }
.asset-item { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8rpx; }
.asset-divider { width: 1rpx; height: 60rpx; background: #e8e8e8; flex-shrink: 0; }
.asset-val { font-size: 34rpx; font-weight: 700; color: #333; }
.asset-val.up { color: #52c41a; }
.asset-val.down { color: #ff4d4f; }
.rank-val { color: #1890ff; }
.asset-label { font-size: 22rpx; color: #999; }
.asset-today {
  display: flex; align-items: center; gap: 16rpx;
  padding: 16rpx 0;
  border-top: 1rpx solid #f0f0f0;
  border-bottom: 1rpx solid #f0f0f0;
  margin-bottom: 20rpx;
}
.asset-today-label { font-size: 24rpx; color: #999; }
.asset-today-val { font-size: 26rpx; font-weight: 600; }
.asset-btns { display: flex; gap: 20rpx; }
.asset-btn {
  flex: 1; padding: 20rpx 0;
  border-radius: 14rpx; text-align: center;
  font-size: 26rpx; font-weight: 600;
}
.asset-btn text { color: #fff; }
.asset-btn.primary { background: #1890ff; }
.asset-btn.primary text { color: #fff; }
.asset-btn.danger { background: #fff1f0; border: 1rpx solid #ffa39e; }
.asset-btn.danger text { color: #ff4d4f; }

/* 新手任务横条 */
.onboarding-bar {
  display: flex; align-items: center; gap: 16rpx;
  margin: 0 30rpx 24rpx;
  background: #fff7e6;
  border: 1rpx solid #ffd591;
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
}
.onboarding-icon { font-size: 32rpx; flex-shrink: 0; }
.onboarding-info { flex: 1; }
.onboarding-title { font-size: 26rpx; color: #faad14; display: block; font-weight: 600; }
.onboarding-desc { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.onboarding-progress { width: 120rpx; flex-shrink: 0; }
.onboarding-bar-bg { height: 8rpx; background: #ffd591; border-radius: 4rpx; }
.onboarding-bar-fill { height: 8rpx; background: #faad14; border-radius: 4rpx; }
.onboarding-arrow { font-size: 36rpx; color: #faad14; flex-shrink: 0; }

/* 分组列表 */
.menu-section { margin: 0 30rpx 20rpx; }
.section-header { padding: 16rpx 4rpx 12rpx; }
.section-title { font-size: 24rpx; color: #999; letter-spacing: 2rpx; }
.menu-list { background: #ffffff; border-radius: 20rpx; overflow: hidden; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.menu-row {
  display: flex; align-items: center; gap: 24rpx;
  padding: 28rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.menu-row:last-child { border-bottom: none; }
.menu-icon-wrap {
  width: 72rpx; height: 72rpx; border-radius: 18rpx;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.menu-icon-text { font-size: 36rpx; }
.menu-content { flex: 1; }
.menu-title { font-size: 28rpx; color: #333; display: block; }
.menu-desc { font-size: 22rpx; color: #999; display: block; margin-top: 6rpx; }
.danger-text { color: #ff4d4f; }
.menu-arrow { font-size: 36rpx; color: #ccc; }
.menu-version { font-size: 26rpx; color: #999; }
.disabled-row { opacity: 0.4; }

/* 未登录 */
.no-login-area {
  display: flex; flex-direction: column; align-items: center;
  padding: 80rpx 30rpx 40rpx;
}
.no-login-avatar {
  width: 140rpx; height: 140rpx; background: #ffffff;
  border-radius: 50%; display: flex; align-items: center;
  justify-content: center; margin-bottom: 24rpx;
}
.no-login-icon { font-size: 80rpx; }
.no-login-tip { font-size: 28rpx; color: #999; margin-bottom: 40rpx; }
.login-btn { background: #1890ff; border-radius: 50rpx; padding: 24rpx 80rpx; }
.login-btn-text { font-size: 30rpx; color: #fff; font-weight: 700; }

/* 弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.6); z-index: 999;
  display: flex; align-items: center; justify-content: center;
}
.modal-dialog {
  width: 580rpx; background: #ffffff; border-radius: 24rpx;
  padding: 50rpx 40rpx 40rpx;
}
.dialog-title { display: block; font-size: 32rpx; font-weight: 700; color: #333; text-align: center; margin-bottom: 16rpx; }
.dialog-desc { display: block; font-size: 26rpx; color: #666; text-align: center; margin-bottom: 40rpx; line-height: 1.6; }
.dialog-btns { display: flex; gap: 20rpx; }
.dialog-btn { flex: 1; padding: 26rpx 0; border-radius: 14rpx; text-align: center; font-size: 28rpx; font-weight: 600; }
.dialog-btn text { display: block; }
.dialog-btn.cancel { background: #f5f5f5; }
.dialog-btn.cancel text { color: #666; }
.dialog-btn.confirm { background: #ff4d4f; }
.dialog-btn.confirm text { color: #fff; }
.dialog-btn.confirm-warn { background: #faad14; }
.dialog-btn.confirm-warn text { color: #fff; font-weight: 700; }
</style>
