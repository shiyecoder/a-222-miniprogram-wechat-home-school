const app = getApp()
const api = require('../../../utils/api')
const util = require('../../../utils/util')

Page({
  data: {
    children: [],
    selectedChild: null,
    attendanceList: [],
    stats: {
      total: 0,
      normal: 0,
      late: 0,
      early: 0,
      leave: 0,
      absent: 0,
      attendanceRate: 100,
      absentRate: 0
    },
    loading: false
  },

  onLoad() {
    this.loadChildren()
  },

  onPullDownRefresh() {
    if (this.data.selectedChild) {
      this.loadAttendance()
    }
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  loadChildren() {
    api.getMyChildren().then(res => {
      const children = res.data || []
      this.setData({ children })
      if (children.length > 0) {
        this.setData({ selectedChild: children[0] })
        this.loadAttendance()
      }
    })
  },

  onChildChange(e) {
    const index = e.detail.value
    this.setData({ selectedChild: this.data.children[index] })
    this.loadAttendance()
  },

  loadAttendance() {
    if (!this.data.selectedChild) return
    this.setData({ loading: true })

    const studentId = this.data.selectedChild.id

    Promise.all([
      api.getChildAttendance(studentId, { current: 1, size: 100 }),
      api.getAbsentStats(studentId)
    ]).then(([attRes, statsRes]) => {
      const records = (attRes.data.records || []).map(item => ({
        ...item,
        date: util.formatDate(item.attendanceDate, 'MM-DD'),
        statusName: this.getStatusName(item.status)
      }))

      const serverStats = statsRes.data || {}
      this.setData({
        attendanceList: records,
        stats: {
          total: serverStats.total || records.length,
          normal: serverStats.normalCount || 0,
          late: serverStats.lateCount || 0,
          early: serverStats.earlyCount || 0,
          leave: serverStats.leaveCount || 0,
          absent: serverStats.absentCount || 0,
          attendanceRate: serverStats.attendanceRate || 100,
          absentRate: serverStats.absentRate || 0
        }
      })
    }).catch(err => {
      console.error('加载考勤失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  getStatusName(status) {
    const names = { 1: '出勤', 2: '迟到', 3: '早退', 4: '请假', 5: '旷课' }
    return names[status] || '未知'
  }
})
