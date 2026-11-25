<template>
  <div class="page-container">
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="学院名称">
        <el-input v-model="queryForm.collegeName" placeholder="请输入学院名称" clearable />
      </el-form-item>
      <el-form-item label="所属学校">
        <el-select v-model="queryForm.schoolId" placeholder="请选择" clearable>
          <el-option v-for="s in schoolList" :key="s.id" :label="s.schoolName" :value="s.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增学院</el-button>
    </div>
    
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="collegeName" label="学院名称" />
      <el-table-column prop="collegeCode" label="学院代码" width="150" />
      <el-table-column prop="schoolId" label="所属学校" width="200">
        <template #default="{ row }">{{ getSchoolName(row.schoolId) }}</template>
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
        <el-form-item label="所属学校" prop="schoolId">
          <el-select v-model="form.schoolId" placeholder="请选择学校">
            <el-option v-for="s in schoolList" :key="s.id" :label="s.schoolName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学院名称" prop="collegeName">
          <el-input v-model="form.collegeName" placeholder="请输入学院名称" />
        </el-form-item>
        <el-form-item label="学院代码" prop="collegeCode">
          <el-input v-model="form.collegeCode" placeholder="请输入学院代码" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入简介" />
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
import { pageCollege, addCollege, updateCollege, deleteCollege, listSchool } from '@/api/org'

const loading = ref(false)
const tableData = ref([])
const schoolList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const queryForm = reactive({ collegeName: '', schoolId: null })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive({ id: null, schoolId: null, collegeName: '', collegeCode: '', description: '', status: 1 })
const rules = { collegeName: [{ required: true, message: '请输入学院名称', trigger: 'blur' }], schoolId: [{ required: true, message: '请选择学校', trigger: 'change' }] }

const getSchoolName = (id) => schoolList.value.find(s => s.id === id)?.schoolName || ''

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageCollege({ current: pagination.current, size: pagination.size, ...queryForm })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally { loading.value = false }
}

const loadSchools = async () => { const res = await listSchool(); schoolList.value = res.data }
const handleQuery = () => { pagination.current = 1; loadData() }
const resetQuery = () => { queryForm.collegeName = ''; queryForm.schoolId = null; handleQuery() }
const handleAdd = () => { dialogTitle.value = '新增学院'; Object.assign(form, { id: null, schoolId: null, collegeName: '', collegeCode: '', description: '', status: 1 }); dialogVisible.value = true }
const handleEdit = (row) => { dialogTitle.value = '编辑学院'; Object.assign(form, row); dialogVisible.value = true }

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) { await updateCollege(form); ElMessage.success('修改成功') }
  else { await addCollege(form); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该学院吗？', '提示', { type: 'warning' })
    .then(async () => { await deleteCollege(row.id); ElMessage.success('删除成功'); loadData() })
}

onMounted(() => { loadData(); loadSchools() })
</script>









