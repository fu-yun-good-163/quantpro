<template>
  <div class="recharge-list">
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><CreditCard /></el-icon>
          充值记录
        </span>
      </div>
      <div class="card-body">
        <div class="toolbar">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索用户ID/订单号"
            style="width: 240px"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="searchForm.plan" placeholder="全部套餐" style="width: 120px" clearable>
            <el-option label="VIP月卡" value="vip_month" />
            <el-option label="VIP季卡" value="vip_quarter" />
            <el-option label="VIP年卡" value="vip_year" />
            <el-option label="企业版" value="enterprise" />
          </el-select>
          <el-select v-model="searchForm.status" placeholder="全部状态" style="width: 120px" clearable>
            <el-option label="已支付" value="paid" />
            <el-option label="待支付" value="pending" />
            <el-option label="已退款" value="refunded" />
          </el-select>
          <div class="toolbar-right">
            <el-button size="small">
              <el-icon><Download /></el-icon> 导出
            </el-button>
          </div>
        </div>
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column prop="orderNo" label="订单号" width="180">
            <template #default="{ row }">
              <span style="font-family: monospace; font-size: 12px;">{{ row.orderNo }}</span>
            </template>
          </el-table-column>
          <el-table-column label="用户" width="160">
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-avatar">{{ row.userName?.charAt(0) }}</div>
                <span style="margin-left: 8px;">{{ row.userUid }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="planName" label="套餐" width="120" />
          <el-table-column prop="amount" label="金额" width="120">
            <template #default="{ row }">
              <span style="font-weight: 600; color: var(--success);">{{ row.amount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="payMethod" label="支付方式" width="120" />
          <el-table-column prop="payTime" label="支付时间" width="160">
            <template #default="{ row }">
              <span style="font-size: 12px; color: var(--text-muted);">{{ row.payTime }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'paid'" type="success" size="small">已支付</el-tag>
              <el-tag v-else-if="row.status === 'pending'" type="warning" size="small">待支付</el-tag>
              <el-tag v-else type="info" size="small">已退款</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default>
              <el-button size="small">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { CreditCard, Search, Download } from '@element-plus/icons-vue'

const loading = ref(false)

const searchForm = reactive({
  keyword: '',
  plan: '',
  status: ''
})

const tableData = ref([
  { id: 1, orderNo: 'ORD20260323001', userUid: '10086001', userName: '李志远', planName: 'VIP年卡', amount: '¥1,980', payMethod: '微信支付', payTime: '2026-01-01 09:00', status: 'paid' },
  { id: 2, orderNo: 'ORD20260323002', userUid: '10086003', userName: '张三丰', planName: '企业版', amount: '¥9,800', payMethod: '对公转账', payTime: '2025-11-01 14:30', status: 'paid' }
])

onMounted(() => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 300)
})
</script>
