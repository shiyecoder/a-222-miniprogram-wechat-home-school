<template>
  <div class="page-container">
    <!-- 搜索表单 -->
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="工号">
        <el-input v-model="queryForm.username" placeholder="请输入工号" clearable />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="queryForm.realName" placeholder="请输入姓名" clearable />
      </el-form-item>
      <el-form-item label="教师类型">
        <el-select v-model="queryForm.userType" placeholder="请选择类型" clearable @change="handleQuery">
          <el-option label="辅导员" :value="5" />
          <el-option label="任课教师" :value="6" />
        </el-select>
      </el-form-item>
      <el-form-item label="学院">
        <el-select v-model="queryForm.collegeId" placeholder="请选择学院" clearable>
          <el-option
            v-for="college in collegeList"
            :key="college.id"
            :label="college.collegeName"
            :value="college.id"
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
        <el-icon><Plus /></el-icon>新增教师
      </el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="username" label="工号" min-width="120" />
      <el-table-column prop="realName" label="姓名" min-width="100" />
      <el-table-column prop="userType" label="教师类型" min-width="100">
        <template #default="{ row }">
          <el-tag :type="row.userType === 5 ? 'warning' : 'success'">
            {{ row.userType === 5 ? '辅导员' : '任课教师' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="gender" label="性别" min-width="80">
        <template #default="{ row }">
          {{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '未知' }}
        </template>
      </el-table-column>
      <el-table-column prop="collegeName" label="所属学院" min-width="150" />
      <el-table-column prop="phone" label="手机号" min-width="130" />
      <el-table-column prop="status" label="状态" min-width="80">
        <template #default="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            @change="handleStatusChange(row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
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
        <el-form-item label="工号" prop="username">
          <el-input v-model="form.username" placeholder="请输入工号" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!form.id">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="教师类型" prop="userType">
          <el-select v-model="form.userType" placeholder="请选择教师类型">
            <el-option label="辅导员" :value="5" />
            <el-option label="任课教师" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="所属学院" prop="collegeId">
          <el-select v-model="form.collegeId" placeholder="请选择学院">
            <el-option
              v-for="college in collegeList"
              :key="college.id"
              :label="college.collegeName"
              :value="college.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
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
import { pageUser, addUser, updateUser, deleteUser, updateUserStatus } from '@/api/system'
import { listCollege } from '@/api/org'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const collegeList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

// 查询时不指定具体类型，同时查询辅导员(5)和任课教师(6)
const queryForm = reactive({
  username: '',
  realName: '',
  collegeId: null,
  userType: null, // null 表示查询所有教师类型
  userTypes: [5, 6] // 辅导员和任课教师
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  userType: 6, // 默认任课教师
  gender: 1,
  collegeId: null,
  phone: '',
  status: 1
})

const rules = {
  username: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  userType: [{ required: true, message: '请选择教师类型', trigger: 'change' }],
  collegeId: [{ required: true, message: '请选择学院', trigger: 'change' }]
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
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      username: queryForm.username,
      realName: queryForm.realName,
      collegeId: queryForm.collegeId
    }
    // 如果选择了具体类型，使用选择的类型，否则查询所有教师类型
    if (queryForm.userType) {
      params.userType = queryForm.userType
    } else {
      params.userTypes = queryForm.userTypes.join(',')
    }
    const res = await pageUser(params)
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

const loadColleges = async () => {
  const res = await listCollege()
  collegeList.value = res.data || []
}

const handleQuery = () => {
  pagination.current = 1
  loadData()
}

const resetQuery = () => {
  queryForm.username = ''
  queryForm.realName = ''
  queryForm.collegeId = null
  queryForm.userType = null
  handleQuery()
}

const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

const handleAdd = () => {
  dialogTitle.value = '新增教师'
  Object.assign(form, { id: null, username: '', password: '', realName: '', userType: 6, gender: 1, collegeId: null, phone: '', status: 1 })
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑教师'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (form.id) {
      await updateUser(form)
      ElMessage.success('修改成功')
    } else {
      await addUser(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该教师吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteUser(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
}

const handleStatusChange = async (row) => {
  await updateUserStatus(row.id, row.status)
  ElMessage.success('状态修改成功')
}

onMounted(() => {
  loadData()
  loadColleges()
})
</script>
