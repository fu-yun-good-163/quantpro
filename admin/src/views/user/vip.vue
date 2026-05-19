<template>
  <div class="vip-list">
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><Medal /></el-icon>
          VIP 会员管理
        </span>
        <el-button type="primary" size="small" @click="openGrantDialog">
          <el-icon><Plus /></el-icon> 手动开通VIP
        </el-button>
      </div>
      <div class="card-body">
        <div class="toolbar">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索用户ID/邮箱"
            style="width: 240px"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="searchForm.plan" placeholder="全部套餐" style="width: 120px" clearable>
            <el-option label="VIP" value="vip" />
            <el-option label="企业版" value="enterprise" />
          </el-select>
          <el-select v-model="searchForm.status" placeholder="全部状态" style="width: 120px" clearable>
            <el-option label="有效" value="active" />
            <el-option label="已过期" value="expired" />
          </el-select>
        </div>
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column label="用户" min-width="200">
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-avatar">{{ row.name?.charAt(0) }}</div>
                <div>
                  <div class="user-name">{{ row.name }}</div>
                  <div class="user-email">{{ row.uid }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="套餐" width="120">
            <template #default="{ row }">
              <el-tag v-if="row.plan === 'vip'" type="primary" size="small">VIP</el-tag>
              <el-tag v-else type="warning" size="small">企业版</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="grantType" label="开通方式" width="100" />
          <el-table-column prop="startDate" label="开通时间" width="140">
            <template #default="{ row }">
              <span style="font-size: 12px; color: var(--text-muted);">{{ row.startDate }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="endDate" label="到期时间" width="140">
            <template #default="{ row }">
              <span style="font-size: 12px;">{{ row.endDate }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'active'" type="success" size="small">有效</el-tag>
              <el-tag v-else type="info" size="small">已过期</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="openGrantDialog(row)">续期</el-button>
              <el-button size="small" type="danger" @click="handleRevoke(row)">撤销</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="grantDialogVisible" :title="isEdit ? '续期 VIP' : '手动开通 VIP'" width="420px">
      <el-form ref="grantFormRef" :model="grantForm" :rules="grantRules" label-width="100px">
        <el-form-item label="用户UID/邮箱" prop="userUid">
          <el-input v-model="grantForm.userUid" placeholder="输入UID或邮箱搜索用户" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="套餐类型" prop="plan">
              <el-select v-model="grantForm.plan" style="width: 100%;">
                <el-option label="VIP" value="vip" />
                <el-option label="企业版" value="enterprise" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="有效期" prop="duration">
              <el-select v-model="grantForm.duration" style="width: 100%;">
                <el-option label="1个月" :value="1" />
                <el-option label="3个月" :value="3" />
                <el-option label="12个月" :value="12" />
                <el-option label="永久" :value="999" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="grantForm.remark" placeholder="如：年度合作赠送" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="handleGrant">确认开通</el-button>
        <el-button @click="grantDialogVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Medal, Plus, Search } from '@element-plus/icons-vue'

const loading = ref(false)
const grantDialogVisible = ref(false)
const grantFormRef = ref(null)
const isEdit = ref(false)

const searchForm = reactive({
  keyword: '',
  plan: '',
  status: ''
})

const tableData = ref([
  { id: 1, uid: '10086001', name: '李志远', plan: 'vip', grantType: '购买', startDate: '2026-01-01', endDate: '2026-12-31', status: 'active' },
  { id: 2, uid: '10086003', name: '张三丰', plan: 'enterprise', grantType: '手动开通', startDate: '2025-11-01', endDate: '2026-11-01', status: 'active' }
])

const grantForm = reactive({
  userUid: '',
  plan: 'vip',
  duration: 1,
  remark: ''
})

const grantRules = {
  userUid: [
    { required: true, message: '请输入用户UID或邮箱', trigger: 'blur' }
  ],
  plan: [
    { required: true, message: '请选择套餐类型', trigger: 'change' }
  ],
  duration: [
    { required: true, message: '请选择有效期', trigger: 'change' }
  ]
}

const openGrantDialog = (row = null) => {
  isEdit.value = !!row
  if (row) {
    grantForm.userUid = row.uid
    grantForm.plan = row.plan
  } else {
    grantForm.userUid = ''
    grantForm.plan = 'vip'
    grantForm.duration = 1
    grantForm.remark = ''
  }
  grantDialogVisible.value = true
}

const handleGrant = async () => {
  if (!grantFormRef.value) return
  await grantFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success(isEdit.value ? '续期成功' : 'VIP已开通')
      grantDialogVisible.value = false
    }
  })
}

const handleRevoke = (row) => {
  ElMessageBox.confirm('确认撤销VIP权限？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 'expired'
    ElMessage.success('VIP权限已撤销')
  }).catch(() => {})
}

onMounted(() => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 300)
})
</script>
