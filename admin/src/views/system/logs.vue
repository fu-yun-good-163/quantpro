<template>
  <div class="logs-list">
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><Document /></el-icon>
          操作日志
        </span>
      </div>
      <div class="card-body">
        <div class="toolbar">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索操作人/IP/备注"
            style="width: 240px"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="searchForm.module" placeholder="全部模块" style="width: 120px" clearable>
            <el-option label="用户" value="user" />
            <el-option label="交易" value="trade" />
            <el-option label="财务" value="finance" />
            <el-option label="内容" value="content" />
            <el-option label="系统" value="system" />
          </el-select>
          <el-select v-model="searchForm.action" placeholder="全部操作" style="width: 120px" clearable>
            <el-option label="登录" value="login" />
            <el-option label="新增" value="create" />
            <el-option label="修改" value="update" />
            <el-option label="删除" value="delete" />
            <el-option label="审核" value="audit" />
          </el-select>
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
          <div class="toolbar-right">
            <el-button size="small">
              <el-icon><Download /></el-icon> 导出
            </el-button>
          </div>
        </div>
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column prop="id" label="ID" width="80">
            <template #default="{ row }">
              <span style="color: var(--text-muted); font-size: 12px;">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="operator" label="操作人" width="120" />
          <el-table-column prop="module" label="模块" width="80">
            <template #default="{ row }">
              <el-tag size="small">{{ row.module }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="action" label="操作" width="80">
            <template #default="{ row }">
              <el-tag :type="getActionType(row.action)" size="small">{{ row.action }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="操作描述" min-width="250" />
          <el-table-column prop="ip" label="IP地址" width="140">
            <template #default="{ row }">
              <span style="font-family: monospace; font-size: 12px;">{{ row.ip }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="location" label="地区" width="120">
            <template #default="{ row }">
              <span style="color: var(--text-muted); font-size: 12px;">{{ row.location }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="时间" width="160">
            <template #default="{ row }">
              <span style="font-size: 12px; color: var(--text-muted);">{{ row.createdAt }}</span>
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
  module: '',
  action: '',
  dateRange: []
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 168
})

const tableData = ref([
  { id: 1, operator: 'admin', module: '系统', action: '登录', description: '后台登录', ip: '127.0.0.1', location: '本地', createdAt: '2026-03-24 10:00:00' },
  { id: 2, operator: 'operator01', module: '用户', action: '审核', description: 'KYC审核通过（用户ID：10086002）', ip: '192.168.1.10', location: '广东深圳', createdAt: '2026-03-24 09:45:00' },
  { id: 3, operator: 'finance01', module: '财务', action: '审核', description: '提现申请通过（单号：WD20260323001）', ip: '192.168.1.11', location: '北京', createdAt: '2026-03-23 15:30:00' },
  { id: 4, operator: 'operator01', module: '内容', action: '创建', description: '发布公告《QuantPro v2.0 功能上线公告》', ip: '192.168.1.10', location: '广东深圳', createdAt: '2026-03-20 10:00:00' },
  { id: 5, operator: 'admin', module: '系统', action: '修改', description: '更新系统配置：开放注册', ip: '127.0.0.1', location: '本地', createdAt: '2026-03-18 14:20:00' }
])

const getActionType = (action) => {
  const types = {
    登录: 'primary',
    新增: 'success',
    创建: 'success',
    修改: 'warning',
    更新: 'warning',
    删除: 'danger',
    审核: 'info'
  }
  return types[action] || 'info'
}

onMounted(() => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 300)
})
</script>
