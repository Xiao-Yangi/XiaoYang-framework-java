# xiaoyang-framework-java

## Project Introduction
`xiaoyang-framework-java` is an enterprise-level microservice framework built on Spring Boot. The project adopts a distributed architecture design, aiming to provide rapid development and easy-to-deploy enterprise application solutions. The framework integrates the Spring Cloud microservice ecosystem and provides highly encapsulated base modules for common business scenarios (such as file storage, user management, system configuration, map services, etc.).

## Technology Stack

*   **Core Framework**: Spring Boot, Spring Cloud
*   **ORM Framework**: Mybatis Plus
*   **Database**: MySQL
*   **Cache**: Redis (Primary Cache Caffeine + Secondary Cache Redis)
*   **Message Queue**: RabbitMQ
*   **API Gateway**: Spring Cloud Gateway
*   **File Storage**: Alibaba Cloud OSS (Object Storage Service)
*   **Map Service**: Tencent Maps (QQMap)
*   **Security Authentication**: JWT (JSON Web Token)

## Module Description

### 1. xiaoyang-admin (Core Management Service)
Provides core business logic for the system, including user management, system configuration, and data dictionaries.
*   **User Module**: Supports user login (password login), user list query, user creation/editing, etc.
*   **Configuration Module**: Manages system parameters (Arguments), providing Key-Value style configuration management.
*   **Dictionary Module**: Manages Dictionary Types (DictionaryType) and Dictionary Data (DictionaryData), supporting infinite level data expansion.
*   **Map Module**:
    *   Provides province/city/district region information query (`SysRegion`).
    *   Supports city pinyin initial letter grouped list.
    *   Provides place search suggestions (Place Suggestion) and location-based city identification via latitude and longitude.
    *   Integrated Tencent Maps API (`QQMapServiceImpl`).
    *   Implements secondary caching for region data using Redis + Caffeine to improve query performance.

### 2. xiaoyang-common (Common Components)
Encapsulates basic capabilities and utility classes shared by all services.
*   **xiaoyang-common-core**: Core toolkit, containing JSON conversion, thread pool configuration, AES encryption/decryption, pagination tools, etc.
*   **xiaoyang-common-security**: Security module, providing JWT Token generation, parsing, and verification, global exception handling (`GlobalExceptionHandler`).
*   **xiaoyang-common-redis**: Redis operation encapsulation, providing rich data structure operation methods (List, Set, Map, ZSet) and distributed lock support (`RedissonLockService`).
*   **xiaoyang-common-cache**: Secondary cache configuration, encapsulating the combined usage logic of Caffeine and Redis.
*   **xiaoyang-common-mybatisplus**: Mybatis Plus common configuration.

### 3. xiaoyang-file (File Service)
Focuses on file upload and storage.
*   Supports local mode (reserved) and OSS mode.
*   **OSS Integration**: Implements Alibaba Cloud OSS file upload, supporting the generation of pre-signed URLs (`SignVO`) for direct frontend file upload.

### 4. xiaoyang-gateway (API Gateway)
Service gateway entry point.
*   **AuthFilter**: Global authentication filter, intercepts requests and verifies JWT Tokens.
*   **Routing Forwarding**: Routes requests to corresponding microservices.
*   **Whitelist Mechanism**: Supports configuring URL paths that do not require authentication.

### 5. xiaoyang-mstemplate (Microservice Template)
Provides a standard microservice development template, including best practices for Controller and Service layers, demonstrating how to properly handle parameter validation, global exceptions, and unified response formats.

## Quick Start

1.  **Environment Preparation**: Ensure JDK 1.8+, MySQL, Redis, Nacos (as Configuration Center) are installed.
2.  **Database Initialization**: Execute the SQL scripts under the `deploy/dev/app/mysql/sql/` directory to initialize the database and users.
3.  **Configuration Modification**: Modify the `application.yml` under each service module or configure via Nacos Configuration Center, confirming configuration items such as database connection, Redis connection, and Tencent Maps Key.
4.  **Start Services**:
    *   Start Nacos (if using Configuration Center).
    *   Start `xiaoyang-gateway`.
    *   Start `xiaoyang-admin`.
    *   Start other business services.

## License

This project follows an open source license; for specific information, please check the LICENSE file in the root directory of the project.