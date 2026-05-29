# 首页接口 + 登录功能 — 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为加盟管理平台后端添加 JWT 认证登录和首页数据接口

**Architecture:** Spring Security + JWT OncePerRequestFilter 认证链路，Controller → Service → Mapper (MyBatis-Plus) 标准分层，H2 内存数据库自动初始化

**Tech Stack:** Spring Boot 2.7.18, MyBatis-Plus 3.5.5, Spring Security, jjwt 0.11.5, H2, JDK 8

---

## 文件结构

```
back/
├── pom.xml                                          # [修改] 新增依赖
├── src/main/resources/
│   ├── application.yml                              # [修改] 新增 JWT 配置
│   └── db/
│       ├── schema.sql                               # [新建] 建表
│       └── data.sql                                 # [新建] 种子数据
└── src/main/java/com/demo/
    ├── Application.java                             # [不变]
    ├── common/
    │   └── Result.java                              # [新建] 统一响应
    ├── config/
    │   ├── SecurityConfig.java                      # [新建] Security 配置
    │   └── JwtAuthenticationFilter.java             # [新建] JWT 过滤器
    ├── controller/
    │   ├── AuthController.java                      # [新建] 登录/登出
    │   └── HomeController.java                      # [新建] 首页接口
    ├── dto/
    │   ├── LoginRequest.java                        # [新建]
    │   ├── LoginResponse.java                       # [新建]
    │   ├── KpiResponse.java                         # [新建]
    │   └── RankingItemResponse.java                 # [新建]
    ├── entity/
    │   ├── SysUser.java                             # [新建]
    │   └── StoreRanking.java                        # [新建]
    ├── mapper/
    │   ├── SysUserMapper.java                       # [新建]
    │   └── StoreRankingMapper.java                  # [新建]
    ├── service/
    │   ├── AuthService.java                         # [新建]
    │   └── HomeService.java                         # [新建]
    └── util/
        └── JwtUtil.java                             # [新建] JWT 工具
```

---

### Task 1: 添加项目依赖与配置

**Files:**
- Modify: `back/pom.xml`
- Modify: `back/src/main/resources/application.yml`

- [ ] **Step 1.1: 在 pom.xml 添加 Spring Security 和 jjwt 依赖**

在 `<dependencies>` 末尾（`</dependencies>` 之前）添加：

```xml
        <!-- Spring Security -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>

        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.11.5</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.11.5</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.11.5</version>
            <scope>runtime</scope>
        </dependency>
```

- [ ] **Step 1.2: 在 application.yml 末尾添加 JWT 配置和初始化 SQL 配置**

```yaml
# JWT 配置
jwt:
  secret: YWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXoxMjM0NTY3ODkwYWJjZGVmZ2hpamtsbW5vcA==
  expiration: 86400000

# 初始化 SQL
spring:
  sql:
    init:
      mode: always
      schema-locations: classpath:db/schema.sql
      data-locations: classpath:db/data.sql
```

- [ ] **Step 1.3: 下载依赖并确认编译通过**

Run: `source ~/.bashrc && cd back && mvn clean compile -q`
Expected: BUILD SUCCESS（无错误输出）

- [ ] **Step 1.4: 提交**

```bash
git add back/pom.xml back/src/main/resources/application.yml
git commit -m "chore: add Spring Security, jjwt dependencies and JWT config"
```

---

### Task 2: 数据库初始化

**Files:**
- Create: `back/src/main/resources/db/schema.sql`
- Create: `back/src/main/resources/db/data.sql`

- [ ] **Step 2.1: 创建 db 目录**

Run: `mkdir -p back/src/main/resources/db`

- [ ] **Step 2.2: 创建 schema.sql**

```sql
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50) NOT NULL,
    store_name VARCHAR(100) NOT NULL,
    store_id BIGINT NOT NULL,
    phone VARCHAR(20),
    status TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS store_ranking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id BIGINT NOT NULL,
    store_name VARCHAR(100) NOT NULL,
    rank INT NOT NULL,
    revenue DECIMAL(12,2) NOT NULL,
    stat_date DATE NOT NULL
);
```

- [ ] **Step 2.3: 创建 data.sql**

BCrypt 密文 `$2a$10$N.zmdrq7gAhw0NRhXVXMeu2/l3bNuKZqBEyIy0kO5kP5Fv6vq7hWi` 对应明文 `123456`。

```sql
-- 测试用户（密码: 123456）
INSERT INTO sys_user (username, password, name, store_name, store_id, phone, status)
VALUES ('zhangjianguo', '$2a$10$N.zmdrq7gAhw0NRhXVXMeu2/l3bNuKZqBEyIy0kO5kP5Fv6vq7hWi', '张建国', '朝阳旗舰店', 1, '138****6789', 1);

-- 门店排名
INSERT INTO store_ranking (store_id, store_name, rank, revenue, stat_date) VALUES
(1, '朝阳旗舰店', 1, 68420, CURRENT_DATE),
(2, '海淀中心店', 2, 52300, CURRENT_DATE),
(3, '西城主力店', 3, 38900, CURRENT_DATE),
(4, '东城社区店', 4, 35200, CURRENT_DATE),
(5, '南苑新店', 5, 28150, CURRENT_DATE),
(6, '丰台万达店', 6, 25600, CURRENT_DATE),
(7, '通州新城店', 7, 23800, CURRENT_DATE),
(8, '昌平回龙观店', 8, 21200, CURRENT_DATE),
(9, '大兴天宫院店', 9, 18900, CURRENT_DATE),
(10, '石景山万达店', 10, 16500, CURRENT_DATE),
(11, '顺义中央店', 11, 14200, CURRENT_DATE),
(12, '房山长阳店', 12, 12100, CURRENT_DATE);
```

- [ ] **Step 2.4: 提交**

```bash
git add back/src/main/resources/db/
git commit -m "feat: add schema and seed data for sys_user and store_ranking"
```

---

### Task 3: 统一响应封装 Result

**Files:**
- Create: `back/src/main/java/com/demo/common/Result.java`

- [ ] **Step 3.1: 创建 common 目录**

Run: `mkdir -p back/src/main/java/com/demo/common`

- [ ] **Step 3.2: 创建 Result.java**

```java
package com.demo.common;

public class Result<T> {
    private int code;
    private String message;
    private T data;

    private Result() {}

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "ok";
        r.data = data;
        return r;
    }

    public static <T> Result<T> ok(String message) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = message;
        return r;
    }

    public static <T> Result<T> fail(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
```

- [ ] **Step 3.3: 提交**

```bash
git add back/src/main/java/com/demo/common/
git commit -m "feat: add unified response wrapper Result<T>"
```

---

### Task 4: Entity 和 Mapper

**Files:**
- Create: `back/src/main/java/com/demo/entity/SysUser.java`
- Create: `back/src/main/java/com/demo/entity/StoreRanking.java`
- Create: `back/src/main/java/com/demo/mapper/SysUserMapper.java`
- Create: `back/src/main/java/com/demo/mapper/StoreRankingMapper.java`

- [ ] **Step 4.1: 创建 entity 和 mapper 目录**

```bash
mkdir -p back/src/main/java/com/demo/entity back/src/main/java/com/demo/mapper
```

- [ ] **Step 4.2: 创建 SysUser.java**

```java
package com.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String name;
    private String storeName;
    private Long storeId;
    private String phone;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

- [ ] **Step 4.3: 创建 StoreRanking.java**

```java
package com.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;

@TableName("store_ranking")
public class StoreRanking {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long storeId;
    private String storeName;
    private Integer rank;
    private BigDecimal revenue;
    private LocalDate statDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }
    public BigDecimal getRevenue() { return revenue; }
    public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
    public LocalDate getStatDate() { return statDate; }
    public void setStatDate(LocalDate statDate) { this.statDate = statDate; }
}
```

- [ ] **Step 4.4: 创建 SysUserMapper.java**

```java
package com.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
```

- [ ] **Step 4.5: 创建 StoreRankingMapper.java**

```java
package com.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.entity.StoreRanking;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StoreRankingMapper extends BaseMapper<StoreRanking> {
}
```

- [ ] **Step 4.6: 编译确认实体和 Mapper 无语法错误**

Run: `source ~/.bashrc && cd back && mvn clean compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 4.7: 提交**

```bash
git add back/src/main/java/com/demo/entity/ back/src/main/java/com/demo/mapper/
git commit -m "feat: add SysUser and StoreRanking entities with MyBatis-Plus mappers"
```

---

### Task 5: JWT 工具类

**Files:**
- Create: `back/src/main/java/com/demo/util/JwtUtil.java`

- [ ] **Step 5.1: 创建 util 目录**

Run: `mkdir -p back/src/main/java/com/demo/util`

- [ ] **Step 5.2: 创建 JwtUtil.java**

```java
package com.demo.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expiration;

    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expiration}") long expiration) {
        byte[] keyBytes = Base64.getDecoder().decode(secret);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expiration = expiration;
    }

    public String generateToken(Long userId, String username, Long storeId) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + expiration);

        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("storeId", storeId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(String.valueOf(userId))
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    public Long getUserIdFromToken(String token) {
        return Long.valueOf(parseToken(token).getSubject());
    }

    public Long getStoreIdFromToken(String token) {
        return parseToken(token).get("storeId", Long.class);
    }
}
```

- [ ] **Step 5.3: 编译确认**

Run: `source ~/.bashrc && cd back && mvn clean compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 5.4: 提交**

```bash
git add back/src/main/java/com/demo/util/
git commit -m "feat: add JwtUtil for JWT generation and validation"
```

---

### Task 6: DTO 层

**Files:**
- Create: back/src/main/java/com/demo/dto/LoginRequest.java
- Create: back/src/main/java/com/demo/dto/LoginResponse.java
- Create: back/src/main/java/com/demo/dto/KpiResponse.java
- Create: back/src/main/java/com/demo/dto/RankingItemResponse.java

- [ ] **Step 6.1: 创建 dto 目录**

Run: mkdir -p back/src/main/java/com/demo/dto
- [ ] **Step 6.2: 创建 LoginRequest.java**

```java
package com.demo.dto;

import javax.validation.constraints.NotBlank;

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

- [ ] **Step 6.3: 创建 LoginResponse.java**

```java
package com.demo.dto;

public class LoginResponse {
    private String token;
    private String userName;
    private String storeName;

    public LoginResponse() {}

    public LoginResponse(String token, String userName, String storeName) {
        this.token = token;
        this.userName = userName;
        this.storeName = storeName;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
}
```
- [ ] **Step 6.4: 创建 KpiResponse.java**

```java
package com.demo.dto;

import java.math.BigDecimal;

public class KpiResponse {
    private Integer todayRevenue;
    private BigDecimal revenueChange;
    private Integer todayOrders;
    private BigDecimal ordersChange;
    private Integer todayCustomers;
    private BigDecimal customersChange;
    private Integer storeRank;
    private Integer rankChange;
    private Integer monthRevenue;
    private Integer monthOrders;
    private Integer monthRank;

    public Integer getTodayRevenue() { return todayRevenue; }
    public void setTodayRevenue(Integer todayRevenue) { this.todayRevenue = todayRevenue; }
    public BigDecimal getRevenueChange() { return revenueChange; }
    public void setRevenueChange(BigDecimal revenueChange) { this.revenueChange = revenueChange; }
    public Integer getTodayOrders() { return todayOrders; }
    public void setTodayOrders(Integer todayOrders) { this.todayOrders = todayOrders; }
    public BigDecimal getOrdersChange() { return ordersChange; }
    public void setOrdersChange(BigDecimal ordersChange) { this.ordersChange = ordersChange; }
    public Integer getTodayCustomers() { return todayCustomers; }
    public void setTodayCustomers(Integer todayCustomers) { this.todayCustomers = todayCustomers; }
    public BigDecimal getCustomersChange() { return customersChange; }
    public void setCustomersChange(BigDecimal customersChange) { this.customersChange = customersChange; }
    public Integer getStoreRank() { return storeRank; }
    public void setStoreRank(Integer storeRank) { this.storeRank = storeRank; }
    public Integer getRankChange() { return rankChange; }
    public void setRankChange(Integer rankChange) { this.rankChange = rankChange; }
    public Integer getMonthRevenue() { return monthRevenue; }
    public void setMonthRevenue(Integer monthRevenue) { this.monthRevenue = monthRevenue; }
    public Integer getMonthOrders() { return monthOrders; }
    public void setMonthOrders(Integer monthOrders) { this.monthOrders = monthOrders; }
    public Integer getMonthRank() { return monthRank; }
    public void setMonthRank(Integer monthRank) { this.monthRank = monthRank; }
}
```

- [ ] **Step 6.5: 创建 RankingItemResponse.java**

```java
package com.demo.dto;

public class RankingItemResponse {
    private Integer rank;
    private String storeName;
    private Integer revenue;

    public RankingItemResponse() {}

    public RankingItemResponse(Integer rank, String storeName, Integer revenue) {
        this.rank = rank;
        this.storeName = storeName;
        this.revenue = revenue;
    }

    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public Integer getRevenue() { return revenue; }
    public void setRevenue(Integer revenue) { this.revenue = revenue; }
}
```

- [ ] **Step 6.6: 编译确认**

Run: `source ~/.bashrc && cd back && mvn clean compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 6.7: 提交**

```bash
git add back/src/main/java/com/demo/dto/
git commit -m "feat: add DTOs for login, KPI and ranking responses"
```

---

### Task 7: 认证安全层

**Files:**
- Create: `back/src/main/java/com/demo/config/JwtAuthenticationFilter.java`
- Create: `back/src/main/java/com/demo/config/SecurityConfig.java`

- [ ] **Step 7.1: 创建 config 目录**

Run: `mkdir -p back/src/main/java/com/demo/config`

- [ ] **Step 7.2: 创建 JwtAuthenticationFilter.java**

```java
package com.demo.config;

import com.demo.util.JwtUtil;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);

        if (StringUtils.hasText(token) && !jwtUtil.isTokenExpired(token)) {
            Long userId = jwtUtil.getUserIdFromToken(token);
            Long storeId = jwtUtil.getStoreIdFromToken(token);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userId, storeId, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(authentication);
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

- [ ] **Step 7.3: 创建 SecurityConfig.java**

```java
package com.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .headers().frameOptions().sameOrigin()
            .and()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
            .antMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
            .antMatchers("/h2-console/**").permitAll()
            .antMatchers("/api/**").authenticated()
            .anyRequest().permitAll()
            .and()
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

- [ ] **Step 7.4: 编译确认**

Run: `source ~/.bashrc && cd back && mvn clean compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 7.5: 提交**

```bash
git add back/src/main/java/com/demo/config/
git commit -m "feat: add JWT authentication filter and Spring Security config"
```

---

### Task 8: 业务逻辑层

**Files:**
- Create: `back/src/main/java/com/demo/service/AuthService.java`
- Create: `back/src/main/java/com/demo/service/HomeService.java`

- [ ] **Step 8.1: 创建 service 目录**

Run: `mkdir -p back/src/main/java/com/demo/service`

- [ ] **Step 8.2: 创建 AuthService.java**

```java
package com.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.dto.LoginResponse;
import com.demo.entity.SysUser;
import com.demo.mapper.SysUserMapper;
import com.demo.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(SysUserMapper sysUserMapper,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(String username, String password) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username));

        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getStoreId());

        return new LoginResponse(token, user.getName(), user.getStoreName());
    }
}
```

- [ ] **Step 8.3: 创建 HomeService.java**

```java
package com.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.dto.KpiResponse;
import com.demo.dto.RankingItemResponse;
import com.demo.entity.SysUser;
import com.demo.entity.StoreRanking;
import com.demo.mapper.StoreRankingMapper;
import com.demo.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HomeService {

    private final SysUserMapper sysUserMapper;
    private final StoreRankingMapper storeRankingMapper;

    public HomeService(SysUserMapper sysUserMapper, StoreRankingMapper storeRankingMapper) {
        this.sysUserMapper = sysUserMapper;
        this.storeRankingMapper = storeRankingMapper;
    }

    public Map<String, Object> getUserInfo(Long storeId) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStoreId, storeId)
                        .last("LIMIT 1"));

        Map<String, Object> info = new HashMap<>();
        info.put("name", user.getName());
        info.put("storeName", user.getStoreName());
        info.put("storeId", user.getStoreId());
        return info;
    }

    public KpiResponse getKpi(Long storeId) {
        KpiResponse kpi = new KpiResponse();
        kpi.setTodayRevenue(12580);
        kpi.setRevenueChange(new BigDecimal("12.5"));
        kpi.setTodayOrders(86);
        kpi.setOrdersChange(new BigDecimal("8.3"));
        kpi.setTodayCustomers(62);
        kpi.setCustomersChange(new BigDecimal("-3.1"));
        kpi.setStoreRank(12);
        kpi.setRankChange(2);
        kpi.setMonthRevenue(386000);
        kpi.setMonthOrders(2486);
        kpi.setMonthRank(12);
        return kpi;
    }

    public List<RankingItemResponse> getRankings() {
        List<StoreRanking> rankings = storeRankingMapper.selectList(
                new LambdaQueryWrapper<StoreRanking>()
                        .orderByAsc(StoreRanking::getRank));

        return rankings.stream()
                .map(r -> new RankingItemResponse(
                        r.getRank(),
                        r.getStoreName(),
                        r.getRevenue().intValue()))
                .collect(Collectors.toList());
    }
}
```

- [ ] **Step 8.4: 编译确认**

Run: `source ~/.bashrc && cd back && mvn clean compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 8.5: 提交**

```bash
git add back/src/main/java/com/demo/service/
git commit -m "feat: add AuthService and HomeService business logic"
```

---

### Task 9: 控制器层

**Files:**
- Create: `back/src/main/java/com/demo/controller/AuthController.java`
- Create: `back/src/main/java/com/demo/controller/HomeController.java`

- [ ] **Step 9.1: 创建 controller 目录**

Run: `mkdir -p back/src/main/java/com/demo/controller`

- [ ] **Step 9.2: 创建 AuthController.java**

```java
package com.demo.controller;

import com.demo.common.Result;
import com.demo.dto.LoginRequest;
import com.demo.dto.LoginResponse;
import com.demo.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse resp = authService.login(request.getUsername(), request.getPassword());
            return Result.ok(resp);
        } catch (RuntimeException e) {
            return Result.fail(401, e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok("已登出");
    }
}
```

- [ ] **Step 9.3: 创建 HomeController.java**

```java
package com.demo.controller;

import com.demo.common.Result;
import com.demo.dto.KpiResponse;
import com.demo.dto.RankingItemResponse;
import com.demo.service.HomeService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/user-info")
    public Result<Map<String, Object>> userInfo() {
        Long storeId = getCurrentStoreId();
        return Result.ok(homeService.getUserInfo(storeId));
    }

    @GetMapping("/kpi")
    public Result<KpiResponse> kpi() {
        Long storeId = getCurrentStoreId();
        return Result.ok(homeService.getKpi(storeId));
    }

    @GetMapping("/ranking")
    public Result<Map<String, Object>> ranking() {
        List<RankingItemResponse> rankings = homeService.getRankings();
        Map<String, Object> result = new HashMap<>();
        result.put("rankings", rankings);
        return Result.ok(result);
    }

    private Long getCurrentStoreId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getCredentials();
    }
}
```

- [ ] **Step 9.4: 编译确认**

Run: `source ~/.bashrc && cd back && mvn clean compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 9.5: 提交**

```bash
git add back/src/main/java/com/demo/controller/
git commit -m "feat: add AuthController and HomeController endpoints"
```

---

### Task 10: 集成验证

- [ ] **Step 10.1: 启动应用**

Run: `source ~/.bashrc && cd back && mvn spring-boot:run`
Expected: Tomcat started on port(s): 8080

- [ ] **Step 10.2: 测试登录接口 — 正常登录**

Run:
```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangjianguo","password":"123456"}'
```
Expected: HTTP 200, `{"code":200,"data":{"token":"eyJ...","userName":"张建国","storeName":"朝阳旗舰店"},"message":"ok"}`

- [ ] **Step 10.3: 测试登录接口 — 错误密码**

Run:
```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangjianguo","password":"wrong"}'
```
Expected: HTTP 200, `{"code":401,"message":"用户名或密码错误","data":null}`

- [ ] **Step 10.4: 测试登录接口 — 缺少参数**

Run:
```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":""}'
```
Expected: 校验失败（Spring Validation 返回 400）

- [ ] **Step 10.5: 测试首页接口 — 带 Token**

先获取 Token：
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangjianguo","password":"123456"}' \
  | sed 's/.*"token":"\([^"]*\)".*/\1/')
echo "Token: $TOKEN"
```

然后测试 KPI 接口：
```bash
curl -s http://localhost:8080/api/home/kpi \
  -H "Authorization: Bearer $TOKEN"
```
Expected: 返回包含 `todayRevenue:12580` 等字段的 KPI 数据

测试用户信息接口：
```bash
curl -s http://localhost:8080/api/home/user-info \
  -H "Authorization: Bearer $TOKEN"
```
Expected: 返回 `{"code":200,"data":{"name":"张建国","storeName":"朝阳旗舰店","storeId":1},"message":"ok"}`

测试排名接口：
```bash
curl -s http://localhost:8080/api/home/ranking \
  -H "Authorization: Bearer $TOKEN"
```
Expected: 返回 12 条排名记录，含 rank、storeName、revenue

- [ ] **Step 10.6: 测试首页接口 — 不带 Token**

Run: `curl -s http://localhost:8080/api/home/kpi`
Expected: HTTP 401（Spring Security 默认返回体）

- [ ] **Step 10.7: 测试首页接口 — 过期 Token（模拟）**

Run:
```bash
curl -s http://localhost:8080/api/home/kpi \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwidXNlcm5hbWUiOiJ0ZXN0Iiwic3RvcmVJZCI6MSwiaWF0IjoxNTE2MjM5MDIyLCJleHAiOjE1MTYyMzkwMjJ9.xxx"
```
Expected: HTTP 401

- [ ] **Step 10.8: 运行单元测试**

Run: `source ~/.bashrc && cd back && mvn test`
Expected: Tests run: 1, Failures: 0, BUILD SUCCESS

- [ ] **Step 10.9: 验证 H2 数据库**

Run: 启动应用后，访问 `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:demo`
- User: `sa`, Password: (空)
- 确认 `SYS_USER` 表和 `STORE_RANKING` 表已创建并有数据

- [ ] **Step 10.10: 提交**

```bash
git add -A
git commit -m "test: verify login and home API endpoints work correctly"
```

---

## 完成后检查清单

- [ ] 登录成功返回 JWT Token
- [ ] 错误密码返回 401
- [ ] 带 Token 能访问首页三个接口
- [ ] 不带 Token 访问受保护接口返回 401
- [ ] KPI 接口返回全部 11 个字段
- [ ] 排名接口返回 12 条排序正确
- [ ] 用户信息接口返回 name、storeName、storeId
- [ ] mvn test 全部通过
