<template>
  <div class="page-container">
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="通知标题">
        <el-input v-model="queryForm.title" placeholder="请输入通知标题" clearable />
      </el-form-item>
      <el-form-item label="通知类型">
        <el-select v-model="queryForm.noticeType" placeholder="请选择" clearable>
          <el-option label="校级通知" :value="1" />
          <el-option label="院级通知" :value="2" />
          <el-option label="年级通知" :value="3" />
          <el-option label="班级通知" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>发布通知</el-button>
    </div>
    
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="title" label="通知标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="noticeType" label="通知类型" width="120">
        <template #default="{ row }">
          <el-tag :type="getNoticeTypeTag(row.noticeType)">{{ getNoticeTypeName(row.noticeType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publisherName" label="发布人" width="120" />
      <el-table-column prop="publishTime" label="发布时间" width="170">
        <template #default="{ row }">{{ formatDateTime(row.publishTime) }}</template>
      </el-table-column>
      <el-table-column prop="topFlag" label="置顶" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.topFlag === 1" type="danger">置顶</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已发布' : '草稿' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="handleTop(row)">{{ row.topFlag === 1 ? '取消置顶' : '置顶' }}</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container">
      <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
        :total="pagination.total" layout="total, sizes, prev, pager, next"
        @size-change="loadData" @current-change="loadData" />
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="通知标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知类型" prop="noticeType">
          <el-select v-model="form.noticeType" placeholder="请选择通知类型">
            <el-option label="校级通知" :value="1" />
            <el-option label="院级通知" :value="2" />
            <el-option label="年级通知" :value="3" />
            <el-option label="班级通知" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="通知内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入通知内容" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { formatDateTime } from '@/utils/format'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const queryForm = reactive({ title: '', noticeType: null })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive({ id: null, title: '', noticeType: null, content: '', status: 1 })
const rules = { title: [{ required: true, message: '请输入通知标题', trigger: 'blur' }], noticeType: [{ required: true, message: '请选择通知类型', trigger: 'change' }], content: [{ required: true, message: '请输入通知内容', trigger: 'blur' }] }

const getNoticeTypeName = (type) => ({ 1: '校级通知', 2: '院级通知', 3: '年级通知', 4: '班级通知' }[type] || '')
const getNoticeTypeTag = (type) => ({ 1: 'danger', 2: 'warning', 3: '', 4: 'success' }[type] || '')

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/notice/page', { params: { current: pagination.current, size: pagination.size, ...queryForm } })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally { loading.value = false }
}

const handleQuery = () => { pagination.current = 1; loadData() }
const resetQuery = () => { queryForm.title = ''; queryForm.noticeType = null; handleQuery() }
const handleAdd = () => { dialogTitle.value = '发布通知'; Object.assign(form, { id: null, title: '', noticeType: null, content: '', status: 1 }); dialogVisible.value = true }
const handleEdit = (row) => { dialogTitle.value = '编辑通知'; Object.assign(form, row); dialogVisible.value = true }

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) { await request.put('/notice', form); ElMessage.success('修改成功') }
  else { await request.post('/notice', form); ElMessage.success('发布成功') }
  dialogVisible.value = false; loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该通知吗？', '提示', { type: 'warning' })
    .then(async () => { await request.delete(`/notice/${row.id}`); ElMessage.success('删除成功'); loadData() })
}

const handleTop = async (row) => {
  await request.put(`/notice/${row.id}/top`, null, { params: { topFlag: row.topFlag === 1 ? 0 : 1 } })
  ElMessage.success(row.topFlag === 1 ? '取消置顶成功' : '置顶成功')
  loadData()
}

onMounted(() => loadData())
</script>









