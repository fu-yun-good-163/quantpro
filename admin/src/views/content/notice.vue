<template>
  <div class="notice-list">
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><Bell /></el-icon>
          公告管理
        </span>
        <el-button type="primary" size="small" @click="openAddDialog">
          <el-icon><Plus /></el-icon> 发布公告
        </el-button>
      </div>
      <div class="card-body">
        <el-table :data="tableData" style="width: 100%;" v-loading="loading">
          <el-table-column prop="title" label="标题" min-width="250" />
          <el-table-column label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getNoticeType(row.type)" size="small">{{ row.typeName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="publishTime" label="发布时间" width="160">
            <template #default="{ row }">
              <span style="font-size: 12px; color: var(--text-muted);">{{ row.publishTime }}</span>
            </template>
          </el-table-column>
          <el-table-column label="置顶" width="80" align="center">
            <template #default="{ row }">
              <span v-if="row.isTop">✅</span>
              <span v-else>❌</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'published'" type="success" size="small">已发布</el-tag>
              <el-tag v-else type="info" size="small">已下线</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
              <el-button
                v-if="row.status === 'published'"
                size="small"
                type="danger"
                @click="handleOffline(row)"
              >下线</el-button>
              <el-button
                v-else
                size="small"
                type="success"
                @click="handlePublish(row)"
              >发布</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布公告'" width="600px">
      <el-form ref="formRef" :model="noticeForm" :rules="noticeRules" label-width="80px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="noticeForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="公告类型" prop="type">
              <el-select v-model="noticeForm.type" style="width: 100%;">
                <el-option label="系统公告" value="system" />
                <el-option label="维护通知" value="maintenance" />
                <el-option label="活动公告" value="activity" />
                <el-option label="版本更新" value="update" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否置顶" prop="isTop">
              <el-select v-model="noticeForm.isTop" style="width: 100%;">
                <el-option label="否" :value="false" />
                <el-option label="是" :value="true" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="noticeForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容，支持换行"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="生效时间">
              <el-date-picker
                v-model="noticeForm.effectiveTime"
                type="datetime"
                placeholder="选择生效时间"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="失效时间">
              <el-date-picker
                v-model="noticeForm.expireTime"
                type="datetime"
                placeholder="选择失效时间"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="handleSave">立即发布</el-button>
        <el-button @click="dialogVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, Plus } from '@element-plus/icons-vue'
import { getNoticeList, createNotice, updateNotice, offlineNotice, publishNotice } from '@/api/index'

const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)
const tableData = ref([])

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const noticeForm = reactive({
  id: null,
  title: '',
  type: 'system',
  isTop: false,
  content: '',
  effectiveTime: null,
  expireTime: null
})

const noticeRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择公告类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

const getNoticeType = (type) => {
  const types = {
    system: 'primary',
    maintenance: 'warning',
    activity: 'success',
    update: 'info'
  }
  return types[type] || 'info'
}

const fetchNoticeList = async () => {
  loading.value = true
  try {
    const res = await getNoticeList({
      page: pagination.page,
      pageSize: pagination.pageSize
    })
    tableData.value = res.data.list
    pagination.total = res.data.total
  } catch (err) {
    ElMessage.error(err.message || '获取公告列表失败')
  } finally {
    loading.value = false
  }
}

const openAddDialog = () => {
  isEdit.value = false
  noticeForm.id = null
  noticeForm.title = ''
  noticeForm.type = 'system'
  noticeForm.isTop = false
  noticeForm.content = ''
  noticeForm.effectiveTime = null
  noticeForm.expireTime = null
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  noticeForm.id = row.id
  noticeForm.title = row.title
  noticeForm.type = row.type
  noticeForm.isTop = row.isTop
  noticeForm.content = row.content || ''
  noticeForm.effectiveTime = row.effectiveTime ? new Date(row.effectiveTime) : null
  noticeForm.expireTime = row.expireTime ? new Date(row.expireTime) : null
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const data = {
          title: noticeForm.title,
          type: noticeForm.type,
          content: noticeForm.content,
          top: noticeForm.isTop,
          effectiveTime: noticeForm.effectiveTime,
          expireTime: noticeForm.expireTime
        }
        if (isEdit.value) {
          await updateNotice(noticeForm.id, data)
          ElMessage.success('编辑成功')
        } else {
          await createNotice(data)
          ElMessage.success('公告已发布')
        }
        dialogVisible.value = false
        fetchNoticeList()
      } catch (err) {
        ElMessage.error(err.message || '操作失败')
      }
    }
  })
}

const handleOffline = (row) => {
  ElMessageBox.confirm('确认下线该公告？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await offlineNotice(row.id)
      row.status = 'offline'
      ElMessage.success('公告已下线')
    } catch (err) {
      ElMessage.error(err.message || '操作失败')
    }
  }).catch(() => {})
}

const handlePublish = (row) => {
  ElMessageBox.confirm('确认重新发布？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await publishNotice(row.id)
      row.status = 'published'
      ElMessage.success('公告已发布')
    } catch (err) {
      ElMessage.error(err.message || '操作失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchNoticeList()
})
</script>
