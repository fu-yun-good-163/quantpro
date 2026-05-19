<template>
  <div class="faq-list">
    <el-alert
      title="前端帮助中心已改为右上角筛选浮层，分类字段对应下方「分类」列。后台新增/编辑 FAQ 时请确保分类填写准确，分类名称将直接展示在前端筛选选项中。"
      type="info"
      show-icon
      style="margin-bottom: 16px;"
    />
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><QuestionFilled /></el-icon>
          FAQ 管理
        </span>
        <el-button type="primary" size="small" @click="openAddDialog">
          <el-icon><Plus /></el-icon> 新增FAQ
        </el-button>
      </div>
      <div class="card-body">
        <div class="toolbar">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索问题关键词"
            style="width: 240px"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="searchForm.category" placeholder="全部分类" style="width: 140px" clearable>
            <el-option label="账号相关" value="account" />
            <el-option label="接口相关" value="api" />
            <el-option label="策略相关" value="strategy" />
            <el-option label="充值提现" value="finance" />
            <el-option label="使用指南" value="guide" />
            <el-option label="安全问题" value="security" />
            <el-option label="财务问题" value="billing" />
          </el-select>
          <el-select v-model="searchForm.status" placeholder="全部状态" style="width: 120px" clearable>
            <el-option label="已发布" value="published" />
            <el-option label="草稿" value="draft" />
            <el-option label="已下线" value="offline" />
          </el-select>
          <div class="toolbar-right">
            <el-button size="small">
              <el-icon><Download /></el-icon> 导出
            </el-button>
          </div>
        </div>
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column prop="question" label="问题" min-width="250" />
          <el-table-column label="分类" width="120">
            <template #default="{ row }">
              <el-tag :type="getCategoryType(row.category)" size="small">{{ row.categoryName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="sort" label="排序" width="80" align="center" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'published'" type="success" size="small">已发布</el-tag>
              <el-tag v-else-if="row.status === 'draft'" type="info" size="small">草稿</el-tag>
              <el-tag v-else type="info" size="small">已下线</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateTime" label="更新时间" width="140">
            <template #default="{ row }">
              <span style="font-size: 12px; color: var(--text-muted);">{{ row.updateTime }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑 FAQ' : '新增 FAQ'" width="600px">
      <el-form ref="formRef" :model="faqForm" :rules="faqRules" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="faqForm.category" style="width: 100%;">
                <el-option label="使用指南" value="guide" />
                <el-option label="安全问题" value="security" />
                <el-option label="财务问题" value="billing" />
                <el-option label="策略问题" value="strategy" />
                <el-option label="账号相关" value="account" />
                <el-option label="接口相关" value="api" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序权重">
              <el-input v-model.number="faqForm.sort" type="number" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="问题" prop="question">
          <el-input v-model="faqForm.question" placeholder="请输入问题" />
        </el-form-item>
        <el-form-item label="解答" prop="answer">
          <el-input
            v-model="faqForm.answer"
            type="textarea"
            :rows="6"
            placeholder="请输入答案"
          />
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
import { QuestionFilled, Plus, Search, Download } from '@element-plus/icons-vue'

const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)

const searchForm = reactive({
  keyword: '',
  category: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 12
})

const tableData = ref([
  { id: 1, question: '如何添加交易所API Key？', category: 'api', categoryName: '接口相关', sort: 1, status: 'published', updateTime: '2026-03-24' },
  { id: 2, question: 'API Key 泄露了怎么办？', category: 'security', categoryName: '安全问题', sort: 2, status: 'published', updateTime: '2026-03-24' },
  { id: 3, question: '策略亏损了能退款吗？', category: 'billing', categoryName: '财务问题', sort: 3, status: 'draft', updateTime: '2026-03-20' },
  { id: 4, question: '如何注册账号？', category: 'account', categoryName: '账号相关', sort: 4, status: 'published', updateTime: '2026-03-18' }
])

const faqForm = reactive({
  id: null,
  category: 'guide',
  sort: 1,
  question: '',
  answer: ''
})

const faqRules = {
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  question: [{ required: true, message: '请输入问题', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入答案', trigger: 'blur' }]
}

const getCategoryType = (category) => {
  const types = {
    account: 'primary',
    api: 'info',
    strategy: 'warning',
    finance: 'success',
    guide: 'info',
    security: 'warning',
    billing: 'info'
  }
  return types[category] || 'info'
}

const openAddDialog = () => {
  isEdit.value = false
  faqForm.id = null
  faqForm.category = 'guide'
  faqForm.sort = 1
  faqForm.question = ''
  faqForm.answer = ''
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  faqForm.id = row.id
  faqForm.category = row.category
  faqForm.sort = row.sort
  faqForm.question = row.question
  faqForm.answer = row.answer || ''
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
  ElMessageBox.confirm('确认删除？', '提示', {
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
