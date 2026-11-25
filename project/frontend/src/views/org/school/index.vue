<template>
  <div class="page-container">
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="学校名称">
        <el-input v-model="queryForm.schoolName" placeholder="请输入学校名称" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增学校</el-button>
    </div>
    
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="schoolName" label="学校名称" />
      <el-table-column prop="schoolCode" label="学校代码" width="150" />
      <el-table-column prop="address" label="地址" />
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
        <el-form-item label="学校名称" prop="schoolName">
          <el-input v-model="form.schoolName" placeholder="请输入学校名称" />
        </el-form-item>
        <el-form-item label="学校代码" prop="schoolCode">
          <el-input v-model="form.schoolCode" placeholder="请输入学校代码" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" />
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
import { pageSchool, addSchool, updateSchool, deleteSchool } from '@/api/org'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const queryForm = reactive({ schoolName: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive({ id: null, schoolName: '', schoolCode: '', address: '', description: '', status: 1 })
const rules = { schoolName: [{ required: true, message: '请输入学校名称', trigger: 'blur' }] }

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageSchool({ current: pagination.current, size: pagination.size, ...queryForm })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally { loading.value = false }
}

const handleQuery = () => { pagination.current = 1; loadData() }
const resetQuery = () => { queryForm.schoolName = ''; handleQuery() }
const handleAdd = () => { dialogTitle.value = '新增学校'; Object.assign(form, { id: null, schoolName: '', schoolCode: '', address: '', description: '', status: 1 }); dialogVisible.value = true }
const handleEdit = (row) => { dialogTitle.value = '编辑学校'; Object.assign(form, row); dialogVisible.value = true }

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) { await updateSchool(form); ElMessage.success('修改成功') }
  else { await addSchool(form); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该学校吗？', '提示', { type: 'warning' })
    .then(async () => { await deleteSchool(row.id); ElMessage.success('删除成功'); loadData() })
}

onMounted(() => loadData())
</script>









