<template>
  <div class="page-container">
    <!-- 搜索表单 -->
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="活动名称">
        <el-input v-model="queryForm.title" placeholder="请输入活动名称" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
          <el-option label="草稿" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="进行中" :value="2" />
          <el-option label="已结束" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 工具栏 -->
    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>发布志愿活动
      </el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="title" label="活动名称" min-width="200" show-overflow-tooltip />
      <el-table-column prop="communityName" label="发布社区" min-width="150" />
      <el-table-column prop="location" label="活动地点" min-width="150" show-overflow-tooltip />
      <el-table-column prop="startTime" label="开始时间" min-width="160">
        <template #default="{ row }">
          {{ formatDateTime(row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间" min-width="160">
        <template #default="{ row }">
          {{ formatDateTime(row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column label="报名人数" min-width="120">
        <template #default="{ row }">
          {{ row.currentParticipants }} / {{ row.maxParticipants || '不限' }}
        </template>
      </el-table-column>
      <el-table-column prop="creditHours" label="二课学时" min-width="100" />
      <el-table-column prop="status" label="状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusTag(row.status)">
            {{ getStatusName(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="success" @click="handleViewSignup(row)">报名管理</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="活动名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="活动时间" prop="startTime">
          <el-date-picker
            v-model="form.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="报名时间">
          <el-date-picker
            v-model="form.signupRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="报名开始"
            end-placeholder="报名截止"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="人数限制" prop="maxParticipants">
          <el-input-number v-model="form.maxParticipants" :min="0" placeholder="0表示不限" />
          <span style="margin-left: 10px; color: #909399;">0表示不限制人数</span>
        </el-form-item>
        <el-form-item label="二课学时" prop="creditHours">
          <el-input-number v-model="form.creditHours" :min="0" :max="10" :precision="1" />
        </el-form-item>
        <el-form-item label="活动内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入活动内容" />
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
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageVolunteer, addVolunteer, updateVolunteer, deleteVolunteer } from '@/api/volunteer'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const queryForm = reactive({
  title: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  title: '',
  location: '',
  timeRange: [],
  signupRange: [],
  maxParticipants: 0,
  creditHours: 0,
  content: '',
  status: 0
})

const rules = {
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }]
}

const getStatusName = (status) => {
  const map = { 0: '草稿', 1: '已发布', 2: '进行中', 3: '已结束', 4: '已取消' }
  return map[status] || '未知'
}

const getStatusTag = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'warning', 3: '', 4: 'danger' }
  return map[status] || ''
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  return dateStr.replace('T', ' ').substring(0, 16)
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageVolunteer({
      current: pagination.current,
      size: pagination.size,
      ...queryForm
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  pagination.current = 1
  loadData()
}

const resetQuery = () => {
  queryForm.title = ''
  queryForm.status = null
  handleQuery()
}

const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

const handleAdd = () => {
  dialogTitle.value = '发布志愿活动'
  Object.assign(form, { id: null, title: '', location: '', timeRange: [], signupRange: [], maxParticipants: 0, creditHours: 0, content: '', status: 0 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑志愿活动'
  Object.assign(form, { 
    ...row,
    timeRange: [row.startTime, row.endTime],
    signupRange: [row.signupStart, row.signupEnd]
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    const data = {
      ...form,
      startTime: form.timeRange?.[0],
      endTime: form.timeRange?.[1],
      signupStart: form.signupRange?.[0],
      signupEnd: form.signupRange?.[1]
    }
    if (form.id) {
      await updateVolunteer(data)
      ElMessage.success('修改成功')
    } else {
      await addVolunteer(data)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该志愿活动吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteVolunteer(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
}

const handleViewSignup = (row) => {
  ElMessage.info('报名管理功能待实现')
}

onMounted(() => {
  loadData()
})
</script>
