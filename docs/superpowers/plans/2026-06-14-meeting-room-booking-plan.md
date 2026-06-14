# MeetBook 会议室预定系统 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建 Spring Boot 会议室预定系统，支持用户登录/注册、查看会议室预定时间线、先到先得预定空闲时段，SQLite 数据库。

**Architecture:** Spring Boot 3.3 单体应用，RESTful API + 纯 HTML/CSS/JS 前端（托管于 static/），JWT 无状态认证。

**Tech Stack:** Spring Boot 3.3, Spring Data JPA, SQLite, jjwt 0.12, Spring Security, BCrypt

---

### Task 1: 项目骨架搭建

**Files:**
- Create: `pom.xml`
- Create: `src/main/java/com/meetbook/MeetBookApplication.java`
- Create: `src/main/resources/application.yml`

- [ ] **Step 1: 创建 pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.2</version>
        <relativePath/>
    </parent>
    <groupId>com.meetbook</groupId>
    <artifactId>meeting-room-booking</artifactId>
    <version>1.0.0</version>
    <name>MeetBook</name>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- SQLite -->
        <dependency>
            <groupId>org.xerial</groupId>
            <artifactId>sqlite-jdbc</artifactId>
            <version>3.46.0.0</version>
        </dependency>
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-community-dialects</artifactId>
        </dependency>

        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.12.6</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.12.6</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.12.6</version>
            <scope>runtime</scope>
        </dependency>

        <!-- Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: 创建 application.yml**

```yaml
spring:
  datasource:
    url: jdbc:sqlite:meetbook.db
    driver-class-name: org.sqlite.JDBC
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.community.dialect.SQLiteDialect
  sql:
    init:
      mode: always
      data-locations: classpath:data.sql

server:
  port: 8080

app:
  jwt:
    secret: meetbook-jwt-secret-key-2026-long-enough-for-hs256!!
    expiration-ms: 86400000
```

- [ ] **Step 3: 创建 MeetBookApplication.java**

```java
package com.meetbook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MeetBookApplication {
    public static void main(String[] args) {
        SpringApplication.run(MeetBookApplication.class, args);
    }
}
```

- [ ] **Step 4: 验证依赖下载并启动**

Run: `mvn spring-boot:run`
Expected: 应用在 8080 端口启动，`meetbook.db` 自动创建

- [ ] **Step 5: Commit**

```
git add pom.xml src/main/java/com/meetbook/MeetBookApplication.java src/main/resources/application.yml
git commit -m "feat: project skeleton with Spring Boot 3.3 + SQLite + JWT"
```

---

### Task 2: Entity 实体模型

**Files:**
- Create: `src/main/java/com/meetbook/model/User.java`
- Create: `src/main/java/com/meetbook/model/MeetingRoom.java`
- Create: `src/main/java/com/meetbook/model/Booking.java`

- [ ] **Step 1: 创建 User.java**

```java
package com.meetbook.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "real_name", nullable = false, length = 50)
    private String realName;

    @Column(nullable = false, length = 50)
    private String department;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public User() {}

    public User(String username, String password, String realName, String department) {
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.department = department;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

> 注意：表名 `user_` 是因为 `user` 是 SQL 保留字，避免 Hibernate 建表冲突。

- [ ] **Step 2: 创建 MeetingRoom.java**

```java
package com.meetbook.model;

import jakarta.persistence.*;

@Entity
@Table(name = "meeting_room")
public class MeetingRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 100)
    private String location;

    @Column(nullable = false)
    private Integer capacity;

    @Column(length = 255)
    private String description;

    public MeetingRoom() {}

    public MeetingRoom(String name, String location, Integer capacity, String description) {
        this.name = name;
        this.location = location;
        this.capacity = capacity;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
```

- [ ] **Step 3: 创建 Booking.java**

```java
package com.meetbook.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "room_id", nullable = false)
    private MeetingRoom room;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 500)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Booking() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public MeetingRoom getRoom() { return room; }
    public void setRoom(MeetingRoom room) { this.room = room; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

- [ ] **Step 4: 验证实体被 Hibernate 识别**

Run: `mvn spring-boot:run`
Expected: 日志中看到表 `user_`, `meeting_room`, `booking` 自动创建

---

### Task 3: Repository 数据访问层

**Files:**
- Create: `src/main/java/com/meetbook/repository/UserRepository.java`
- Create: `src/main/java/com/meetbook/repository/MeetingRoomRepository.java`
- Create: `src/main/java/com/meetbook/repository/BookingRepository.java`

- [ ] **Step 1: 创建 UserRepository.java**

```java
package com.meetbook.repository;

import com.meetbook.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}
```

- [ ] **Step 2: 创建 MeetingRoomRepository.java**

```java
package com.meetbook.repository;

import com.meetbook.model.MeetingRoom;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingRoomRepository extends JpaRepository<MeetingRoom, Long> {
}
```

- [ ] **Step 3: 创建 BookingRepository.java**

```java
package com.meetbook.repository;

import com.meetbook.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.startTime < :endTime AND b.endTime > :startTime")
    long countConflicts(@Param("roomId") Long roomId,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime);

    @Query("SELECT b FROM Booking b JOIN FETCH b.user WHERE b.room.id = :roomId " +
           "AND b.startTime < :endTime AND b.endTime > :startTime")
    List<Booking> findConflicting(@Param("roomId") Long roomId,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime);

    @Query("SELECT b FROM Booking b JOIN FETCH b.user JOIN FETCH b.room " +
           "WHERE b.room.id = :roomId AND b.startTime >= :dayStart AND b.startTime < :dayEnd " +
           "ORDER BY b.startTime")
    List<Booking> findByRoomAndDate(@Param("roomId") Long roomId,
                                    @Param("dayStart") LocalDateTime dayStart,
                                    @Param("dayEnd") LocalDateTime dayEnd);

    @Query("SELECT b FROM Booking b JOIN FETCH b.user JOIN FETCH b.room " +
           "WHERE b.startTime >= :dayStart AND b.startTime < :dayEnd " +
           "ORDER BY b.startTime")
    List<Booking> findByDateRange(@Param("dayStart") LocalDateTime dayStart,
                                  @Param("dayEnd") LocalDateTime dayEnd);

    @Query("SELECT b FROM Booking b JOIN FETCH b.room " +
           "WHERE b.user.id = :userId ORDER BY b.startTime DESC")
    List<Booking> findByUserId(@Param("userId") Long userId);
}
```

- [ ] **Step 4: 验证编译**

Run: `mvn compile`
Expected: BUILD SUCCESS

---

### Task 4: DTO 数据传输对象

**Files:**
- Create: `src/main/java/com/meetbook/dto/ApiResponse.java`
- Create: `src/main/java/com/meetbook/dto/LoginRequest.java`
- Create: `src/main/java/com/meetbook/dto/RegisterRequest.java`
- Create: `src/main/java/com/meetbook/dto/BookingRequest.java`
- Create: `src/main/java/com/meetbook/dto/BookingResponse.java`
- Create: `src/main/java/com/meetbook/dto/UserResponse.java`

- [ ] **Step 1: 创建 ApiResponse.java**

```java
package com.meetbook.dto;

public class ApiResponse<T> {
    private int code;
    private String message;
    private T data;

    public ApiResponse() {}

    public ApiResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "success", data);
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(200, message, data);
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
```

- [ ] **Step 2: 创建 LoginRequest.java**

```java
package com.meetbook.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
```

- [ ] **Step 3: 创建 RegisterRequest.java**

```java
package com.meetbook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {
    @NotBlank @Size(min = 2, max = 50)
    private String username;

    @NotBlank @Size(min = 6, max = 100)
    private String password;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "部门不能为空")
    private String department;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
```

- [ ] **Step 4: 创建 BookingRequest.java**

```java
package com.meetbook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class BookingRequest {
    @NotNull(message = "会议室ID不能为空")
    private Long roomId;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @NotBlank(message = "预定标题不能为空")
    private String title;

    private String description;

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
```

- [ ] **Step 5: 创建 BookingResponse.java**

```java
package com.meetbook.dto;

import com.meetbook.model.Booking;
import java.time.LocalDateTime;

public class BookingResponse {
    private Long id;
    private Long roomId;
    private String roomName;
    private Long userId;
    private String userName;
    private String userDepartment;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String title;
    private String description;
    private LocalDateTime createdAt;

    public static BookingResponse from(Booking b) {
        BookingResponse r = new BookingResponse();
        r.id = b.getId();
        r.roomId = b.getRoom().getId();
        r.roomName = b.getRoom().getName();
        r.userId = b.getUser().getId();
        r.userName = b.getUser().getRealName();
        r.userDepartment = b.getUser().getDepartment();
        r.startTime = b.getStartTime();
        r.endTime = b.getEndTime();
        r.title = b.getTitle();
        r.description = b.getDescription();
        r.createdAt = b.getCreatedAt();
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getUserDepartment() { return userDepartment; }
    public void setUserDepartment(String userDepartment) { this.userDepartment = userDepartment; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

- [ ] **Step 6: 创建 UserResponse.java**

```java
package com.meetbook.dto;

import com.meetbook.model.User;

public class UserResponse {
    private Long id;
    private String username;
    private String realName;
    private String department;

    public static UserResponse from(User u) {
        UserResponse r = new UserResponse();
        r.id = u.getId();
        r.username = u.getUsername();
        r.realName = u.getRealName();
        r.department = u.getDepartment();
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
```

- [ ] **Step 7: 验证编译**

Run: `mvn compile`
Expected: BUILD SUCCESS

---

### Task 5: JWT 工具类

**Files:**
- Create: `src/main/java/com/meetbook/util/JwtUtil.java`

- [ ] **Step 1: 创建 JwtUtil.java**

```java
package com.meetbook.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expirationMs;

    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expiration-ms}") long expirationMs) {
        String padded = secret.length() < 32 ? String.format("%-32s", secret).replace(' ', '0') : secret;
        this.key = Keys.hmacShaKeyFor(padded.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generateToken(Long userId, String username) {
        Date now = new Date();
        return Jwts.builder()
                .subject(userId.toString())
                .claim("username", username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(key)
                .compact();
    }

    public Long getUserId(String token) {
        return Long.parseLong(parseClaims(token).getSubject());
    }

    public String getUsername(String token) {
        return parseClaims(token).get("username", String.class);
    }

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
    }
}
```

- [ ] **Step 2: 验证编译**

Run: `mvn compile`
Expected: BUILD SUCCESS

---

### Task 6: Service 服务层

**Files:**
- Create: `src/main/java/com/meetbook/service/AuthService.java`
- Create: `src/main/java/com/meetbook/service/BookingService.java`
- Create: `src/main/java/com/meetbook/service/UserService.java`

- [ ] **Step 1: 创建 AuthService.java**

```java
package com.meetbook.service;

import com.meetbook.dto.LoginRequest;
import com.meetbook.dto.RegisterRequest;
import com.meetbook.model.User;
import com.meetbook.repository.UserRepository;
import com.meetbook.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public String login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        return jwtUtil.generateToken(user.getId(), user.getUsername());
    }

    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getRealName(),
                request.getDepartment()
        );
        userRepository.save(user);
    }
}
```

- [ ] **Step 2: 创建 BookingService.java**

```java
package com.meetbook.service;

import com.meetbook.dto.BookingRequest;
import com.meetbook.dto.BookingResponse;
import com.meetbook.model.Booking;
import com.meetbook.model.MeetingRoom;
import com.meetbook.model.User;
import com.meetbook.repository.BookingRepository;
import com.meetbook.repository.MeetingRoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final MeetingRoomRepository roomRepository;

    public BookingService(BookingRepository bookingRepository, MeetingRoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public BookingResponse create(BookingRequest request, User user) {
        MeetingRoom room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("会议室不存在"));

        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new RuntimeException("结束时间必须晚于开始时间");
        }

        List<Booking> conflicts = bookingRepository.findConflicting(
                request.getRoomId(), request.getStartTime(), request.getEndTime());
        if (!conflicts.isEmpty()) {
            Booking c = conflicts.get(0);
            throw new RuntimeException(String.format(
                    "该时间段已被预定，预定人：%s（%s）",
                    c.getUser().getRealName(), c.getUser().getDepartment()));
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoom(room);
        booking.setStartTime(request.getStartTime());
        booking.setEndTime(request.getEndTime());
        booking.setTitle(request.getTitle());
        booking.setDescription(request.getDescription());

        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional
    public void cancel(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("预定不存在"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("只能取消自己的预定");
        }
        bookingRepository.delete(booking);
    }

    public List<BookingResponse> getByRoomAndDate(Long roomId, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return bookingRepository.findByRoomAndDate(roomId, start, end)
                .stream().map(BookingResponse::from).collect(Collectors.toList());
    }

    public List<BookingResponse> getByDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return bookingRepository.findByDateRange(start, end)
                .stream().map(BookingResponse::from).collect(Collectors.toList());
    }

    public List<BookingResponse> getByUser(Long userId) {
        return bookingRepository.findByUserId(userId)
                .stream().map(BookingResponse::from).collect(Collectors.toList());
    }

    public BookingResponse getById(Long id) {
        return BookingResponse.from(bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预定不存在")));
    }
}
```

- [ ] **Step 3: 创建 UserService.java**

```java
package com.meetbook.service;

import com.meetbook.dto.UserResponse;
import com.meetbook.model.User;
import com.meetbook.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return UserResponse.from(user);
    }

    public User getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}
```

- [ ] **Step 4: 验证编译**

Run: `mvn compile`
Expected: BUILD SUCCESS

---

### Task 7: Spring Security 配置

**Files:**
- Create: `src/main/java/com/meetbook/config/JwtAuthFilter.java`
- Create: `src/main/java/com/meetbook/config/SecurityConfig.java`

- [ ] **Step 1: 创建 JwtAuthFilter.java**

```java
package com.meetbook.config;

import com.meetbook.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);
        if (StringUtils.hasText(token) && jwtUtil.validateToken(token)) {
            Long userId = jwtUtil.getUserId(token);
            String username = jwtUtil.getUsername(token);
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
            auth.setDetails(username);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String bearer = request.getHeader("Authorization");
        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        return null;
    }
}
```

- [ ] **Step 2: 创建 SecurityConfig.java**

```java
package com.meetbook.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/login.html", "/css/**", "/js/**").permitAll()
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

- [ ] **Step 3: 验证编译**

Run: `mvn compile`
Expected: BUILD SUCCESS

---

### Task 8: Controller 控制器层

**Files:**
- Create: `src/main/java/com/meetbook/controller/AuthController.java`
- Create: `src/main/java/com/meetbook/controller/RoomController.java`
- Create: `src/main/java/com/meetbook/controller/BookingController.java`
- Create: `src/main/java/com/meetbook/controller/UserController.java`

- [ ] **Step 1: 创建 AuthController.java**

```java
package com.meetbook.controller;

import com.meetbook.dto.*;
import com.meetbook.model.User;
import com.meetbook.repository.UserRepository;
import com.meetbook.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@Valid @RequestBody LoginRequest request) {
        try {
            String token = authService.login(request);
            User user = userRepository.findByUsername(request.getUsername()).get();
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", UserResponse.from(user));
            return ResponseEntity.ok(ApiResponse.success("登录成功", data));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest request) {
        try {
            authService.register(request);
            return ResponseEntity.ok(ApiResponse.success("注册成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
        }
    }
}
```

- [ ] **Step 2: 创建 RoomController.java**

```java
package com.meetbook.controller;

import com.meetbook.dto.ApiResponse;
import com.meetbook.model.MeetingRoom;
import com.meetbook.repository.MeetingRoomRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final MeetingRoomRepository roomRepository;

    public RoomController(MeetingRoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MeetingRoom>>> list() {
        return ResponseEntity.ok(ApiResponse.success(roomRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MeetingRoom>> get(@PathVariable Long id) {
        return roomRepository.findById(id)
                .map(r -> ResponseEntity.ok(ApiResponse.success(r)))
                .orElse(ResponseEntity.notFound().build());
    }
}
```

- [ ] **Step 3: 创建 BookingController.java**

```java
package com.meetbook.controller;

import com.meetbook.dto.ApiResponse;
import com.meetbook.dto.BookingRequest;
import com.meetbook.dto.BookingResponse;
import com.meetbook.service.BookingService;
import com.meetbook.service.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserService userService;

    public BookingController(BookingService bookingService, UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingResponse>>> list(
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<BookingResponse> bookings;
        if (roomId != null && date != null) {
            bookings = bookingService.getByRoomAndDate(roomId, date);
        } else if (date != null) {
            bookings = bookingService.getByDate(date);
        } else {
            bookings = bookingService.getByDate(LocalDate.now());
        }
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> myBookings(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(bookingService.getByUser(userId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> create(
            @Valid @RequestBody BookingRequest request, Authentication auth) {
        try {
            Long userId = (Long) auth.getPrincipal();
            BookingResponse booking = bookingService.create(request, userService.getUserEntity(userId));
            return ResponseEntity.ok(ApiResponse.success("预定成功", booking));
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if (msg.contains("已被预定")) {
                return ResponseEntity.status(409).body(ApiResponse.error(409, msg));
            }
            return ResponseEntity.badRequest().body(ApiResponse.error(400, msg));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable Long id, Authentication auth) {
        try {
            Long userId = (Long) auth.getPrincipal();
            bookingService.cancel(id, userId);
            return ResponseEntity.ok(ApiResponse.success("取消成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
        }
    }
}
```

- [ ] **Step 4: 创建 UserController.java**

```java
package com.meetbook.controller;

import com.meetbook.dto.ApiResponse;
import com.meetbook.dto.UserResponse;
import com.meetbook.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/current")
    public ResponseEntity<ApiResponse<UserResponse>> currentUser(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(userService.getCurrentUser(userId)));
    }
}
```

- [ ] **Step 5: 验证编译**

Run: `mvn compile`
Expected: BUILD SUCCESS

---

### Task 9: 数据初始化脚本

**Files:**
- Create: `src/main/resources/data.sql`

- [ ] **Step 1: 创建 data.sql**

```sql
INSERT OR IGNORE INTO meeting_room (id, name, location, capacity, description) VALUES (1, '创智厅 A101', '1楼东侧', 12, '适合中小型会议，配备投影仪和白板');
INSERT OR IGNORE INTO meeting_room (id, name, location, capacity, description) VALUES (2, '思源厅 B201', '2楼西侧', 8, '安静舒适的讨论空间，适合团队脑暴');
INSERT OR IGNORE INTO meeting_room (id, name, location, capacity, description) VALUES (3, '远航厅 C301', '3楼南侧', 20, '大型会议室，配备视频会议系统和双屏显示');
```

- [ ] **Step 2: 确认 application.yml 中 sql.init.mode=always 已设置** (Task 1 已配置，此处确认即可)

- [ ] **Step 3: 验证数据初始化**

Run: `mvn spring-boot:run`，然后 `curl http://localhost:8080/api/rooms -H "Authorization: Bearer <token>"`
Expected: 返回 3 间会议室

---

### Task 10: 前端工具库

**Files:**
- Create: `src/main/resources/static/js/auth.js`
- Create: `src/main/resources/static/js/api.js`
- Create: `src/main/resources/static/css/app.css`

- [ ] **Step 1: 创建 js/auth.js**

```javascript
const TOKEN_KEY = 'meetbook_token';
const USER_KEY = 'meetbook_user';

function getToken() { return localStorage.getItem(TOKEN_KEY); }
function setToken(t) { localStorage.setItem(TOKEN_KEY, t); }
function removeToken() { localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY); }
function getUser() { const u = localStorage.getItem(USER_KEY); return u ? JSON.parse(u) : null; }
function setUser(u) { localStorage.setItem(USER_KEY, JSON.stringify(u)); }
function isLoggedIn() { return !!getToken(); }

function requireAuth() {
    if (!isLoggedIn()) { window.location.href = '/login.html'; return false; }
    return true;
}

function logout() { removeToken(); window.location.href = '/login.html'; }
```

- [ ] **Step 2: 创建 js/api.js**

```javascript
async function api(path, options = {}) {
    const headers = { 'Content-Type': 'application/json', ...options.headers };
    const token = getToken();
    if (token) headers['Authorization'] = 'Bearer ' + token;

    const resp = await fetch(path, { ...options, headers });
    const body = await resp.json();

    if (resp.status === 401) { removeToken(); window.location.href = '/login.html'; throw new Error('未登录'); }
    if (!resp.ok) throw new Error(body.message || '请求失败');
    return body;
}

const API = {
    login: (data) => api('/api/auth/login', { method: 'POST', body: JSON.stringify(data) }),
    register: (data) => api('/api/auth/register', { method: 'POST', body: JSON.stringify(data) }),
    getRooms: () => api('/api/rooms'),
    getRoom: (id) => api('/api/rooms/' + id),
    getBookings: (params = {}) => { const qs = new URLSearchParams(params).toString(); return api('/api/bookings' + (qs ? '?' + qs : '')); },
    getMyBookings: () => api('/api/bookings/my'),
    createBooking: (data) => api('/api/bookings', { method: 'POST', body: JSON.stringify(data) }),
    cancelBooking: (id) => api('/api/bookings/' + id, { method: 'DELETE' }),
    getCurrentUser: () => api('/api/users/current'),
};
```

- [ ] **Step 3: 创建 css/app.css**

```css
:root {
    --bg: #faf8f5; --surface: #ffffff;
    --navy-900: #080d1a; --navy-700: #1a2744; --navy-100: #e8ecf3;
    --brass: #c8963e; --brass-dark: #a0752e;
    --sage: #4a9e7b; --sage-light: #e6f4ed;
    --coral: #e85d5d; --coral-light: #fef0f0;
    --text: #1a1e2b; --text-muted: #6b7183; --text-light: #949aad;
    --border: #e5e7ec; --radius: 14px; --radius-sm: 8px;
    --shadow-sm: 0 1px 3px rgba(8,13,26,0.06);
    --shadow: 0 4px 16px rgba(8,13,26,0.08);
    --shadow-lg: 0 12px 40px rgba(8,13,26,0.12);
    --font-display: 'Fraunces', 'PingFang SC', 'Microsoft YaHei', serif;
    --font-body: 'DM Sans', 'PingFang SC', 'Microsoft YaHei', -apple-system, sans-serif;
}
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: var(--font-body); background: var(--bg); color: var(--text); min-height: 100vh; }

/* Navbar */
.navbar { background: var(--navy-900); color: #fff; padding: 0 32px; height: 64px; display: flex; align-items: center; justify-content: space-between; position: sticky; top: 0; z-index: 100; box-shadow: 0 2px 20px rgba(8,13,26,0.3); }
.navbar-logo { font-family: var(--font-display); font-size: 26px; font-weight: 600; }
.navbar-logo a { color: #fff; text-decoration: none; }
.navbar-logo span { color: var(--brass); }
.navbar-right { display: flex; align-items: center; gap: 20px; font-size: 14px; }
.navbar-user { display: flex; align-items: center; gap: 10px; padding: 6px 14px; border-radius: 24px; background: rgba(255,255,255,0.06); }
.navbar-avatar { width: 32px; height: 32px; border-radius: 50%; background: linear-gradient(135deg, var(--brass), var(--brass-dark)); display: flex; align-items: center; justify-content: center; font-weight: 600; font-size: 14px; }
.nav-link { color: #a5adc2; text-decoration: none; font-size: 13px; padding: 6px 14px; border-radius: 16px; transition: all 0.2s; }
.nav-link:hover, .nav-link.active { color: #fff; background: rgba(255,255,255,0.08); }
.btn-logout { background: none; border: 1px solid rgba(255,255,255,0.2); color: #fff; padding: 8px 18px; border-radius: 20px; cursor: pointer; font-family: var(--font-body); font-size: 13px; transition: all 0.2s; }
.btn-logout:hover { background: rgba(255,255,255,0.08); border-color: rgba(255,255,255,0.4); }

/* Buttons */
.btn-primary { background: var(--navy-900); color: #fff; border: none; padding: 14px 24px; border-radius: var(--radius-sm); font-family: var(--font-body); font-weight: 600; font-size: 15px; cursor: pointer; transition: all 0.2s; }
.btn-primary:hover { background: var(--navy-700); }
.btn-cancel { background: #f3f4f6; color: var(--text); border: none; padding: 14px 24px; border-radius: var(--radius-sm); font-family: var(--font-body); font-weight: 600; font-size: 15px; cursor: pointer; transition: all 0.2s; }
.btn-cancel:hover { background: #e5e7ec; }
.btn-danger { background: var(--coral); color: #fff; border: none; padding: 8px 16px; border-radius: 16px; font-family: var(--font-body); font-size: 12px; font-weight: 600; cursor: pointer; transition: all 0.2s; }
.btn-danger:hover { background: #d94444; }

/* Modal */
.modal-overlay { position: fixed; inset: 0; background: rgba(8,13,26,0.5); backdrop-filter: blur(6px); display: flex; align-items: center; justify-content: center; z-index: 1000; opacity: 0; pointer-events: none; transition: opacity 0.3s; }
.modal-overlay.active { opacity: 1; pointer-events: auto; }
.modal { background: var(--surface); border-radius: 20px; width: 480px; max-width: 94vw; box-shadow: var(--shadow-lg); transform: translateY(20px) scale(0.96); transition: transform 0.3s cubic-bezier(0.34,1.56,0.64,1); overflow: hidden; }
.modal-overlay.active .modal { transform: translateY(0) scale(1); }
.modal-header { padding: 24px 28px 16px; border-bottom: 1px solid var(--border); display: flex; justify-content: space-between; align-items: center; }
.modal-close { width: 36px; height: 36px; border-radius: 50%; border: none; background: #f3f4f6; font-size: 18px; cursor: pointer; display: flex; align-items: center; justify-content: center; }
.modal-body { padding: 20px 28px 28px; }

/* Forms */
.form-group { margin-bottom: 18px; }
.form-label { display: block; font-size: 13px; font-weight: 600; color: var(--text-muted); margin-bottom: 6px; text-transform: uppercase; letter-spacing: 0.5px; }
.form-input, .form-select { width: 100%; padding: 12px 16px; border: 2px solid var(--border); border-radius: var(--radius-sm); font-family: var(--font-body); font-size: 15px; background: #fafbfc; outline: none; transition: border-color 0.2s, box-shadow 0.2s; }
.form-input:focus, .form-select:focus { border-color: var(--brass); box-shadow: 0 0 0 3px rgba(200,150,62,0.1); }
.form-row { display: flex; gap: 12px; } .form-row .form-group { flex: 1; }
.form-error { background: var(--coral-light); color: #b91c1c; padding: 12px 16px; border-radius: var(--radius-sm); font-size: 13px; margin-bottom: 16px; display: none; }
.form-error.show { display: block; }

/* Login page */
.login-page { min-height: 100vh; display: flex; }
.login-brand { flex: 1; background: var(--navy-900); display: flex; flex-direction: column; align-items: center; justify-content: center; color: #fff; padding: 60px; }
.login-brand h1 { font-family: var(--font-display); font-size: 48px; margin-bottom: 16px; }
.login-brand h1 span { color: var(--brass); }
.login-brand p { color: #a5adc2; font-size: 16px; max-width: 360px; text-align: center; line-height: 1.7; }
.login-form-area { flex: 1; display: flex; align-items: center; justify-content: center; background: var(--bg); }
.login-card { background: var(--surface); border-radius: var(--radius); box-shadow: var(--shadow-lg); padding: 40px; width: 400px; max-width: 90vw; }
.login-card h2 { font-family: var(--font-display); font-size: 28px; color: var(--navy-900); margin-bottom: 8px; }
.login-card .subtitle { color: var(--text-muted); font-size: 14px; margin-bottom: 28px; }
.form-toggle { text-align: center; margin-top: 20px; font-size: 13px; color: var(--text-muted); }
.form-toggle a { color: var(--brass); cursor: pointer; text-decoration: none; font-weight: 600; }

/* Room Cards */
.page-header { max-width: 1200px; margin: 0 auto; padding: 40px 32px 28px; display: flex; align-items: center; justify-content: space-between; }
.page-header h1 { font-family: var(--font-display); font-size: 32px; font-weight: 600; color: var(--navy-900); }
.date-picker { display: flex; align-items: center; gap: 12px; background: var(--surface); padding: 10px 18px; border-radius: 28px; border: 1px solid var(--border); box-shadow: var(--shadow-sm); }
.date-picker input { border: none; font-family: var(--font-body); font-size: 15px; background: transparent; outline: none; cursor: pointer; }
.rooms-container { max-width: 1200px; margin: 0 auto; padding: 0 32px 60px; display: flex; flex-direction: column; gap: 28px; }
.room-card { background: var(--surface); border-radius: var(--radius); box-shadow: var(--shadow); border: 1px solid var(--border); overflow: hidden; animation: fadeUp 0.5s ease both; transition: box-shadow 0.3s, transform 0.3s; }
.room-card:hover { box-shadow: var(--shadow-lg); transform: translateY(-2px); }
.room-card-header { padding: 20px 28px; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid var(--border); }
.room-info h3 { font-family: var(--font-display); font-size: 20px; font-weight: 600; color: var(--navy-900); }
.room-meta { display: flex; gap: 18px; margin-top: 4px; font-size: 13px; color: var(--text-muted); }
.room-status { font-size: 12px; font-weight: 600; padding: 6px 14px; border-radius: 16px; letter-spacing: 0.5px; }
.room-status.free { background: var(--sage-light); color: #2d6b4f; }
.room-status.partial { background: #fef3c7; color: #92400e; }
.btn-book { background: var(--brass); color: #fff; border: none; padding: 10px 22px; border-radius: 22px; font-family: var(--font-body); font-weight: 600; font-size: 14px; cursor: pointer; transition: all 0.2s; box-shadow: 0 2px 8px rgba(200,150,62,0.3); }
.btn-book:hover { background: var(--brass-dark); transform: translateY(-1px); box-shadow: 0 4px 14px rgba(200,150,62,0.4); }
.btn-row { display: flex; gap: 12px; margin-top: 8px; }

/* Timeline */
.room-timeline { padding: 24px 28px; }
.timeline-header { display: flex; justify-content: space-between; font-size: 12px; color: var(--text-muted); margin-bottom: 10px; padding: 0 2px; }
.timeline-track { position: relative; height: 44px; background: #f3f4f6; border-radius: 22px; overflow: hidden; cursor: pointer; }
.timeline-block { position: absolute; top: 0; height: 100%; border-radius: 22px; transition: transform 0.15s, filter 0.15s; display: flex; align-items: center; justify-content: center; font-size: 11px; font-weight: 600; color: #fff; overflow: hidden; padding: 0 10px; cursor: pointer; }
.timeline-block.booked { background: linear-gradient(135deg, #e85d5d, #d94444); }
.timeline-block.booked:hover { transform: scaleY(1.15); filter: brightness(1.1); }
.timeline-block.free-slot { background: transparent; border: 2px dashed var(--sage); color: transparent; }
.timeline-block.free-slot:hover { background: rgba(74,158,123,0.1); border-color: var(--sage); border-style: solid; }
.timeline-legend { display: flex; gap: 20px; font-size: 12px; color: var(--text-muted); align-items: center; margin-top: 12px; }
.legend-dot { width: 10px; height: 10px; border-radius: 3px; display: inline-block; }
.legend-dot.booked { background: #e85d5d; }
.legend-dot.free { background: #4a9e7b; }

/* Tooltip */
.booking-tooltip { position: fixed; background: var(--navy-900); color: #fff; padding: 14px 18px; border-radius: 12px; font-size: 13px; z-index: 500; pointer-events: none; box-shadow: 0 8px 30px rgba(8,13,26,0.35); opacity: 0; transition: opacity 0.15s; max-width: 260px; }
.booking-tooltip.show { opacity: 1; }

/* Booking list */
.bookings-list { max-width: 900px; margin: 0 auto; padding: 0 32px 60px; }
.booking-item { background: var(--surface); border-radius: var(--radius); padding: 20px 24px; margin-bottom: 12px; box-shadow: var(--shadow-sm); border: 1px solid var(--border); display: flex; justify-content: space-between; align-items: center; animation: fadeUp 0.4s ease both; }
.booking-item.past { opacity: 0.5; }
.booking-date-group { font-family: var(--font-display); font-size: 18px; color: var(--navy-700); margin: 24px 0 12px; }

@keyframes fadeUp { from { opacity: 0; transform: translateY(16px); } to { opacity: 1; transform: translateY(0); } }

/* Toast */
.toast { position: fixed; bottom: 32px; left: 50%; transform: translateX(-50%); background: var(--navy-900); color: #fff; padding: 14px 28px; border-radius: 30px; font-size: 14px; font-weight: 600; z-index: 2000; box-shadow: 0 8px 30px rgba(8,13,26,0.3); animation: fadeUp 0.3s ease; }
```

---

### Task 11: 登录/注册页面

**Files:**
- Create: `src/main/resources/static/login.html`

- [ ] **Step 1: 创建 login.html**

完整页面结构：
- 包含 `<link>` 引入 Google Fonts、`app.css`
- 包含 `<script>` 引入 `auth.js`、`api.js`
- 左半边 `.login-brand`：MeetBook Logo + 标语「让每一次会议都有归属」
- 右半边 `.login-form-area`：白色卡片 `.login-card`
  - 登录表单：用户名、密码、登录按钮
  - 注册表单（默认隐藏）：用户名、密码、真实姓名、部门、注册按钮
  - 底部切换链接：「没有账号？立即注册」/「已有账号？立即登录」
- 表单 submit 调用 `API.login()` 或 `API.register()`
- 成功后 `setToken()` + `setUser()` + 跳转 `index.html`
- 失败显示 `.form-error`

（代码完整复用原型设计中已验证的交互逻辑和视觉风格）

- [ ] **Step 2: 验证页面**

启动应用，访问 `http://localhost:8080/login.html`，测试注册→登录→跳转流程

---

### Task 12: 会议室总览页面

**Files:**
- Create: `src/main/resources/static/index.html`

- [ ] **Step 1: 创建 index.html**

基于浏览器原型 `dashboard.html` 改造：
- 页面加载 `requireAuth()` → 导航栏显示当前用户名
- `API.getRooms()` 获取会议室 → 渲染卡片
- `API.getBookings({ date })` 获取当天预定 → 渲染时间线
- 时间线交互：点击空闲区域打开预定 Modal，悬停已预定块显示 tooltip
- Modal 组合日期选择 + 半小时粒度时间下拉 + 冲突检测
- `API.createBooking()` 提交预定 → 刷新页面
- 日期切换器调用 `API.getBookings({ date: newDate })`
- 导航栏「我的预定」链接到 `my-bookings.html`

（核心交互逻辑与原型一致，数据来源从 mock 数据改为 API 调用）

- [ ] **Step 2: 验证功能**

启动后登录，访问 `/index.html`，验证预定创建和冲突检测

---

### Task 13: 我的预定页面

**Files:**
- Create: `src/main/resources/static/my-bookings.html`

- [ ] **Step 1: 创建 my-bookings.html**

- `requireAuth()` + 导航栏
- 页面加载 `API.getMyBookings()` → 按日期分组渲染
- 每条显示：会议室名、时间段、标题、描述
- 未到期的预定显示红色「取消预定」按钮
- 过去的预定灰色显示
- 取消前 `confirm()` 确认
- 取消后 `API.cancelBooking(id)` → 刷新列表
- 空数据时显示友好提示

- [ ] **Step 2: 验证功能**

登录后预定几间会议室，访问 `/my-bookings.html`，验证取消功能

---

### Task 14: 后端测试

**Files:**
- Create: `src/test/resources/application-test.yml`
- Create: `src/test/java/com/meetbook/service/BookingServiceTest.java`

- [ ] **Step 1: 创建 application-test.yml**

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
    properties:
      hibernate:
        dialect: org.hibernate.dialect.H2Dialect
app:
  jwt:
    secret: test-secret-key-that-is-long-enough-for-hs256
    expiration-ms: 3600000
```

- [ ] **Step 2: 创建 BookingServiceTest.java**

测试 5 个核心场景：
1. **shouldCreateBookingSuccessfully** — 正常创建预定
2. **shouldRejectOverlappingBooking** — 时间重叠被拒绝（9:00-10:00 vs 9:30-10:30）
3. **shouldAllowAdjacentBooking** — 紧接预定允许（9:00-10:00 vs 10:00-11:00）
4. **shouldCancelOwnBooking** — 取消自己的预定成功
5. **shouldNotCancelOthersBooking** — 不能取消别人的预定

```java
package com.meetbook.service;

import com.meetbook.dto.BookingRequest;
import com.meetbook.model.MeetingRoom;
import com.meetbook.model.User;
import com.meetbook.repository.BookingRepository;
import com.meetbook.repository.MeetingRoomRepository;
import com.meetbook.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookingServiceTest {

    @Autowired private BookingService bookingService;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private MeetingRoomRepository roomRepository;
    @Autowired private UserRepository userRepository;

    private User u1, u2;
    private MeetingRoom room;

    @BeforeEach
    void setUp() {
        u1 = userRepository.save(new User("alice", "pass", "Alice", "Tech"));
        u2 = userRepository.save(new User("bob", "pass", "Bob", "Market"));
        room = roomRepository.save(new MeetingRoom("R1", "1F", 10, "test"));
    }

    private BookingRequest req(int sH, int sM, int eH, int eM, String title) {
        BookingRequest r = new BookingRequest();
        r.setRoomId(room.getId());
        r.setStartTime(LocalDateTime.of(2026, 6, 15, sH, sM));
        r.setEndTime(LocalDateTime.of(2026, 6, 15, eH, eM));
        r.setTitle(title);
        return r;
    }

    @Test void shouldCreateBookingSuccessfully() {
        var r = bookingService.create(req(9,0,10,0,"Test"), u1);
        assertNotNull(r.getId());
        assertEquals("Test", r.getTitle());
    }

    @Test void shouldRejectOverlappingBooking() {
        bookingService.create(req(9,0,10,0,"First"), u1);
        assertThrows(RuntimeException.class, () ->
            bookingService.create(req(9,30,10,30,"Second"), u2));
    }

    @Test void shouldAllowAdjacentBooking() {
        bookingService.create(req(9,0,10,0,"First"), u1);
        var r = bookingService.create(req(10,0,11,0,"Second"), u2);
        assertNotNull(r.getId());
    }

    @Test void shouldCancelOwnBooking() {
        var r = bookingService.create(req(9,0,10,0,"Test"), u1);
        bookingService.cancel(r.getId(), u1.getId());
        assertTrue(bookingRepository.findById(r.getId()).isEmpty());
    }

    @Test void shouldNotCancelOthersBooking() {
        var r = bookingService.create(req(9,0,10,0,"Test"), u1);
        assertThrows(RuntimeException.class, () ->
            bookingService.cancel(r.getId(), u2.getId()));
    }
}
```

- [ ] **Step 3: 运行测试**

Run: `mvn test`
Expected: 5 tests passed, BUILD SUCCESS

---

### Task 15: 端到端验证

- [ ] **Step 1: 启动应用**

Run: `mvn spring-boot:run`

- [ ] **Step 2: 测试注册**

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456","realName":"测试","department":"研发部"}'
```
Expected: `{"code":200,"message":"注册成功","data":null}`

- [ ] **Step 3: 测试登录**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'
```
Expected: 返回 JWT token + user 信息

- [ ] **Step 4: 测试预定（使用上一步的 token）**

```bash
TOKEN="<token>"
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"roomId":1,"startTime":"2026-06-15T09:00:00","endTime":"2026-06-15T10:30:00","title":"Q2评审"}'
```
Expected: 预定成功

- [ ] **Step 5: 测试冲突**

再次发送相同请求 → Expected: HTTP 409 + 冲突提示

- [ ] **Step 6: 测试取消**

```bash
curl -X DELETE http://localhost:8080/api/bookings/1 -H "Authorization: Bearer $TOKEN"
```
Expected: 取消成功

- [ ] **Step 7: 验证前端**

浏览器依次访问 `login.html` → 注册 → 登录 → `index.html` → 预定 → `my-bookings.html` → 取消

- [ ] **Step 8: Commit**

```
git add .
git commit -m "feat: complete MeetBook meeting room booking system"
```

---

## 补充说明

### 表名注意事项
User 实体映射到 `user_` 表（`@Table(name = "user_")`），因为 `user` 是 SQLite 保留字。`data.sql` 中的会议室数据插入 `meeting_room` 表（Hibernate 驼峰转下划线默认映射）。

### 扩展指南
- **增加会议室**: 在 `data.sql` 追加 `INSERT OR IGNORE`，重启服务
- **管理后台**: 为 RoomController 增加 POST/PUT/DELETE 端点 + 权限控制即可
- **迁移数据库**: 修改 `application.yml` datasource + dialect，无需改代码
