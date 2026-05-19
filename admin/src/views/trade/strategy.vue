<template>
  <div class="strategy-list">
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><TrendCharts /></el-icon>
          策略管理
        </span>
        <el-button type="primary" size="small" @click="openAddDialog">
          <el-icon><Plus /></el-icon> 新增策略
        </el-button>
      </div>
      <div class="card-body">
        <div class="toolbar">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索策略名称/ID"
            style="width: 240px"
            clearable
            @keyup.enter="fetchStrategyList"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="searchForm.category" placeholder="全部分类" style="width: 120px" clearable @change="fetchStrategyList">
            <el-option label="趋势跟踪" value="trend" />
            <el-option label="网格交易" value="grid" />
            <el-option label="套利策略" value="arbitrage" />
            <el-option label="AI策略" value="ai" />
          </el-select>
          <el-select v-model="searchForm.status" placeholder="全部状态" style="width: 120px" clearable @change="fetchStrategyList">
            <el-option label="上架" value="active" />
            <el-option label="下架" value="inactive" />
            <el-option label="审核中" value="pending" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
          <el-select v-model="searchForm.riskLevel" placeholder="风险等级" style="width: 120px" clearable @change="fetchStrategyList">
            <el-option label="低风险" value="low" />
            <el-option label="中风险" value="medium" />
            <el-option label="高风险" value="high" />
          </el-select>
          <el-select v-model="searchForm.accountType" placeholder="适用账户" style="width: 120px" clearable @change="fetchStrategyList">
            <el-option label="仅现货" value="spot" />
            <el-option label="仅合约" value="contract" />
            <el-option label="两者皆可" value="both" />
          </el-select>
          <el-button type="primary" size="small" @click="fetchStrategyList">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button size="small" @click="resetSearch">重置</el-button>
        </div>
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column prop="name" label="策略名称" min-width="150">
            <template #default="{ row }">
              <span style="font-weight: 600;">{{ row.name }}</span>
            </template>
          </el-table-column>
          <el-table-column label="分类" width="100">
            <template #default="{ row }">
              <el-tag :type="getCategoryType(row.category)" size="small">{{ row.categoryName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="provider" label="策略方" width="100" />
          <el-table-column label="适用账户" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.accountTypeSupport === 'spot'" type="success" size="small">现货</el-tag>
              <el-tag v-else-if="row.accountTypeSupport === 'contract'" type="warning" size="small">合约</el-tag>
              <el-tag v-else type="primary" size="small">两者皆可</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="followers" label="跟随数" width="80" align="center" />
          <el-table-column prop="monthlyReturn" label="月收益率" width="100" align="center">
            <template #default="{ row }">
              <span style="color: var(--success);">{{ row.monthlyReturn }}%</span>
            </template>
          </el-table-column>
          <el-table-column prop="maxDrawdown" label="最大回撤" width="100" align="center">
            <template #default="{ row }">
              <span style="color: var(--danger);">{{ row.maxDrawdown }}%</span>
            </template>
          </el-table-column>
          <el-table-column prop="minAmount" label="最低金额" width="100" align="center">
            <template #default="{ row }">${{ row.minAmount }}</template>
          </el-table-column>
          <el-table-column label="支持交易所" width="160">
            <template #default="{ row }">
              <span v-if="Array.isArray(row.supportedExchanges)">{{ row.supportedExchanges.join(', ') }}</span>
              <span v-else>{{ row.supportedExchanges }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'active'" type="success" size="small">上架</el-tag>
              <el-tag v-else-if="row.status === 'pending'" type="warning" size="small">审核中</el-tag>
              <el-tag v-else-if="row.status === 'rejected'" type="danger" size="small">已拒绝</el-tag>
              <el-tag v-else type="info" size="small">已下架</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="260" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
              <el-button
                v-if="row.status === 'pending'"
                size="small"
                type="success"
                @click="handleApprove(row)"
              >通过上架</el-button>
              <el-button
                v-if="row.status === 'pending'"
                size="small"
                type="danger"
                @click="handleReject(row)"
              >拒绝</el-button>
              <el-button
                v-if="row.status === 'active'"
                size="small"
                type="danger"
                @click="handleOffline(row)"
              >下架</el-button>
              <el-button
                v-if="row.status === 'inactive' || row.status === 'rejected'"
                size="small"
                type="success"
                @click="handleOnline(row)"
              >上架</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination">
          <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchStrategyList"
            @current-change="fetchStrategyList"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="addDialogVisible" title="新增策略" width="600px">
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="策略名称" prop="name">
              <el-input v-model="addForm.name" placeholder="请输入策略名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="addForm.category" style="width: 100%;">
                <el-option label="趋势跟踪" value="trend" />
                <el-option label="网格交易" value="grid" />
                <el-option label="套利策略" value="arbitrage" />
                <el-option label="DCA策略" value="dca" />
                <el-option label="马丁策略" value="martingale" />
                <el-option label="AI策略" value="ai" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="风险等级" prop="riskLevel">
              <el-select v-model="addForm.riskLevel" style="width: 100%;">
                <el-option label="低风险" value="low" />
                <el-option label="中风险" value="medium" />
                <el-option label="高风险" value="high" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最低金额($)" prop="minAmount">
              <el-input v-model.number="addForm.minAmount" type="number" placeholder="如：1000" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="月收益率(%)">
              <el-input v-model.number="addForm.monthlyReturn" type="number" placeholder="如：5.6" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大回撤(%)">
              <el-input v-model.number="addForm.maxDrawdown" type="number" placeholder="如：-8.2" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="适用账户">
              <el-select v-model="addForm.accountTypeSupport" style="width: 100%;">
                <el-option label="仅现货" value="spot" />
                <el-option label="仅合约" value="contract" />
                <el-option label="两者皆可" value="both" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="策略方">
              <el-input v-model="addForm.provider" placeholder="如：系统策略" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="支持交易所">
          <el-checkbox-group v-model="addForm.supportedExchanges">
            <el-checkbox label="okx">OKX</el-checkbox>
            <el-checkbox label="binance">Binance</el-checkbox>
            <el-checkbox label="bybit">Bybit</el-checkbox>
            <el-checkbox label="gate">Gate.io</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="策略描述" prop="description">
          <el-input v-model="addForm.description" type="textarea" :rows="3" placeholder="请输入策略简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="handleAdd">创建策略</el-button>
        <el-button @click="addDialogVisible = false">取消</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editDialogVisible" title="编辑策略" width="600px">
      <el-form ref="editFormRef" :model="editForm" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="策略名称">
              <el-input v-model="editForm.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类">
              <el-select v-model="editForm.category" style="width: 100%;">
                <el-option label="趋势跟踪" value="trend" />
                <el-option label="网格交易" value="grid" />
                <el-option label="套利策略" value="arbitrage" />
                <el-option label="DCA策略" value="dca" />
                <el-option label="马丁策略" value="martingale" />
                <el-option label="AI策略" value="ai" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="风险等级">
              <el-select v-model="editForm.riskLevel" style="width: 100%;">
                <el-option label="低风险" value="low" />
                <el-option label="中风险" value="medium" />
                <el-option label="高风险" value="high" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最低金额($)">
              <el-input v-model.number="editForm.minAmount" type="number" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="月收益率(%)">
              <el-input v-model.number="editForm.monthlyReturn" type="number" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大回撤(%)">
              <el-input v-model.number="editForm.maxDrawdown" type="number" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="适用账户">
              <el-select v-model="editForm.accountTypeSupport" style="width: 100%;">
                <el-option label="仅现货" value="spot" />
                <el-option label="仅合约" value="contract" />
                <el-option label="两者皆可" value="both" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="策略方">
              <el-input v-model="editForm.provider" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="支持交易所">
          <el-checkbox-group v-model="editForm.supportedExchanges">
            <el-checkbox label="okx">OKX</el-checkbox>
            <el-checkbox label="binance">Binance</el-checkbox>
            <el-checkbox label="bybit">Bybit</el-checkbox>
            <el-checkbox label="gate">Gate.io</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="策略描述">
          <el-input v-model="editForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="handleEditSave">保存</el-button>
        <el-button @click="editDialogVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { TrendCharts, Plus, Search } from '@element-plus/icons-vue'
import {
  getStrategyList,
  createStrategy,
  updateStrategy,
  approveStrategy,
  rejectStrategy,
  onlineStrategy,
  offlineStrategy
} from '@/api/index'

const loading = ref(false)
const addDialogVisible = ref(false)
const editDialogVisible = ref(false)
const addFormRef = ref(null)
const editFormRef = ref(null)

const searchForm = reactive({
  keyword: '',
  category: '',
  status: '',
  riskLevel: '',
  accountType: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const addForm = reactive({
  name: '',
  category: 'trend',
  riskLevel: 'medium',
  minAmount: 1000,
  monthlyReturn: 0,
  maxDrawdown: 0,
  accountTypeSupport: 'both',
  supportedExchanges: ['okx', 'binance'],
  provider: '系统策略',
  description: ''
})

const editForm = reactive({
  id: null,
  name: '',
  category: 'trend',
  riskLevel: 'medium',
  minAmount: 1000,
  monthlyReturn: 0,
  maxDrawdown: 0,
  accountTypeSupport: 'both',
  supportedExchanges: ['okx', 'binance'],
  provider: '系统策略',
  description: ''
})

const addRules = {
  name: [{ required: true, message: '请输入策略名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  riskLevel: [{ required: true, message: '请选择风险等级', trigger: 'change' }],
  minAmount: [{ required: true, message: '请输入最低金额', trigger: 'blur' }],
  description: [{ required: true, message: '请输入策略描述', trigger: 'blur' }]
}

const getCategoryType = (category) => {
  const types = {
    trend: 'primary',
    grid: 'warning',
    arbitrage: 'info',
    ai: 'success',
    dca: 'success',
    martingale: 'danger'
  }
  return types[category] || 'info'
}

const fetchStrategyList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword,
      status: searchForm.status,
      category: searchForm.category,
      riskLevel: searchForm.riskLevel,
      accountType: searchForm.accountType
    }
    const res = await getStrategyList(params)
    if (res.code === 0) {
      tableData.value = res.data.list
      pagination.total = res.data.total
    } else {
      ElMessage.error(res.message || '获取策略列表失败')
    }
  } catch (error) {
    ElMessage.error('获取策略列表失败')
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.category = ''
  searchForm.status = ''
  searchForm.riskLevel = ''
  searchForm.accountType = ''
  pagination.page = 1
  fetchStrategyList()
}

const openAddDialog = () => {
  addForm.name = ''
  addForm.category = 'trend'
  addForm.riskLevel = 'medium'
  addForm.minAmount = 1000
  addForm.monthlyReturn = 0
  addForm.maxDrawdown = 0
  addForm.accountTypeSupport = 'both'
  addForm.supportedExchanges = ['okx', 'binance']
  addForm.provider = '系统策略'
  addForm.description = ''
  addDialogVisible.value = true
}

const openEditDialog = (row) => {
  editForm.id = row.id
  editForm.name = row.name
  editForm.category = row.category
  editForm.riskLevel = row.riskLevel || 'medium'
  editForm.minAmount = row.minAmount
  editForm.monthlyReturn = row.monthlyReturn
  editForm.maxDrawdown = row.maxDrawdown
  editForm.accountTypeSupport = row.accountTypeSupport
  editForm.supportedExchanges = Array.isArray(row.supportedExchanges)
    ? [...row.supportedExchanges]
    : (row.supportedExchanges ? row.supportedExchanges.split(', ').map(e => e.toLowerCase()) : [])
  editForm.provider = row.provider || '系统策略'
  editForm.description = row.description || ''
  editDialogVisible.value = true
}

const handleAdd = async () => {
  if (!addFormRef.value) return
  await addFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const res = await createStrategy({
          name: addForm.name,
          category: addForm.category,
          riskLevel: addForm.riskLevel,
          minAmount: addForm.minAmount,
          monthlyReturn: addForm.monthlyReturn,
          maxDrawdown: addForm.maxDrawdown,
          accountTypeSupport: addForm.accountTypeSupport,
          supportedExchanges: addForm.supportedExchanges,
          provider: addForm.provider,
          description: addForm.description
        })
        if (res.code === 0) {
          ElMessage.success('策略已创建，待审核')
          addDialogVisible.value = false
          fetchStrategyList()
        } else {
          ElMessage.error(res.message || '创建失败')
        }
      } catch (error) {
        ElMessage.error('创建失败')
      }
    }
  })
}

const handleEditSave = async () => {
  try {
    const res = await updateStrategy(editForm.id, {
      name: editForm.name,
      category: editForm.category,
      riskLevel: editForm.riskLevel,
      minAmount: editForm.minAmount,
      monthlyReturn: editForm.monthlyReturn,
      maxDrawdown: editForm.maxDrawdown,
      accountTypeSupport: editForm.accountTypeSupport,
      supportedExchanges: editForm.supportedExchanges,
      provider: editForm.provider,
      description: editForm.description
    })
    if (res.code === 0) {
      ElMessage.success('保存成功')
      editDialogVisible.value = false
      fetchStrategyList()
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确认通过并上架该策略？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      const res = await approveStrategy(row.id)
      if (res.code === 0) {
        row.status = 'active'
        row.active = true
        ElMessage.success('策略已上架')
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.confirm('确认拒绝该策略？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await rejectStrategy(row.id)
      if (res.code === 0) {
        row.status = 'rejected'
        row.active = false
        ElMessage.success('已拒绝')
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleOffline = (row) => {
  ElMessageBox.confirm('确认下架该策略？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await offlineStrategy(row.id)
      if (res.code === 0) {
        row.status = 'inactive'
        row.active = false
        ElMessage.success('策略已下架')
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleOnline = (row) => {
  ElMessageBox.confirm('确认上架该策略？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      const res = await onlineStrategy(row.id)
      if (res.code === 0) {
        row.status = 'active'
        row.active = true
        ElMessage.success('策略已上架')
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchStrategyList()
})
</script>

<style lang="scss" scoped>
.strategy-list {
  .card {
    background: var(--el-bg-color);
    border-radius: 8px;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.03);

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px 20px;
      border-bottom: 1px solid var(--el-border-color-lighter);

      .card-title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 16px;
        font-weight: 600;
      }
    }

    .card-body {
      padding: 20px;

      .toolbar {
        display: flex;
        gap: 12px;
        margin-bottom: 16px;
        flex-wrap: wrap;
      }

      .pagination {
        margin-top: 20px;
        display: flex;
        justify-content: flex-end;
      }
    }
  }
}
</style>
