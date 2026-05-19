<template>
  <div class="kyc-list">
    <el-alert
      v-if="pendingCount > 0"
      :title="`当前有 ${pendingCount} 条待审核实名申请，请及时处理。`"
      type="warning"
      show-icon
      style="margin-bottom: 16px;"
    />
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><Postcard /></el-icon>
          实名认证审核
        </span>
        <div class="header-actions">
          <el-input
            v-model="keyword"
            placeholder="搜索用户UID/邮箱/姓名"
            style="width: 220px; margin-right: 12px;"
            clearable
            @keyup.enter="loadData"
          />
          <el-select v-model="statusFilter" placeholder="全部状态" style="width: 120px; margin-right: 12px;" clearable>
            <el-option label="待审核" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
          </el-select>
          <el-button type="primary" @click="loadData">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
        </div>
      </div>
      <div class="card-body">
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column label="用户" min-width="200">
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-avatar">{{ row.nickname?.charAt(0) || row.uid?.charAt(0) }}</div>
                <div>
                  <div class="user-name">{{ row.nickname }}</div>
                  <div class="user-email">{{ row.uid }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="realName" label="真实姓名" width="120" />
          <el-table-column prop="idCard" label="证件号" width="200" />
          <el-table-column prop="authSubmittedAt" label="提交时间" width="180">
            <template #default="{ row }">
              <span style="color: var(--text-muted); font-size: 12px;">{{ formatTime(row.authSubmittedAt) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.authStatus === 1" type="warning" size="small">待审核</el-tag>
              <el-tag v-else-if="row.authStatus === 2" type="success" size="small">已通过</el-tag>
              <el-tag v-else type="danger" size="small">已拒绝</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="拒绝原因" min-width="150">
            <template #default="{ row }">
              <span v-if="row.authStatus === 3" style="color: #f56c6c; font-size: 12px;">{{ row.authRejectReason || '-' }}</span>
              <span v-else style="color: var(--text-muted); font-size: 12px;">-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.authStatus === 1"
                size="small"
                type="success"
                @click="handleApprove(row)"
              >通过</el-button>
              <el-button
                v-if="row.authStatus === 1"
                size="small"
                type="danger"
                @click="openRejectDialog(row)"
              >拒绝</el-button>
              <el-button size="small" @click="viewDetail(row)">查看</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="detailDialogVisible" title="查看实名信息" width="480px">
      <div v-if="currentKyc">
        <div style="padding: 12px; background: #fafafa; border-radius: 6px; font-size: 13px; line-height: 2;">
          <div><strong>用户昵称：</strong>{{ currentKyc.nickname }}</div>
          <div><strong>用户UID：</strong>{{ currentKyc.uid }}</div>
          <div><strong>邮箱：</strong>{{ currentKyc.email }}</div>
          <div><strong>真实姓名：</strong>{{ currentKyc.realName }}</div>
          <div><strong>身份证号：</strong>{{ currentKyc.idCard }}</div>
          <div><strong>提交时间：</strong>{{ formatTime(currentKyc.authSubmittedAt) }}</div>
          <div><strong>状态：</strong>
            <el-tag v-if="currentKyc.authStatus === 1" type="warning" size="small">待审核</el-tag>
            <el-tag v-else-if="currentKyc.authStatus === 2" type="success" size="small">已通过</el-tag>
            <el-tag v-else type="danger" size="small">已拒绝</el-tag>
          </div>
          <div v-if="currentKyc.authStatus === 3"><strong>拒绝原因：</strong>{{ currentKyc.authRejectReason || '-' }}</div>
        </div>
      </div>
      <template #footer>
        <el-button v-if="currentKyc?.authStatus === 1" type="success" @click="handleApprove(currentKyc)">通过</el-button>
        <el-button v-if="currentKyc?.authStatus === 1" type="danger" @click="openRejectDialog(currentKyc)">拒绝</el-button>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rejectDialogVisible" title="填写拒绝原因" width="400px">
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="拒绝原因">
          <el-select v-model="rejectForm.reason" style="width: 100%;">
            <el-option label="证件图片模糊" value="证件图片模糊" />
            <el-option label="证件信息不匹配" value="证件信息不匹配" />
            <el-option label="证件已过期" value="证件已过期" />
            <el-option label="其他原因" value="其他原因" />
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
import { Postcard, Search } from '@element-plus/icons-vue'
import { getKycList, approveKyc, rejectKyc } from '@/api'

const loading = ref(false)
const keyword = ref('')
const statusFilter = ref(null)
const detailDialogVisible = ref(false)
const rejectDialogVisible = ref(false)
const currentKyc = ref(null)

const tableData = ref([])

const rejectForm = reactive({
  reason: '证件图片模糊',
  remark: ''
})

const pendingCount = computed(() => tableData.value.filter(item => item.authStatus === 1).length)

const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  try {
    const date = new Date(timeStr)
    const y = date.getFullYear()
    const m = String(date.getMonth() + 1).padStart(2, '0')
    const d = String(date.getDate()).padStart(2, '0')
    const h = String(date.getHours()).padStart(2, '0')
    const min = String(date.getMinutes()).padStart(2, '0')
    return `${y}-${m}-${d} ${h}:${min}`
  } catch (e) {
    return timeStr
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: 1,
      pageSize: 100
    }
    if (keyword.value.trim()) {
      params.keyword = keyword.value.trim()
    }
    if (statusFilter.value !== null) {
      params.status = statusFilter.value
    }
    const res = await getKycList(params)
    tableData.value = res.data?.list || []
  } catch (e) {
    console.error('加载实名认证列表失败', e)
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确认通过实名认证？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await approveKyc(row.id)
      row.authStatus = 2
      ElMessage.success('实名认证已通过')
      detailDialogVisible.value = false
    } catch (e) {
      console.error('通过失败', e)
      ElMessage.error(e.message || '操作失败')
    }
  }).catch(() => {})
}

const openRejectDialog = (row) => {
  currentKyc.value = row
  rejectForm.reason = '证件图片模糊'
  rejectForm.remark = ''
  rejectDialogVisible.value = true
  detailDialogVisible.value = false
}

const confirmReject = async () => {
  if (!currentKyc.value) return
  try {
    const reason = rejectForm.reason + (rejectForm.remark ? `：${rejectForm.remark}` : '')
    await rejectKyc(currentKyc.value.id, { reason })
    currentKyc.value.authStatus = 3
    currentKyc.value.authRejectReason = reason
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
  } catch (e) {
    console.error('拒绝失败', e)
    ElMessage.error(e.message || '操作失败')
  }
}

const viewDetail = (row) => {
  currentKyc.value = row
  detailDialogVisible.value = true
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.kyc-list {
  padding: 20px;
}

.card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-actions {
  display: flex;
  align-items: center;
}

.card-body {
  padding: 16px 20px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 2px;
}

.user-email {
  font-size: 12px;
  color: #999;
}
</style>
