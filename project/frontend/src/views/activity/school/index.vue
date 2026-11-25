<template>
  <div class="page-container">
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="活动标题">
        <el-input v-model="queryForm.title" placeholder="请输入活动标题" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryForm.status" placeholder="请选择" clearable>
          <el-option label="草稿" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="进行中" :value="2" />
          <el-option label="已结束" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>发布校级活动</el-button>
    </div>
    
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column label="封面" width="100">
        <template #default="{ row }">
          <el-image 
            v-if="row.coverImage" 
            :src="getImageUrl(row.coverImage)" 
            :preview-src-list="[getImageUrl(row.coverImage)]"
            fit="cover" 
            style="width: 60px; height: 40px; border-radius: 4px;"
          />
          <div v-else class="no-cover">暂无</div>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="活动标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="location" label="活动地点" width="150" />
      <el-table-column prop="startTime" label="开始时间" width="170">
        <template #default="{ row }">{{ formatDateTime(row.startTime) }}</template>
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="170">
        <template #default="{ row }">{{ formatDateTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column prop="creditHours" label="二课学时" width="100" />
      <el-table-column prop="currentParticipants" label="报名人数" width="100">
        <template #default="{ row }">{{ row.currentParticipants }}/{{ row.maxParticipants || '不限' }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="380" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="success" @click="handleChangeStatus(row, 2)" v-if="row.status === 1">开始活动</el-button>
          <el-button link type="warning" @click="handleChangeStatus(row, 3)" v-if="row.status === 2">结束活动</el-button>
          <el-button link type="warning" @click="handleShowQrCode(row)" v-if="row.status >= 1 && row.status <= 2">签到码</el-button>
          <el-button link type="success" @click="handleGrant(row)" v-if="row.status === 3">发放学时</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container">
      <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
        :total="pagination.total" layout="total, sizes, prev, pager, next" @change="loadData" />
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动标题" />
        </el-form-item>
        <el-form-item label="封面图片">
          <el-upload
            class="cover-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <img v-if="form.coverImage" :src="getImageUrl(form.coverImage)" class="cover-preview" />
            <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 jpg/png 格式，建议尺寸 750x400</div>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="报名开始" prop="signupStart">
              <el-date-picker v-model="form.signupStart" type="datetime" placeholder="选择报名开始时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报名截止" prop="signupEnd">
              <el-date-picker v-model="form.signupEnd" type="datetime" placeholder="选择报名截止时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="人数限制" prop="maxParticipants">
              <el-input-number v-model="form.maxParticipants" :min="0" placeholder="0表示不限" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="二课学时" prop="creditHours">
              <el-input-number v-model="form.creditHours" :min="0" :step="0.5" :precision="1" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="活动内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入活动内容" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    <!-- 签到码二维码弹窗 -->
    <el-dialog v-model="qrDialogVisible" title="活动签到码" width="450px" align-center>
      <div class="qr-container">
        <h3 class="qr-activity-title">{{ qrActivityTitle }}</h3>
        <div class="qr-image-wrap">
          <canvas ref="qrCanvas" style="display:none"></canvas>
          <img v-if="qrDataUrl" :src="qrDataUrl" class="qr-image" />
          <div v-else class="qr-loading">生成中...</div>
        </div>
        <div class="qr-sign-code">签到码：<span class="code-text">{{ qrSignCode }}</span></div>
        <div class="qr-tip">学生可使用小程序扫描二维码签到，或手动输入签到码</div>
      </div>
      <template #footer>
        <el-button @click="qrDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="downloadQrCode">下载二维码</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageActivity, addActivity, updateActivity, deleteActivity, grantCreditHours, getSignCode } from '@/api/activity'
import QRCode from 'qrcode'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const queryForm = reactive({ title: '', status: null, activityType: 1 })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive({ id: null, title: '', activityType: 1, coverImage: '', location: '', startTime: '', endTime: '', signupStart: '', signupEnd: '', maxParticipants: 0, creditHours: 0, content: '', status: 1 })
const rules = { title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }], startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }], endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }] }

// 文件上传配置
const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: localStorage.getItem('token') || '' }))
const getImageUrl = (path) => path ? (path.startsWith('http') ? path : `/api/files/${path}`) : ''

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.coverImage = res.data.filePath
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) { ElMessage.error('只能上传图片文件'); return false }
  if (!isLt5M) { ElMessage.error('图片大小不能超过 5MB'); return false }
  return true
}

const getStatusName = (status) => ({ 0: '草稿', 1: '已发布', 2: '进行中', 3: '已结束', 4: '已取消' }[status] || '')
const getStatusType = (status) => ({ 0: 'info', 1: 'primary', 2: 'success', 3: '', 4: 'danger' }[status] || '')

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageActivity({ current: pagination.current, size: pagination.size, ...queryForm })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally { loading.value = false }
}

const handleQuery = () => { pagination.current = 1; loadData() }
const resetQuery = () => { queryForm.title = ''; queryForm.status = null; handleQuery() }
const handleAdd = () => { dialogTitle.value = '发布校级活动'; Object.assign(form, { id: null, title: '', activityType: 1, coverImage: '', location: '', startTime: '', endTime: '', signupStart: '', signupEnd: '', maxParticipants: 0, creditHours: 0, content: '', status: 1 }); dialogVisible.value = true }
const handleEdit = (row) => { dialogTitle.value = '编辑活动'; Object.assign(form, { ...row, coverImage: row.coverImage || '' }); dialogVisible.value = true }

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.id) { await updateActivity(form); ElMessage.success('修改成功') }
  else { await addActivity(form); ElMessage.success('发布成功') }
  dialogVisible.value = false; loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该活动吗？', '提示', { type: 'warning' })
    .then(async () => { await deleteActivity(row.id); ElMessage.success('删除成功'); loadData() })
}

// 签到码相关
const qrDialogVisible = ref(false)
const qrActivityTitle = ref('')
const qrSignCode = ref('')
const qrDataUrl = ref('')
const qrCanvas = ref()

const handleShowQrCode = async (row) => {
  try {
    const res = await getSignCode(row.id)
    qrActivityTitle.value = res.data.activityTitle
    qrSignCode.value = res.data.signCode
    qrDataUrl.value = ''
    qrDialogVisible.value = true
    await nextTick()
    const dataUrl = await QRCode.toDataURL(res.data.signCode, {
      width: 300,
      margin: 2,
      color: { dark: '#000000', light: '#ffffff' }
    })
    qrDataUrl.value = dataUrl
  } catch (e) {
    ElMessage.error('获取签到码失败')
  }
}

const downloadQrCode = () => {
  if (!qrDataUrl.value) return
  const link = document.createElement('a')
  link.download = `签到码_${qrActivityTitle.value}.png`
  link.href = qrDataUrl.value
  link.click()
}

const statusActionMap = { 2: '开始活动', 3: '结束活动' }
const handleChangeStatus = (row, newStatus) => {
  ElMessageBox.confirm(`确定要${statusActionMap[newStatus]}「${row.title}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await updateActivity({ id: row.id, status: newStatus })
      ElMessage.success(`${statusActionMap[newStatus]}成功`)
      loadData()
    })
}

const handleGrant = (row) => {
  ElMessageBox.confirm('确定要为该活动的参与者发放学时吗？', '提示', { type: 'warning' })
    .then(async () => { await grantCreditHours(row.id); ElMessage.success('学时发放成功'); loadData() })
}

onMounted(() => loadData())
</script>

<style scoped>
.cover-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 200px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.3s;
}
.cover-uploader:hover {
  border-color: #409eff;
}
.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}
.cover-preview {
  width: 200px;
  height: 120px;
  object-fit: cover;
}
.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}
.no-cover {
  width: 60px;
  height: 40px;
  background: #f5f7fa;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #909399;
}
.qr-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}
.qr-activity-title {
  font-size: 18px;
  color: #303133;
  margin-bottom: 20px;
  text-align: center;
}
.qr-image-wrap {
  width: 300px;
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}
.qr-image {
  width: 100%;
  height: 100%;
}
.qr-loading {
  color: #909399;
  font-size: 14px;
}
.qr-sign-code {
  margin-top: 20px;
  font-size: 14px;
  color: #606266;
}
.code-text {
  font-family: 'Courier New', monospace;
  font-weight: 600;
  color: #409eff;
  user-select: all;
  letter-spacing: 1px;
}
.qr-tip {
  margin-top: 12px;
  font-size: 12px;
  color: #909399;
}
</style>








