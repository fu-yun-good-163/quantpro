# MEMORY.md - QuantPro 项目长期记忆

_最后更新：2026-05-02_

## 项目技术栈
- **框架**：UniApp + Vue2 Options API
- **生命周期**：`onLoad` / `onShow`（UniApp 生命周期，非 Vue mounted）
- **存储**：`uni.getStorageSync` / `uni.setStorageSync` 跨页面同步
- **样式**：CSS scoped，rpx 单位

## 已完成的主要功能改动

### API管理登录态修复（2026-04-18）
文件：`pages/profile/strategy/api-manage.vue`
- 提取 `_checkLoginAndLoad()` 方法统一处理登录检测
- `onLoad` 和 `onShow` 都调用该方法（不跳过）
- 已登录时主动重置 `needLogin = false`，防止历史状态残留

### 消息中心重构（2026-04-18）
文件：`pages/service/message/list.vue`
- 类拼多多聊天列表风格，统一消息流
- 客服入口置顶（带官方红色 tag + 未读角标）
- 系统推送消息按 `sortTs` 降序排列
- 右上角"全部已读"蓝色胶囊 tag
- 未读状态：图标右上角红点 + 标题加粗

### 首页铃铛未读角标（2026-04-18）
文件：`pages/home/home.vue`
- `data.unreadCount`（初始 0），`onShow` 读取 `uni.getStorageSync('msg_unread_count')`
- 铃铛角标：`v-if="unreadCount > 0"`，最多显示 `99+`
- 消息中心 `_syncUnread()` 写入 Storage + 直接更新首页 vm

## 用户偏好
- 中文回复
- 喜欢类微信/拼多多的聊天列表 UI 风格
- UniApp 开发，需兼容小程序环境
