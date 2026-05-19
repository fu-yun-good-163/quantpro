<template>
  <view class="faq-page">
    <!-- 状态栏 -->
    <view class="status-bar" :style="{height: statusBarHeight + 'px'}"></view>

    <!-- 顶部导航 -->
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="header-title">帮助中心</text>
      <view class="filter-btn" @click="showFilterPanel = true">
        <text class="filter-icon">☰</text>
        <text class="filter-label" v-if="selectedCategory !== 'all'">{{ currentCategoryName }}</text>
      </view>
    </view>

    <!-- 筛选浮层 -->
    <view class="filter-mask" v-if="showFilterPanel">
      <view class="filter-mask-bg" @click="showFilterPanel = false"></view>
      <view class="filter-panel">
        <view class="filter-panel-header">
          <text class="filter-panel-title">筛选分类</text>
          <view class="filter-close-btn" @click="showFilterPanel = false">
            <text>✕</text>
          </view>
        </view>
        <view class="filter-options">
          <view
            class="filter-option"
            v-for="cat in categories"
            :key="cat.id"
            :class="{active: selectedCategory === cat.id}"
            @click="selectCategory(cat.id)"
          >
            <text>{{ cat.name }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 搜索框 -->
    <view class="search-bar">
      <view class="search-input-wrap">
        <text class="search-icon">🔍</text>
        <input class="search-input" v-model="searchKeyword" placeholder="搜索问题关键词" @input="onSearch" />
        <text class="filter-active-tag" v-if="selectedCategory !== 'all'">{{ currentCategoryName }} ✕</text>
      </view>
    </view>

    <!-- FAQ列表 -->
    <scroll-view scroll-y class="list-scroll">
      <!-- 空搜索结果 -->
      <view class="empty-wrap" v-if="filteredList.length === 0">
        <text class="empty-icon">🔍</text>
        <text class="empty-text">暂无相关内容</text>
      </view>

      <!-- 问题折叠卡片 -->
      <view class="faq-list">
        <view class="faq-card" v-for="(item, idx) in filteredList" :key="idx">
          <view class="faq-question" @click="toggleExpand(idx)">
            <text class="question-text">{{ item.question }}</text>
            <text class="expand-icon" :class="{rotated: item.expanded}">▼</text>
          </view>
          <view class="faq-answer" v-if="item.expanded">
            <text class="answer-text">{{ item.answer }}</text>
          </view>
        </view>
      </view>

      <view style="height: 40rpx;"></view>
    </scroll-view>

    <!-- 底部联系客服 -->
    <view class="contact-bar">
      <view class="contact-btn" @click="goContact">
        <text>💬 联系客服</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      statusBarHeight: 44,
      searchKeyword: '',
      selectedCategory: 'all',
      showFilterPanel: false,
      categories: [
        { id: 'all', name: '全部' },
        { id: 'account', name: '账号相关' },
        { id: 'api', name: '接口相关' },
        { id: 'strategy', name: '策略相关' },
        { id: 'recharge', name: '充值提现' }
      ],
      faqList: [
        {
          category: 'account',
          question: '如何注册账号？',
          answer: '点击首页登录按钮，选择邮箱注册或使用交易所授权登录即可完成注册。',
          expanded: false
        },
        {
          category: 'account',
          question: '忘记密码怎么办？',
          answer: '在登录页面点击"忘记密码"，输入注册邮箱，通过验证码即可重置密码。',
          expanded: false
        },
        {
          category: 'account',
          question: '如何进行实名认证？',
          answer: '登录后在"我的"页面选择"实名认证"，上传身份证件照片即可完成Lv1认证。',
          expanded: false
        },
        {
          category: 'api',
          question: '如何绑定交易所API？',
          answer: '在"我的"页面进入"API管理"，点击"添加API"，按照指引创建交易所API并填入即可。',
          expanded: false
        },
        {
          category: 'api',
          question: 'API安全吗？',
          answer: '我们只请求"读取"权限，不包含"交易"和"提现"权限，您的资产完全安全。',
          expanded: false
        },
        {
          category: 'strategy',
          question: '什么是策略？',
          answer: '策略是一套预设的交易规则，系统会根据策略自动进行买卖操作。',
          expanded: false
        },
        {
          category: 'strategy',
          question: '如何运行策略？',
          answer: '在策略广场选择你喜欢的策略，点击"立即运行"，选择API和投入金额即可开始。',
          expanded: false
        },
        {
          category: 'strategy',
          question: '如何暂停策略？',
          answer: '在"我的策略"页面，点击策略卡片上的"暂停"按钮即可停止策略运行。',
          expanded: false
        },
        {
          category: 'recharge',
          question: '支持哪些充值方式？',
          answer: '目前支持USDT充值，包括TRC20、ERC20、BEP20三种网络。',
          expanded: false
        },
        {
          category: 'recharge',
          question: '充值多久到账？',
          answer: '正常情况下10分钟内到账，如超过30分钟未到账请联系客服处理。',
          expanded: false
        },
        {
          category: 'recharge',
          question: '如何提现？',
          answer: '在储值中心点击"提现"，输入提现地址和金额，通过安全验证后即可提现。',
          expanded: false
        }
      ]
    }
  },
  computed: {
    currentCategoryName() {
      const cat = this.categories.find(c => c.id === this.selectedCategory)
      return cat ? cat.name : ''
    },
    filteredList() {
      let list = this.faqList
      if (this.selectedCategory !== 'all') {
        list = list.filter(x => x.category === this.selectedCategory)
      }
      if (this.searchKeyword) {
        const kw = this.searchKeyword.toLowerCase()
        list = list.filter(x =>
          x.question.toLowerCase().includes(kw) ||
          x.answer.toLowerCase().includes(kw)
        )
      }
      return list
    }
  },
  onLoad() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    selectCategory(id) {
      this.selectedCategory = id
      this.showFilterPanel = false
    },
    onSearch() {
      // 实时搜索
    },
    toggleExpand(idx) {
      const item = this.filteredList[idx]
      if (item) {
        item.expanded = !item.expanded
      }
    },
    goContact() {
      uni.navigateTo({ url: '/pages/service/service/chat' })
    }
  }
}
</script>

<style scoped>
.faq-page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx; }
.status-bar { background: #f5f7fa; }
.header { background: #fff; padding: 20rpx 30rpx; display: flex; align-items: center; justify-content: space-between; border-bottom: 1rpx solid #eee; }
.header-title { font-size: 38rpx; font-weight: 700; color: #333; flex: 1; text-align: center; }
.back-btn { width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; }
.back-icon { font-size: 48rpx; color: #333; font-weight: 300; }

/* 右上角筛选按钮 */
.filter-btn {
  display: flex; align-items: center; gap: 8rpx;
  padding: 12rpx 20rpx; border-radius: 30rpx;
  background: #f5f5f5; border: 1rpx solid #e0e0e0;
  min-width: 60rpx; justify-content: center;
}
.filter-icon { font-size: 28rpx; color: #555; }
.filter-label { font-size: 20rpx; color: #f0b429; font-weight: 600; max-width: 100rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* 筛选浮层 */
.filter-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  z-index: 999;
  display: flex; align-items: flex-start; justify-content: flex-end;
}
.filter-mask-bg {
  position: absolute; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.4);
}
.filter-panel {
  position: relative; z-index: 1;
  background: #fff; width: 380rpx; min-height: 100vh;
  padding: 60rpx 30rpx 40rpx;
}
.filter-panel-header {
  display: flex; align-items: center; justify-content: space-between; margin-bottom: 36rpx;
}
.filter-panel-title { font-size: 30rpx; font-weight: 700; color: #333; }
.filter-close-btn {
  width: 52rpx; height: 52rpx; border-radius: 26rpx;
  background: #f0f0f0; display: flex; align-items: center; justify-content: center;
}
.filter-close-btn text { font-size: 24rpx; color: #666; }
.filter-options { display: flex; flex-direction: column; gap: 16rpx; }
.filter-option {
  padding: 22rpx 24rpx; border-radius: 14rpx;
  border: 2rpx solid #e8e8e8; background: #fff;
}
.filter-option text { font-size: 26rpx; color: #555; }
.filter-option.active { border-color: #f0b429; background: #fff8e6; }
.filter-option.active text { color: #f0b429; font-weight: 600; }

/* 搜索框 */
.search-bar { padding: 20rpx 30rpx; }
.search-input-wrap {
  display: flex; align-items: center; gap: 16rpx;
  background: #fff; border-radius: 30rpx; padding: 20rpx 30rpx;
  border: 1rpx solid #e8e8e8;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}
.search-icon { font-size: 28rpx; }
.search-input { flex: 1; font-size: 26rpx; color: #333; }
.search-input::placeholder { color: #bbb; }
.filter-active-tag {
  font-size: 20rpx; color: #f0b429; background: #fff8e6;
  border: 1rpx solid #f0b429; border-radius: 20rpx; padding: 4rpx 14rpx;
  flex-shrink: 0; white-space: nowrap;
}

/* 滚动区 */
.list-scroll { height: calc(100vh - 200rpx); }

/* 空状态 */
.empty-wrap {
  display: flex; flex-direction: column; align-items: center;
  padding: 120rpx 40rpx; gap: 20rpx;
}
.empty-icon { font-size: 80rpx; }
.empty-text { font-size: 28rpx; color: #bbb; }

/* FAQ列表 */
.faq-list { padding: 0 30rpx; }
.faq-card {
  background: #fff; border-radius: 16rpx; margin-bottom: 16rpx; overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.faq-question {
  display: flex; justify-content: space-between; align-items: center;
  padding: 28rpx 30rpx;
}
.question-text { flex: 1; font-size: 28rpx; color: #333; font-weight: 600; }
.expand-icon {
  width: 40rpx; height: 40rpx; display: flex; align-items: center; justify-content: center;
  background: #f5f5f5; border-radius: 50%; font-size: 20rpx; color: #aaa;
  transition: transform 0.3s;
}
.expand-icon.rotated { transform: rotate(180deg); }
.faq-answer {
  padding: 0 30rpx 28rpx; border-top: 1rpx solid #f0f0f0;
  background: #fafafa;
}
.answer-text {
  font-size: 24rpx; color: #666; line-height: 1.6; padding-top: 20rpx;
}

/* 底部联系 */
.contact-bar {
  position: fixed; bottom: 0; left: 0; right: 0;
  background: #fff; padding: 20rpx 30rpx; border-top: 1rpx solid #eee;
}
.contact-btn {
  padding: 24rpx 0; background: linear-gradient(135deg, #f0b429, #ff9a00);
  border-radius: 30rpx; text-align: center;
}
.contact-btn text { font-size: 28rpx; color: #fff; font-weight: 700; }
</style>
