# 单位额度管理系统后端

基于Spring Boot 3.x的单位额度管理系统后端，完全根据前端mock数据设计，提供单位管理、余额管理、操作审计和安全API等功能。

## 技术栈

- **框架**: Spring Boot 3.2.0
- **数据库**: MySQL 8.x
- **ORM**: MyBatis Plus 3.5.4
- **安全**: Spring Security + JWT
- **API文档**: SpringDoc OpenAPI 3
- **工具**: Lombok、Commons Lang3、Commons Codec

## 项目结构

```
quota-management-backend/
├── src/main/java/com/quota/management/
│   ├── config/          # 配置类
│   ├── controller/      # 控制器层
│   ├── service/         # 业务逻辑层
│   ├── mapper/          # 数据访问层
│   ├── entity/          # 实体类
│   ├── dto/             # 数据传输对象
│   ├── vo/              # 视图对象
│   ├── request/         # API请求对象
│   ├── security/        # 安全相关
│   ├── util/            # 工具类
│   ├── exception/       # 异常处理
│   └── common/          # 通用组件
├── src/main/resources/
│   ├── application.yml  # 配置文件
│   └── mapper/          # MyBatis映射文件
└── pom.xml              # Maven配置
```

## 快速开始

### 1. 使用Docker部署（推荐）

```bash
# 克隆项目
git clone <repository-url>
cd quota-management-backend

# 一键部署
chmod +x scripts/deploy.sh
./scripts/deploy.sh
```

### 2. 手动部署

#### 2.1 数据库初始化

执行SQL脚本初始化数据库：

```sql
mysql -u root -p < src/main/resources/mapper/init.sql
```

#### 2.2 配置文件

修改`application.yml`中的数据库连接配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/quota_management
    username: root
    password: your_password
```

#### 2.3 运行应用

```bash
# 构建项目
mvn clean package

# 运行应用
java -jar target/quota-management-1.0.0.jar
```

应用将在`http://localhost:8080/api`启动。

## 核心功能

### 1. 用户管理

- 用户登录认证
- 用户增删改查
- 密码加密存储

### 2. 单位管理

- 单位信息管理
- 唯一Key自动生成
- 单位状态控制

### 3. 余额管理

- 余额查询和更新
- 余额操作记录
- 乐观锁并发控制

### 4. 对外API

- 余额查询接口
- 使用量同步接口
- AES加密传输
- 签名验证机制
- 防重放攻击

## API接口

### 认证接口

- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 用户登出
- `POST /api/auth/refresh` - 刷新Token

### 管理接口

- `GET /api/internal/users` - 用户列表
- `POST /api/internal/users` - 创建用户
- `PUT /api/internal/users/{id}` - 更新用户
- `DELETE /api/internal/users/{id}` - 删除用户

- `GET /api/internal/organizations` - 单位列表
- `POST /api/internal/organizations` - 创建单位
- `PUT /api/internal/organizations/{id}` - 更新单位
- `DELETE /api/internal/organizations/{id}` - 删除单位

- `GET /api/internal/balance/operations` - 余额操作记录
- `POST /api/internal/balance/increase` - 增加余额
- `POST /api/internal/balance/decrease` - 减少余额

### 对外API

- `GET /api/public/balance` - 查询余额（加密）
- `POST /api/public/sync-usage` - 同步使用量（加密）

## 安全特性

### 1. JWT认证

- 无状态Token认证
- Token自动刷新机制
- 请求拦截器验证

### 2. API安全

- AES-256数据加密
- MD5签名验证
- 时间戳防重放
- Nonce机制防重复

### 3. 数据安全

- 密码BCrypt加密
- SQL注入防护
- XSS攻击防护
- CSRF保护

## 配置说明

### JWT配置

```yaml
jwt:
  secret: your-jwt-secret-key
  expiration: 604800000  # 7天
  refresh-expiration: 1209600000  # 14天
```

### API安全配置

```yaml
api:
  security:
    aes-secret: your-aes-secret-32byte
    aes-iv: your-aes-iv-16byte
    sign-secret: your-sign-secret-key
    timestamp-validity: 300000  # 5分钟
    nonce-validity: 5  # 5分钟
```

## 监控和日志

### 1. 操作日志

- 记录所有管理操作
- 包含操作人、时间、IP等信息
- 支持条件查询和导出

### 2. API调用日志

- 记录所有对外API调用
- 包含请求参数、响应结果
- 支持调用统计和分析

## 开发指南

### 1. 新增接口

1. 创建DTO/VO类
2. 实现Service业务逻辑
3. 创建Controller接口
4. 添加权限注解
5. 编写单元测试

### 2. 异常处理

使用`BusinessException`抛出业务异常：

```java
if (balance < amount) {
    throw new BusinessException("余额不足");
}
```

### 3. 数据库操作

继承`BaseMapper`获得基础CRUD：

```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 自定义查询方法
}
```

## 部署说明

### 1. 环境要求

- JDK 17+
- MySQL 8.0+
- Maven 3.6+

### 2. 构建部署

```bash
# 打包
mvn clean package

# 运行
java -jar target/quota-management-1.0.0.jar
```

### 3. Docker部署

```dockerfile
FROM openjdk:17-jre-slim
COPY target/quota-management-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## 默认账号

- 用户名: admin
- 密码: admin123

**请及时修改默认密码以确保系统安全！**

## 许可证

MIT License