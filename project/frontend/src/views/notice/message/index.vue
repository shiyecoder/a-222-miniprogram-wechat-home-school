<template>
  <div class="page-container">
    <!-- 搜索表单 -->
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="消息类型">
        <el-select v-model="queryForm.msgType" placeholder="请选择类型" clearable>
          <el-option label="系统消息" :value="1" />
          <el-option label="私信" :value="2" />
          <el-option label="预警通知" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="阅读状态">
        <el-select v-model="queryForm.readStatus" placeholder="请选择状态" clearable>
          <el-option label="未读" :value="0" />
          <el-option label="已读" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 工具栏 -->
    <div class="table-toolbar">
      <el-button type="primary" @click="handleSend">
        <el-icon><ChatDotRound /></el-icon>发送消息
      </el-button>
      <el-button type="success" @click="handleMarkAllRead">
        <el-icon><Check /></el-icon>全部已读
      </el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="msgType" label="消息类型" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getMsgTypeTag(row.msgType)">
            {{ getMsgTypeName(row.msgType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
      <el-table-column prop="senderName" label="发送人" min-width="100" />
      <el-table-column prop="receiverName" label="接收人" min-width="100" />
      <el-table-column prop="readStatus" label="状态" min-width="80">
        <template #default="{ row }">
          <el-tag :type="row.readStatus === 1 ? 'success' : 'warning'">
            {{ row.readStatus === 1 ? '已读' : '未读' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发送时间" min-width="170">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleView(row)">查看</el-button>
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
    
    <!-- 发送消息弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      title="发送消息"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="消息类型" prop="msgType">
          <el-select v-model="form.msgType" placeholder="请选择消息类型">
            <el-option label="系统消息" :value="1" />
            <el-option label="私信" :value="2" />
            <el-option label="预警通知" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="接收人" prop="receiverId">
          <el-select v-model="form.receiverId" filterable placeholder="请选择接收人">
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="`${user.realName} (${user.username})`"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">发送</el-button>
      </template>
    </el-dialog>
    
    <!-- 查看消息弹窗 -->
    <el-dialog
      v-model="viewVisible"
      title="消息详情"
      width="600px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="消息类型">{{ getMsgTypeName(currentRow.msgType) }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentRow.title }}</el-descriptions-item>
        <el-descriptions-item label="内容">{{ currentRow.content }}</el-descriptions-item>
        <el-descriptions-item label="发送人">{{ currentRow.senderName }}</el-descriptions-item>
        <el-descriptions-item label="发送时间">{{ formatDateTime(currentRow.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageMessage, sendMessage, deleteMessage, markAllRead as markAllReadApi, markRead } from '@/api/message'
import { pageUser } from '@/api/system'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const userList = ref([])
const dialogVisible = ref(false)
const viewVisible = ref(false)
const currentRow = ref({})
const formRef = ref()

const queryForm = reactive({
  msgType: null,
  readStatus: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  msgType: 1,
  receiverId: null,
  title: '',
  content: ''
})

const rules = {
  msgType: [{ required: true, message: '请选择消息类型', trigger: 'change' }],
  receiverId: [{ required: true, message: '请选择接收人', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const getMsgTypeName = (type) => {
  const map = { 1: '系统消息', 2: '私信', 3: '预警通知' }
  return map[type] || '未知'
}

const getMsgTypeTag = (type) => {
  const map = { 1: '', 2: 'success', 3: 'warning' }
  return map[type] || ''
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageMessage({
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

const loadUsers = async () => {
  const res = await pageUser({ current: 1, size: 1000 })
  userList.value = res.data.records || []
}

const handleQuery = () => {
  pagination.current = 1
  loadData()
}

const resetQuery = () => {
  queryForm.msgType = null
  queryForm.readStatus = null
  handleQuery()
}

const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

const handleSend = () => {
  Object.assign(form, { msgType: 1, receiverId: null, title: '', content: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    await sendMessage(form)
    ElMessage.success('发送成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

const handleView = async (row) => {
  currentRow.value = row
  viewVisible.value = true
  if (row.readStatus === 0) {
    await markRead(row.id)
    row.readStatus = 1
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该消息吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteMessage(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
}

const handleMarkAllRead = async () => {
  await markAllReadApi()
  ElMessage.success('已全部标记为已读')
  loadData()
}

onMounted(() => {
  loadData()
  loadUsers()
})
</script>
