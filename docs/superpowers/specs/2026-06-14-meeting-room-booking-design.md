# MeetBook — 会议室预定系统设计文档

**日期**: 2026-06-14
**状态**: 已确认

---

## 一、项目概述

面向公司内部的会议室预定系统，解决线下预定会议室冲突问题。员工登录后可查看各会议室预定情况，先到先得预定空闲时段。

### 核心原则

- **严格冲突检测**: 同一会议室同一时间段不允许任何时间重叠
- **先到先得**: 无需审批，预定即生效
- **可扩展**: 当前 1 间会议室，设计上支持多间会议室

### 当前阶段范围

- 支持多间会议室（预置数据可配）
- 自定义时间段预定（精确到半小时）
- 严格冲突检测
- 用户登录/注册
- 员工可查看和取消自己的预定
- 前端使用 frontend-design 生成

### 暂不包含（后续考虑）

- 审批流
- 邮件/消息通知
- 周期性预定（每周例会）
- 管理员强制取消他人预定
- 签到/签退

---

## 二、技术栈

| 层次 | 技术 | 说明 |
|------|------|------|
| **框架** | Spring Boot 3.x | 主框架 |
| **数据库** | SQLite + Hibernate Dialect | 使用 `sqlite-jdbc` + 自定义 dialect |
| **ORM** | Spring Data JPA | 数据访问层 |
| **认证** | JWT (jjwt) | 无状态认证，前端存 localStorage |
| **安全** | Spring Security | 接口鉴权 |
| **构建** | Maven | 项目管理 |
| **前端** | 纯 HTML/CSS/JS | 托管在 `src/main/resources/static/` |
| **Java** | JDK 17+ | LTS 版本 |

---

## 三、数据模型

### 表结构

**user (用户表)**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| username | VARCHAR(50) | 用户名，唯一 |
| password | VARCHAR(255) | BCrypt 加密 |
| real_name | VARCHAR(50) | 真实姓名 |
| department | VARCHAR(50) | 部门 |
| created_at | DATETIME | 创建时间 |

**meeting_room (会议室表)**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| name | VARCHAR(100) | 会议室名称，唯一 |
| location | VARCHAR(100) | 位置 |
| capacity | INT | 容纳人数 |
| description | VARCHAR(255) | 描述 |

**booking (预定表)**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| user_id | BIGINT | 外键 → user.id |
| room_id | BIGINT | 外键 → meeting_room.id |
| start_time | DATETIME | 开始时间 |
| end_time | DATETIME | 结束时间 |
| title | VARCHAR(200) | 预定标题 |
| description | VARCHAR(500) | 预定说明（可选） |
| created_at | DATETIME | 创建时间 |

### 冲突检测

后端 Service 层在创建预定前查询数据库：
```sql
SELECT COUNT(*) FROM booking
WHERE room_id = ?
  AND start_time < :newEndTime
  AND end_time > :newStartTime
```
如果 count > 0，返回 HTTP 409 冲突错误。

---

## 四、API 设计

### 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { }
}
```

### 认证相关 (无需 Token)

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/login` | 登录，返回 JWT |
| POST | `/api/auth/register` | 注册 |

**POST /api/auth/login**
```json
// Request
{ "username": "zhangsan", "password": "123456" }
// Response
{ "code": 200, "message": "登录成功", "data": { "token": "eyJ...", "user": { "id": 1, "username": "zhangsan", "realName": "张三", "department": "研发部" } } }
```

**POST /api/auth/register**
```json
// Request
{ "username": "zhangsan", "password": "123456", "realName": "张三", "department": "研发部" }
// Response
{ "code": 200, "message": "注册成功", "data": null }
```

### 会议室管理

**当前方案**: SQL 脚本管理（方案 A）。增删会议室通过修改 `data.sql` 后重启服务生效。低频操作（几个月一次），无需开发管理后台。

**操作流程**:
1. 编辑 `src/main/resources/data.sql`，INSERT 或 DELETE 会议室记录
2. 重启服务：`java -jar meetbook.jar`
3. `spring.sql.init.mode=always` 确保每次启动执行脚本

**后续迁移路径**: 如需管理后台，只需为 `/api/rooms` 增加 POST/PUT/DELETE 端点并加权限控制即可，数据库无需变动。

### 会议室内相关 (需要 Token)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/rooms` | 获取所有会议室列表 |
| GET | `/api/rooms/{id}` | 获取单个会议室详情 |

### 预定相关 (需要 Token)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/bookings` | 获取预定列表，支持参数：`?roomId=&date=` |
| POST | `/api/bookings` | 创建预定（含冲突检测） |
| DELETE | `/api/bookings/{id}` | 取消预定（仅限本人） |
| GET | `/api/bookings/{id}` | 获取单个预定详情 |

**POST /api/bookings**
```json
// Request (需要 Authorization: Bearer <token>)
{ "roomId": 1, "startTime": "2026-06-14T09:00:00", "endTime": "2026-06-14T10:30:00", "title": "Q2产品规划", "description": "讨论Q2产品路线图" }
// Response (成功)
{ "code": 200, "message": "预定成功", "data": { "id": 5, ... } }
// Response (冲突)
{ "code": 409, "message": "该时间段已被预定，预定人：张三（研发部）", "data": { "conflictBookingId": 3 } }
```

### 用户相关 (需要 Token)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/users/current` | 获取当前登录用户信息 |

### 错误码

| Code | 说明 |
|------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录/Token 过期 |
| 403 | 无权限 |
| 409 | 时间冲突 |
| 500 | 服务器内部错误 |

---

## 五、前端页面

所有页面托管在 Spring Boot `static/` 目录，通过 JS fetch 调用后端 API。

| 页面 | 路由 | 说明 |
|------|------|------|
| 登录/注册 | `/login.html` | 登录和注册表单切换，深蓝全屏背景 + 白色卡片 |
| 会议室总览 | `/index.html` | 核心页面：会议室卡片 + 今日时间线 + 一键预定 |
| 我的预定 | `/my-bookings.html` | 当前用户所有预定，按日期分组，可取消未来预定 |
| 会议室详情 | `/room.html?id=1` | 单个会议室日历视图（后续迭代） |

### 路由守卫

前端 JS 检查 localStorage 中是否存在 token：
- 无 token → 跳转 `/login.html`
- 有 token → 正常加载，每次 fetch 携带 `Authorization: Bearer <token>`

### 设计风格

- **配色**: 深蓝 (#080d1a) 为主色，黄铜金 (#c8963e) 为强调色，珊瑚红标记已预定
- **布局**: 卡片式 + 横向时间线，清晰的视觉层级
- **动效**: 页面加载渐入动画，Modal 弹性缩放入场，hover 微交互
- **字体**: Fraunces (英文标题) + DM Sans (正文) + PingFang SC / Microsoft YaHei (中文)

---

## 六、项目结构

```
meeting-room-booking/
├── pom.xml
├── src/
│   └── main/
│       ├── java/com/meetbook/
│       │   ├── MeetBookApplication.java
│       │   ├── config/
│       │   │   ├── SecurityConfig.java
│       │   │   ├── JwtAuthFilter.java
│       │   │   └── WebConfig.java
│       │   ├── controller/
│       │   │   ├── AuthController.java
│       │   │   ├── RoomController.java
│       │   │   ├── BookingController.java
│       │   │   └── UserController.java
│       │   ├── model/
│       │   │   ├── User.java
│       │   │   ├── MeetingRoom.java
│       │   │   └── Booking.java
│       │   ├── repository/
│       │   │   ├── UserRepository.java
│       │   │   ├── MeetingRoomRepository.java
│       │   │   └── BookingRepository.java
│       │   ├── service/
│       │   │   ├── AuthService.java
│       │   │   ├── BookingService.java
│       │   │   └── UserService.java
│       │   ├── dto/
│       │   │   ├── LoginRequest.java
│       │   │   ├── RegisterRequest.java
│       │   │   ├── BookingRequest.java
│       │   │   └── ApiResponse.java
│       │   └── util/
│       │       └── JwtUtil.java
│       └── resources/
│           ├── application.yml
│           ├── data.sql          # 会议室预置数据
│           └── static/
│               ├── login.html
│               ├── index.html
│               ├── my-bookings.html
│               ├── css/
│               │   └── app.css
│               └── js/
│                   ├── api.js    # API 请求封装
│                   └── auth.js   # Token 管理
```

---

## 七、安全设计

1. **密码加密**: BCryptPasswordEncoder
2. **JWT Token**: 24 小时过期，包含 userId + username
3. **接口鉴权**: Spring Security + OncePerRequestFilter 拦截所有 `/api/**` 请求（除 `/api/auth/**`）
4. **前端路由**: 无 token 自动跳转登录页
5. **CORS**: 开发阶段允许 localhost 跨域

---

## 八、测试策略

- **Service 层单元测试**: 重点测试 BookingService 的冲突检测逻辑
- **Controller 层集成测试**: 使用 MockMvc 测试 API 端点
- **前端**: 手动验证页面交互

---

## 九、部署

- `mvn package` 生成 fat jar
- `java -jar meetbook.jar` 单命令启动
- SQLite 数据库文件自动创建在项目根目录
