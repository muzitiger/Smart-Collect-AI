# AI驱动财务应收风险预警与智能催收系统

## 项目概述

本系统是一个基于Spring Boot微服务架构的AI驱动财务应收风险预警与智能催收系统，旨在通过自动化客户信用评估、智能催收策略和全面风险监控，实现应收账款管理的"降本、提效、控险"目标。

## 技术架构

### 核心技术栈
- **框架**: Spring Boot 3.2.0, Spring Cloud 2023.0.0
- **AI框架**: LangChain4j 0.25.0
- **数据库**: MySQL 8.0
- **缓存**: Redis 7
- **消息队列**: RabbitMQ 3
- **服务发现**: Eureka
- **API网关**: Spring Cloud Gateway
- **监控**: Micrometer + Prometheus + Grafana
- **安全**: Spring Security + JWT

### 微服务模块
- **gateway**: API网关服务 (端口: 8080)
- **customer-service**: 客户服务 (端口: 8081)
- **credit-service**: 信用服务 (端口: 8082)
- **collection-service**: 催收服务 (端口: 8083)
- **notification-service**: 通知服务 (端口: 8084)
- **common**: 公共模块

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.8+
- Docker & Docker Compose

### 1. 启动基础设施

```bash
# 启动MySQL、Redis、RabbitMQ等基础服务
docker-compose up -d mysql redis rabbitmq eureka-server prometheus grafana
```

### 2. 配置环境变量

创建 `.env` 文件：

```bash
# 数据库配置
DB_HOST=localhost
DB_PORT=3306
DB_NAME=ai_collection
DB_USERNAME=ai_user
DB_PASSWORD=ai_password

# Redis配置
REDIS_HOST=localhost
REDIS_PORT=6379

# RabbitMQ配置
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=admin
RABBITMQ_PASSWORD=admin123

# OpenAI配置
OPENAI_API_KEY=your_openai_api_key_here

# Eureka配置
EUREKA_SERVER=http://localhost:8761/eureka/
```

### 3. 编译项目

```bash
# 编译所有模块
mvn clean compile

# 或者编译并跳过测试
mvn clean compile -DskipTests
```

### 4. 启动服务

按以下顺序启动各个服务：

```bash
# 1. 启动网关服务
cd gateway
mvn spring-boot:run

# 2. 启动客户服务
cd customer-service
mvn spring-boot:run

# 3. 启动信用服务
cd credit-service
mvn spring-boot:run

# 4. 启动催收服务
cd collection-service
mvn spring-boot:run

# 5. 启动通知服务
cd notification-service
mvn spring-boot:run
```

### 5. 验证部署

访问以下地址验证服务状态：

- **API网关**: http://localhost:8080/actuator/health
- **Eureka控制台**: http://localhost:8761
- **RabbitMQ管理界面**: http://localhost:15672 (admin/admin123)
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000 (admin/admin123)

## 项目结构

```
ai-financial-collection-system/
├── common/                     # 公共模块
│   ├── src/main/java/com/ai/collection/common/
│   │   ├── config/            # 配置类
│   │   ├── entity/            # 实体类
│   │   ├── repository/        # 数据访问层
│   │   └── util/              # 工具类
│   └── src/main/resources/
├── gateway/                    # API网关
├── customer-service/           # 客户服务
├── credit-service/            # 信用服务
├── collection-service/        # 催收服务
├── notification-service/      # 通知服务
├── scripts/                   # 数据库脚本
├── monitoring/                # 监控配置
├── docker-compose.yml         # Docker编排文件
└── pom.xml                    # 父级POM文件
```

## 核心功能

### 1. 客户信用管理
- 多维度信用分计算（内部交易55%、外部舆情25%、财务数据20%）
- 自动信用等级分配（A-E级）
- 白名单和质保金客户管理

### 2. 智能催收系统
- 多阶段催收流程（0-15天销售协同、16-30天自动通知、31-60天AI外呼、>60天法务升级）
- AI语音外呼和情绪分析
- 智能分期方案推荐

### 3. 风险预警
- 基于向量数据库的客户相似度匹配
- 实时风险预警模型
- 预警结果可视化展示

### 4. 系统集成
- ERP系统实时数据同步
- CRM系统每日数据同步
- 企查查外部征信API集成

## 开发指南

### 代码规范
- 使用Java 17语法特性
- 遵循Spring Boot最佳实践
- 实体类使用JPA注解
- 服务层使用事务管理
- 控制器层使用RESTful API设计

### 测试
```bash
# 运行所有测试
mvn test

# 运行特定模块测试
mvn test -pl customer-service
```

### 打包部署
```bash
# 打包所有模块
mvn clean package -DskipTests

# 构建Docker镜像
docker build -t ai-collection-gateway:latest gateway/
docker build -t ai-collection-customer:latest customer-service/
# ... 其他服务
```

## 监控和运维

### 健康检查
所有服务都提供健康检查端点：`/actuator/health`

### 指标监控
- Prometheus指标收集：`/actuator/prometheus`
- Grafana可视化面板：http://localhost:3000

### 日志管理
- 统一日志格式
- 支持日志级别动态调整
- 集成链路追踪

## 许可证

本项目采用 MIT 许可证。详见 [LICENSE](LICENSE) 文件。