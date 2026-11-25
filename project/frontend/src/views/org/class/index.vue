<template>
  <div class="page-container">
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="班级名称">
        <el-input v-model="queryForm.className" placeholder="请输入班级名称" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增班级</el-button>
    </div>
    
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="className" label="班级名称" />
      <el-table-column prop="grade" label="年级" width="100" />
      <el-table-column prop="majorId" label="所属专业" width="180">
        <template #default="{ row }">{{ getMajorName(row.majorId) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container">
      <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
        :total="pagination.total" layout="total, sizes, prev, pager, next" @change="loadData" />
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属学院" prop="collegeId">
          <el-select v-model="form.collegeId" placeholder="请选择学院" @change="handleCollegeChange">
            <el-option v-for="c in collegeList" :key="c.id" :label="c.collegeName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="form.majorId" placeholder="请选择专业">
            <el-option v-for="m in majorList" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" placeholder="请输入班级名称" />
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-input v-model="form.grade" placeholder="请输入年级，如2022" />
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
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageClass, addClass, updateClass, deleteClass, listCollege, listMajor } from '@/api/org'

const loading = ref(false)
const tableData = ref([])
const collegeList = ref([])
const majorList = ref([])
const allMajors = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const queryForm = reactive({ className: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive({ id: null, collegeId: null, majorId: null, className: '', grade: '', status: 1 })
const rules = { className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }], majorId: [{ required: true, message: '请选择专业', trigger: 'change' }], collegeId: [{ required: true, message: '请选择学院', trigger: 'change' }] }

const getMajorName = (id) => allMajors.value.find(m => m.id === id)?.majorName || ''

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageClass({ current: pagination.current, size: pagination.size, ...queryForm })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally { loading.value = false }
}

const loadColleges = async () => { const res = await listCollege(); collegeList.value = res.data }
const loadAllMajors = async () => { const res = await listMajor(); allMajors.value = res.data }
const handleCollegeChange = async () => { form.majorId = null; const res = await listMajor(form.collegeId); majorList.value = res.data }
const handleQuery = () => { pagination.current = 1; loadData() }
const resetQuery = () => { queryForm.className = ''; handleQuery() }
const handleAdd = () => { dialogTitle.value = '新增班级'; Object.assign(form, { id: null, collegeId: null, majorId: null, className: '', grade: '', status: 1 }); majorList.value = []; dialogVisible.value = true }
const handleEdit = async (row) => { dialogTitle.value = '编辑班级'; Object.assign(form, row); const res = await listMajor(row.collegeId); majorList.value = res.data; dialogVisible.value = true }

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) { await updateClass(form); ElMessage.success('修改成功') }
  else { await addClass(form); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该班级吗？', '提示', { type: 'warning' })
    .then(async () => { await deleteClass(row.id); ElMessage.success('删除成功'); loadData() })
}

onMounted(() => { loadData(); loadColleges(); loadAllMajors() })
</script>









