// pages/parent/contact/index.js
const app = getApp()
const api = require('../../../utils/api')
const util = require('../../../utils/util')

Page({
  data: {
    children: [],
    selectedChild: null,
    counselor: null,
    messageList: [],
    inputMessage: '',
    loading: false
  },

  onLoad() {
    this.loadChildren()
  },

  onShow() {
    if (this.data.selectedChild) {
      this.loadMessages()
    }
  },

  onPullDownRefresh() {
    if (this.data.selectedChild) {
      this.loadMessages()
    }
    setTimeout(() => wx.stopPullDownRefresh(), 1000)
  },

  // 加载绑定的学生
  loadChildren() {
    api.getMyChildren().then(res => {
      const children = res.data || []
      this.setData({ children })
      if (children.length > 0) {
        this.setData({ selectedChild: children[0] })
        this.loadCounselor()
        this.loadMessages()
      }
    }).catch(err => {
      console.error('加载失败:', err)
    })
  },

  loadCounselor() {
    const child = this.data.selectedChild
    if (!child || !child.id) return
    api.getChildCounselor(child.id).then(res => {
      if (res.data) {
        this.setData({
          counselor: {
            id: res.data.id,
            name: res.data.realName || '辅导员',
            phone: res.data.phone || ''
          }
        })
      } else {
        this.setData({ counselor: null })
      }
    }).catch(() => {
      this.setData({ counselor: null })
    })
  },

  // 加载消息记录
  loadMessages() {
    this.setData({ loading: true })

    api.getMessageList({
      current: 1,
      size: 50
    }).then(res => {
      const records = (res.data.records || []).map(item => ({
        ...item,
        time: util.formatDate(item.sendTime, 'MM-DD HH:mm'),
        isMine: item.senderId === app.globalData.userInfo?.userId
      }))
      this.setData({ messageList: records })
    }).catch(err => {
      console.error('加载消息失败:', err)
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  // 切换学生
  onChildChange(e) {
    const index = e.detail.value
    this.setData({ selectedChild: this.data.children[index] })
    this.loadCounselor()
    this.loadMessages()
  },

  // 输入消息
  onMessageInput(e) {
    this.setData({ inputMessage: e.detail.value })
  },

  // 发送消息
  sendMessage() {
    const content = this.data.inputMessage.trim()
    if (!content) {
      wx.showToast({ title: '请输入消息内容', icon: 'none' })
      return
    }

    if (!this.data.counselor) {
      wx.showToast({ title: '未找到辅导员信息', icon: 'none' })
      return
    }

    api.sendMessage({
      receiverId: this.data.counselor.id,
      content: content,
      messageType: 1 // 文本消息
    }).then(() => {
      this.setData({ inputMessage: '' })
      this.loadMessages()
    }).catch(err => {
      console.error('发送失败:', err)
    })
  },

  // 拨打电话
  callCounselor() {
    if (this.data.counselor && this.data.counselor.phone) {
      wx.makePhoneCall({
        phoneNumber: this.data.counselor.phone
      })
    } else {
      wx.showToast({ title: '暂无联系电话', icon: 'none' })
    }
  }
})
