<template>
  <div class="page-container">
    <!-- 搜索表单 -->
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="学期">
        <el-select v-model="queryForm.semester" placeholder="请选择学期" clearable>
          <el-option label="2024-2025学年第一学期" value="2024-2025-1" />
          <el-option label="2024-2025学年第二学期" value="2024-2025-2" />
          <el-option label="2025-2026学年第一学期" value="2025-2026-1" />
          <el-option label="2025-2026学年第二学期" value="2025-2026-2" />
        </el-select>
      </el-form-item>
      <el-form-item label="班级">
        <el-select v-model="queryForm.classId" placeholder="请选择班级" clearable>
          <el-option
            v-for="cls in classList"
            :key="cls.id"
            :label="cls.className"
            :value="cls.id"
          />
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
        <el-icon><Plus /></el-icon>新增课表
      </el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="semester" label="学期" min-width="180" />
      <el-table-column prop="className" label="班级" min-width="150" />
      <el-table-column prop="courseName" label="课程名称" min-width="150" />
      <el-table-column prop="teacherName" label="任课教师" min-width="100" />
      <el-table-column prop="weekDay" label="星期" min-width="80">
        <template #default="{ row }">
          {{ getWeekDayName(row.weekDay) }}
        </template>
      </el-table-column>
      <el-table-column label="节次" min-width="100">
        <template #default="{ row }">
          第{{ row.startSection }}-{{ row.endSection }}节
        </template>
      </el-table-column>
      <el-table-column prop="classroom" label="教室" min-width="120" />
      <el-table-column label="周次" min-width="100">
        <template #default="{ row }">
          {{ row.startWeek }}-{{ row.endWeek }}周
        </template>
      </el-table-column>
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
            <el-option label="2024-2025学年第一学期" value="2024-2025-1" />
            <el-option label="2024-2025学年第二学期" value="2024-2025-2" />
            <el-option label="2025-2026学年第一学期" value="2025-2026-1" />
            <el-option label="2025-2026学年第二学期" value="2025-2026-2" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级" prop="classId">
          <el-select v-model="form.classId" placeholder="请选择班级">
            <el-option
              v-for="cls in classList"
              :key="cls.id"
              :label="cls.className"
              :value="cls.id"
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
        <el-form-item label="任课教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="请选择教师">
            <el-option
              v-for="teacher in teacherList"
              :key="teacher.id"
              :label="teacher.realName"
              :value="teacher.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="星期" prop="weekDay">
          <el-select v-model="form.weekDay" placeholder="请选择星期">
            <el-option label="星期一" :value="1" />
            <el-option label="星期二" :value="2" />
            <el-option label="星期三" :value="3" />
            <el-option label="星期四" :value="4" />
            <el-option label="星期五" :value="5" />
            <el-option label="星期六" :value="6" />
            <el-option label="星期日" :value="7" />
          </el-select>
        </el-form-item>
        <el-form-item label="节次">
          <el-col :span="11">
            <el-input-number v-model="form.startSection" :min="1" :max="12" placeholder="开始节次" />
          </el-col>
          <el-col :span="2" style="text-align: center;">-</el-col>
          <el-col :span="11">
            <el-input-number v-model="form.endSection" :min="1" :max="12" placeholder="结束节次" />
          </el-col>
        </el-form-item>
        <el-form-item label="教室" prop="classroom">
          <el-input v-model="form.classroom" placeholder="请输入教室" />
        </el-form-item>
        <el-form-item label="周次">
          <el-col :span="11">
            <el-input-number v-model="form.startWeek" :min="1" :max="20" placeholder="开始周" />
          </el-col>
          <el-col :span="2" style="text-align: center;">-</el-col>
          <el-col :span="11">
            <el-input-number v-model="form.endWeek" :min="1" :max="20" placeholder="结束周" />
          </el-col>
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
import { pageSchedule, addSchedule, updateSchedule, deleteSchedule, listCourse } from '@/api/education'
import { pageUser } from '@/api/system'
import { listClass } from '@/api/org'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const classList = ref([])
const courseList = ref([])
const teacherList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const queryForm = reactive({
  semester: '',
  classId: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  semester: '',
  classId: null,
  courseId: null,
  teacherId: null,
  weekDay: 1,
  startSection: 1,
  endSection: 2,
  classroom: '',
  startWeek: 1,
  endWeek: 18
})

const rules = {
  semester: [{ required: true, message: '请选择学期', trigger: 'change' }],
  classId: [{ required: true, message: '请选择班级', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  weekDay: [{ required: true, message: '请选择星期', trigger: 'change' }]
}

const getWeekDayName = (day) => {
  const map = { 1: '星期一', 2: '星期二', 3: '星期三', 4: '星期四', 5: '星期五', 6: '星期六', 7: '星期日' }
  return map[day] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageSchedule({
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

const loadCourses = async () => {
  const res = await listCourse()
  courseList.value = res.data || []
}

const loadTeachers = async () => {
  const res = await pageUser({ current: 1, size: 1000, userTypes: '5,6' })
  teacherList.value = res.data.records || []
}

const loadClasses = async () => {
  const res = await listClass()
  classList.value = res.data || []
}

const handleQuery = () => {
  pagination.current = 1
  loadData()
}

const resetQuery = () => {
  queryForm.semester = ''
  queryForm.classId = null
  handleQuery()
}

const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

const handleAdd = () => {
  dialogTitle.value = '新增课表'
  Object.assign(form, { id: null, semester: '', classId: null, courseId: null, teacherId: null, weekDay: 1, startSection: 1, endSection: 2, classroom: '', startWeek: 1, endWeek: 18 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑课表'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (form.id) {
      await updateSchedule(form)
      ElMessage.success('修改成功')
    } else {
      await addSchedule(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该课表吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteSchedule(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
}

onMounted(() => {
  loadData()
  loadCourses()
  loadTeachers()
  loadClasses()
})
</script>
