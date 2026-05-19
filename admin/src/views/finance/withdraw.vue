<template>
  <div class="withdraw-list">
    <el-alert
      v-if="pendingCount > 0"
      :title="`当前有 ${pendingCount} 条提现申请待审核处理。`"
      type="warning"
      show-icon
      style="margin-bottom: 16px;"
    />
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><CreditCard /></el-icon>
          提现管理
        </span>
      </div>
      <div class="card-body">
        <div class="toolbar">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索用户ID/提现单号"
            style="width: 240px"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="searchForm.status" placeholder="全部状态" style="width: 120px" clearable>
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </div>
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column label="用户" width="180">
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-avatar">{{ row.userName?.charAt(0) }}</div>
                <div>
                  <div class="user-name">{{ row.userName }}</div>
                  <div class="user-email">{{ row.userUid }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="提现金额" width="120">
            <template #default="{ row }">
              <span style="font-weight: 600;">{{ row.amount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="address" label="收款地址" width="200">
            <template #default="{ row }">
              <span style="font-family: monospace; font-size: 11px;">{{ row.address }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="applyTime" label="申请时间" width="160">
            <template #default="{ row }">
              <span style="font-size: 12px; color: var(--text-muted);">{{ row.applyTime }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'pending'" type="warning" size="small">待审核</el-tag>
              <el-tag v-else-if="row.status === 'approved'" type="success" size="small">已通过</el-tag>
              <el-tag v-else type="danger" size="small">已拒绝</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 'pending'"
                size="small"
                type="success"
                @click="handleApprove(row)"
              >通过</el-button>
              <el-button
                v-if="row.status === 'pending'"
                size="small"
                type="danger"
                @click="openRejectDialog(row)"
              >拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="rejectDialogVisible" title="填写拒绝原因" width="400px">
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="拒绝原因">
          <el-select v-model="rejectForm.reason" style="width: 100%;">
            <el-option label="余额不足" value="insufficient" />
            <el-option label="地址错误" value="invalid_address" />
            <el-option label="风控限制" value="risk_limit" />
            <el-option label="其他原因" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="补充说明">
          <el-input
            v-model="rejectForm.remark"
            type="textarea"
            :rows="3"
            placeholder="可选：补充说明将发送给用户"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CreditCard, Search } from '@element-plus/icons-vue'

const loading = ref(false)
const rejectDialogVisible = ref(false)
const currentWithdraw = ref(null)

const searchForm = reactive({
  keyword: '',
  status: ''
})

const tableData = ref([
  { id: 1, userUid: '10086005', userName: '周杰伦', amount: '$500 USDT', address: 'TRX...abc123', applyTime: '2026-03-23 08:00', status: 'pending' }
])

const rejectForm = reactive({
  reason: 'insufficient',
  remark: ''
})

const pendingCount = computed(() => tableData.value.filter(item => item.status === 'pending').length)

const handleApprove = (row) => {
  ElMessageBox.confirm('确认通过该提现申请？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    row.status = 'approved'
    ElMessage.success('提现申请已通过')
  }).catch(() => {})
}

const openRejectDialog = (row) => {
  currentWithdraw.value = row
  rejectForm.reason = 'insufficient'
  rejectForm.remark = ''
  rejectDialogVisible.value = true
}

const confirmReject = () => {
  if (currentWithdraw.value) {
    currentWithdraw.value.status = 'rejected'
  }
  ElMessage.success('已拒绝')
  rejectDialogVisible.value = false
}

onMounted(() => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 300)
})
</script>
