<template>
  <div class="page-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人中心</span>
        </div>
      </template>
      
      <div class="profile-content">
        <div class="avatar-section">
          <el-avatar :size="100" :src="avatarUrl" />
          <el-upload
            class="avatar-uploader"
            action="/api/files/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :on-error="handleAvatarError"
            :before-upload="beforeAvatarUpload"
          >
            <el-button size="small" type="primary">更换头像</el-button>
          </el-upload>
        </div>
        
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="profile-form">
          <el-form-item label="用户名">
            <el-input v-model="form.username" disabled />
          </el-form-item>
          <el-form-item label="姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="请输入姓名" />
          </el-form-item>
          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="form.gender">
              <el-radio :label="1">男</el-radio>
              <el-radio :label="2">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="用户类型">
            <el-input :value="getUserTypeName(form.userType)" disabled />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="loading">保存修改</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import request from '@/utils/request'

const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const form = reactive({
  username: '',
  realName: '',
  gender: 1,
  phone: '',
  email: '',
  avatar: '',
  userType: null
})

// 上传请求头，携带token
const uploadHeaders = computed(() => ({
  Authorization: userStore.token ? `Bearer ${userStore.token}` : ''
}))

// 头像URL，处理相对路径
const avatarUrl = computed(() => {
  if (!form.avatar) return defaultAvatar
  if (form.avatar.startsWith('http')) return form.avatar
  // 后端返回的url已包含/api前缀，直接使用
  if (form.avatar.startsWith('/api')) return form.avatar
  // 兼容旧数据，如果只有/files/开头则加上/api
  if (form.avatar.startsWith('/files')) return '/api' + form.avatar
  return form.avatar
})

const rules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const getUserTypeName = (type) => {
  const map = {
    1: '学生',
    2: '家长',
    3: '校级管理员',
    4: '院级管理员',
    5: '辅导员',
    6: '任课教师',
    7: '社区管理员',
    99: '超级管理员'
  }
  return map[type] || '未知'
}

const loadUserInfo = () => {
  // 从 store 获取用户信息
  Object.assign(form, {
    username: userStore.username,
    realName: userStore.realName,
    gender: userStore.gender || 1,
    phone: userStore.phone || '',
    email: userStore.email || '',
    avatar: userStore.avatar || '',
    userType: userStore.userType
  })
}

// 上传前校验
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

// 上传成功
const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    form.avatar = response.data.url
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

// 上传失败
const handleAvatarError = () => {
  ElMessage.error('头像上传失败')
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await request.put('/user/profile', {
      realName: form.realName,
      gender: form.gender,
      phone: form.phone,
      email: form.email,
      avatar: form.avatar
    })
    ElMessage.success('修改成功')
    // 更新 store 中的用户信息并同步到 localStorage
    userStore.realName = form.realName
    userStore.gender = form.gender
    userStore.phone = form.phone
    userStore.email = form.email
    userStore.avatar = form.avatar
    localStorage.setItem('realName', form.realName)
    localStorage.setItem('avatar', form.avatar || '')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style lang="scss" scoped>
.profile-card {
  max-width: 600px;
  margin: 0 auto;
  
  .card-header {
    font-size: 18px;
    font-weight: 600;
  }
}

.profile-content {
  .avatar-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: 30px;
    
    .avatar-uploader {
      margin-top: 15px;
    }
  }
  
  .profile-form {
    max-width: 400px;
    margin: 0 auto;
  }
}
</style>
