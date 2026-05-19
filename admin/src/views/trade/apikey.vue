<template>
  <div class="apikey-list">
    <el-alert
      title="API Key 的 secretKey 在后台不可查看明文，仅支持禁用/删除操作。"
      type="info"
      show-icon
      style="margin-bottom: 16px;"
    />
    <el-alert
      title="v1.1.0 变更：账户类型（现货/合约/统一账户）现由系统在 API Key 验证时自动从交易所接口检测填充，前端新增 API 流程已移除手动选择账户类型步骤。"
      type="warning"
      show-icon
      style="margin-bottom: 16px;"
    />
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><Key /></el-icon>
          用户 API Key 管理
        </span>
      </div>
      <div class="card-body">
        <div class="toolbar">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索用户ID/ApiKey名称"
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
            <el-option label="Gate.io" value="gate" />
          </el-select>
          <el-select v-model="searchForm.status" placeholder="全部状态" style="width: 120px" clearable>
            <el-option label="启用" value="enabled" />
            <el-option label="禁用" value="disabled" />
          </el-select>
        </div>
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column label="用户" min-width="180">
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
          <el-table-column prop="remarkName" label="API名称" width="120" />
          <el-table-column prop="exchangeName" label="交易所" width="100" />
          <el-table-column prop="accountType" label="账户类型" width="100" />
          <el-table-column prop="apiKeyMask" label="ApiKey(掩码)" width="160">
            <template #default="{ row }">
              <span style="font-family: monospace; font-size: 12px;">{{ row.apiKeyMask }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="runningStrategies" label="运行策略数" width="100" align="center" />
          <el-table-column prop="createdAt" label="创建时间" width="140">
            <template #default="{ row }">
              <span style="font-size: 12px; color: var(--text-muted);">{{ row.createdAt }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.enabled" type="success" size="small">启用</el-tag>
              <el-tag v-else type="info" size="small">禁用</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-switch
                v-model="row.enabled"
                @change="handleToggle(row)"
              />
              <el-button
                size="small"
                type="danger"
                @click="handleDelete(row)"
              >删除</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Key, Search } from '@element-plus/icons-vue'

const loading = ref(false)

const searchForm = reactive({
  keyword: '',
  exchange: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 8231
})

const tableData = ref([
  { id: 1, userUid: '10086001', userName: '李志远', remarkName: 'OKX主账户', exchange: 'okx', exchangeName: '🟠 OKX', accountType: '现货', apiKeyMask: 'okx_****_xyz', runningStrategies: 2, createdAt: '2026-01-20', enabled: true },
  { id: 2, userUid: '10086003', userName: '张三丰', remarkName: 'Binance合约', exchange: 'binance', exchangeName: '🟡 Binance', accountType: '合约', apiKeyMask: 'bnb_****_uvw', runningStrategies: 3, createdAt: '2025-12-01', enabled: true },
  { id: 3, userUid: '10086009', userName: '孙悟空', remarkName: 'Bybit测试', exchange: 'bybit', exchangeName: '🔵 Bybit', accountType: '统一账户', apiKeyMask: 'bbt_****_rst', runningStrategies: 0, createdAt: '2026-03-01', enabled: false }
])

const handleToggle = (row) => {
  ElMessage.success(row.enabled ? '已启用' : '已禁用')
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该ApiKey？此操作将同步停止关联策略！', '提示', {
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
