<template>
  <view class="chat-page">
    <!-- 顶部导航 -->
    <view class="chat-header">
      <view class="header-left" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <view class="header-center">
        <text class="header-title">{{ chatInfo.title }}</text>
        <text class="header-status">{{ isOnline ? '在线' : '离线' }}</text>
      </view>
      <view class="header-right" @click="showMoreMenu = true">
        <text class="more-icon">⋯</text>
      </view>
    </view>

    <!-- 聊天内容区域 -->
    <scroll-view 
      scroll-y 
      class="chat-content" 
      :scroll-into-view="scrollToView"
      :scroll-with-animation="true"
    >
      <!-- 消息列表 -->
      <view class="message-list">
        <view 
          v-for="(msg, index) in messageList" 
          :key="index" 
          :id="'msg-' + index"
          class="message-item"
          :class="msg.type"
        >
          <!-- 时间标签 -->
          <view v-if="msg.showTime" class="time-tag">
            <text>{{ msg.time }}</text>
          </view>

          <!-- 机器人消息 -->
          <view v-if="msg.type === 'robot'" class="message-robot">
            <image class="msg-avatar" :src="chatInfo.avatar" mode="aspectFill"/>
            <view class="msg-content">
              <text class="msg-text">{{ msg.text }}</text>
            </view>
          </view>

          <!-- 用户消息 -->
          <view v-if="msg.type === 'user'" class="message-user">
            <view class="msg-content user-content">
              <text class="msg-text">{{ msg.text }}</text>
            </view>
            <image class="msg-avatar" src="/static/default-avatar.png" mode="aspectFill"/>
          </view>

          <!-- 快捷问题选项 -->
          <view v-if="msg.type === 'quick-questions'" class="quick-questions">
            <view class="quick-title">猜你想问</view>
            <view class="quick-options">
              <view 
                v-for="(option, idx) in msg.options" 
                :key="idx"
                class="quick-option"
                @click="selectQuickQuestion(option)"
              >
                <text>{{ option }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 猜你想问区域 -->
      <view class="guess-section" v-if="showGuess">
        <view class="guess-title">猜你想问</view>
        <view class="guess-options">
          <view 
            v-for="(item, index) in guessList" 
            :key="index"
            class="guess-option"
            @click="selectGuess(item)"
          >
            <text>{{ item }}</text>
          </view>
        </view>
      </view>
    </scroll-view>

    <!-- 底部输入区 -->
    <view class="input-area">
      <view class="input-row">
        <view class="input-left">
          <view class="icon-btn" @click="showQuickPhrases = true">
            <text>📝</text>
          </view>
          <input 
            class="chat-input" 
            v-model="inputText"
            placeholder="请输入您的问题..."
            @confirm="sendMessage"
          />
        </view>
        <view class="input-right">
          <view 
            class="send-btn" 
            :class="{ active: inputText.trim() }"
            @click="sendMessage"
          >
            <text>发送</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 快捷短语弹窗 -->
    <view class="popup-mask" v-if="showQuickPhrases" @click="showQuickPhrases = false">
      <view class="popup-content quick-phrases-popup" @click.stop>
        <view class="popup-header">
          <text class="popup-title">快捷短语</text>
          <text class="popup-close" @click="showQuickPhrases = false">✕</text>
        </view>
        <view class="quick-phrases-list">
          <view 
            v-for="(phrase, index) in quickPhrases" 
            :key="index"
            class="phrase-item"
            @click="insertPhrase(phrase)"
          >
            <text>{{ phrase }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 更多菜单 -->
    <view class="popup-mask" v-if="showMoreMenu" @click="showMoreMenu = false">
      <view class="popup-content more-popup" @click.stop>
        <view class="more-item" @click="goHistory">
          <text class="more-icon">📜</text>
          <text class="more-text">历史对话</text>
        </view>
        <view class="more-item" @click="clearChat">
          <text class="more-icon">🗑️</text>
          <text class="more-text">清空对话</text>
        </view>
        <view class="more-item" @click="goTemplates">
          <text class="more-icon">📋</text>
          <text class="more-text">客服模板</text>
        </view>
        <view class="more-item" @click="goQuickQuestions">
          <text class="more-icon">❓</text>
          <text class="more-text">快捷问题</text>
        </view>
        <view class="more-item" @click="transferToHuman">
          <text class="more-icon">👤</text>
          <text class="more-text">转人工客服</text>
        </view>
        <view class="more-item danger" @click="reportService">
          <text class="more-icon">⚠️</text>
          <text class="more-text">举报客服</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      chatId: '',
      chatInfo: {
        title: 'QuantPro智能客服',
        avatar: 'https://api.dicebear.com/7.x/bottts/svg?seed=service'
      },
      isOnline: true,
      inputText: '',
      messageList: [
        {
          type: 'robot',
          text: '您好！我是QuantPro智能客服，很高兴为您服务！请问有什么可以帮助您的？',
          showTime: true,
          time: '10:30'
        },
        {
          type: 'quick-questions',
          options: [
            '如何绑定交易所API？',
            '策略如何暂停？',
            '合作中心有什么服务？',
            '如何查看收益明细？'
          ]
        }
      ],
      scrollToView: '',
      showGuess: true,
      guessList: [
        '如何绑定交易所API？',
        '策略如何暂停？',
        '合作中心有什么服务？',
        '如何查看收益明细？'
      ],
      showQuickPhrases: false,
      quickPhrases: [
        '你好',
        '我想咨询一下',
        '谢谢',
        '好的，明白了',
        '请问还有其他问题吗？',
        '我已经解决，感谢'
      ],
      showMoreMenu: false
    }
  },
  onLoad(options) {
    if (options.id) {
      this.chatId = options.id
    }
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    sendMessage() {
      if (!this.inputText.trim()) {
        return
      }
      
      // 添加用户消息
      this.messageList.push({
        type: 'user',
        text: this.inputText
      })
      
      const userMsg = this.inputText
      this.inputText = ''
      
      // 模拟机器人回复
      setTimeout(() => {
        this.messageList.push({
          type: 'robot',
          text: this.getRobotReply(userMsg)
        })
        this.scrollToBottom()
      }, 1000)
      
      this.scrollToBottom()
    },
    getRobotReply(userMsg) {
      if (userMsg.includes('API') || userMsg.includes('绑定')) {
        return '绑定交易所API的步骤：\n1. 进入"我的" → "策略管理" → "API管理"\n2. 点击"新增API"\n3. 选择交易所，填写API Key和Secret\n4. 完成后即可使用该交易所的量化策略'
      } else if (userMsg.includes('暂停') || userMsg.includes('策略')) {
        return '您可以通过以下方式暂停策略：\n1. 在"我的"页面点击"一键暂停"按钮\n2. 进入"策略管理" → "风险控制"设置自动暂停条件\n3. 单独暂停某个跟随的策略'
      } else if (userMsg.includes('合作') || userMsg.includes('机构') || userMsg.includes('Pro') || userMsg.includes('VIP') || userMsg.includes('会员')) {
        return '合作中心为您提供两种合作方案：\n⭐ 个人版：免费使用或订阅个人 Pro（99 USDT/月），解锁更多策略\n🏢 机构定制版：适合专业交易者和机构，提供专属顾问、定制策略等深度服务\n\n如需了解详情，请进入「我的」→「合作中心」'
      } else if (userMsg.includes('收益') || userMsg.includes('明细')) {
        return '查看收益明细：\n1. 进入"我的"页面\n2. 点击"收益明细"\n3. 可查看每日、每周、每月的收益情况\n4. 支持导出收益报表'
      } else {
        return '感谢您的提问！我会尽快为您解答。您也可以点击"转人工客服"获取更专业的帮助。'
      }
    },
    selectQuickQuestion(option) {
      this.inputText = option
      this.sendMessage()
      this.showGuess = false
    },
    selectGuess(item) {
      this.inputText = item
      this.sendMessage()
      this.showGuess = false
    },
    insertPhrase(phrase) {
      this.inputText = phrase
      this.showQuickPhrases = false
    },
    scrollToBottom() {
      this.$nextTick(() => {
        const lastIndex = this.messageList.length - 1
        this.scrollToView = 'msg-' + lastIndex
      })
    },
    goHistory() {
      uni.navigateTo({
        url: '/pages/service/service/history'
      })
      this.showMoreMenu = false
    },
    clearChat() {
      uni.showModal({
        title: '清空对话',
        content: '确定要清空当前对话记录吗？',
        success: (res) => {
          if (res.confirm) {
            this.messageList = []
            this.showMoreMenu = false
            uni.showToast({
              title: '已清空',
              icon: 'success'
            })
          }
        }
      })
    },
    goTemplates() {
      uni.showToast({
        title: '客服模板开发中',
        icon: 'none'
      })
      this.showMoreMenu = false
    },
    goQuickQuestions() {
      uni.showToast({
        title: '快捷问题开发中',
        icon: 'none'
      })
      this.showMoreMenu = false
    },
    transferToHuman() {
      uni.showModal({
        title: '转人工客服',
        content: '即将为您接入人工客服，请稍候...',
        success: (res) => {
          if (res.confirm) {
            this.showMoreMenu = false
            this.isOnline = true
            this.chatInfo.title = '人工客服'
            this.messageList.push({
              type: 'robot',
              text: '已为您接入人工客服，客服专员将在1分钟内为您服务。',
              showTime: true,
              time: this.getCurrentTime()
            })
            this.scrollToBottom()
          }
        }
      })
    },
    reportService() {
      uni.showModal({
        title: '举报客服',
        content: '确定要举报当前客服吗？',
        success: (res) => {
          if (res.confirm) {
            this.showMoreMenu = false
            uni.showToast({
              title: '已提交举报',
              icon: 'success'
            })
          }
        }
      })
    },
    getCurrentTime() {
      const now = new Date()
      const hours = String(now.getHours()).padStart(2, '0')
      const minutes = String(now.getMinutes()).padStart(2, '0')
      return `${hours}:${minutes}`
    }
  }
}
</script>

<style scoped>
.chat-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

/* 顶部导航 */
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background: #fff;
  border-bottom: 1rpx solid #e8e8e8;
}

.header-left {
  width: 60rpx;
  display: flex;
  align-items: center;
}

.back-icon {
  font-size: 60rpx;
  color: #333;
}

.header-center {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.header-title {
  font-size: 32rpx;
  color: #333;
  font-weight: 600;
}

.header-status {
  font-size: 22rpx;
  color: #52c41a;
}

.header-right {
  width: 60rpx;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.more-icon {
  font-size: 48rpx;
  color: #333;
}

/* 聊天内容 */
.chat-content {
  flex: 1;
  overflow-y: auto;
  padding: 20rpx 30rpx;
}

.message-list {
  padding-bottom: 20rpx;
}

.message-item {
  margin-bottom: 30rpx;
}

.time-tag {
  text-align: center;
  margin-bottom: 20rpx;
}

.time-tag text {
  font-size: 22rpx;
  color: #999;
  padding: 8rpx 20rpx;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 20rpx;
}

/* 机器人消息 */
.message-robot {
  display: flex;
  gap: 20rpx;
}

.msg-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.msg-content {
  max-width: 480rpx;
  padding: 24rpx 28rpx;
  background: #fff;
  border-radius: 20rpx;
  border-top-left-radius: 4rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06);
}

.msg-text {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
}

/* 用户消息 */
.message-user {
  display: flex;
  gap: 20rpx;
  justify-content: flex-end;
}

.user-content {
  background: linear-gradient(135deg, #f0b429, #ff9a00);
  border-top-left-radius: 20rpx;
  border-top-right-radius: 4rpx;
}

.user-content .msg-text {
  color: #fff;
}

/* 快捷问题 */
.quick-questions {
  margin-top: 20rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 16rpx;
  border: 1rpx solid #e8e8e8;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06);
}

.quick-title {
  font-size: 24rpx;
  color: #666;
  margin-bottom: 16rpx;
}

.quick-options {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.quick-option {
  padding: 16rpx 24rpx;
  background: #f0f0f0;
  border-radius: 30rpx;
}

.quick-option text {
  font-size: 26rpx;
  color: #333;
}

/* 猜你想问 */
.guess-section {
  padding: 24rpx;
  background: #fff;
  border-radius: 16rpx;
  border: 1rpx solid #e8e8e8;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06);
}

.guess-title {
  font-size: 24rpx;
  color: #666;
  margin-bottom: 16rpx;
}

.guess-options {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.guess-option {
  padding: 16rpx 24rpx;
  background: #f0f0f0;
  border-radius: 30rpx;
}

.guess-option text {
  font-size: 26rpx;
  color: #333;
}

/* 输入区域 */
.input-area {
  background: #fff;
  padding: 20rpx 30rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  border-top: 1rpx solid #e8e8e8;
}

.input-row {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.input-left {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16rpx;
  background: #f5f5f5;
  border-radius: 40rpx;
  padding: 16rpx 24rpx;
}

.icon-btn {
  font-size: 36rpx;
}

.chat-input {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.input-right {
  flex-shrink: 0;
}

.send-btn {
  padding: 20rpx 40rpx;
  background: #e8e8e8;
  border-radius: 40rpx;
  transition: all 0.3s;
}

.send-btn.active {
  background: linear-gradient(135deg, #f0b429, #ff9a00);
}

.send-btn text {
  font-size: 26rpx;
  color: #999;
  font-weight: 600;
}

.send-btn.active text {
  color: #fff;
}

/* 弹窗遮罩 */
.popup-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.popup-content {
  background: #fff;
  border-radius: 24rpx;
  max-width: 580rpx;
  width: 90%;
  box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.1);
}

/* 快捷短语弹窗 */
.quick-phrases-popup {
  max-height: 600rpx;
}

.popup-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx;
  border-bottom: 1rpx solid #e8e8e8;
}

.popup-title {
  font-size: 32rpx;
  color: #333;
  font-weight: 600;
}

.popup-close {
  font-size: 36rpx;
  color: #999;
}

.quick-phrases-list {
  max-height: 450rpx;
  overflow-y: auto;
  padding: 10rpx;
}

.phrase-item {
  padding: 24rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.phrase-item:last-child {
  border-bottom: none;
}

.phrase-item text {
  font-size: 28rpx;
  color: #333;
}

/* 更多菜单弹窗 */
.more-popup {
  overflow: hidden;
}

.more-item {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.more-item:last-child {
  border-bottom: none;
}

.more-item.danger {
  color: #ff4d4f;
}

.more-icon {
  font-size: 36rpx;
}

.more-text {
  font-size: 28rpx;
  color: #333;
}

.more-item.danger .more-text {
  color: #ff4d4f;
}
</style>
