<template>
  <div class="page-container">
    <!-- 搜索表单 -->
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="学号">
        <el-input v-model="queryForm.studentNo" placeholder="请输入学号" clearable />
      </el-form-item>
      <el-form-item label="请假类型">
        <el-select v-model="queryForm.leaveType" placeholder="请选择类型" clearable>
          <el-option label="事假" :value="1" />
          <el-option label="病假" :value="2" />
          <el-option label="其他" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
          <el-option label="待家长审批" :value="0" />
          <el-option label="待辅导员审批" :value="1" />
          <el-option label="已通过" :value="2" />
          <el-option label="已拒绝" :value="3" />
          <el-option label="已销假" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="studentNo" label="学号" min-width="120" />
      <el-table-column prop="studentName" label="姓名" min-width="100" />
      <el-table-column prop="className" label="班级" min-width="150" />
      <el-table-column prop="leaveType" label="请假类型" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getLeaveTypeTag(row.leaveType)">
            {{ getLeaveTypeName(row.leaveType) }}
          </el-tag>
        </template>
      </el-table-column>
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
      <el-table-column prop="reason" label="请假原因" min-width="200" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" min-width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusTag(row.status)">
            {{ getStatusName(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" min-width="160">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleView(row)">查看</el-button>
          <el-button link type="success" v-if="row.status === 1" @click="handleApprove(row)">审批</el-button>
          <el-button link type="danger" v-if="row.status === 1" @click="handleReject(row)">拒绝</el-button>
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
    
    <!-- 查看详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="请假详情"
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="学号">{{ currentRow.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ currentRow.studentName }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ currentRow.className }}</el-descriptions-item>
        <el-descriptions-item label="请假类型">{{ getLeaveTypeName(currentRow.leaveType) }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatDateTime(currentRow.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatDateTime(currentRow.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="请假原因" :span="2">{{ currentRow.reason }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(currentRow.status)">
            {{ getStatusName(currentRow.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDateTime(currentRow.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="家长意见" :span="2">{{ currentRow.parentOpinion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="辅导员意见" :span="2">{{ currentRow.counselorOpinion || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
    
    <!-- 审批弹窗 -->
    <el-dialog
      v-model="approveVisible"
      title="审批请假"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="approveFormRef" :model="approveForm" label-width="100px">
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.opinion" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApprove" :loading="submitLoading">确定审批</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageLeave, approveLeave } from '@/api/education'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const approveVisible = ref(false)
const currentRow = ref({})

const queryForm = reactive({
  studentNo: '',
  leaveType: null,
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const approveForm = reactive({
  id: null,
  opinion: ''
})

const getLeaveTypeName = (type) => {
  const map = { 1: '事假', 2: '病假', 3: '其他' }
  return map[type] || '未知'
}

const getLeaveTypeTag = (type) => {
  const map = { 1: '', 2: 'warning', 3: 'info' }
  return map[type] || ''
}

const getStatusName = (status) => {
  const map = { 0: '待家长审批', 1: '待辅导员审批', 2: '已通过', 3: '已拒绝', 4: '已销假' }
  return map[status] || '未知'
}

const getStatusTag = (status) => {
  const map = { 0: 'warning', 1: '', 2: 'success', 3: 'danger', 4: 'info' }
  return map[status] || ''
}

// 时间格式化
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageLeave({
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
  queryForm.studentNo = ''
  queryForm.leaveType = null
  queryForm.status = null
  handleQuery()
}

const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

const handleView = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

const handleApprove = (row) => {
  currentRow.value = row
  approveForm.id = row.id
  approveForm.opinion = ''
  approveVisible.value = true
}

const submitApprove = async () => {
  submitLoading.value = true
  try {
    await approveLeave(approveForm.id, 2, approveForm.opinion)
    ElMessage.success('审批成功')
    approveVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

const handleReject = (row) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝请假', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'textarea'
  }).then(async ({ value }) => {
    await approveLeave(row.id, 3, value)
    ElMessage.success('已拒绝')
    loadData()
  })
}

onMounted(() => {
  loadData()
})
</script>
