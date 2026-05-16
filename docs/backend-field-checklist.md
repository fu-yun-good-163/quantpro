# 后端接口字段补充 / 修改清单

> 整理时间：2026-03-25  
> 当前已有接口：`GET /public/strategy/list`、`GET /public/strategy/detail/:id`

---

## 一、结构不一致问题（必须修）

列表接口和详情接口的字段层级**不一样**，前端需要写两套适配代码，容易出 bug。

| 字段 | 列表接口（当前）| 详情接口（当前）| 建议统一为 |
|---|---|---|---|
| `marketType` | 根层 `data[].marketType` | `data.params.marketType` | 统一放 `params` 里 |
| `minInvestment` | 根层 `data[].minInvestment` | `data.params.minInvestment` | 统一放 `params` 里 |
| `defaultStopLoss` | 根层 `data[].defaultStopLoss` | `data.params.defaultStopLoss` | 统一放 `params` 里 |
| `maxPosition` | 根层 `data[].maxPosition` | `data.params.maxPosition` | 统一放 `params` 里 |
| `cycle` | 根层 `data[].cycle` | `data.params.cycle` | 统一放 `params` 里 |
| `tags` | 字符串 `"趋势，止损"` | 数组 `["趋势，止损"]` | 统一为**字符串数组** `["趋势", "止损"]` |

**建议：列表接口的响应结构对齐详情接口，params 单独作为对象，tags 统一为真正的字符串数组。**

---

## 二、缺失字段（必须加）

### 1. `params.tradeType` — 交易类型（最重要）

**当前：没有这个字段**，前端只能靠 `marketType` 里有没有"合约"二字来猜，非常不可靠。

```json
// 建议加入 params 对象中
"params": {
  "tradeType": "spot",   // spot=现货  futures=合约
  ...
}
```

影响范围：策略广场筛选"现货/合约"、详情页"交易类型"预选、运行策略时的类型判断。

---

### 2. `tags` — 标签格式修正

**当前（列表接口）：** `"tags": "趋势，严格止损，大盈亏比，风险控制"` → 整体一个字符串  
**当前（详情接口）：** `"tags": ["趋势，严格止损，大盈亏比，风险控制"]` → 数组但只有一个元素，内容还是逗号拼接的字符串

**建议改为真正的字符串数组：**
```json
"tags": ["趋势", "严格止损", "大盈亏比", "风险控制"]
```

---

### 3. `description` — 策略说明文字

**当前：** `"description": "资金费趋势策略"` → 和 name 一模一样，没有实质内容

**建议：** 填写真实的策略说明，前端详情页"策略说明"模块会展示此字段，用户决策跟单时依赖这段文字。

```json
"description": "基于资金费率的趋势跟随策略，在资金费率异常时顺势建仓，结合止损控制风险，适合波动行情。"
```

---

## 三、performance 字段（有数据后补充）

**当前全是 0：**
```json
"performance": {
  "winRate": 0,
  "maxDrawdown": 0,
  "sharpeRatio": 0,
  "runCount": 0,
  "weeklyReturn": 0,
  "monthlyReturn": 0
}
```

理解策略刚上线还没跑出数据，前端目前显示 `--` 占位。等策略有实际运行数据后，**字段命名确认使用以下格式**，前端按此对接：

| 字段名 | 类型 | 说明 | 示例值 |
|---|---|---|---|
| `winRate` | float | 胜率，0~1 之间 | `0.73`（=73%）|
| `maxDrawdown` | float | 最大回撤，负数 | `-0.042`（=-4.2%）|
| `sharpeRatio` | float | 夏普比率 | `2.18` |
| `runCount` | int | 运行次数 | `1200` |
| `weeklyReturn` | float | 近7日收益率 | `0.0832`（=+8.32%）|
| `monthlyReturn` | float | 近30日收益率 | `0.156`（=+15.6%）|

> 注意：收益率请统一用**小数**（0.0832），不要用百分比字符串（"8.32%"），前端自行格式化展示。

---

## 四、列表接口建议补充分页

**当前：** 直接返回 data 数组，没有分页信息  
**建议：** 加分页结构，策略多了之后前端可以做分页/下拉加载

```json
// 建议结构
{
  "code": 200,
  "data": {
    "list": [...],
    "total": 10,
    "page": 1,
    "pageSize": 20
  }
}
```

---

## 五、优先级汇总

| 优先级 | 问题 | 影响 |
|---|---|---|
| 🔴 P0 | 列表/详情接口结构不一致 | 前端需要两套适配代码，容易出 bug |
| 🔴 P0 | 缺少 `tradeType` 字段 | 现货/合约无法区分，筛选功能失效 |
| 🔴 P0 | `tags` 格式不统一 | 标签展示异常 |
| 🟡 P1 | `description` 内容无效 | 策略说明页空白，用户无法了解策略 |
| 🟡 P1 | `performance` 全为 0 | 胜率/收益全显示 `--`，影响用户决策 |
| 🟢 P2 | 列表接口加分页 | 策略少时影响不大，多了必须加 |
