<template>
  <div class="dashboard">
    <div class="welcome-banner">
      <div class="welcome-text">
        <h2>欢迎使用家校社高校学生管理系统</h2>
        <p>今天是 {{ currentDate }}，祝您工作愉快！</p>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #e3f2fd;">
            <el-icon style="color: #1a73e8;"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">学生总数</div>
            <div class="stat-value">{{ overview.studentCount || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #e8f5e9;">
            <el-icon style="color: #34a853;"><UserFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">教师总数</div>
            <div class="stat-value">{{ overview.teacherCount || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #fff3e0;">
            <el-icon style="color: #fb8c00;"><Flag /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">活动数量</div>
            <div class="stat-value">{{ overview.activityCount || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #fce4ec;">
            <el-icon style="color: #e91e63;"><Bell /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">通知公告</div>
            <div class="stat-value">{{ overview.noticeCount || 0 }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 第二行统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #e8eaf6;">
            <el-icon style="color: #5c6bc0;"><Connection /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">家长总数</div>
            <div class="stat-value">{{ overview.parentCount || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #e0f2f1;">
            <el-icon style="color: #26a69a;"><Tickets /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">活动报名数</div>
            <div class="stat-value">{{ overview.signupCount || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #fff8e1;">
            <el-icon style="color: #ffa000;"><Clock /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">累计学时</div>
            <div class="stat-value">{{ overview.totalCreditHours || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #efebe9;">
            <el-icon style="color: #8d6e63;"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">请假申请</div>
            <div class="stat-value">{{ overview.leaveCount || 0 }}</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 图表第一行 -->
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title">近7天活动趋势</span>
          </template>
          <div ref="activityTrendChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title">用户类型分布</span>
          </template>
          <div ref="userTypeChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表第二行 -->
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title">活动类型统计</span>
          </template>
          <div ref="activityTypeChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title">请假类型分布</span>
          </template>
          <div ref="leaveTypeChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title">学院人数统计</span>
          </template>
          <div ref="collegeChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表第三行 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title">月度活动统计</span>
          </template>
          <div ref="monthlyActivityChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span class="card-title">学时排行榜 TOP 10</span>
          </template>
          <div ref="creditRankingChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <!-- 最新活动 -->
      <el-col :span="12">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span>最新活动</span>
              <el-button link type="primary" @click="$router.push('/activity/school')">查看更多</el-button>
            </div>
          </template>
          <div class="activity-list">
            <div class="activity-item" v-for="item in recentActivities" :key="item.id">
              <div class="activity-icon">
                <el-icon><Flag /></el-icon>
              </div>
              <div class="activity-info">
                <div class="activity-title">{{ item.title }}</div>
                <div class="activity-meta">
                  <span><el-icon><Calendar /></el-icon> {{ formatDate(item.activityTime) }}</span>
                  <span><el-icon><Location /></el-icon> {{ item.location || '待定' }}</span>
                </div>
              </div>
              <el-tag :type="getStatusType(item.status)" size="small">{{ getStatusText(item.status) }}</el-tag>
            </div>
            <el-empty v-if="recentActivities.length === 0" description="暂无活动" :image-size="60" />
          </div>
        </el-card>
      </el-col>
      
      <!-- 最新通知 -->
      <el-col :span="12">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span>最新通知</span>
              <el-button link type="primary" @click="$router.push('/notice')">查看更多</el-button>
            </div>
          </template>
          <div class="notice-list">
            <div class="notice-item" v-for="item in recentNotices" :key="item.id">
              <div class="notice-title">{{ item.title }}</div>
              <div class="notice-meta">
                <span>{{ item.publisherName || '系统' }}</span>
                <span>{{ formatDate(item.createTime) }}</span>
              </div>
            </div>
            <el-empty v-if="recentNotices.length === 0" description="暂无通知" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import {
  getOverview,
  getUserTypeDistribution,
  getActivityTypeStats,
  getActivityTrend,
  getCollegeUserStats,
  getCreditRanking,
  getLeaveStats,
  getMonthlyActivityStats,
  getRecentActivities,
  getRecentNotices
} from '@/api/dashboard'

dayjs.locale('zh-cn')

const currentDate = ref(dayjs().format('YYYY年MM月DD日 dddd'))

// 数据
const overview = ref({})
const recentActivities = ref([])
const recentNotices = ref([])

// 图表refs
const activityTrendChart = ref(null)
const userTypeChart = ref(null)
const activityTypeChart = ref(null)
const leaveTypeChart = ref(null)
const collegeChart = ref(null)
const monthlyActivityChart = ref(null)
const creditRankingChart = ref(null)

// 图表实例
let charts = []

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD')
}

const getStatusType = (status) => {
  const types = { 1: 'success', 2: 'primary', 3: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 1: '报名中', 2: '进行中', 3: '已结束' }
  return texts[status] || '未知'
}

// 初始化活动趋势图
const initActivityTrendChart = async () => {
  const res = await getActivityTrend()
  if (res.code !== 200) return
  
  const chart = echarts.init(activityTrendChart.value)
  charts.push(chart)
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['新增活动', '活动报名'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
    xAxis: { type: 'category', data: res.data.dates },
    yAxis: { type: 'value' },
    series: [
      {
        name: '新增活动',
        type: 'line',
        smooth: true,
        data: res.data.activityCounts,
        itemStyle: { color: '#1a73e8' },
        areaStyle: { color: 'rgba(26, 115, 232, 0.1)' }
      },
      {
        name: '活动报名',
        type: 'line',
        smooth: true,
        data: res.data.signupCounts,
        itemStyle: { color: '#34a853' },
        areaStyle: { color: 'rgba(52, 168, 83, 0.1)' }
      }
    ]
  })
}

// 初始化用户类型分布图
const initUserTypeChart = async () => {
  const res = await getUserTypeDistribution()
  if (res.code !== 200) return
  
  const chart = echarts.init(userTypeChart.value)
  charts.push(chart)
  
  const data = res.data.types.map((name, index) => ({
    name,
    value: res.data.counts[index]
  }))
  
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'horizontal', bottom: 0, itemWidth: 10, itemHeight: 10 },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      label: { show: false },
      data,
      itemStyle: {
        borderRadius: 4,
        borderColor: '#fff',
        borderWidth: 2
      },
      color: ['#1a73e8', '#34a853', '#fbbc04', '#ea4335', '#9c27b0', '#00bcd4']
    }]
  })
}

// 初始化活动类型统计图
const initActivityTypeChart = async () => {
  const res = await getActivityTypeStats()
  if (res.code !== 200) return
  
  const chart = echarts.init(activityTypeChart.value)
  charts.push(chart)
  
  const data = res.data.types.map((name, index) => ({
    name,
    value: res.data.counts[index]
  }))
  
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'horizontal', bottom: 0 },
    series: [{
      type: 'pie',
      radius: '60%',
      center: ['50%', '45%'],
      data,
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      },
      color: ['#1a73e8', '#fb8c00', '#34a853']
    }]
  })
}

// 初始化请假类型分布图
const initLeaveTypeChart = async () => {
  const res = await getLeaveStats()
  if (res.code !== 200) return
  
  const chart = echarts.init(leaveTypeChart.value)
  charts.push(chart)
  
  const data = res.data.types.map((name, index) => ({
    name,
    value: res.data.counts[index]
  }))
  
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'horizontal', bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['35%', '60%'],
      center: ['50%', '45%'],
      roseType: 'area',
      data,
      color: ['#5c6bc0', '#26a69a', '#78909c', '#8d6e63']
    }]
  })
}

// 初始化学院人数统计图
const initCollegeChart = async () => {
  const res = await getCollegeUserStats()
  if (res.code !== 200) return
  
  const chart = echarts.init(collegeChart.value)
  charts.push(chart)
  
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: res.data.colleges.reverse() },
    series: [{
      type: 'bar',
      data: res.data.counts.reverse(),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#1a73e8' },
          { offset: 1, color: '#4285f4' }
        ]),
        borderRadius: [0, 4, 4, 0]
      },
      barWidth: 16
    }]
  })
}

// 初始化月度活动统计图
const initMonthlyActivityChart = async () => {
  const res = await getMonthlyActivityStats()
  if (res.code !== 200) return
  
  const chart = echarts.init(monthlyActivityChart.value)
  charts.push(chart)
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['校级活动', '院级活动', '社区活动'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
    xAxis: { type: 'category', data: res.data.months },
    yAxis: { type: 'value' },
    series: [
      {
        name: '校级活动',
        type: 'bar',
        stack: 'total',
        data: res.data.schoolCounts,
        itemStyle: { color: '#1a73e8' }
      },
      {
        name: '院级活动',
        type: 'bar',
        stack: 'total',
        data: res.data.collegeCounts,
        itemStyle: { color: '#fb8c00' }
      },
      {
        name: '社区活动',
        type: 'bar',
        stack: 'total',
        data: res.data.communityCounts,
        itemStyle: { color: '#34a853' }
      }
    ]
  })
}

// 初始化学时排行榜图
const initCreditRankingChart = async () => {
  const res = await getCreditRanking()
  if (res.code !== 200) return
  
  const chart = echarts.init(creditRankingChart.value)
  charts.push(chart)
  
  const rankings = res.data.rankings || []
  const names = rankings.map(r => r.realName || r.username).reverse()
  const hours = rankings.map(r => r.totalHours || 0).reverse()
  
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '10%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', name: '学时' },
    yAxis: { type: 'category', data: names },
    series: [{
      type: 'bar',
      data: hours,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#ffa726' },
          { offset: 1, color: '#ffcc80' }
        ]),
        borderRadius: [0, 4, 4, 0]
      },
      barWidth: 14,
      label: {
        show: true,
        position: 'right',
        formatter: '{c}h'
      }
    }]
  })
}

// 加载概览数据
const loadOverview = async () => {
  const res = await getOverview()
  if (res.code === 200) {
    overview.value = res.data
  }
}

// 加载最新活动
const loadRecentActivities = async () => {
  const res = await getRecentActivities()
  if (res.code === 200) {
    recentActivities.value = res.data || []
  }
}

// 加载最新通知
const loadRecentNotices = async () => {
  const res = await getRecentNotices()
  if (res.code === 200) {
    recentNotices.value = res.data || []
  }
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  charts.forEach(chart => chart.resize())
}

onMounted(async () => {
  await loadOverview()
  await loadRecentActivities()
  await loadRecentNotices()
  
  await nextTick()
  
  // 初始化所有图表
  initActivityTrendChart()
  initUserTypeChart()
  initActivityTypeChart()
  initLeaveTypeChart()
  initCollegeChart()
  initMonthlyActivityChart()
  initCreditRankingChart()
  
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(chart => chart.dispose())
})
</script>

<style lang="scss" scoped>
.dashboard {
  .welcome-banner {
    background: linear-gradient(135deg, #1a73e8 0%, #4285f4 100%);
    border-radius: 12px;
    padding: 32px;
    margin-bottom: 24px;
    
    .welcome-text {
      h2 {
        color: #fff;
        font-size: 24px;
        font-weight: 600;
        margin-bottom: 8px;
      }
      
      p {
        color: rgba(255, 255, 255, 0.85);
        font-size: 14px;
      }
    }
  }
  
  .stat-row {
    margin-bottom: 24px;
  }
  
  .stat-card {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    display: flex;
    align-items: center;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    transition: transform 0.2s, box-shadow 0.2s;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }
    
    .stat-icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 16px;
      
      .el-icon {
        font-size: 28px;
      }
    }
    
    .stat-info {
      .stat-title {
        font-size: 14px;
        color: #5f6368;
        margin-bottom: 4px;
      }
      
      .stat-value {
        font-size: 28px;
        font-weight: 600;
        color: #202124;
      }
    }
  }

  .chart-card {
    margin-bottom: 20px;
    
    .card-title {
      font-weight: 600;
    }
    
    .chart-container {
      height: 280px;
    }
  }
  
  .dashboard-card {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      span {
        font-weight: 600;
      }
    }
  }
  
  .activity-list {
    .activity-item {
      display: flex;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .activity-icon {
        width: 40px;
        height: 40px;
        background: #e3f2fd;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 12px;
        
        .el-icon {
          font-size: 20px;
          color: #1a73e8;
        }
      }
      
      .activity-info {
        flex: 1;
        
        .activity-title {
          font-size: 14px;
          color: #202124;
          margin-bottom: 4px;
        }
        
        .activity-meta {
          font-size: 12px;
          color: #5f6368;
          
          span {
            margin-right: 16px;
            
            .el-icon {
              margin-right: 4px;
            }
          }
        }
      }
    }
  }
  
  .notice-list {
    .notice-item {
      padding: 12px 0;
      border-bottom: 1px solid #f0f0f0;
      cursor: pointer;
      
      &:last-child {
        border-bottom: none;
      }
      
      &:hover .notice-title {
        color: #1a73e8;
      }
      
      .notice-title {
        font-size: 14px;
        color: #202124;
        margin-bottom: 8px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      
      .notice-meta {
        font-size: 12px;
        color: #5f6368;
        display: flex;
        justify-content: space-between;
      }
    }
  }
}
</style>
