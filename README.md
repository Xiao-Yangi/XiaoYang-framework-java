

# xiaoyang-framework-java

## 项目简介
`xiaoyang-framework-java` 是一个基于 Spring Boot 构建的企业级微服务框架。该项目采用分布式架构设计，旨在提供快速开发、易于部署的企业应用解决方案。框架整合了 Spring Cloud 微服务生态，并针对常见业务场景（如文件存储、用户管理、系统配置、地图服务等）提供了高度封装的基础模块。

## 技术栈

*   **核心框架**: Spring Boot, Spring Cloud
*   **ORM 框架**: Mybatis Plus
*   **数据库**: MySQL
*   **缓存**: Redis (一级缓存 Caffeine + 二级缓存 Redis)
*   **消息队列**: RabbitMQ
*   **API 网关**: Spring Cloud Gateway
*   **文件存储**: 阿里云 OSS (对象存储服务)
*   **地图服务**: 腾讯地图 (QQMap)
*   **安全认证**: JWT (JSON Web Token)

## 模块说明

### 1. xiaoyang-admin (核心管理服务)
提供系统核心业务逻辑，包括用户管理、系统配置和数据字典。
*   **用户模块**: 支持用户登录（密码登录）、用户列表查询、用户新增/编辑等功能。
*   **配置模块**: 管理系统参数（Argument），提供 Key-Value 形式的配置管理。
*   **字典模块**: 管理字典类型（DictionaryType）和字典数据（DictionaryData），支持无限级别的数据扩展。
*   **地图模块**:
    *   提供省市区区域信息查询（`SysRegion`）。
    *   支持城市拼音首字母分组列表。
    *   提供地点搜索建议（Place Suggestion）和根据经纬度定位城市。
    *   集成了腾讯地图 API (`QQMapServiceImpl`)。
    *   使用 Redis + Caffeine 实现区域数据的二级缓存，提升查询性能。

### 2. xiaoyang-common (公共组件)
封装了所有服务共用的基础能力和工具类。
*   **xiaoyang-common-core**: 核心工具包，包含 JSON 转换、线程池配置、AES 加解密、分页工具等。
*   **xiaoyang-common-security**: 安全模块，提供 JWT Token 的生成、解析与验证，全局异常处理（`GlobalExceptionHandler`）。
*   **xiaoyang-common-redis**: Redis 操作封装，提供丰富的数据结构操作方法（List, Set, Map, ZSet）及分布式锁支持（RedissonLockService）。
*   **xiaoyang-common-cache**: 二级缓存配置，封装了 Caffeine 与 Redis 的结合使用逻辑。
*   **xiaoyang-common-mybatisplus**: Mybatis Plus 公共配置。

### 3. xiaoyang-file (文件服务)
专注于文件上传与存储。
*   支持本地模式（预留）与 OSS 模式。
*   **OSS 集成**: 实现了阿里云 OSS 的文件上传，支持生成预签名 URL（`SignVO`）供前端直传文件。

### 4. xiaoyang-gateway (API 网关)
服务网关入口。
*   **AuthFilter**: 全局认证过滤器，拦截请求并验证 JWT Token。
*   **路由转发**: 将请求路由到对应的微服务。
*   **白名单机制**: 支持配置无需认证的 URL 路径。

### 5. xiaoyang-mstemplate (微服务模板)
提供了一个标准的微服务开发模板，包含 Controller、Service 层的最佳实践，演示了如何正确处理参数校验、全局异常以及统一响应格式。

## 快速开始

1.  **环境准备**: 确保安装 JDK 1.8+, MySQL, Redis, Nacos (作为配置中心)。
2.  **数据库初始化**: 执行 `deploy/dev/app/mysql/sql/` 目录下的 SQL 脚本初始化数据库和用户。
3.  **配置修改**: 修改各服务模块下的 `application.yml` 或 Nacos 配置中心配置，确认数据库连接、Redis 连接及腾讯地图 Key 等配置项。
4.  **启动服务**:
    *   启动 Nacos (如使用配置中心)。
    *   启动 `xiaoyang-gateway`。
    *   启动 `xiaoyang-admin`。
    *   启动其他业务服务。

## 许可证

本项目遵循开源许可证，具体信息请查看项目根目录下的 LICENSE 文件。