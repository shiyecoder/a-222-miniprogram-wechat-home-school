# 家校社管理系统 - 微信小程序（原生版）

## 项目说明

这是一个使用微信小程序原生语法开发的家校社管理系统小程序端。

## 项目结构

```
miniapp-native/
├── app.js              # 应用入口
├── app.json            # 全局配置
├── app.wxss            # 全局样式
├── project.config.json # 项目配置
├── sitemap.json        # 站点地图
├── utils/              # 工具类
│   ├── api.js          # API 接口
│   ├── request.js      # 网络请求封装
│   └── util.js         # 通用工具函数
├── images/             # 图片资源
│   └── tabbar/         # TabBar 图标（需自行添加）
└── pages/              # 页面目录
    ├── login/          # 登录页
    ├── index/          # 首页
    ├── activity/       # 活动相关页面
    ├── notice/         # 通知相关页面
    ├── mine/           # 我的页面
    ├── leave/          # 请假申请
    ├── credit/         # 学时记录
    ├── profile/        # 个人资料
    └── setting/        # 设置页面
```

## 使用说明

### 1. 导入项目

1. 打开微信开发者工具
2. 选择"导入项目"
3. 选择 `miniapp-native` 目录
4. 填入自己的 AppID（或使用测试号）

### 2. 配置后端地址

修改 `app.js` 中的 `baseUrl`：

```javascript
globalData: {
  baseUrl: 'http://localhost:8080/api'  // 改成你的后端地址
}
```

### 3. 添加 TabBar 图标（可选）

在 `images/tabbar/` 目录下添加以下图标文件：
- home.png / home-active.png
- activity.png / activity-active.png
- notice.png / notice-active.png
- mine.png / mine-active.png

图标尺寸建议：81px × 81px

然后修改 `app.json` 中的 tabBar 配置，添加 iconPath 和 selectedIconPath。

### 4. 运行项目

确保后端服务已启动，然后在微信开发者工具中编译运行。

## 功能模块

- **登录**：用户名密码登录，支持记住密码
- **首页**：展示最新通知和热门活动
- **活动**：活动列表、详情、报名、签到
- **通知**：通知列表、详情查看
- **我的**：个人中心、我的活动、学时记录、请假申请、设置

## 技术栈

- 微信小程序原生开发
- WXML + WXSS + JavaScript
- 原生组件和 API

## 注意事项

1. 开发时需要在微信开发者工具中关闭"不校验合法域名"选项（用于本地调试）
2. 正式发布前需要在小程序后台配置服务器域名
3. 部分功能需要真机调试才能正常使用








