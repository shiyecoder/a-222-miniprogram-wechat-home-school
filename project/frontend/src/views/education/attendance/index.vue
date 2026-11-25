<template>
  <div class="page-container">
    <!-- 搜索表单 -->
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="考勤日期">
        <el-date-picker
          v-model="queryForm.attendanceDate"
          type="date"
          placeholder="选择日期"
          value-format="YYYY-MM-DD"
          clearable
        />
      </el-form-item>
      <el-form-item label="学号">
        <el-input v-model="queryForm.studentNo" placeholder="请输入学号" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
          <el-option label="出勤" :value="1" />
          <el-option label="迟到" :value="2" />
          <el-option label="早退" :value="3" />
          <el-option label="请假" :value="4" />
          <el-option label="旷课" :value="5" />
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
        <el-icon><Plus /></el-icon>录入考勤
      </el-button>
      <el-button type="success" @click="handleBatchAttendance">
        <el-icon><Check /></el-icon>批量考勤
      </el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="attendanceDate" label="考勤日期" min-width="120" />
      <el-table-column prop="studentNo" label="学号" min-width="120" />
      <el-table-column prop="studentName" label="姓名" min-width="100" />
      <el-table-column prop="className" label="班级" min-width="150" />
      <el-table-column prop="courseName" label="课程" min-width="150" />
      <el-table-column prop="status" label="状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusTag(row.status)">
            {{ getStatusName(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="150" />
      <el-table-column prop="recorderName" label="记录人" min-width="100" />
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
        <el-form-item label="考勤日期" prop="attendanceDate">
          <el-date-picker
            v-model="form.attendanceDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="学生" prop="studentId">
          <el-select v-model="form.studentId" filterable placeholder="请选择学生">
            <el-option
              v-for="student in studentList"
              :key="student.id"
              :label="`${student.username} - ${student.realName}`"
              :value="student.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程">
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.courseName"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="考勤状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">出勤</el-radio>
            <el-radio :label="2">迟到</el-radio>
            <el-radio :label="3">早退</el-radio>
            <el-radio :label="4">请假</el-radio>
            <el-radio :label="5">旷课</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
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
import { pageAttendance, addAttendance, updateAttendance, deleteAttendance, listCourse } from '@/api/education'
import { pageUser } from '@/api/system'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const studentList = ref([])
const courseList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const queryForm = reactive({
  attendanceDate: '',
  studentNo: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  attendanceDate: '',
  studentId: null,
  courseId: null,
  status: 1,
  remark: ''
})

const rules = {
  attendanceDate: [{ required: true, message: '请选择考勤日期', trigger: 'change' }],
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  status: [{ required: true, message: '请选择考勤状态', trigger: 'change' }]
}

const getStatusName = (status) => {
  const map = { 1: '出勤', 2: '迟到', 3: '早退', 4: '请假', 5: '旷课' }
  return map[status] || '未知'
}

const getStatusTag = (status) => {
  const map = { 1: 'success', 2: 'warning', 3: 'warning', 4: 'info', 5: 'danger' }
  return map[status] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageAttendance({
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

const loadStudents = async () => {
  const res = await pageUser({ current: 1, size: 1000, userType: 1 })
  studentList.value = res.data.records || []
}

const loadCourses = async () => {
  const res = await listCourse()
  courseList.value = res.data || []
}

const handleQuery = () => {
  pagination.current = 1
  loadData()
}

const resetQuery = () => {
  queryForm.attendanceDate = ''
  queryForm.studentNo = ''
  queryForm.status = null
  handleQuery()
}

const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

const handleAdd = () => {
  dialogTitle.value = '录入考勤'
  Object.assign(form, { id: null, attendanceDate: '', studentId: null, courseId: null, status: 1, remark: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑考勤'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (form.id) {
      await updateAttendance(form)
      ElMessage.success('修改成功')
    } else {
      await addAttendance(form)
      ElMessage.success('录入成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该考勤记录吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteAttendance(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
}

const handleBatchAttendance = () => {
  ElMessage.info('批量考勤功能待实现')
}

onMounted(() => {
  loadData()
  loadStudents()
  loadCourses()
})
</script>
