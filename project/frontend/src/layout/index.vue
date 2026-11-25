<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <div class="sidebar" :class="{ 'is-collapse': isCollapse }">
      <div class="logo">
        <img src="@/assets/logo.svg" alt="Logo" v-if="!isCollapse" />
        <span v-if="!isCollapse">家校社管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#1e293b"
        text-color="#e2e8f0"
        active-text-color="#1a73e8"
        router
      >
        <!-- 首页菜单（固定显示） -->
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        
        <!-- 动态菜单渲染 -->
        <template v-for="menu in menuList" :key="menu.id">
          <!-- 目录类型（有子菜单） -->
          <el-sub-menu v-if="menu.menuType === 1 && menu.children && menu.children.length > 0" :index="menu.path">
            <template #title>
              <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <!-- 子菜单 -->
            <template v-for="child in menu.children" :key="child.id">
              <el-menu-item v-if="child.menuType === 2 && child.visible !== 0" :index="child.path">
                {{ child.menuName }}
              </el-menu-item>
            </template>
          </el-sub-menu>
          
          <!-- 菜单类型（无子菜单） -->
          <el-menu-item v-else-if="menu.menuType === 2 && menu.visible !== 0" :index="menu.path">
            <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </div>
    
    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 顶部导航 -->
      <div class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="avatarUrl" />
              <span class="username">{{ userStore.realName || userStore.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
      
      <!-- 内容区 -->
      <div class="content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'
import {
  HomeFilled,
  Setting,
  OfficeBuilding,
  Flag,
  Bell,
  User,
  UserFilled,
  Menu,
  Cellphone,
  School,
  House,
  Reading,
  Collection,
  Avatar,
  Location,
  Notebook,
  Tickets,
  Calendar,
  Document,
  Clock,
  DocumentRemove,
  Trophy,
  Medal,
  Promotion,
  Coin,
  ChatDotSquare,
  Message,
  Edit,
  EditPen,
  List,
  SetUp,
  Folder
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const activeMenu = computed(() => route.path)

// 头像URL，处理相对路径
const avatarUrl = computed(() => {
  const avatar = userStore.avatar
  if (!avatar) return defaultAvatar
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/api')) return avatar
  if (avatar.startsWith('/files')) return '/api' + avatar
  return avatar
})

// 从 store 获取菜单列表
const menuList = computed(() => {
  return userStore.menus || []
})

// 图标映射表
const iconMap = {
  'HomeFilled': HomeFilled,
  'Setting': Setting,
  'OfficeBuilding': OfficeBuilding,
  'Flag': Flag,
  'Bell': Bell,
  'User': User,
  'UserFilled': UserFilled,
  'Menu': Menu,
  'Cellphone': Cellphone,
  'School': School,
  'House': House,
  'Reading': Reading,
  'Collection': Collection,
  'Avatar': Avatar,
  'Location': Location,
  'Notebook': Notebook,
  'Tickets': Tickets,
  'Calendar': Calendar,
  'Document': Document,
  'Clock': Clock,
  'DocumentRemove': DocumentRemove,
  'Trophy': Trophy,
  'Medal': Medal,
  'Promotion': Promotion,
  'Coin': Coin,
  'ChatDotSquare': ChatDotSquare,
  'Message': Message,
  'Edit': Edit,
  'EditPen': EditPen,
  'List': List,
  'SetUp': SetUp,
  'Folder': Folder
}

// 根据图标名称获取图标组件
const getIconComponent = (iconName) => {
  return iconMap[iconName] || Folder
}

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    })
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'password') {
    router.push('/password')
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  display: flex;
  height: 100vh;
  width: 100vw;
}

.sidebar {
  width: 220px;
  background-color: #1e293b;
  transition: width 0.3s;
  overflow: hidden;
  
  &.is-collapse {
    width: 64px;
  }
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 16px;
    background-color: #0f172a;
    
    img {
      width: 32px;
      height: 32px;
      margin-right: 8px;
    }
    
    span {
      font-size: 16px;
      font-weight: 600;
      color: #fff;
      white-space: nowrap;
    }
  }
  
  .el-menu {
    border-right: none;
    height: calc(100vh - 60px);
    overflow-y: auto;
    overflow-x: hidden;
    
    &::-webkit-scrollbar {
      width: 6px;
    }
    
    &::-webkit-scrollbar-thumb {
      background-color: #475569;
      border-radius: 3px;
    }
    
    &::-webkit-scrollbar-track {
      background-color: transparent;
    }
  }
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  
  .header-left {
    display: flex;
    align-items: center;
    
    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      margin-right: 16px;
      color: #5f6368;
      
      &:hover {
        color: #1a73e8;
      }
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      
      .username {
        margin: 0 8px;
        color: #202124;
      }
    }
  }
}

.content {
  flex: 1;
  padding: 20px;
  overflow: auto;
  background-color: #f8f9fa;
}
</style>









