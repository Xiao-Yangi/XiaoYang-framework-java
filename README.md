

# xiaoyang-framework-java

## 项目简介

`xiaoyang-framework-java` 是一个基于 Spring Boot 构建的企业级微服务框架。该项目采用分布式架构设计，旨在提供快速开发、易于部署的企业应用解决方案。框架整合了 Spring Cloud 微服务生态，并针对常见业务场景（如文件存储、用户管理、系统配置、地图服务等）提供了高度封装的基础模块。

通过使用本框架，开发者可以快速搭建企业级微服务应用，享受开箱即用的基础设施组件，降低项目初期搭建成本，专注于业务逻辑的实现。

## 技术栈

| 类别 | 技术选型 |
|------|----------|
| 核心框架 | Spring Boot 2.7.x, Spring Cloud 2021.x |
| ORM 框架 | MyBatis Plus |
| 数据库 | MySQL 8.0+ |
| 缓存 | Redis + Caffeine（二级缓存架构） |
| 消息队列 | RabbitMQ |
| API 网关 | Spring Cloud Gateway |
| 文件存储 | 阿里云 OSS（对象存储服务） |
| 地图服务 | 腾讯地图 API |
| 安全认证 | JWT（JSON Web Token） |
| 分布式锁 | Redisson |

## 模块说明

### 1. xiaoyang-admin（核心管理服务）

核心业务服务，提供系统基础管理能力。

**主要功能模块：**

- **用户模块**：`UserController`
  - 用户登录（密码登录）
  - 用户列表查询
  - 用户新增/编辑
  - 获取当前登录用户信息

- **配置模块**：`SysArgumentController`
  - 系统参数管理（Key-Value 形式）
  - 参数的新增、编辑、列表查询
  - 支持 Feign 远程调用获取配置

- **字典模块**：`SysDictionaryTypeController`
  - 字典类型管理（DictionaryType）
  - 字典数据管理（DictionaryData）
  - 支持无限级别的数据扩展
  - 提供批量查询接口

- **地图模块**：`MapController`
  - 省市区区域信息查询（`SysRegion`）
  - 城市拼音首字母分组列表
  - 地点搜索建议（Place Suggestion）
  - 根据经纬度定位城市
  - 腾讯地图 API 集成（`QQMapServiceImpl`）
  - **Redis + Caffeine 二级缓存**：提升区域数据查询性能

### 2. xiaoyang-common（公共组件）

封装所有服务共用的基础能力和工具类。

| 子模块 | 功能描述 |
|--------|----------|
| xiaoyang-common-core | 核心工具包，包含 JSON 转换、线程池配置、AES 加解密、分页工具等 |
| xiaoyang-common-security | 安全模块，提供 JWT Token 的生成、解析与验证，全局异常处理 |
| xiaoyang-common-redis | Redis 操作封装，提供丰富的数据结构操作方法及分布式锁支持（RedissonLockService） |
| xiaoyang-common-cache | 二级缓存配置，封装 Caffeine 与 Redis 的结合使用逻辑 |
| xiaoyang-common-mybatisplus | MyBatis Plus 公共配置 |
| xiaoyang-common-rabbitmq | RabbitMQ 消息队列公共配置 |

**核心工具类：**

- `JsonUtil`：对象与 JSON 字符串互转
- `PageUtil`：分页计算工具
- `BeanCopyUtil`：对象属性拷贝
- `AESUtil`：AES 加解密
- `TimestampUtil`：时间戳处理工具
- `RedisService`：Redis 模板服务类

### 3. xiaoyang-file（文件服务）

专注于文件上传与存储。

- **OSS 模式**：集成阿里云 OSS，实现文件上传、删除等操作
- **预签名 URL**：生成预签名 URL（`SignVO`），支持前端直传文件，减少服务端压力
- **配置管理**：`OSSProperties` 支持从配置中心动态刷新

### 4. xiaoyang-gateway（API 网关）

微服务统一入口。

- **AuthFilter**：全局认证过滤器，拦截请求并验证 JWT Token
- **路由转发**：将请求路由到对应的微服务
- **白名单机制**：支持配置无需认证的 URL 路径
- **异常处理**：`GatewayExceptionHandler` 统一处理网关层异常

### 5. xiaoyang-mstemplate（微服务模板）

标准微服务开发模板，包含最佳实践示例。

- Controller 层参数校验
- 全局异常处理
- 统一响应格式
- 演示 `R<T>` 统一响应结构的使用

## 快速开始

### 环境要求

- JDK 1.8+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+
- Nacos 2.x（作为配置中心，可选）

### 数据库初始化

执行部署脚本中的 SQL 脚本初始化数据库：

```bash
# 执行数据库初始化脚本
deploy/dev/app/mysql/sql/nacos.sql    # Nacos 配置数据
deploy/dev/app/mysql/sql/inituser.sql # 初始用户数据
```

### 配置修改

修改各服务模块下的 `application.yml` 或 Nacos 配置中心配置：

```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/your_database
    username: your_username
    password: your_password

# Redis 配置
spring:
  redis:
    host: localhost
    port: 6379

# 腾讯地图配置（可选）
qqmap:
  key: your_map_key
  apiServer: https://apis.map.qq.com

# 阿里云 OSS 配置
oss:
  endpoint: oss-cn-hangzhou.aliyuncs.com
  access-key-id: your_access_key
  access-key-secret: your_secret
  bucket-name: your_bucket_name
```

### 启动服务

1. 启动 Nacos（如果使用配置中心）
2. 依次启动微服务：

```bash
# 1. 启动网关服务
mvn -pl xiaoyang-gateway spring-boot:run

# 2. 启动管理服务
mvn -pl xiaoyang-admin/xiaoyang-admin-service spring-boot:run

# 3. 启动文件服务（可选）
mvn -pl xiaoyang-file/xiaoyang-file-service spring-boot:run
```

### 验证部署

服务启动后，访问网关接口验证部署是否成功：

```bash
# 访问管理服务用户登录接口
curl -X POST http://localhost:8080/user/login \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "your_phone", "password": "your_password"}'
```

## 项目结构

```
xiaoyang-framework-java/
├── xiaoyang-admin/                 # 核心管理服务
│   ├── xiaoyang-admin-api/         # API 模块（DTO/VO/Feign接口）
│   └── xiaoyang-admin-service/     # 服务实现模块
├── xiaoyang-common/                # 公共组件
│   ├── xiaoyang-common-core/       # 核心工具
│   ├── xiaoyang-common-security/   # 安全模块
│   ├── xiaoyang-common-redis/      # Redis 操作
│   ├── xiaoyang-common-cache/      # 缓存模块
│   ├── xiaoyang-common-mybatisplus/
│   └── xiaoyang-common-rabbitmq/
├── xiaoyang-file/                  # 文件服务
├── xiaoyang-gateway/               # API 网关
├── xiaoyang-mstemplate/            # 微服务模板
└── deploy/                         # 部署配置
```

## API 文档

核心 API 统一响应格式 `R<T>`：

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | 响应状态码（0 表示成功） |
| msg | String | 响应消息 |
| data | T | 响应数据 |

**常用接口：**

| 服务 | 接口路径 | 说明 |
|------|----------|------|
| admin | `POST /user/login` | 用户登录 |
| admin | `GET /user/login_info/get` | 获取当前登录用户 |
| admin | `POST /argument/add` | 新增系统参数 |
| admin | `GET /argument/list` | 获取参数列表 |
| admin | `GET /dictionary_type/list` | 获取字典类型列表 |
| admin | `GET /map/region/list` | 获取区域列表 |
| file | `POST /upload` | 文件上传 |
| file | `GET /sign` | 获取 OSS 预签名信息 |

## 许可证

本项目遵循开源许可证，具体信息请查看项目根目录下的 LICENSE 文件。

## 贡献指南

欢迎提交 Issue 和 Pull Request，共同完善本框架。