# 点餐系统后端

## 项目简介

基于SpringBoot + MySQL的点餐系统后端，支持用户端和管理端双端协同，采用JWT认证机制，实现积分、余额等字段的实时同步。

## 技术栈

- Spring Boot 2.7.18
- MyBatis Plus 3.5.3.1
- MySQL 8.0
- JWT (jjwt 0.11.5)
- Lombok
- Hutool

## 项目结构

```
src/main/java/org/example/ordersystem/
├── OrderSystemApplication.java          # 启动类
├── common/                              # 公共模块
│   ├── annotation/                     # 注解
│   │   ├── RequireUser.java            # 需要用户登录
│   │   └── RequireAdmin.java           # 需要管理员登录
│   ├── config/                         # 配置类
│   │   ├── WebConfig.java              # Web配置
│   │   └── InterceptorConfig.java      # 拦截器配置
│   ├── constant/                       # 常量
│   │   └── RoleConstant.java           # 角色常量
│   ├── exception/                      # 异常处理
│   │   ├── BusinessException.java      # 业务异常
│   │   └── GlobalExceptionHandler.java # 全局异常处理器
│   ├── interceptor/                    # 拦截器
│   │   └── AuthInterceptor.java        # 认证拦截器
│   ├── util/                           # 工具类
│   │   └── JwtUtil.java                # JWT工具类
│   ├── PageQuery.java                  # 分页查询参数
│   ├── PageResult.java                 # 分页结果
│   └── Result.java                     # 统一响应结果
├── controller/                         # 控制器
│   ├── user/                           # 用户端控制器
│   │   └── UserAuthController.java     # 用户认证
│   └── admin/                          # 管理端控制器
│       ├── AdminAuthController.java    # 管理员认证
│       └── MemberController.java       # 会员管理
├── entity/                             # 实体类
│   ├── User.java                       # 用户
│   ├── Admin.java                      # 管理员
│   ├── Order.java                      # 订单
│   ├── Product.java                    # 商品
│   ├── Coupon.java                     # 优惠券
│   ├── PointsLog.java                  # 积分日志
│   └── BalanceLog.java                 # 余额日志
├── mapper/                             # Mapper接口
│   ├── UserMapper.java                 # 用户Mapper
│   ├── AdminMapper.java                # 管理员Mapper
│   ├── PointsLogMapper.java            # 积分日志Mapper
│   └── BalanceLogMapper.java           # 余额日志Mapper
└── service/                            # 服务层
    ├── UserService.java                # 用户服务接口
    └── impl/
        └── UserServiceImpl.java         # 用户服务实现
```

## 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE order_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改配置文件 `src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/order_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

3. 执行数据库脚本（参考 `数据库设计文档.md` 创建表结构）

## API接口说明

### 用户端API

#### 1. 用户登录
- **URL**: `/api/user/auth/login`
- **Method**: POST
- **请求体**:
```json
{
  "phone": "13800138000",
  "code": "123456"
}
```
- **响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "userInfo": {
      "id": 1,
      "phone": "13800138000",
      "nickname": "用户3800",
      "level": 1,
      "points": 0,
      "balance": 0.00
    }
  }
}
```

#### 2. 获取用户信息
- **URL**: `/api/user/auth/profile`
- **Method**: GET
- **Headers**: `Authorization: Bearer {token}`
- **需要**: `@RequireUser` 注解

### 管理端API

#### 1. 管理员登录
- **URL**: `/api/admin/auth/login`
- **Method**: POST
- **请求体**:
```json
{
  "username": "admin",
  "password": "admin123"
}
```

#### 2. 获取会员列表
- **URL**: `/api/admin/members`
- **Method**: GET
- **Headers**: `Authorization: Bearer {token}`
- **参数**: `page`, `pageSize`, `keyword`, `level`, `isBanned`
- **需要**: `@RequireAdmin` 注解

#### 3. 调整会员积分
- **URL**: `/api/admin/members/{id}/points/adjust`
- **Method**: POST
- **Headers**: `Authorization: Bearer {token}`
- **请求体**:
```json
{
  "amount": 100,
  "reason": "活动奖励"
}
```

#### 4. 调整会员余额
- **URL**: `/api/admin/members/{id}/balance/adjust`
- **Method**: POST
- **Headers**: `Authorization: Bearer {token}`
- **请求体**:
```json
{
  "amount": 50.00,
  "reason": "补偿"
}
```

## 核心特性

### 1. JWT认证机制
- 用户端和管理端使用不同的登录接口
- Token中包含用户ID和角色信息
- 通过 `@RequireUser` 和 `@RequireAdmin` 注解控制访问权限

### 2. 字段同步机制
- **积分同步**: 所有积分操作都通过 `UserService` 的方法进行，自动记录操作日志
- **余额同步**: 所有余额操作都通过 `UserService` 的方法进行，自动记录操作日志
- **事务保证**: 使用 `@Transactional` 注解保证数据一致性

### 3. 操作日志
- 积分操作记录在 `points_log` 表
- 余额操作记录在 `balance_log` 表
- 每条日志包含操作者类型、操作者ID、关联类型、关联ID等信息

### 4. 图片存储
- 所有图片以base64格式存储在数据库中
- 实体类中图片字段类型为 `String` 或 `TEXT`

## 开发说明

### 添加新的实体类
1. 在 `entity` 包下创建实体类，使用 `@TableName` 注解指定表名
2. 在 `mapper` 包下创建Mapper接口，继承 `BaseMapper<T>`
3. 在 `service` 包下创建Service接口和实现类

### 添加新的Controller
1. 用户端Controller放在 `controller.user` 包下，使用 `@RequireUser` 注解
2. 管理端Controller放在 `controller.admin` 包下，使用 `@RequireAdmin` 注解
3. 公共接口放在 `controller.common` 包下，不需要认证注解

### 字段同步最佳实践
1. 涉及积分、余额的操作必须使用 `UserService` 的专用方法
2. 不要直接操作数据库更新积分和余额
3. 操作时传入完整的参数，包括原因、操作者信息等

## 待完善功能

1. 订单管理模块（OrderController）
2. 商品管理模块（ProductController）
3. 优惠券管理模块（CouponController）
4. 营销活动模块（CampaignController）
5. 内容管理模块（BannerController, FeedbackController）
6. 系统设置模块（StoreSettingsController）
7. 权限管理模块（RoleController, PermissionController）

## 注意事项

1. JWT Secret密钥需要修改为安全的随机字符串
2. 密码存储需要使用BCrypt加密（当前为简化处理）
3. 验证码功能需要接入短信服务
4. 图片base64存储适合小图片，大图片建议使用OSS存储
5. 生产环境需要配置CORS白名单

## 运行项目

1. 确保MySQL数据库已创建并配置正确
2. 执行数据库脚本创建表结构
3. 运行 `OrderSystemApplication.main()` 方法
4. 访问 `http://localhost:8080` 测试接口
