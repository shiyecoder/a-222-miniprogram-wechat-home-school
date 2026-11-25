Component({
  data: {
    selected: 0,
    list: [
      {
        pagePath: "/pages/index/index",
        icon: "🏠",
        text: "首页"
      },
      {
        pagePath: "/pages/activity/index",
        icon: "🎯",
        text: "活动"
      },
      {
        pagePath: "/pages/notice/index",
        icon: "📬",
        text: "通知"
      },
      {
        pagePath: "/pages/mine/index",
        icon: "👤",
        text: "我的"
      }
    ]
  },
  methods: {
    switchTab(e) {
      const data = e.currentTarget.dataset
      const url = data.path
      wx.switchTab({ url })
    }
  }
})
