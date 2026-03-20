# 卖课平台（Vue3 + SpringBoot3）

基于“卖课平台（Vue + SpringBoot）”文档实现，当前版本已覆盖完整主链路：

- 角色权限：超管 / 代理商 / 学员
- 课程管理：创建课程、上/下线、代理上架
- 交易链路：下单、取消、模拟支付、支付网关回调状态机
- 资源链路：超管上传课程资源、学员按已购课程播放/下载
- VIP链路：学员先创建VIP订单，再支付生效包月/包年权益
- 学习链路：学员学习进度自动同步、资源明细与按课程聚合统计
- 风控与治理：支付签名验签、回调重放防护、接口限流、审计日志
- 运维能力：审计查询页面、限流可视化配置（动态覆盖）、登录日志查询
- 数据分析：超管/代理商订单 CSV 导出
- 数据迁移：Flyway（V1/V2/V3/V4/V5/V6）

## 技术栈

- 前端：Vue3 + Vite + Pinia + Element Plus
- 后端：SpringBoot3 + MyBatis-Plus + MySQL + Redis + RabbitMQ + WebSocket + Flyway

## 目录

- `backend`：后端服务
- `frontend`：前端服务
- `backend/src/main/resources/db/migration`：Flyway 迁移脚本
- `backend/src/main/resources/sql/full_init_v6.sql`：整库一键初始化 SQL（不依赖 Flyway）

## 新增能力说明

### 1. 支付签名验签 + 回调重放防护

回调接口：`POST /api/payments/callback`

- 验签算法：`HMAC-SHA256`
- 签名明文格式：

```text
orderNo|payStatus|payChannel|payTradeNo|timestamp|nonce
```

- 配置项：
  - `platform.payment.sign-secret`
  - `platform.payment.sign-window-seconds`
  - `platform.payment.replay-ttl-seconds`

重放防护：`nonce` 写入 Redis，TTL 内重复回调会被拒绝。

### 2. 支付回调状态机

订单状态流转：

- `PENDING -> PAID`
- `PENDING -> CANCELED`

约束：

- 终态不可再次变更
- 同状态重复回调按幂等返回
- 非法状态迁移直接拒绝

### 3. 课程资源播放/下载

超管接口：

- `POST /api/admin/courses/{courseId}/resources/upload`（multipart）
- `GET /api/admin/courses/{courseId}/resources`
- `DELETE /api/admin/courses/{courseId}/resources/{resourceId}`

学员接口：

- `GET /api/student/resources`
- `GET /api/student/resources/{resourceId}/play`
- `GET /api/student/resources/{resourceId}/download`

访问控制：学员满足 `已购课程` 或 `VIP有效期内` 可播放；下载仅限 `已购课程`。

### 4. VIP与学习进度

VIP接口：

- `GET /api/student/vip/status`
- `POST /api/student/vip/orders`（创建VIP订单，`planType=MONTHLY|YEARLY`）
- `GET /api/student/vip/orders`
- `POST /api/student/vip/orders/{orderNo}/pay-mock`
- `POST /api/student/vip/orders/{orderNo}/cancel`

学习进度接口：

- `GET /api/student/progress`
- `POST /api/student/resources/{resourceId}/progress`
- `GET /api/student/progress/course-summary`

访问规则：

- 在线观看：`已购课程` 或 `VIP有效期内`
- 下载课程文件：仅 `已购课程`
- VIP生效时机：仅当VIP订单状态从 `PENDING -> PAID` 后开通权益

### 5. 审计日志与查询

- 审计自动记录 Controller 调用（用户、路径、请求体、耗时、结果）
- 查询接口：`GET /api/admin/ops/audit/logs`
- 支持条件：`username/path/success/startAt/endAt/page/size`

### 6. 限流与可视化配置

- 基于 `@RateLimit` + Redis 计数窗口
- 动态规则覆盖（Redis Hash）
- 管理接口：
  - `GET /api/admin/ops/rate-limit/rules`
  - `POST /api/admin/ops/rate-limit/rules`
  - `DELETE /api/admin/ops/rate-limit/rules/{ruleKey}`
  - `GET /api/admin/ops/rate-limit/counters`

### 7. 登录日志

- 自动记录登录成功、登录失败、退出登录
- 超管查询接口：`GET /api/admin/ops/login/logs`
- 个人查询接口：`GET /api/auth/login-logs`

### 8. 订单导出

- 超管导出：`GET /api/admin/orders/export`
- 代理商导出：`GET /api/agent/orders/export`
- 导出格式：CSV

## Flyway 版本

- `V1__init_schema.sql`
- `V2__payment_and_audit_enhancements.sql`
- `V3__course_resource.sql`
- `V4__login_log.sql`
- `V5__vip_and_learning_progress.sql`
- `V6__vip_order_info.sql`

## 运行方式

### 1) 启动中间件

```bash
cd backend
docker compose up -d
```

### 2) 启动后端

要求：JDK 17+，Maven 3.6+

```bash
cd backend
mvn spring-boot:run
```

### 3) 启动前端

要求：Node.js 18+

```bash
cd frontend
npm install
npm run dev
```

## 关键配置

`backend/src/main/resources/application.yml`：

- `platform.payment.sign-secret`
- `platform.payment.sign-window-seconds`
- `platform.payment.replay-ttl-seconds`
- `platform.vip.monthly-price`
- `platform.vip.yearly-price`
- `platform.rate-limit.enabled`
- `platform.storage.course-resource-dir`

`frontend/.env.development`：

- `VITE_API_BASE_URL`
- `VITE_WS_BASE_URL`

## 演示账号

- 超级管理员：`admin / admin123`
- 代理商：`agent_a / agent123`
- 学员：`student_a / stu123`

## 本地验证

- 前端：`npm run build` 通过
- 后端：`mvn -q compile`（JDK17）通过
