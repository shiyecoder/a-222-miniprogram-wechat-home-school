<template>
  <div class="page-container">
    <!-- 搜索表单 -->
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="学期">
        <el-select v-model="queryForm.semester" placeholder="请选择学期" clearable>
          <el-option label="2022-2023学年第一学期" value="2022-2023-1" />
          <el-option label="2022-2023学年第二学期" value="2022-2023-2" />
          <el-option label="2023-2024学年第一学期" value="2023-2024-1" />
          <el-option label="2023-2024学年第二学期" value="2023-2024-2" />
          <el-option label="2024-2025学年第一学期" value="2024-2025-1" />
          <el-option label="2024-2025学年第二学期" value="2024-2025-2" />
        </el-select>
      </el-form-item>
      <el-form-item label="学号">
        <el-input v-model="queryForm.studentNo" placeholder="请输入学号" clearable />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="queryForm.studentName" placeholder="请输入姓名" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 工具栏 -->
    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>录入成绩
      </el-button>
      <el-button type="success" @click="handleImport">
        <el-icon><Upload /></el-icon>批量导入
      </el-button>
      <el-button type="warning" @click="handleExport">
        <el-icon><Download /></el-icon>导出成绩
      </el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="semester" label="学期" min-width="180" />
      <el-table-column prop="studentNo" label="学号" min-width="120" />
      <el-table-column prop="studentName" label="姓名" min-width="100" />
      <el-table-column prop="courseName" label="课程" min-width="150" />
      <el-table-column prop="regularScore" label="平时成绩" min-width="100" />
      <el-table-column prop="midtermScore" label="期中成绩" min-width="100" />
      <el-table-column prop="finalScore" label="期末成绩" min-width="100" />
      <el-table-column prop="totalScore" label="总成绩" min-width="100">
        <template #default="{ row }">
          <span :class="{ 'score-fail': row.totalScore < 60 }">{{ row.totalScore }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="gpa" label="绩点" min-width="80" />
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
            <el-option label="2022-2023学年第一学期" value="2022-2023-1" />
            <el-option label="2022-2023学年第二学期" value="2022-2023-2" />
            <el-option label="2023-2024学年第一学期" value="2023-2024-1" />
            <el-option label="2023-2024学年第二学期" value="2023-2024-2" />
            <el-option label="2024-2025学年第一学期" value="2024-2025-1" />
            <el-option label="2024-2025学年第二学期" value="2024-2025-2" />
          </el-select>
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
        <el-form-item label="平时成绩" prop="regularScore">
          <el-input-number v-model="form.regularScore" :min="0" :max="100" :precision="1" />
        </el-form-item>
        <el-form-item label="期中成绩" prop="midtermScore">
          <el-input-number v-model="form.midtermScore" :min="0" :max="100" :precision="1" />
        </el-form-item>
        <el-form-item label="期末成绩" prop="finalScore">
          <el-input-number v-model="form.finalScore" :min="0" :max="100" :precision="1" />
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
import { pageScore, addScore, updateScore, deleteScore, listCourse } from '@/api/education'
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
  semester: '',
  studentNo: '',
  studentName: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  semester: '',
  studentId: null,
  courseId: null,
  regularScore: null,
  midtermScore: null,
  finalScore: null
})

const rules = {
  semester: [{ required: true, message: '请选择学期', trigger: 'change' }],
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageScore({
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
  queryForm.semester = ''
  queryForm.studentNo = ''
  queryForm.studentName = ''
  handleQuery()
}

const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

const handleAdd = () => {
  dialogTitle.value = '录入成绩'
  Object.assign(form, { id: null, semester: '', studentId: null, courseId: null, regularScore: null, midtermScore: null, finalScore: null })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑成绩'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (form.id) {
      await updateScore(form)
      ElMessage.success('修改成功')
    } else {
      await addScore(form)
      ElMessage.success('录入成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该成绩记录吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteScore(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
}

const handleImport = () => {
  ElMessage.info('批量导入功能待实现')
}

const handleExport = () => {
  ElMessage.info('导出成绩功能待实现')
}

onMounted(() => {
  loadData()
  loadStudents()
  loadCourses()
})
</script>

<style scoped>
.score-fail {
  color: #f56c6c;
  font-weight: bold;
}
</style>
