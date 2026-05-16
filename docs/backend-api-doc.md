# QuantPro 前后端接口对接文档

> 版本：v1.1.0  
> 更新：2026-03-24  
> 协议：REST API / HTTPS  
> 前端框架：uni-app  

---

## 变更日志

### v1.1.0（2026-03-24）

| 模块 | 变更类型 | 说明 |
|------|---------|------|
| `POST /api-keys/add` | **字段删除** | 移除请求体中的 `accountType` 和 `accountTypeLabel` 字段，前端新增 API 流程不再需要用户选择账户类型 |
| `GET /api-keys/list` | **字段保留** | 响应中 `accountType` / `accountTypeKey` 字段**保留**，由后端根据交易所 API 权限自动检测并填充 |
| `GET /strategies/list` | **字段新增** | 响应中每条策略新增 `accountTypeSupport` 字段，标注该策略适用的账户类型 |
| `GET /strategies/detail` | **字段新增** | 同上，详情接口同步新增 `accountTypeSupport` |

> **accountType 自动检测说明：** 后端在 `POST /api-keys/verify` 验证通过后，根据交易所返回的账户信息自动识别账户类型（现货/合约/统一账户），写入 API Key 记录，无需前端传递。

---

## 目录

1. [通用规范](#1-通用规范)
2. [认证模块 /auth](#2-认证模块-auth)
3. [用户模块 /user](#3-用户模块-user)
4. [API Key 管理 /api-keys](#4-api-key-管理-api-keys)
5. [策略模块 /strategies](#5-策略模块-strategies)
6. [资产收益 /assets](#6-资产收益-assets)
7. [错误码一览](#7-错误码一览)
8. [前端工具层说明](#8-前端工具层说明)

---

## 1. 通用规范

### 1.1 基础 URL

| 环境 | BaseURL |
|------|---------|
| 开发 | `https://dev-api.quantpro.com` |
| 生产 | `https://api.quantpro.com` |

> 可在 `config/index.js` 的 `API_CONFIG.baseURL` 修改。

### 1.2 请求头

所有需要登录的接口必须带：

```
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

> 前端已在 `utils/request.js` 中自动注入，无需手动处理。

### 1.3 统一响应结构

**所有接口必须返回以下格式：**

```json
{
  "code": 0,
  "message": "ok",
  "data": { ... }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | number | `0` 表示成功，其余为业务错误码 |
| message | string | 成功时为 `"ok"`，失败时为可读错误描述（会直接展示给用户） |
| data | any | 业务数据，成功时必填 |

**HTTP 状态码约定：**

| HTTP Code | 含义 |
|-----------|------|
| 200 | 业务层成功（code 由 data 里决定） |
| 401 | token 无效或过期（前端自动跳登录） |
| 403 | 无权限 |
| 404 | 接口不存在 |
| 5xx | 服务器异常 |

### 1.4 分页参数（列表接口通用）

```json
{
  "page": 1,
  "pageSize": 20
}
```

分页响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "list": [...],
    "total": 100,
    "page": 1,
    "pageSize": 20
  }
}
```

---

## 2. 认证模块 /auth

### 2.1 邮箱登录

```
POST /auth/login
noAuth: true（无需 token）
```

**请求体：**

```json
{
  "email": "user@example.com",
  "password": "Abc12345"
}
```

**响应 data：**

```json
{
  "token": "eyJhbGci...",
  "userInfo": {
    "uid": "10086001",
    "nickname": "QuantPro用户",
    "email": "user@example.com",
    "avatar": "https://...",
    "isVip": false,
    "isAuth": false,
    "expireDate": ""
  }
}
```

---

### 2.2 邮箱注册

```
POST /auth/register
noAuth: true
```

**请求体：**

```json
{
  "email": "user@example.com",
  "password": "Abc12345",
  "emailCode": "123456",
  "inviteCode": "INVITE888"  // 选填
}
```

**响应 data：** 同登录（直接返回 token，注册即登录）

---

### 2.3 发送邮箱验证码

```
POST /auth/send-code
noAuth: true
```

**请求体：**

```json
{
  "email": "user@example.com",
  "type": "register"  // "register" | "reset"
}
```

**响应 data：**

```json
{
  "expireSeconds": 300
}
```

> 频率限制建议：同一邮箱 60 秒内只能发一次。

---

### 2.4 交易所 OAuth 登录

```
POST /auth/exchange-oauth
noAuth: true
```

**请求体：**

```json
{
  "exchange": "binance",  // "binance" | "okx" | "bybit" | "gate"
  "code": "oauth_code_from_exchange",  // 交易所回调的 code
  "state": "optional_state"
}
```

**响应 data：** 同登录

> **注意：** 每个交易所的 OAuth 流程后端需自行对接。

---

### 2.5 登出

```
POST /auth/logout
需要 token
```

**请求体：** 空

**响应 data：** `null`

> 后端需将该 token 加入黑名单（或使 JWT 过期）。

---

### 2.6 忘记密码

```
POST /auth/forgot-password
noAuth: true
```

**请求体：**

```json
{
  "email": "user@example.com"
}
```

**响应 data：** `null`（发送成功即可）

---

## 3. 用户模块 /user

### 3.1 获取当前用户信息

```
GET /user/info
需要 token
```

**响应 data：**

```json
{
  "uid": "10086001",
  "nickname": "QuantPro用户",
  "email": "user@example.com",
  "avatar": "https://...",
  "isVip": true,
  "isAuth": true,
  "expireDate": "2026-12-31",
  "totalAsset": "128560.00",
  "profitRate": 18.6,
  "rank": 88,
  "todayProfit": 320.5,
  "todayRate": 0.25
}
```

---

### 3.2 更新用户信息

```
PUT /user/info
需要 token
```

**请求体（部分字段）：**

```json
{
  "nickname": "新昵称",
  "avatar": "https://..."
}
```

**响应 data：** 更新后的 userInfo（同上）

---

## 4. API Key 管理 /api-keys

### 4.1 获取 API Key 列表

```
GET /api-keys/list
需要 token
```

**响应 data：**

```json
[
  {
    "id": "ak_001",
    "name": "OKX主账户",
    "exchange": "OKX",
    "exchangeKey": "okx",
    "accountType": "现货账户",
    "accountTypeKey": "spot",
    "logo": "🟠",
    "color": "#f0b429",
    "apiKey": "okx_api_key_abc123xyz",  // 只返回部分掩码，或返回前4+后4位
    "enabled": true,
    "runningStrategies": ["黄金趋势策略", "BTC信号跟随"],
    "createdAt": "2026-01-01T12:00:00Z"
  }
]
```

> `apiKey` 字段：出于安全，后端只返回掩码形式（如 `okx_****_xyz`），不返回明文。

---

### 4.2 新增 API Key

```
POST /api-keys/add
需要 token
```

**请求体：**

```json
{
  "exchange": "okx",
  "exchangeName": "OKX",
  "remarkName": "OKX主账户",
  "apiKey": "xxxxxxxxxxxxxxxxxxx",
  "secretKey": "yyyyyyyyyyyyyyyyyyyyyy",
  "passphrase": "mypassphrase123"  // 仅 OKX 必填，其余可不传
}
```

> ⚠️ **v1.1.0 变更：** `accountType` 和 `accountTypeLabel` 字段已从请求体中**移除**。  
> 账户类型由后端在验证 API Key 时自动从交易所接口检测，写入 `accountType` / `accountTypeKey` 字段，前端无需传递。

**响应 data：** 新建的 API Key 对象（同列表单条，包含后端自动填充的 `accountType`）

> **安全要求：** 后端存储时 `secretKey` 和 `passphrase` 必须加密存储（AES-256 或使用 KMS）。

---

### 4.3 验证 API Key 连接

```
POST /api-keys/verify
需要 token
```

**两种使用场景：**

**场景 A：新增时验证（传明文 Key）**

```json
{
  "exchange": "okx",
  "apiKey": "xxxxxxxxxxxxxxxxxxx",
  "secretKey": "yyyyyyyyyyyyyyyyyyyyyy",
  "passphrase": "mypassphrase123"
}
```

**场景 B：已有 Key 重新验证（传 id）**

```json
{
  "id": "ak_001"
}
```

**响应 data：**

```json
{
  "valid": true,
  "permissions": ["read", "trade"],  // 检测到的权限列表
  "accountInfo": {
    "uid": "12345678",
    "totalBalance": "10000.00"
  }
}
```

---

### 4.4 启用/禁用 API Key

```
POST /api-keys/toggle
需要 token
```

**请求体：**

```json
{
  "id": "ak_001",
  "enabled": false
}
```

**响应 data：**

```json
{
  "id": "ak_001",
  "enabled": false
}
```

---

### 4.5 修改备注名称

```
PUT /api-keys/rename
需要 token
```

**请求体：**

```json
{
  "id": "ak_001",
  "name": "OKX备用账户"
}
```

**响应 data：** 更新后的 API Key 对象

---

### 4.6 删除 API Key

```
DELETE /api-keys/delete
需要 token
```

**请求体：**

```json
{
  "id": "ak_001"
}
```

**响应 data：** `null`

> 删除时后端需同步停止该 Key 关联的所有运行中策略。

---

## 5. 策略模块 /strategies

### 5.1 策略市场列表

```
GET /strategies/list
需要 token
```

**查询参数：**

```
page=1&pageSize=20&category=trend
```

**响应 data：**

```json
{
  "list": [
    {
      "id": "st_001",
      "name": "黄金趋势策略",
      "category": "trend",
      "description": "跟随主流趋势，适合中线持仓",
      "profitRate": 32.5,
      "maxDrawdown": 8.2,
      "followers": 1280,
      "monthlyReturn": 5.6,
      "riskLevel": "medium",  // "low" | "medium" | "high"
      "accountTypeSupport": "spot",  // "spot"=仅现货 | "contract"=仅合约 | "both"=两者皆可
      "supportedExchanges": ["okx", "binance"],
      "minAmount": 1000,
      "createdAt": "2025-06-01T00:00:00Z"
    }
  ],
  "total": 50,
  "page": 1,
  "pageSize": 20
}
```

> **accountTypeSupport 说明：**
> - `"spot"` — 仅适用于现货账户，无杠杆策略
> - `"contract"` — 仅适用于合约账户，含做多/做空方向
> - `"both"` — 两者皆可，但建议前端提示用户合约账户需配置不同风险参数

---

### 5.2 我的策略列表

```
GET /my-strategies/list
需要 token
```

**响应 data：** 参考 5.1，额外包含：

```json
{
  "apiKeyId": "ak_001",
  "followedAt": "2026-01-15T08:00:00Z",
  "status": "running",  // "running" | "paused" | "stopped"
  "investAmount": 5000,
  "currentProfit": 320.5,
  "currentProfitRate": 6.41
}
```

---

### 5.3 策略详情

```
GET /strategies/detail?id=st_001
需要 token
```

---

### 5.4 跟随策略

```
POST /strategies/follow
需要 token
```

**请求体：**

```json
{
  "strategyId": "st_001",
  "apiKeyId": "ak_001",
  "amount": 5000
}
```

**响应 data：**

```json
{
  "followId": "follow_001",
  "status": "running"
}
```

---

### 5.5 取消跟随

```
POST /strategies/unfollow
需要 token
```

**请求体：**

```json
{
  "strategyId": "st_001"
}
```

**响应 data：** `null`

---

## 6. 资产收益 /assets

### 6.1 资产概览

```
GET /assets/overview
需要 token
```

**响应 data：**

```json
{
  "totalAsset": "128560.00",
  "totalProfit": "12580.00",
  "totalProfitRate": 18.6,
  "rank": 88,
  "todayProfit": 320.5,
  "todayRate": 0.25
}
```

---

### 6.2 收益明细

```
GET /assets/profit-detail
需要 token
```

**查询参数：**

```
page=1&pageSize=20&startDate=2026-01-01&endDate=2026-03-31
```

**响应 data（分页）：**

```json
{
  "list": [
    {
      "date": "2026-03-23",
      "profit": 320.5,
      "rate": 0.25,
      "strategyName": "黄金趋势策略"
    }
  ],
  "total": 90
}
```

---

### 6.3 交易记录

```
GET /assets/trade-records
需要 token
```

**响应 data（分页）：**

```json
{
  "list": [
    {
      "id": "tr_001",
      "symbol": "BTC/USDT",
      "side": "buy",
      "price": "65000.00",
      "amount": "0.1",
      "total": "6500.00",
      "status": "filled",
      "exchange": "OKX",
      "strategyName": "黄金趋势策略",
      "createdAt": "2026-03-23T10:00:00Z"
    }
  ],
  "total": 58
}
```

---

### 6.4 收益排名

```
GET /assets/rank
需要 token
```

**响应 data：**

```json
{
  "myRank": 88,
  "list": [
    {
      "rank": 1,
      "nickname": "用户****001",
      "avatar": "https://...",
      "profitRate": 58.3,
      "isMe": false
    }
  ]
}
```

---

### 6.5 止损记录

```
GET /assets/stoploss
需要 token
```

**响应 data（分页）：**

```json
{
  "list": [
    {
      "id": "sl_001",
      "strategyName": "黄金网格策略",
      "triggerAt": "2026-02-15T14:30:00Z",
      "loss": -280.5,
      "symbol": "ETH/USDT",
      "reason": "触发最大回撤限制"
    }
  ],
  "total": 3
}
```

---

## 7. 错误码一览

| code | 含义 | 建议处理 |
|------|------|---------|
| 0 | 成功 | 正常处理 |
| 1001 | 邮箱或密码错误 | 提示用户 |
| 1002 | 验证码错误或过期 | 提示重新获取 |
| 1003 | 邮箱已注册 | 提示去登录 |
| 1004 | 邀请码无效 | 提示用户 |
| 1005 | 账号已被封禁 | 提示联系客服 |
| 2001 | API Key 格式错误 | 提示用户检查 |
| 2002 | API Key 验证失败（交易所拒绝） | 提示重新检查权限 |
| 2003 | API Key 数量超出套餐限制 | 提示升级 VIP |
| 2004 | API Key 不存在或无权操作 | 刷新列表 |
| 3001 | 策略不存在 | 返回列表 |
| 3002 | 跟随策略数量超出限制 | 提示升级 VIP |
| 3003 | 投入金额不足最低要求 | 提示最低金额 |
| 9001 | 参数缺失或格式错误 | 检查请求体 |
| 9999 | 服务器内部错误 | 提示稍后重试 |

---

## 8. 前端工具层说明

### 文件结构

```
utils/
├── request.js     # HTTP 请求封装（uni.request + token + 错误处理）
├── api.js         # 业务接口方法（按模块组织）
├── auth.js        # 登录态管理（token 存取、跳转守卫）
├── storage.js     # 本地存储封装（含加密存储）
└── validator.js   # 表单验证工具
```

### 使用示例

```js
// 页面中引入
import api from '@/utils/api.js'

// 登录
async onLogin() {
  try {
    const res = await api.auth.login({ email, password })
    // res 即后端返回的 data 字段内容
    Auth.login(res.token, 'email', res.userInfo)
  } catch (err) {
    // 错误 toast 已自动弹出，此处可做额外处理（如清空密码框）
  }
}

// 获取 API 列表（loading 自动显示/隐藏）
async loadList() {
  const list = await api.apiKeys.list()
  this.apiList = list
}
```

### request.js 配置项

```js
http.post('/path', data, {
  loading: true,          // 是否显示 loading（默认 true）
  loadingText: '加载中', // loading 文案
  noAuth: false,          // 是否跳过 token 注入（登录注册用）
})
```

### 后端响应与前端接收映射

```
后端返回：
{ "code": 0, "message": "ok", "data": { "token": "xxx", "userInfo": {...} } }

前端 await 拿到的：
{ "token": "xxx", "userInfo": {...} }   ← 只有 data 部分，code/message 已在 request.js 处理
```

---

## 附：域名配置方法

修改 `config/index.js`：

```js
export const API_CONFIG = {
  baseURL: isDev
    ? 'https://dev-api.your-domain.com'   // 改这里（开发环境）
    : 'https://api.your-domain.com',       // 改这里（生产环境）
  timeout: 15000,
  ...
}
```

> 小程序还需在 `manifest.json` 或微信开发者工具后台配置合法域名白名单。
