# MeetBook — 会议室预定系统

> 让每一次会议都有归属 · 轻量级企业内部会议室预定解决方案

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

---

## 📖 项目简介

MeetBook 是一个面向公司内部的会议室预定系统，解决线下预定会议室冲突问题。员工登录后可查看各会议室当天预定情况，以**先到先得**的方式预定空闲时段，无需审批流程。

### 核心功能

- 🔐 **用户认证** — 注册/登录，JWT 无状态认证，BCrypt 密码加密
- 🏠 **会议室总览** — 卡片式展示所有会议室，含位置、容量、设施描述
- 📊 **时间线可视化** — 横向 08:00-20:00 时间线，已预定（红色）/ 空闲（绿色）一目了然
- ⚡ **一键预定** — 点击空闲时段弹出预定窗口，选择起止时间（30 分钟粒度），填写会议主题
- 🛡️ **冲突检测** — 后端严格检查时间重叠，前端即时提示，防止重复预定
- 📋 **我的预定** — 按日期分组展示，支持取消未来的预定
- 📱 **响应式设计** — 适配桌面与移动端

### 📸 界面预览

| 登录/注册 | 会议室总览 |
|:---------:|:---------:|
| ![登录页面](docs/screenshots/login.png) | ![仪表盘](docs/screenshots/dashboard.png) |

| 我的预定 |
|:-------:|
| ![我的预定](docs/screenshots/my-bookings.png) |

---

## 🛠️ 技术栈

| 层次 | 技术 | 版本 | 说明 |
|------|------|------|------|
| **框架** | Spring Boot | 3.3.2 | 主框架 |
| **语言** | Java | 17 | LTS 版本 |
| **数据库** | SQLite | 3.46.0.0 | 文件数据库，零配置 |
| **ORM** | Spring Data JPA + Hibernate | — | `hibernate-community-dialects` 适配 SQLite |
| **认证** | JWT (jjwt) | 0.12.6 | HMAC-SHA256 签名，24h 过期 |
| **安全** | Spring Security | — | 无状态 Session，BCrypt 密码加密 |
| **校验** | Jakarta Validation | — | `@NotBlank` / `@NotNull` 参数校验 |
| **前端** | 原生 HTML/CSS/JS | — | 托管于 `static/`，零构建步骤 |
| **测试** | JUnit 5 + H2 | — | 集成测试使用内存数据库 |
| **构建** | Maven | — | `spring-boot-maven-plugin` Fat Jar |

---

## 📁 项目结构

```
meetbook/
├── pom.xml                                    # Maven 构建配置
├── README.md                                  # 项目文档
├── meetbook.db                                # SQLite 数据库（自动生成）
├── docs/                                      # 设计文档
│   └── superpowers/
│       ├── specs/                             # 需求规格说明
│       └── plans/                             # 实施计划
└── src/
    ├── main/
    │   ├── java/com/meetbook/
    │   │   ├── MeetBookApplication.java       # Spring Boot 入口
    │   │   ├── config/                        # 配置层
    │   │   │   ├── SecurityConfig.java        #   Spring Security 配置
    │   │   │   └── JwtAuthFilter.java         #   JWT 请求拦截过滤器
    │   │   ├── controller/                    # 控制器层
    │   │   │   ├── AuthController.java        #   /api/auth/** — 登录注册
    │   │   │   ├── RoomController.java        #   /api/rooms/** — 会议室查询
    │   │   │   ├── BookingController.java     #   /api/bookings/** — 预定管理
    │   │   │   └── UserController.java        #   /api/users/** — 用户信息
    │   │   ├── dto/                           # 数据传输对象
    │   │   │   ├── ApiResponse.java           #   统一响应包装 {code, message, data}
    │   │   │   ├── LoginRequest.java
    │   │   │   ├── RegisterRequest.java
    │   │   │   ├── BookingRequest.java
    │   │   │   ├── BookingResponse.java
    │   │   │   └── UserResponse.java
    │   │   ├── model/                         # JPA 实体
    │   │   │   ├── User.java                  #   用户表 (user_)
    │   │   │   ├── MeetingRoom.java           #   会议室表 (meeting_room)
    │   │   │   └── Booking.java               #   预定表 (booking)
    │   │   ├── repository/                    # 数据访问层
    │   │   │   ├── UserRepository.java
    │   │   │   ├── MeetingRoomRepository.java
    │   │   │   └── BookingRepository.java     #   含时间冲突检测 JPQL 查询
    │   │   ├── service/                       # 业务逻辑层
    │   │   │   ├── AuthService.java           #   登录/注册逻辑
    │   │   │   ├── BookingService.java        #   预定 CRUD + 冲突检测
    │   │   │   └── UserService.java           #   当前用户查询
    │   │   └── util/
    │   │       └── JwtUtil.java               # JWT 生成与验证工具
    │   └── resources/
    │       ├── application.yml                # 应用配置
    │       ├── data.sql                       # 会议室预置种子数据
    │       └── static/                        # 前端静态资源
    │           ├── index.html                 #   仪表盘 — 会议室卡片 + 时间线
    │           ├── login.html                 #   登录/注册页
    │           ├── my-bookings.html           #   我的预定页
    │           ├── css/
    │           │   └── app.css                #   全局样式（CSS 变量设计系统）
    │           └── js/
    │               ├── api.js                 #   Fetch API 封装 + 401 拦截
    │               └── auth.js                #   Token/localStorage 管理
    └── test/
        ├── java/com/meetbook/service/
        │   └── BookingServiceTest.java        # 预定服务集成测试（5 个用例）
        └── resources/
            └── application-test.yml           # 测试环境配置（H2 内存库）
```

---

## 🚀 快速开始

### 环境要求

- **JDK 17** 或更高版本
- **Maven 3.6** 或更高版本

### 1. 克隆项目

```bash
git clone <repository-url>
cd meetbook
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

或者先打包再运行：

```bash
mvn clean package -DskipTests
java -jar target/meeting-room-booking-1.0.0.jar
```

### 3. 访问系统

打开浏览器访问：**http://localhost:8080**

- 首次使用需注册账号（点击"没有账号？立即注册"）
- 注册后自动跳转至仪表盘
- 默认预置了 3 间会议室：创智厅 A101、思源厅 B201、远航厅 C301

### 4. 运行测试

```bash
mvn test
```

---

## 📡 API 文档

所有接口返回统一格式：

```json
{
  "code": 200,
  "message": "success",
  "data": { }
}
```

### 🔓 认证接口（无需 Token）

| 方法 | 路径 | 说明 |
|------|------|------|
| `POST` | `/api/auth/login` | 用户登录，返回 JWT Token |
| `POST` | `/api/auth/register` | 用户注册 |

<details>
<summary>登录示例</summary>

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'

# Response:
# { "code": 200, "message": "登录成功", "data": { "token": "eyJ...", "user": {...} } }
```
</details>

### 🔒 会议室接口（需要 Token）

| 方法 | 路径 | 说明 |
|------|------|------|
| `GET` | `/api/rooms` | 获取所有会议室列表 |
| `GET` | `/api/rooms/{id}` | 获取单个会议室详情 |

### 🔒 预定接口（需要 Token）

| 方法 | 路径 | 参数 | 说明 |
|------|------|------|------|
| `GET` | `/api/bookings` | `?roomId=&date=` | 查询预定（按会议室 + 日期过滤） |
| `GET` | `/api/bookings/my` | — | 查询当前用户的预定列表 |
| `GET` | `/api/bookings/{id}` | — | 获取单个预定详情（仅限本人） |
| `POST` | `/api/bookings` | Body: `BookingRequest` | 创建预定（含冲突检测） |
| `DELETE` | `/api/bookings/{id}` | — | 取消预定（仅限本人） |

<details>
<summary>创建预定示例</summary>

```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-token>" \
  -d '{
    "roomId": 1,
    "startTime": "2026-06-17T09:00:00",
    "endTime": "2026-06-17T10:00:00",
    "title": "Q3 产品规划讨论",
    "description": "讨论下季度产品路线图"
  }'
```
</details>

### 🔒 用户接口（需要 Token）

| 方法 | 路径 | 说明 |
|------|------|------|
| `GET` | `/api/users/current` | 获取当前登录用户信息 |

### 错误码

| Code | 说明 |
|------|------|
| 200 | 请求成功 |
| 400 | 参数校验失败 |
| 401 | 未登录或 Token 已过期 |
| 403 | 无权限操作（如取消他人预定） |
| 409 | 时间段冲突 |
| 500 | 服务器内部错误 |

---

## 🗄️ 数据库设计

系统使用 SQLite 文件数据库，通过 Hibernate `ddl-auto: update` 自动建表。

### 用户表 `user_`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 用户 ID |
| `username` | VARCHAR(50) | NOT NULL, UNIQUE | 用户名 |
| `password` | VARCHAR(255) | NOT NULL | BCrypt 加密密码 |
| `real_name` | VARCHAR(50) | NOT NULL | 真实姓名 |
| `department` | VARCHAR(50) | NOT NULL | 所属部门 |
| `created_at` | DATETIME | NOT NULL | 注册时间 |

### 会议室表 `meeting_room`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 会议室 ID |
| `name` | VARCHAR(100) | NOT NULL, UNIQUE | 会议室名称 |
| `location` | VARCHAR(100) | — | 所在位置 |
| `capacity` | INT | NOT NULL | 容纳人数 |
| `description` | VARCHAR(255) | — | 设施描述 |

### 预定表 `booking`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 预定 ID |
| `user_id` | BIGINT | FK → user_.id | 预定人 |
| `room_id` | BIGINT | FK → meeting_room.id | 会议室 |
| `start_time` | DATETIME | NOT NULL | 开始时间 |
| `end_time` | DATETIME | NOT NULL | 结束时间 |
| `title` | VARCHAR(200) | NOT NULL | 会议主题 |
| `description` | VARCHAR(500) | — | 会议说明 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |

### 冲突检测算法

```sql
SELECT COUNT(*) FROM booking
WHERE room_id = :roomId
  AND start_time < :newEndTime
  AND end_time > :newStartTime
```

两段时间重叠当且仅当 `A.start < B.end AND A.end > B.start`。相邻时间段（如 9:00-10:00 和 10:00-11:00）**不会**被判为冲突。

---

## ⚙️ 配置说明

核心配置在 [application.yml](src/main/resources/application.yml)：

```yaml
server:
  port: 8080                          # 服务端口

spring:
  datasource:
    url: jdbc:sqlite:meetbook.db      # SQLite 数据库文件路径
  jpa:
    hibernate:
      ddl-auto: update                # 自动更新表结构
  sql:
    init:
      mode: always                    # 每次启动执行 data.sql

app:
  jwt:
    secret: <your-secret-key>         # JWT 签名密钥（至少 32 字节）
    expiration-ms: 86400000           # Token 有效期（毫秒，默认 24h）
```

### 管理会议室

通过编辑 [data.sql](src/main/resources/data.sql) 增删会议室，重启生效：

```sql
-- 添加新会议室
INSERT OR IGNORE INTO meeting_room (id, name, location, capacity, description)
VALUES (4, '新会议室', '4楼', 15, '设施描述');

-- 删除会议室（需同时清理相关预定）
DELETE FROM booking WHERE room_id = 4;
DELETE FROM meeting_room WHERE id = 4;
```

---

## 🔒 安全设计

- **密码加密**: BCryptPasswordEncoder，数据库中不存明文
- **JWT 无状态认证**: Token 含 `userId` + `username`，24 小时过期
- **请求拦截**: `JwtAuthFilter` 对所有 `/api/**` 路径（除 `/api/auth/**`）进行 Token 校验
- **Session 管理**: `SessionCreationPolicy.STATELESS`，服务端不保存会话
- **权限控制**: 取消预定、查看预定详情均校验操作用户身份
- **前端守卫**: 无 Token 自动跳转登录页，API 返回 401 自动重定向

> ⚠️ **当前限制**: 无管理员角色，所有已认证用户权限相同。会议室管理通过 SQL 脚本而非管理后台。

---

## 🧪 测试

测试使用 H2 内存数据库，不依赖本地 SQLite 文件。

```bash
mvn test
```

测试覆盖 [BookingServiceTest.java](src/test/java/com/meetbook/service/BookingServiceTest.java)：

| # | 测试用例 | 说明 |
|---|---------|------|
| 1 | `shouldCreateBookingSuccessfully` | 正常创建预定 |
| 2 | `shouldRejectOverlappingBooking` | 时间重叠应抛出异常 |
| 3 | `shouldAllowAdjacentBooking` | 相邻时间段允许预定 |
| 4 | `shouldCancelOwnBooking` | 本人可取消预定 |
| 5 | `shouldNotCancelOthersBooking` | 不可取消他人预定 |

---

## 📦 部署

```bash
# 打包
mvn clean package -DskipTests

# 运行
java -jar target/meeting-room-booking-1.0.0.jar
```

- 单个 Fat Jar，包含所有依赖
- SQLite 数据库文件 `meetbook.db` 自动在 Jar 同级目录创建
- 默认端口 8080，可通过 `--server.port=9090` 覆盖

---

## 🔮 后续规划

当前版本聚焦核心预定流程，以下功能留待后续迭代：

- [ ] 管理员角色与权限（强制取消、会议室管理后台）
- [ ] 邮件/消息通知（预定成功、会议提醒）
- [ ] 周期性预定（每周例会）
- [ ] 会议室日历月视图
- [ ] 签到/签退
- [ ] 审批流

---

## 📄 许可

MIT License

---

## 👥 贡献

欢迎提交 Issue 和 Pull Request。
