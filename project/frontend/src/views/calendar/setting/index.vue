<template>
  <div class="page-container">
    <!-- 搜索表单 -->
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="学期">
        <el-select v-model="queryForm.semester" placeholder="请选择学期" clearable>
          <el-option label="2025-2026学年第一学期" value="2025-2026-1" />
          <el-option label="2025-2026学年第二学期" value="2025-2026-2" />
        </el-select>
      </el-form-item>
      <el-form-item label="事件类型">
        <el-select v-model="queryForm.eventType" placeholder="请选择类型" clearable>
          <el-option label="假期" :value="1" />
          <el-option label="考试" :value="2" />
          <el-option label="活动" :value="3" />
          <el-option label="其他" :value="4" />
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
        <el-icon><Plus /></el-icon>新增事件
      </el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="semester" label="学期" min-width="180" />
      <el-table-column prop="eventName" label="事件名称" min-width="200" />
      <el-table-column prop="eventType" label="事件类型" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getEventTypeTag(row.eventType)">
            {{ getEventTypeName(row.eventType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="eventDate" label="开始日期" min-width="120" />
      <el-table-column prop="endDate" label="结束日期" min-width="120" />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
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
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学期" prop="semester">
          <el-select v-model="form.semester" placeholder="请选择学期">
            <el-option label="2025-2026学年第一学期" value="2025-2026-1" />
            <el-option label="2025-2026学年第二学期" value="2025-2026-2" />
          </el-select>
        </el-form-item>
        <el-form-item label="事件名称" prop="eventName">
          <el-input v-model="form.eventName" placeholder="请输入事件名称" />
        </el-form-item>
        <el-form-item label="事件类型" prop="eventType">
          <el-select v-model="form.eventType" placeholder="请选择事件类型">
            <el-option label="假期" :value="1" />
            <el-option label="考试" :value="2" />
            <el-option label="活动" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围" prop="eventDate">
          <el-date-picker
            v-model="form.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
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
import { pageCalendar, addCalendar, updateCalendar, deleteCalendar } from '@/api/calendar'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const queryForm = reactive({
  semester: '',
  eventType: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  semester: '',
  eventName: '',
  eventType: 1,
  dateRange: [],
  description: ''
})

const rules = {
  semester: [{ required: true, message: '请选择学期', trigger: 'change' }],
  eventName: [{ required: true, message: '请输入事件名称', trigger: 'blur' }],
  eventType: [{ required: true, message: '请选择事件类型', trigger: 'change' }]
}

const getEventTypeName = (type) => {
  const map = { 1: '假期', 2: '考试', 3: '活动', 4: '其他' }
  return map[type] || '未知'
}

const getEventTypeTag = (type) => {
  const map = { 1: 'success', 2: 'danger', 3: 'warning', 4: 'info' }
  return map[type] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageCalendar({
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
  queryForm.semester = ''
  queryForm.eventType = null
  handleQuery()
}

const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

const handleAdd = () => {
  dialogTitle.value = '新增事件'
  Object.assign(form, { id: null, semester: '', eventName: '', eventType: 1, dateRange: [], description: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑事件'
  Object.assign(form, {
    ...row,
    dateRange: [row.eventDate, row.endDate]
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
      eventDate: form.dateRange?.[0],
      endDate: form.dateRange?.[1]
    }
    if (form.id) {
      await updateCalendar(data)
      ElMessage.success('修改成功')
    } else {
      await addCalendar(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该事件吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteCalendar(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
}

onMounted(() => {
  loadData()
})
</script>
