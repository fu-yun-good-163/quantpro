<template>
  <div class="orders-list">
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><Document /></el-icon>
          交易记录
        </span>
      </div>
      <div class="card-body">
        <div class="toolbar">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索用户ID/交易对"
            style="width: 240px"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="searchForm.exchange" placeholder="全部交易所" style="width: 120px" clearable>
            <el-option label="OKX" value="okx" />
            <el-option label="Binance" value="binance" />
            <el-option label="Bybit" value="bybit" />
          </el-select>
          <el-select v-model="searchForm.side" placeholder="买/卖方向" style="width: 120px" clearable>
            <el-option label="买入" value="buy" />
            <el-option label="卖出" value="sell" />
          </el-select>
          <el-select v-model="searchForm.status" placeholder="全部状态" style="width: 120px" clearable>
            <el-option label="已成交" value="filled" />
            <el-option label="部分成交" value="partial" />
            <el-option label="已撤销" value="cancelled" />
          </el-select>
          <div class="toolbar-right">
            <el-button size="small">
              <el-icon><Download /></el-icon> 导出
            </el-button>
          </div>
        </div>
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column label="用户" width="160">
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-avatar">{{ row.userName?.charAt(0) }}</div>
                <span style="margin-left: 8px;">{{ row.userUid }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="symbol" label="交易对" width="120">
            <template #default="{ row }">
              <span style="font-weight: 600;">{{ row.symbol }}</span>
            </template>
          </el-table-column>
          <el-table-column label="方向" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.side === 'buy'" type="success" size="small">买入</el-tag>
              <el-tag v-else type="danger" size="small">卖出</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="price" label="价格" width="120" align="right" />
          <el-table-column prop="amount" label="数量" width="100" align="right" />
          <el-table-column prop="total" label="成交额" width="120" align="right" />
          <el-table-column prop="exchange" label="交易所" width="100" />
          <el-table-column prop="strategy" label="策略" width="120" />
          <el-table-column prop="time" label="时间" width="160">
            <template #default="{ row }">
              <span style="font-size: 12px; color: var(--text-muted);">{{ row.time }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'filled'" type="success" size="small">已成交</el-tag>
              <el-tag v-else-if="row.status === 'partial'" type="warning" size="small">部分成交</el-tag>
              <el-tag v-else type="info" size="small">已撤销</el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          style="margin-top: 16px; justify-content: flex-end;"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Document, Search, Download } from '@element-plus/icons-vue'

const loading = ref(false)

const searchForm = reactive({
  keyword: '',
  exchange: '',
  side: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 45280
})

const tableData = ref([
  { id: 1, userUid: '10086001', userName: '李志远', symbol: 'BTC/USDT', side: 'buy', price: '65,000', amount: '0.1', total: '$6,500', exchange: 'OKX', strategy: '黄金趋势', time: '2026-03-23 10:00', status: 'filled' },
  { id: 2, userUid: '10086003', userName: '张三丰', symbol: 'ETH/USDT', side: 'sell', price: '3,200', amount: '2.5', total: '$8,000', exchange: 'Binance', strategy: 'ETH网格', time: '2026-03-23 09:30', status: 'filled' }
])

onMounted(() => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 300)
})
</script>
