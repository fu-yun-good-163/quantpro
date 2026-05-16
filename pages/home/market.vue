<template>
  <view class="market-page">

    <!-- 搜索框 -->
    <view class="search-wrap">
      <view class="search-box">
        <text class="search-icon">🔍</text>
        <input
          class="search-input"
          v-model="searchKey"
          placeholder="搜索币种，如 BTC、ETH"
          placeholder-style="color:#555"
          confirm-type="search"
        />
        <text v-if="searchKey" class="search-clear" @click="searchKey = ''">✕</text>
        <view class="search-btn" @click="doSearch">
          <text class="search-btn-text">搜索</text>
        </view>
      </view>
    </view>

    <!-- 排序表头（固定） -->
    <view class="market-header-row">
      <text class="mh-col">币种</text>
      <view class="mh-col center sort-col" @click="sortBy('price')">
        <text>最新价(USDT)</text>
        <text class="sort-icon">{{ sortField === 'price' ? (sortAsc ? '↑' : '↓') : '⇅' }}</text>
      </view>
      <view class="mh-col right sort-col" @click="sortBy('change')">
        <text>24H涨跌</text>
        <text class="sort-icon">{{ sortField === 'change' ? (sortAsc ? '↑' : '↓') : '⇅' }}</text>
      </view>
    </view>

    <!-- 列表内容 -->
    <scroll-view scroll-y class="scroll-content">
      <!-- 加载中 -->
      <view v-if="marketLoading" class="loading-wrap">
        <text class="loading-text">行情加载中...</text>
      </view>

      <!-- 无搜索结果 -->
      <view v-else-if="filteredList.length === 0" class="empty-wrap">
        <text class="empty-icon">🔎</text>
        <text class="empty-text">没有找到 "{{searchKey}}" 相关币种</text>
      </view>

      <!-- 数据列表 -->
      <view v-else>
        <view
          class="market-item"
          v-for="item in filteredList"
          :key="item.symbol"
        >
          <view class="market-left">
            <text class="market-symbol">{{item.symbol}}</text>
            <text class="market-volume">量 {{item.volume}}</text>
          </view>
          <text class="market-price">{{item.price}}</text>
          <view class="market-change" :class="item.change >= 0 ? 'up-bg' : 'down-bg'">
            <text>{{item.change >= 0 ? '+' : ''}}{{item.change}}%</text>
          </view>
        </view>

        <!-- 底部提示 -->
        <view class="list-bottom">
          <text class="list-bottom-text">共 {{filteredList.length}} 个币种 · 数据来源 Binance</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      marketList: [],
      marketLoading: true,
      searchKey: '',
      sortField: '',
      sortAsc: false
    }
  },
  computed: {
    filteredList() {
      let list = this.marketList
      if (this.searchKey.trim()) {
        const key = this.searchKey.trim().toUpperCase()
        list = list.filter(item => item.symbol.includes(key))
      }
      if (this.sortField) {
        list = [...list].sort((a, b) => {
          const va = parseFloat(a[this.sortField])
          const vb = parseFloat(b[this.sortField])
          return this.sortAsc ? va - vb : vb - va
        })
      }
      return list
    }
  },
  onLoad() {
    this.fetchMarket()
  },
  // 顶部右侧刷新按钮
  onNavigationBarButtonTap(e) {
    if (e.index === 0) {
      this.fetchMarket()
    }
  },
  methods: {
    doSearch() {
      // 搜索按钮点击，收起键盘即可（filteredList 是 computed 实时过滤）
      uni.hideKeyboard && uni.hideKeyboard()
    },
    sortBy(field) {
      if (this.sortField === field) {
        this.sortAsc = !this.sortAsc
      } else {
        this.sortField = field
        this.sortAsc = false
      }
    },
    fetchMarket() {
      this.marketLoading = true
      uni.showNavigationBarLoading()
      const symbols = [
        'BTCUSDT','ETHUSDT','BNBUSDT','SOLUSDT','XRPUSDT',
        'DOGEUSDT','ADAUSDT','AVAXUSDT','SHIBUSDT','DOTUSDT',
        'LINKUSDT','MATICUSDT','LTCUSDT','UNIUSDT','ATOMUSDT',
        'XLMUSDT','ETCUSDT','VETUSDT','FILUSDT','TRXUSDT',
        'APTUSDT','ARBUSDT','OPUSDT','NEARUSDT','INJUSDT',
        'SUIUSDT','RUNEUSDT','STXUSDT','ORDIUSDT','WLDUSDT',
        'GALAUSDT','SANDUSDT','MANAUSDT','AXSUSDT','APEUSDT',
        'FTMUSDT','CRVUSDT','AAVEUSDT','COMPUSDT','MKRUSDT',
        'SNXUSDT','LDOUSDT','RPLUSDT','GMXUSDT','DGBUSDT',
        'ZILUSDT','KAVAUSDT','BANDUSDT','SKLUSDT','ANKRUSDT'
      ]
      const symbolsParam = JSON.stringify(symbols)
      uni.request({
        url: `https://data-api.binance.vision/api/v3/ticker/24hr?symbols=${encodeURIComponent(symbolsParam)}`,
        method: 'GET',
        success: (res) => {
          if (res.statusCode === 200 && Array.isArray(res.data)) {
            this.marketList = res.data.map(item => ({
              symbol: item.symbol.replace('USDT', ''),
              price: parseFloat(item.lastPrice).toFixed(2),
              change: parseFloat(item.priceChangePercent).toFixed(2),
              volume: (parseFloat(item.quoteVolume) / 1e8).toFixed(2) + '亿'
            }))
          } else {
            uni.showToast({ title: '行情数据异常', icon: 'none' })
          }
          this.marketLoading = false
          uni.hideNavigationBarLoading()
        },
        fail: () => {
          uni.showToast({ title: '行情获取失败', icon: 'none' })
          this.marketLoading = false
          uni.hideNavigationBarLoading()
        }
      })
    }
  }
}
</script>

<style scoped>
.market-page { min-height: 100vh; background: #f5f7fa; color: #333; display: flex; flex-direction: column; }

/* 搜索框 */
.search-wrap { padding: 24rpx 30rpx; background: #fff; flex-shrink: 0; border-bottom: 1rpx solid #e8e8e8; }
.search-box {
  display: flex; align-items: center;
  background: #f5f5f5; border-radius: 16rpx;
  padding: 16rpx 20rpx; gap: 14rpx;
}
.search-icon { font-size: 26rpx; color: #999; flex-shrink: 0; }
.search-input { flex: 1; font-size: 28rpx; color: #333; background: transparent; height: 44rpx; }
.search-clear { font-size: 26rpx; color: #999; padding: 0 8rpx; flex-shrink: 0; }
.search-btn {
  background: #1890ff; border-radius: 10rpx;
  padding: 10rpx 24rpx; flex-shrink: 0;
}
.search-btn-text { font-size: 26rpx; color: #fff; font-weight: 600; }

/* 表头 */
.market-header-row {
  display: flex; padding: 18rpx 30rpx;
  border-top: 1rpx solid #e8e8e8;
  border-bottom: 1rpx solid #e8e8e8;
  font-size: 24rpx; color: #666;
  background: #fff; flex-shrink: 0;
}
.mh-col { flex: 1; }
.mh-col.center { text-align: center; }
.mh-col.right { text-align: right; }
.sort-col { display: flex; align-items: center; gap: 6rpx; }
.mh-col.center.sort-col { justify-content: center; }
.mh-col.right.sort-col { justify-content: flex-end; }
.sort-icon { font-size: 20rpx; color: #1890ff; }

/* 滚动列表 */
.scroll-content { flex: 1; height: calc(100vh - 260rpx); background: #f5f7fa; }
.loading-wrap { padding: 100rpx 0; display: flex; justify-content: center; }
.loading-text { color: #999; font-size: 28rpx; }
.empty-wrap { padding: 100rpx 0; display: flex; flex-direction: column; align-items: center; gap: 24rpx; }
.empty-icon { font-size: 80rpx; }
.empty-text { font-size: 28rpx; color: #999; }

.market-item {
  display: flex; align-items: center;
  padding: 26rpx 30rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}
.market-item:active { background: #fafafa; }
.market-left { flex: 1; display: flex; flex-direction: column; }
.market-symbol { font-size: 30rpx; font-weight: 600; color: #333; }
.market-volume { font-size: 22rpx; color: #999; margin-top: 6rpx; }
.market-price { flex: 1; text-align: center; font-size: 28rpx; color: #333; font-weight: 500; }
.market-change {
  width: 160rpx; text-align: center;
  padding: 10rpx 0; border-radius: 10rpx;
  font-size: 26rpx; font-weight: 600;
}
.up-bg { background: #e6f7ff; color: #52c41a; }
.down-bg { background: #fff1f0; color: #ff4d4f; }

/* 底部 */
.list-bottom { padding: 40rpx 0 80rpx; display: flex; justify-content: center; }
.list-bottom-text { font-size: 22rpx; color: #999; }
</style>

