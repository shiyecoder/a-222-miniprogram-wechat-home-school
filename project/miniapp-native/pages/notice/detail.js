// pages/notice/detail.js
const api = require('../../utils/api')
const util = require('../../utils/util')

Page({
  data: {
    id: null,
    notice: null
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ id: options.id })
      this.loadDetail()
    }
  },

  // 加载详情
  loadDetail() {
    api.getNoticeDetail(this.data.id)
      .then(res => {
        const notice = res.data
        notice.typeName = util.getNoticeTypeName(notice.noticeType)
        notice.dateStr = util.formatDate(notice.publishTime, 'YYYY-MM-DD HH:mm')
        this.setData({ notice })
        
        // 标记已读
        api.markNoticeRead(this.data.id).catch(() => {})
      })
      .catch(err => console.error('加载详情失败:', err))
  }
})








