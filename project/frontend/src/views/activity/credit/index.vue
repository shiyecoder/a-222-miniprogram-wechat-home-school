<template>
  <div class="page-container">
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="学生姓名">
        <el-input v-model="queryForm.studentName" placeholder="请输入学生姓名" clearable />
      </el-form-item>
      <el-form-item label="来源类型">
        <el-select v-model="queryForm.sourceType" placeholder="请选择" clearable>
          <el-option label="校级活动" :value="1" />
          <el-option label="院级活动" :value="2" />
          <el-option label="社区志愿活动" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
      <el-form-item>
        <el-button type="success" @click="handleDownloadTemplate">
          <el-icon style="margin-right: 4px;"><Download /></el-icon>下载模板
        </el-button>
        <el-button type="warning" @click="importDialogVisible = true">
          <el-icon style="margin-right: 4px;"><Upload /></el-icon>导入学时
        </el-button>
      </el-form-item>
    </el-form>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-title">学时记录总数</div>
          <div class="stat-value">{{ stats.totalCount }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-title">校级活动学时</div>
          <div class="stat-value">{{ stats.schoolHours }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-title">院级活动学时</div>
          <div class="stat-value">{{ stats.collegeHours }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-title">志愿活动学时</div>
          <div class="stat-value">{{ stats.volunteerHours }}</div>
        </div>
      </el-col>
    </el-row>

    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="studentName" label="学生姓名" width="120" />
      <el-table-column prop="sourceType" label="来源类型" width="120">
        <template #default="{ row }">
          <el-tag :type="getSourceTypeTag(row.sourceType)">{{ getSourceTypeName(row.sourceType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sourceName" label="来源名称" min-width="200" show-overflow-tooltip />
      <el-table-column prop="creditHours" label="学时数" width="100" />
      <el-table-column prop="grantTime" label="发放时间" width="170" />
      <el-table-column prop="operatorName" label="操作人" width="120" />
      <el-table-column prop="remark" label="备注" width="150" show-overflow-tooltip />
    </el-table>

    <div class="pagination-container">
      <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
        :total="pagination.total" layout="total, sizes, prev, pager, next" @change="loadData" />
    </div>

    <!-- 导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="导入学时" width="520px" :close-on-click-modal="false">
      <div class="import-dialog-content">
        <el-alert title="导入说明" type="info" :closable="false" style="margin-bottom: 16px;">
          <template #default>
            <div style="line-height: 1.8;">
              1. 请先下载导入模板，按照模板格式填写数据<br />
              2. 学号和学生姓名为必填项，学号需与系统中一致<br />
              3. 来源类型：1-校级活动、2-院级活动、3-社区志愿活动<br />
              4. 支持 .xlsx 格式的 Excel 文件
            </div>
          </template>
        </el-alert>
        <div style="text-align: center; margin-bottom: 16px;">
          <el-button type="success" @click="handleDownloadTemplate">
            <el-icon style="margin-right: 4px;"><Download /></el-icon>下载导入模板
          </el-button>
        </div>
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :limit="1"
          accept=".xlsx,.xls"
          :on-change="handleFileChange"
          :on-exceed="handleFileExceed"
          drag
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">拖拽文件到此处，或 <em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">只能上传 xlsx/xls 文件</div>
          </template>
        </el-upload>
      </div>
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="importLoading" :disabled="!selectedFile" @click="handleImport">
          开始导入
        </el-button>
      </template>
    </el-dialog>

    <!-- 导入结果对话框 -->
    <el-dialog v-model="resultDialogVisible" title="导入结果" width="500px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="总行数">{{ importResult.totalRows }}</el-descriptions-item>
        <el-descriptions-item label="成功">
          <el-text type="success">{{ importResult.successCount }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="失败">
          <el-text type="danger">{{ importResult.failCount }}</el-text>
        </el-descriptions-item>
      </el-descriptions>
      <div v-if="importResult.errors && importResult.errors.length > 0" style="margin-top: 16px;">
        <el-text type="danger" style="font-weight: bold;">错误详情：</el-text>
        <div style="max-height: 200px; overflow-y: auto; margin-top: 8px; padding: 12px; background: #fef0f0; border-radius: 4px;">
          <div v-for="(err, idx) in importResult.errors" :key="idx" style="line-height: 1.8; color: #f56c6c;">
            {{ err }}
          </div>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="resultDialogVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, genFileId } from 'element-plus'
import { Download, Upload, UploadFilled } from '@element-plus/icons-vue'
import request from '@/utils/request'
import axios from 'axios'
import { useUserStore } from '@/store/user'

const loading = ref(false)
const tableData = ref([])
const queryForm = reactive({ studentName: '', sourceType: null })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const stats = reactive({ totalCount: 0, schoolHours: 0, collegeHours: 0, volunteerHours: 0 })

const importDialogVisible = ref(false)
const resultDialogVisible = ref(false)
const importLoading = ref(false)
const selectedFile = ref(null)
const uploadRef = ref(null)
const importResult = reactive({ totalRows: 0, successCount: 0, failCount: 0, errors: [] })

const getSourceTypeName = (type) => ({ 1: '校级活动', 2: '院级活动', 3: '社区志愿活动' }[type] || '')
const getSourceTypeTag = (type) => ({ 1: 'danger', 2: 'warning', 3: 'success' }[type] || '')

const loadData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/credit/admin/page',
      method: 'get',
      params: {
        pageNum: pagination.current,
        pageSize: pagination.size,
        studentName: queryForm.studentName || undefined,
        sourceType: queryForm.sourceType || undefined
      }
    })
    const data = res.data
    tableData.value = data.records || []
    pagination.total = data.total || 0
    if (data.stats) {
      stats.totalCount = data.stats.totalCount || 0
      stats.schoolHours = data.stats.schoolHours || 0
      stats.collegeHours = data.stats.collegeHours || 0
      stats.volunteerHours = data.stats.volunteerHours || 0
    }
  } catch (e) {
    console.error('加载学时数据失败', e)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { pagination.current = 1; loadData() }
const resetQuery = () => { queryForm.studentName = ''; queryForm.sourceType = null; handleQuery() }

const handleDownloadTemplate = () => {
  const userStore = useUserStore()
  const link = document.createElement('a')
  link.href = '/api/credit/admin/template'
  const xhr = new XMLHttpRequest()
  xhr.open('GET', '/api/credit/admin/template', true)
  xhr.responseType = 'blob'
  xhr.setRequestHeader('Authorization', `Bearer ${userStore.token}`)
  xhr.onload = () => {
    if (xhr.status === 200) {
      const blob = xhr.response
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = '学时导入模板.xlsx'
      a.click()
      window.URL.revokeObjectURL(url)
    } else {
      ElMessage.error('下载模板失败')
    }
  }
  xhr.onerror = () => { ElMessage.error('下载模板失败') }
  xhr.send()
}

const handleFileChange = (file) => {
  selectedFile.value = file.raw
}

const handleFileExceed = (files) => {
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
    const file = files[0]
    file.uid = genFileId()
    uploadRef.value.handleStart(file)
    selectedFile.value = file
  }
}

const handleImport = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }
  importLoading.value = true
  try {
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    const userStore = useUserStore()
    const res = await axios.post('/api/credit/admin/import', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        'Authorization': `Bearer ${userStore.token}`
      }
    })
    if (res.data.code === 200) {
      const resultData = res.data.data
      importResult.totalRows = resultData.totalRows
      importResult.successCount = resultData.successCount
      importResult.failCount = resultData.failCount
      importResult.errors = resultData.errors || []
      importDialogVisible.value = false
      resultDialogVisible.value = true
      selectedFile.value = null
      if (uploadRef.value) uploadRef.value.clearFiles()
      loadData()
    } else {
      ElMessage.error(res.data.message || '导入失败')
    }
  } catch (e) {
    ElMessage.error('导入失败: ' + (e.response?.data?.message || e.message))
  } finally {
    importLoading.value = false
  }
}

onMounted(() => loadData())
</script>









