<template>
  <div class="user-list">
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><UserFilled /></el-icon>
          用户管理
        </span>
        <el-button type="primary" size="small" @click="openAddDialog">
          <el-icon><Plus /></el-icon> 新增用户
        </el-button>
      </div>
      <div class="card-body">
        <div class="toolbar">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索用户ID/邮箱/昵称"
            style="width: 240px"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="searchForm.status" placeholder="全部状态" style="width: 120px" clearable>
            <el-option label="正常" value="active" />
            <el-option label="已封禁" value="banned" />
            <el-option label="待实名" value="pending" />
          </el-select>
          <el-select v-model="searchForm.type" placeholder="全部类型" style="width: 120px" clearable>
            <el-option label="免费用户" value="free" />
            <el-option label="VIP" value="vip" />
            <el-option label="企业版" value="enterprise" />
          </el-select>
          <el-select v-model="searchForm.timeRange" placeholder="注册时间" style="width: 120px" clearable>
            <el-option label="今日" value="today" />
            <el-option label="本周" value="week" />
            <el-option label="本月" value="month" />
          </el-select>
          <div class="toolbar-right">
            <el-button size="small">
              <el-icon><Download /></el-icon> 导出
            </el-button>
          </div>
        </div>
        <el-table :data="tableData" style="width: 100%" v-loading="loading">
          <el-table-column type="selection" width="50" />
          <el-table-column label="用户" min-width="200">
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-avatar">{{ row.nickname?.charAt(0) || row.email?.charAt(0) }}</div>
                <div>
                  <div class="user-name">{{ row.nickname }}</div>
                  <div class="user-email">{{ row.email }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="uid" label="UID" width="140">
            <template #default="{ row }">
              <span style="font-family: monospace; color: var(--text-muted)">{{ row.uid }}</span>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.isVip" type="primary" size="small">VIP</el-tag>
              <el-tag v-else type="info" size="small">免费</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="apiKeyCount" label="API数" width="80" align="center" />
          <el-table-column prop="runningStrategies" label="运行策略" width="100" align="center" />
          <el-table-column prop="totalAsset" label="总资产(USDT)" width="140">
            <template #default="{ row }">
              <span style="font-weight: 600;">{{ row.totalAsset }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="注册时间" width="160">
            <template #default="{ row }">
              <span style="color: var(--text-muted); font-size: 12px;">{{ row.createdAt }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.active" type="success" size="small">正常</el-tag>
              <el-tag v-else type="danger" size="small">已封禁</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="viewDetail(row)">详情</el-button>
              <el-button
                v-if="row.active"
                size="small"
                type="danger"
                @click="handleBan(row)"
              >封禁</el-button>
              <el-button
                v-else
                size="small"
                type="success"
                @click="handleUnban(row)"
              >解封</el-button>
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
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog v-model="detailDialogVisible" title="用户详情" width="600px">
      <div v-if="currentUser" style="display: flex; align-items: center; gap: 16px; margin-bottom: 20px; padding: 16px; background: var(--bg-page); border-radius: 8px;">
        <div class="user-avatar" style="width: 56px; height: 56px; font-size: 22px;">{{ currentUser.nickname?.charAt(0) }}</div>
        <div>
          <div style="font-size: 18px; font-weight: 700;">{{ currentUser.nickname }}</div>
          <div style="color: var(--text-muted); font-size: 13px; margin-top: 2px;">UID: {{ currentUser.uid }}</div>
          <div style="margin-top: 6px;">
            <el-tag v-if="currentUser.isVip" type="primary" size="small">VIP</el-tag>
            <el-tag v-if="currentUser.isAuth" type="success" size="small" style="margin-left: 4px;">已实名</el-tag>
          </div>
        </div>
      </div>
      <el-form :model="currentUser" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="注册邮箱">
              <el-input v-model="currentUser.email" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="注册时间">
              <el-input v-model="currentUser.createdAt" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="VIP到期">
              <el-input v-model="currentUser.vipExpireDate" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="总资产">
              <el-input v-model="currentUser.totalAsset" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="API Key数">
              <el-input :model-value="3" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="运行策略">
              <el-input :model-value="2" readonly />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button type="danger" @click="handleBan(currentUser)">封禁账号</el-button>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="addDialogVisible" title="新增用户" width="420px">
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="80px">
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="addForm.email" placeholder="用户登录邮箱" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="addForm.password" type="password" placeholder="至少8位" show-password />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="addForm.nickname" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="handleAddUser">创建</el-button>
        <el-button @click="addDialogVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UserFilled, Plus, Search, Download } from '@element-plus/icons-vue'
import { getUserList, createUser, updateUserStatus } from '@/api/index'

const loading = ref(false)
const detailDialogVisible = ref(false)
const addDialogVisible = ref(false)
const addFormRef = ref(null)
const currentUser = ref(null)

const searchForm = reactive({
  keyword: '',
  status: '',
  type: '',
  timeRange: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const addForm = reactive({
  email: '',
  password: '',
  nickname: ''
})

const addRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, message: '密码长度不能少于8位', trigger: 'blur' }
  ]
}

const handleSearch = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword || undefined,
      status: searchForm.status || undefined,
      type: searchForm.type || undefined
    }
    const res = await getUserList(params)
    if (res.code === 0) {
      tableData.value = res.data.list
      pagination.total = res.data.total
    } else {
      ElMessage.error(res.message || '获取用户列表失败')
    }
  } catch (e) {
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  handleSearch()
}

const handlePageChange = (page) => {
  pagination.page = page
  handleSearch()
}

const viewDetail = (row) => {
  currentUser.value = { ...row }
  detailDialogVisible.value = true
}

const handleBan = async (row) => {
  ElMessageBox.confirm('确认封禁该用户？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await updateUserStatus(row.id, { active: false })
      if (res.code === 0) {
        row.active = false
        ElMessage.success('用户已封禁')
        detailDialogVisible.value = false
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (e) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleUnban = async (row) => {
  ElMessageBox.confirm('确认解封该用户？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await updateUserStatus(row.id, { active: true })
      if (res.code === 0) {
        row.active = true
        ElMessage.success('用户已解封')
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (e) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const openAddDialog = () => {
  addForm.email = ''
  addForm.password = ''
  addForm.nickname = ''
  addDialogVisible.value = true
}

const handleAddUser = async () => {
  if (!addFormRef.value) return
  await addFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const res = await createUser({
          email: addForm.email,
          password: addForm.password,
          nickname: addForm.nickname
        })
        if (res.code === 0) {
          ElMessage.success('用户创建成功')
          addDialogVisible.value = false
          handleSearch()
        } else {
          ElMessage.error(res.message || '创建失败')
        }
      } catch (e) {
        ElMessage.error('创建失败')
      }
    }
  })
}

onMounted(() => {
  handleSearch()
})
</script>
