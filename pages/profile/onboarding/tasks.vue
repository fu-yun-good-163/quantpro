<template>
  <view class="tasks-page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">新手任务</text>
      <view class="header-right">
        <text class="progress-text">{{ completedCount }}/{{ totalCount }}</text>
      </view>
    </view>

    <!-- 进度卡片 -->
    <view class="progress-card">
      <view class="progress-bar-wrap">
        <view class="progress-bar-bg">
          <view class="progress-bar-fill" :style="{width: progressPercent + '%'}"></view>
        </view>
        <text class="progress-percent">{{ progressPercent }}%</text>
      </view>
      <text class="progress-desc">完成所有任务，领取丰厚奖励</text>
    </view>

    <!-- 奖励预览 -->
    <view class="reward-card">
      <text class="reward-title">任务奖励</text>
      <view class="reward-grid">
        <view class="reward-item" v-for="(item, idx) in rewards" :key="idx">
          <text class="reward-icon">{{ item.icon }}</text>
          <text class="reward-val">{{ item.val }}</text>
          <text class="reward-label">{{ item.label }}</text>
        </view>
      </view>
    </view>

    <!-- 任务列表 -->
    <scroll-view scroll-y class="list-scroll">
      <view class="section-title">
        <text>任务列表</text>
      </view>

      <view class="task-list">
        <view class="task-card" v-for="(task, idx) in tasks" :key="idx" :class="{completed: task.completed, locked: task.locked}" @click="onTaskClick(task)">
          <!-- 左侧状态图标 -->
          <view class="task-status">
            <view class="status-circle" v-if="task.completed">
              <text>✓</text>
            </view>
            <view class="status-circle locked-circle" v-else-if="task.locked">
              <text>🔒</text>
            </view>
            <view class="status-circle pending-circle" v-else></view>
          </view>

          <!-- 任务信息 -->
          <view class="task-info">
            <text class="task-name">{{ task.name }}</text>
            <text class="task-desc">{{ task.desc }}</text>
          </view>

          <!-- 右侧奖励和按钮 -->
          <view class="task-right">
            <text class="task-reward">+{{ task.reward }} USDT</text>
            <view class="task-btn" :class="{disabled: task.completed || task.locked}" v-if="!task.completed && !task.locked">
              <text>{{ task.claimed ? '已领取' : '去完成' }}</text>
            </view>
          </view>
        </view>
      </view>

      <view style="height: 40rpx;"></view>
    </scroll-view>

    <!-- 领取奖励弹窗 -->
    <view class="modal-mask" v-if="showRewardModal" @click="showRewardModal = false">
      <view class="reward-dialog" @click.stop>
        <text class="reward-icon-large">🎉</text>
        <text class="reward-title">恭喜完成任务！</text>
        <text class="reward-desc">您已获得 {{ selectedTask?.reward }} USDT 奖励</text>
        <view class="reward-btn" @click="claimReward">
          <text>立即领取</text>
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
      totalReward: 50,
      completedCount: 2,
      rewards: [
        { icon: '💰', val: '50', label: 'USDT' },
        { icon: '💎', icon2: '🎫', val: '7', label: '天Pro' },
        { icon: '🎯', val: '∞', label: '策略运行' }
      ],
      tasks: [
        {
          id: 1,
          name: '完成注册',
          desc: '完成手机号注册并登录',
          reward: 5,
          completed: true,
          claimed: true,
          locked: false,
          action: null
        },
        {
          id: 2,
          name: '绑定交易所',
          desc: '绑定至少一个交易所API',
          reward: 10,
          completed: true,
          claimed: true,
          locked: false,
          action: '/pages/profile/strategy/api-manage'
        },
        {
          id: 3,
          name: '运行第一个策略',
          desc: '从策略广场选择并运行一个策略',
          reward: 15,
          completed: false,
          claimed: false,
          locked: false,
          action: '/pages/strategy/strategy'
        },
        {
          id: 4,
          name: '完成实名认证',
          desc: '完成Lv1实名认证',
          reward: 10,
          completed: false,
          claimed: false,
          locked: false,
          action: '/pages/profile/account/kyc'
        },
        {
          id: 5,
          name: '首次充值',
          desc: '充值金额不少于100 USDT',
          reward: 10,
          completed: false,
          claimed: false,
          locked: false,
          action: '/pages/profile/recharge/index'
        }
      ],
      showRewardModal: false,
      selectedTask: null
    }
  },
  computed: {
    totalCount() { return this.tasks.length },
    progressPercent() {
      if (this.totalCount === 0) return 0
      return Math.round((this.completedCount / this.totalCount) * 100)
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
    onTaskClick(task) {
      if (task.locked) {
        uni.showToast({ title: '请先完成前置任务', icon: 'none' })
        return
      }
      if (task.completed) {
        uni.showToast({ title: '该任务已完成', icon: 'none' })
        return
      }
      if (task.claimed) {
        uni.showToast({ title: '奖励已领取', icon: 'none' })
        return
      }
      // 跳转到对应页面
      if (task.action) {
        uni.navigateTo({ url: task.action })
      } else {
        this.selectedTask = task
        this.showRewardModal = true
      }
    },
    claimReward() {
      if (!this.selectedTask) return
      this.selectedTask.completed = true
      this.selectedTask.claimed = true
      this.completedCount = this.tasks.filter(t => t.completed).length
      this.showRewardModal = false
      uni.showToast({ title: '奖励已到账', icon: 'success' })
    }
  }
}
</script>

<style scoped>
.tasks-page { min-height: 100vh; background: #f5f7fa; }
.status-bar { background: #fff; }
.header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 20rpx 30rpx; background: #fff; border-bottom: 1rpx solid #e8e8e8;
}
.header-title { font-size: 38rpx; font-weight: 700; color: #333; flex: 1; text-align: center; }
.back-btn { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.back-icon { font-size: 48rpx; color: #333; font-weight: 300; }
.header-right { display: flex; align-items: center; gap: 12rpx; }
.progress-text {
  padding: 10rpx 24rpx; background: rgba(240,180,41,0.12);
  border-radius: 20rpx; font-size: 24rpx; color: #d48806; font-weight: 600;
}

/* 进度卡 */
.progress-card {
  margin: 20rpx 30rpx; background: #fff; border-radius: 20rpx;
  padding: 30rpx; border: 1rpx solid #e8e8e8;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.progress-bar-wrap {
  display: flex; align-items: center; gap: 16rpx; margin-bottom: 12rpx;
}
.progress-bar-bg {
  flex: 1; height: 12rpx; background: #f0f0f0;
  border-radius: 6rpx; overflow: hidden;
}
.progress-bar-fill {
  height: 100%; background: linear-gradient(90deg, #f0b429, #ff9a00);
  border-radius: 6rpx; transition: width 0.3s;
}
.progress-percent {
  font-size: 28rpx; font-weight: 700; color: #f0b429;
  width: 70rpx; text-align: right;
}
.progress-desc { font-size: 24rpx; color: #999; }

/* 奖励卡 */
.reward-card {
  margin: 0 30rpx 30rpx;
  background: linear-gradient(135deg, #1e2a4a, #2a1e4a);
  border-radius: 20rpx; padding: 30rpx; border: 1rpx solid rgba(240,180,41,0.25);
}
.reward-title { font-size: 26rpx; color: #f0b429; font-weight: 600; display: block; margin-bottom: 20rpx; }
.reward-grid { display: flex; justify-content: space-around; }
.reward-item {
  display: flex; flex-direction: column; align-items: center; gap: 8rpx;
}
.reward-icon { font-size: 48rpx; }
.reward-val { font-size: 28rpx; font-weight: 700; color: #fff; }
.reward-label { font-size: 20rpx; color: rgba(255,255,255,0.6); }

/* 滚动区 */
.list-scroll { height: calc(100vh - 280rpx); }
.section-title {
  padding: 0 30rpx 20rpx; font-size: 28rpx; color: #333; font-weight: 700;
}

/* 任务列表 */
.task-list { padding: 0 30rpx; }
.task-card {
  display: flex; align-items: center; gap: 20rpx;
  background: #fff; border-radius: 20rpx; padding: 28rpx;
  margin-bottom: 16rpx; border: 1rpx solid #e8e8e8;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.task-card.completed { opacity: 0.6; }
.task-card.locked { opacity: 0.5; }

/* 状态圆圈 */
.task-status { flex-shrink: 0; }
.status-circle {
  width: 48rpx; height: 48rpx; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
}
.status-circle text { font-size: 24rpx; }
.task-card.completed .status-circle {
  background: #52c41a; color: #fff;
}
.task-card.completed .status-circle text { font-weight: 700; }
.task-card.locked .status-circle {
  background: #f0f0f0; color: #bbb;
}
.task-card:not(.completed):not(.locked) .status-circle.pending-circle {
  background: rgba(240,180,41,0.12); border: 3rpx solid #f0b429;
}

/* 任务信息 */
.task-info { flex: 1; }
.task-name { font-size: 28rpx; color: #333; font-weight: 600; display: block; margin-bottom: 6rpx; }
.task-desc { font-size: 22rpx; color: #999; }

/* 任务右侧 */
.task-right { display: flex; flex-direction: column; align-items: flex-end; gap: 12rpx; }
.task-reward {
  font-size: 26rpx; font-weight: 700; color: #f0b429;
}
.task-btn {
  padding: 12rpx 28rpx; background: linear-gradient(135deg, #f0b429, #ff9a00);
  border-radius: 20rpx;
}
.task-btn text { font-size: 24rpx; color: #fff; font-weight: 600; }
.task-btn.disabled {
  background: #f0f0f0; pointer-events: none;
}
.task-btn.disabled text { color: #bbb; font-weight: normal; }

/* 领取弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5); z-index: 999;
  display: flex; align-items: center; justify-content: center;
}
.reward-dialog {
  width: 520rpx; background: #fff; border-radius: 24rpx;
  padding: 60rpx 40rpx 50rpx; text-align: center;
  box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.12);
}
.reward-icon-large { font-size: 80rpx; display: block; margin-bottom: 20rpx; }
.reward-title {
  font-size: 32rpx; font-weight: 700; color: #333;
  display: block; margin-bottom: 12rpx;
}
.reward-desc {
  font-size: 24rpx; color: #888; display: block; margin-bottom: 40rpx; line-height: 1.5;
}
.reward-btn {
  padding: 24rpx 0; background: linear-gradient(135deg, #f0b429, #ff9a00);
  border-radius: 16rpx;
}
.reward-btn text { font-size: 28rpx; color: #fff; font-weight: 700; }
</style>
