import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { useUserStore } from '@/store/user'

// 静态路由
const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'password',
        name: 'Password',
        component: () => import('@/views/password/index.vue'),
        meta: { title: '修改密码' }
      }
    ]
  },
  // 系统管理
  {
    path: '/system',
    component: () => import('@/layout/index.vue'),
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理' }
      },
      {
        path: 'miniMenu',
        name: 'SystemMiniMenu',
        component: () => import('@/views/system/miniMenu/index.vue'),
        meta: { title: '小程序菜单' }
      }
    ]
  },
  // 用户中心
  {
    path: '/userCenter',
    component: () => import('@/layout/index.vue'),
    meta: { title: '用户中心', icon: 'Avatar' },
    children: [
      {
        path: 'student',
        name: 'UserCenterStudent',
        component: () => import('@/views/userCenter/student/index.vue'),
        meta: { title: '学生管理' }
      },
      {
        path: 'parent',
        name: 'UserCenterParent',
        component: () => import('@/views/userCenter/parent/index.vue'),
        meta: { title: '家长管理' }
      },
      {
        path: 'teacher',
        name: 'UserCenterTeacher',
        component: () => import('@/views/userCenter/teacher/index.vue'),
        meta: { title: '教师管理' }
      },
      {
        path: 'community',
        name: 'UserCenterCommunity',
        component: () => import('@/views/userCenter/community/index.vue'),
        meta: { title: '社区管理' }
      }
    ]
  },
  // 组织管理
  {
    path: '/org',
    component: () => import('@/layout/index.vue'),
    meta: { title: '组织管理', icon: 'OfficeBuilding' },
    children: [
      {
        path: 'school',
        name: 'OrgSchool',
        component: () => import('@/views/org/school/index.vue'),
        meta: { title: '学校管理' }
      },
      {
        path: 'college',
        name: 'OrgCollege',
        component: () => import('@/views/org/college/index.vue'),
        meta: { title: '学院管理' }
      },
      {
        path: 'major',
        name: 'OrgMajor',
        component: () => import('@/views/org/major/index.vue'),
        meta: { title: '专业管理' }
      },
      {
        path: 'class',
        name: 'OrgClass',
        component: () => import('@/views/org/class/index.vue'),
        meta: { title: '班级管理' }
      }
    ]
  },
  // 教务管理
  {
    path: '/education',
    component: () => import('@/layout/index.vue'),
    meta: { title: '教务管理', icon: 'Notebook' },
    children: [
      {
        path: 'course',
        name: 'EducationCourse',
        component: () => import('@/views/education/course/index.vue'),
        meta: { title: '课程管理' }
      },
      {
        path: 'schedule',
        name: 'EducationSchedule',
        component: () => import('@/views/education/schedule/index.vue'),
        meta: { title: '课表管理' }
      },
      {
        path: 'score',
        name: 'EducationScore',
        component: () => import('@/views/education/score/index.vue'),
        meta: { title: '成绩管理' }
      },
      {
        path: 'attendance',
        name: 'EducationAttendance',
        component: () => import('@/views/education/attendance/index.vue'),
        meta: { title: '考勤管理' }
      },
      {
        path: 'leave',
        name: 'EducationLeave',
        component: () => import('@/views/education/leave/index.vue'),
        meta: { title: '请假管理' }
      }
    ]
  },
  // 活动管理
  {
    path: '/activity',
    component: () => import('@/layout/index.vue'),
    meta: { title: '活动管理', icon: 'Flag' },
    children: [
      {
        path: 'school',
        name: 'ActivitySchool',
        component: () => import('@/views/activity/school/index.vue'),
        meta: { title: '校级活动' }
      },
      {
        path: 'college',
        name: 'ActivityCollege',
        component: () => import('@/views/activity/college/index.vue'),
        meta: { title: '院级活动' }
      },
      {
        path: 'credit',
        name: 'ActivityCredit',
        component: () => import('@/views/activity/credit/index.vue'),
        meta: { title: '二课学时' }
      },
      {
        path: 'volunteer',
        name: 'ActivityVolunteer',
        component: () => import('@/views/activity/volunteer/index.vue'),
        meta: { title: '志愿活动' }
      }
    ]
  },
  // 通知管理
  {
    path: '/notice',
    component: () => import('@/layout/index.vue'),
    meta: { title: '通知管理', icon: 'Bell' },
    children: [
      {
        path: 'list',
        name: 'NoticeList',
        component: () => import('@/views/notice/list/index.vue'),
        meta: { title: '通知公告' }
      },
      {
        path: 'message',
        name: 'NoticeMessage',
        component: () => import('@/views/notice/message/index.vue'),
        meta: { title: '消息中心' }
      }
    ]
  },
  // 考试管理
  {
    path: '/exam',
    component: () => import('@/layout/index.vue'),
    meta: { title: '考试管理', icon: 'Edit' },
    children: [
      {
        path: 'level',
        name: 'ExamLevel',
        component: () => import('@/views/exam/level/index.vue'),
        meta: { title: '等级考试' }
      },
      {
        path: 'signup',
        name: 'ExamSignup',
        component: () => import('@/views/exam/signup/index.vue'),
        meta: { title: '报名管理' }
      }
    ]
  },
  // 校历管理
  {
    path: '/calendar',
    component: () => import('@/layout/index.vue'),
    meta: { title: '校历管理', icon: 'Calendar' },
    children: [
      {
        path: 'setting',
        name: 'CalendarSetting',
        component: () => import('@/views/calendar/setting/index.vue'),
        meta: { title: '校历设置' }
      }
    ]
  },
  // 404
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  NProgress.start()
  
  const userStore = useUserStore()
  const token = userStore.token
  
  if (to.path === '/login') {
    next()
  } else {
    if (token) {
      next()
    } else {
      next('/login')
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router









