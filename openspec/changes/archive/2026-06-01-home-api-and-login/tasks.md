## 1. 项目依赖与配置

- [ ] 1.1 pom.xml 新增 Spring Security 和 jjwt 依赖
- [ ] 1.2 application.yml 新增 JWT 密钥和过期时间配置
- [ ] 1.3 application.yml 新增 H2 控制台和初始化 SQL 配置

## 2. 数据库初始化

- [ ] 2.1 创建 schema.sql（sys_user 和 store_ranking 建表 DDL）
- [ ] 2.2 创建 data.sql（测试用户和排名数据 INSERT）

## 3. 基础代码层

- [ ] 3.1 创建统一响应封装类 Result<T>
- [ ] 3.2 创建 SysUser 实体类
- [ ] 3.3 创建 StoreRanking 实体类
- [ ] 3.4 创建 SysUserMapper
- [ ] 3.5 创建 StoreRankingMapper
- [ ] 3.6 创建 JwtUtil 工具类（生成/解析 Token）

## 4. DTO 层

- [ ] 4.1 创建 LoginRequest
- [ ] 4.2 创建 LoginResponse
- [ ] 4.3 创建 KpiResponse
- [ ] 4.4 创建 RankingItemResponse

## 5. 认证安全层

- [ ] 5.1 创建 JwtAuthenticationFilter（OncePerRequestFilter）
- [ ] 5.2 创建 SecurityConfig（过滤器链、密码编码器、白名单）

## 6. 业务逻辑层

- [ ] 6.1 创建 AuthService（登录校验、密码 BCrypt 匹配）
- [ ] 6.2 创建 HomeService（根据 storeId 组装 KPI 数据）
- [ ] 6.3 创建 HomeService（查询用户信息）
- [ ] 6.4 创建 HomeService（查询排名列表）

## 7. 控制器层

- [ ] 7.1 创建 AuthController（POST /api/auth/login、POST /api/auth/logout）
- [ ] 7.2 创建 HomeController（GET /api/home/user-info、GET /api/home/kpi、GET /api/home/ranking）

## 8. 验证测试

- [ ] 8.1 启动应用，验证 H2 数据库自动建表和数据初始化
- [ ] 8.2 测试登录接口（正确/错误密码、禁用账户）
- [ ] 8.3 测试三个首页接口（带 Token 和不带 Token）
- [ ] 8.4 运行 mvn test 确保已有测试不受影响
