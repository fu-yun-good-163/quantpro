<template>
  <div class="admin-list">
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><UserFilled /></el-icon>
          管理员账号
        </span>
        <el-button type="primary" size="small" @click="openAddDialog">
          <el-icon><Plus /></el-icon> 新增管理员
        </el-button>
      </div>
      <div class="card-body">
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column label="账号" width="200">
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-avatar">{{ row.username?.charAt(0) }}</div>
                <div>
                  <div class="user-name">{{ row.username }}</div>
                  <div class="user-email">{{ row.realName }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="role" label="角色" width="120">
            <template #default="{ row }">
              <el-tag :type="getRoleType(row.role)" size="small">{{ getRoleName(row.role) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="权限范围" width="180">
            <template #default="{ row }">
              <div class="permissions">
                <el-tag
                  v-for="perm in row.permissions"
                  :key="perm"
                  size="small"
                  style="margin-right: 4px; margin-bottom: 4px;"
                >{{ perm }}</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="loginIp" label="最近登录IP" width="140">
            <template #default="{ row }">
              <span style="font-family: monospace; font-size: 12px;">{{ row.loginIp }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="loginTime" label="最近登录时间" width="160">
            <template #default="{ row }">
              <span style="font-size: 12px; color: var(--text-muted);">{{ row.loginTime }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'active'" type="success" size="small">启用</el-tag>
              <el-tag v-else type="info" size="small">禁用</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
              <el-button
                v-if="row.username !== 'admin'"
                size="small"
                type="danger"
                @click="handleDelete(row)"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑管理员' : '新增管理员'" width="500px">
      <el-form ref="formRef" :model="adminForm" :rules="adminRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="adminForm.username" placeholder="登录账号" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="adminForm.realName" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item label="登录密码" prop="password">
          <el-input v-model="adminForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="adminForm.role" style="width: 100%;">
            <el-option label="超级管理员" value="super" />
            <el-option label="运营" value="operator" />
            <el-option label="财务" value="finance" />
            <el-option label="客服" value="support" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="handleSave">保存</el-button>
        <el-button @click="dialogVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UserFilled, Plus } from '@element-plus/icons-vue'

const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)

const tableData = ref([
  { id: 1, username: 'admin', realName: '系统管理员', role: 'super', permissions: ['全部'], loginIp: '127.0.0.1', loginTime: '2026-03-24 10:00', status: 'active' },
  { id: 2, username: 'operator01', realName: '王晓峰', role: 'operator', permissions: ['用户运营', '内容运营'], loginIp: '192.168.1.10', loginTime: '2026-03-23 14:30', status: 'active' },
  { id: 3, username: 'finance01', realName: '李会计', role: 'finance', permissions: ['财务模块', '交易记录'], loginIp: '192.168.1.11', loginTime: '2026-03-22 16:00', status: 'active' }
])

const adminForm = reactive({
  id: null,
  username: '',
  realName: '',
  password: '',
  role: 'operator'
})

const adminRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const getRoleType = (role) => {
  const types = {
    super: 'danger',
    operator: 'primary',
    finance: 'warning',
    support: 'success'
  }
  return types[role] || 'info'
}

const getRoleName = (role) => {
  const names = {
    super: '超级管理员',
    operator: '运营',
    finance: '财务',
    support: '客服'
  }
  return names[role] || role
}

const openAddDialog = () => {
  isEdit.value = false
  adminForm.id = null
  adminForm.username = ''
  adminForm.realName = ''
  adminForm.password = ''
  adminForm.role = 'operator'
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  adminForm.id = row.id
  adminForm.username = row.username
  adminForm.realName = row.realName
  adminForm.password = '********'
  adminForm.role = row.role
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该管理员账号？删除后无法恢复。', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = tableData.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      tableData.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

onMounted(() => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 300)
})
</script>
