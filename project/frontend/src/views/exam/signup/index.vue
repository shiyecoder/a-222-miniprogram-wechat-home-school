<template>
  <div class="page-container">
    <!-- 搜索表单 -->
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="考试名称">
        <el-select v-model="queryForm.examId" placeholder="请选择考试" clearable>
          <el-option
            v-for="exam in examList"
            :key="exam.id"
            :label="exam.examName"
            :value="exam.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="学号">
        <el-input v-model="queryForm.studentNo" placeholder="请输入学号" clearable />
      </el-form-item>
      <el-form-item label="支付状态">
        <el-select v-model="queryForm.payStatus" placeholder="请选择状态" clearable>
          <el-option label="未支付" :value="0" />
          <el-option label="已支付" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 工具栏 -->
    <div class="table-toolbar">
      <el-button type="success" @click="handleExport">
        <el-icon><Download /></el-icon>导出报名表
      </el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="examName" label="考试名称" min-width="200" />
      <el-table-column prop="studentNo" label="学号" min-width="120" />
      <el-table-column prop="studentName" label="姓名" min-width="100" />
      <el-table-column prop="collegeName" label="学院" min-width="150" />
      <el-table-column prop="className" label="班级" min-width="150" />
      <el-table-column prop="signupTime" label="报名时间" min-width="170">
        <template #default="{ row }">
          {{ formatDateTime(row.signupTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="payStatus" label="支付状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="row.payStatus === 1 ? 'success' : 'warning'">
            {{ row.payStatus === 1 ? '已支付' : '未支付' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="报名状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '有效' : '已取消' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="warning" v-if="row.payStatus === 0" @click="handleConfirmPay(row)">确认支付</el-button>
          <el-button link type="danger" v-if="row.status === 1" @click="handleCancel(row)">取消报名</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageExamSignup, listLevelExam, confirmPay, cancelSignup } from '@/api/exam'

const route = useRoute()
const loading = ref(false)
const tableData = ref([])
const examList = ref([])

const queryForm = reactive({
  examId: null,
  studentNo: '',
  payStatus: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageExamSignup({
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

const loadExams = async () => {
  const res = await listLevelExam()
  examList.value = res.data || []
}

const handleQuery = () => {
  pagination.current = 1
  loadData()
}

const resetQuery = () => {
  queryForm.examId = null
  queryForm.studentNo = ''
  queryForm.payStatus = null
  handleQuery()
}

const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

const handleConfirmPay = (row) => {
  ElMessageBox.confirm('确认该学生已完成支付？', '提示', { type: 'warning' })
    .then(async () => {
      await confirmPay(row.id)
      ElMessage.success('确认成功')
      loadData()
    })
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该学生的报名吗？', '提示', { type: 'warning' })
    .then(async () => {
      await cancelSignup(row.id)
      ElMessage.success('取消成功')
      loadData()
    })
}

const handleExport = () => {
  ElMessage.info('导出功能待实现')
}

onMounted(() => {
  // 从路由参数获取考试ID
  if (route.query.examId) {
    queryForm.examId = Number(route.query.examId)
  }
  loadData()
  loadExams()
})
</script>
