# QuantPro 后端（Java）

Spring Boot **2.7** + JPA + MySQL，与现有 uni-app 前端约定一致：统一响应 `{ code, message, data }`，HTTP 上下文路径 **`/api`**（与前端 `API_CONFIG.baseURL` 如 `https://host/api` 对齐）。

---

## 目录结构

```
backend/
├── pom.xml
├── init.sql                 # MySQL 建表（首次部署执行）
├── .env.example             # 环境变量说明（见下表）
└── src/main/
    ├── java/com/quantpro/
    │   ├── QuantProApplication.java
    │   ├── api/             # ApiResponse 统一包装
    │   ├── config/          # JWT 过滤器、CORS、配置属性、RestTemplate
    │   ├── entity/          # JPA 实体
    │   ├── repo/            # Spring Data JPA
    │   ├── security/        # JWT、BCrypt
    │   ├── service/         # 邮件验证码、AES-GCM、交易所 HTTP
    │   └── web/             # REST 控制器
    └── resources/application.yml
```

---

## 环境要求

- **JDK 8+**（当前工程 `maven.compiler` 目标为 1.8；若使用 JDK 11/17 可在 `pom.xml` 中提高 `java.version`）
- Maven 3.6+
- MySQL 8.0+

---

## 配置说明

数据库、JWT、加密密钥等可通过环境变量覆盖（与 `application.yml` 中 `${VAR:default}` 对应），主要变量：

| 变量 | 说明 |
|------|------|
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PASSWORD` | MySQL 连接 |
| `SECRET_KEY` | JWT 签名密钥（生产务必随机） |
| `ACCESS_TOKEN_EXPIRE_MINUTES` | Token 有效期（分钟） |
| `ENCRYPT_KEY` | API Key 落库 AES 用字符串（UTF-8 取前 32 字节，不足补 0） |
| `SMTP_HOST` / `SMTP_PORT` / `SMTP_USER` / `SMTP_PASSWORD` | 邮件发验证码 |
| `JPA_DDL_AUTO` | 默认 `update`；生产建议 `validate` + 手工迁移 |

---

## 构建与运行

```bash
cd backend
mvn clean package -DskipTests
java -jar target/quantpro-api-1.1.0.jar
```

开发调试：

```bash
mvn spring-boot:run
```

默认端口 **8080**，完整 API 前缀为：`http://localhost:8080/api`  
例如登录：`POST http://localhost:8080/api/auth/login`

---

## 数据库

首次执行：

```bash
mysql -u root -p < init.sql
```

若表结构早于业务代码，可依赖 `JPA_DDL_AUTO=update` 补齐 `user_strategies` 等扩展字段；生产环境请改为受控迁移。

---

## 接口一览

与原先 Python 版对齐的主要路径（均需 `Authorization: Bearer <token>`，除 `/auth/*` 与 `/`、`/health`）：

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /auth/login | 登录 |
| POST | /auth/register | 注册 |
| POST | /auth/send-code | 发验证码 |
| POST | /auth/forgot-password | 忘记密码 |
| POST | /auth/reset-password | 重置密码 |
| POST | /auth/logout | 登出 |
| GET/PUT | /user/info | 用户信息 |
| GET/POST/PUT/DELETE | /api-keys/* | API Key |
| GET | /strategies/list、/strategies/detail | 策略广场 |
| GET | /my-strategies/list | 我的策略 |
| POST | /strategies/follow、unfollow、control、place-order | 跟单与下单 |
| GET | /strategies/positions | 持仓 |
| GET | /assets/* | 资产与记录 |

---

## 生产检查

- 修改 `SECRET_KEY`、`ENCRYPT_KEY`，且二者不要相同。
- 将 `JPA_DDL_AUTO` 设为 `validate` 或关闭自动更新。
- 配置真实 SMTP；未配置时验证码仍会写入数据库但可能无法送达邮箱。
- CORS 当前为放开模式，上线请按域名收紧。
