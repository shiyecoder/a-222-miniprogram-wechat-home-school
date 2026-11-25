<template>
  <div class="error-page">
    <div class="error-content">
      <h1>404</h1>
      <p>抱歉，您访问的页面不存在</p>
      <el-button type="primary" @click="goHome">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}
</script>

<style lang="scss" scoped>
.error-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8f9fa;
  
  .error-content {
    text-align: center;
    
    h1 {
      font-size: 120px;
      font-weight: 700;
      color: #1a73e8;
      margin-bottom: 16px;
    }
    
    p {
      font-size: 18px;
      color: #5f6368;
      margin-bottom: 32px;
    }
  }
}
</style>









