// pages/counselor/contact/index.js - 联系家长
const app = getApp()
const api = require('../../../utils/api')
const util = require('../../../utils/util')

Page({
  data: {
    parentList: [],
    selectedParent: null,
    messageList: [],
    inputMessage: '',
    loading: false
  },

  onLoad() {
    this.loadParents()
  },

  onShow() {
    if (this.data.selectedParent) {
      this.loadMessages()
    }
  },

  // 加载家长列表
  loadParents() {
    const request = require('../../../utils/request')
    request.get('/user/page', {
      current: 1,
      size: 100,
      userType: 2 // 家长类型
    }).then(res => {
      const records = res.data.records || []
      this.setData({ parentList: records })
      if (records.length > 0) {
        this.setData({ selectedParent: records[0] })
        this.loadMessages()
      }
    }).catch(err => {
      console.error('加载家长失败:', err)
    })
  },

  // 选择家长
  onParentChange(e) {
    const index = e.detail.value
    this.setData({ selectedParent: this.data.parentList[index] })
    this.loadMessages()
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

    if (!this.data.selectedParent) {
      wx.showToast({ title: '请选择联系人', icon: 'none' })
      return
    }

    api.sendMessage({
      receiverId: this.data.selectedParent.id,
      content: content,
      messageType: 1
    }).then(() => {
      this.setData({ inputMessage: '' })
      this.loadMessages()
    }).catch(err => {
      console.error('发送失败:', err)
    })
  },

  // 拨打电话
  callParent() {
    if (this.data.selectedParent && this.data.selectedParent.phone) {
      wx.makePhoneCall({ phoneNumber: this.data.selectedParent.phone })
    } else {
      wx.showToast({ title: '暂无联系电话', icon: 'none' })
    }
  }
})
