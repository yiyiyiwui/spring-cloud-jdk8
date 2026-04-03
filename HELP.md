# Spring Cloud Alibaba 完美微服务项目操作文档（JDK 8 版）

**项目名称**：`spring-cloud-jdk8`（父工程）  
**技术栈**：
- Spring Boot: 2.7.17
- Spring Cloud: 2021.0.3
- Spring Cloud Alibaba: 2021.0.1.0（集成 Nacos 1.4.x + Sentinel 1.8.3）
- 核心组件：Nacos（注册发现 + 配置中心）、Sentinel（熔断、限流、降级）、OpenFeign、Spring Cloud Gateway、MyBatis-Plus、Druid

---

## 1. 项目结构说明

```
spring-cloud-jdk8 (Parent - 父工程)
├── cloud-common              // 公共组件：Result 统一返回、GlobalExceptionHandler 全局异常、公共工具
├── cloud-pojo                // 实体类层：User 等 POJO，使用 Lombok + MyBatis-Plus 注解
├── feign-api                 // Feign 接口抽取层：UserClient 接口 + UserClientImpl 降级实现（推荐命名为 cloud-api）
├── gateway                   // 网关服务：路由转发、负载均衡入口、请求头过滤
├── cloud-testa               // 用户服务实例 A（端口 1315）：完整业务（Controller + Service + Mapper）
└── cloud-testb               // 用户服务实例 B（端口 1316）：与 testa 同应用名，实现负载均衡演示
```

### 每个模块具体作用

- **cloud-common**：存放所有微服务共享的组件（统一返回 Result、全局异常处理、常量、工具类等）。后续新增公共代码写在这里。
- **cloud-pojo**：存放所有实体类（Entity/POJO）。新增业务实体（如 Order、Product）时在这里创建。
- **feign-api**：抽取 Feign 客户端接口和降级类（Fallback）。其他服务需要调用用户服务时，依赖此模块即可（避免循环依赖）。
- **gateway**：API 网关。所有外部请求统一通过这里进入，支持负载均衡（`lb://userservice`）、路由匹配、请求过滤、Sentinel 网关流控。
- **cloud-testa / cloud-testb**：业务微服务（当前都是用户服务）。两个服务**应用名相同（userservice）**，端口不同，实现**负载均衡**。后续可新增 cloud-order-service 等新模块。

**负载均衡在哪里实现？**  
在 `gateway` 的 `application.yml` 中使用 `uri: lb://userservice`（lb = LoadBalancer）。
Nacos 注册多个同名实例后，Gateway + Spring Cloud LoadBalancer 自动实现轮询负载均衡。
Feign 调用也会自动负载均衡。

---

## 2. 代码编写位置指南

- **实体类** → `cloud-pojo/src/main/java/com/inspur/pojo/`
- **Feign 接口** → `feign-api/src/main/java/com/inspur/feign/client/`
- **Feign 降级类** → `feign-api/src/main/java/com/inspur/feign/client/fallback/`
- **公共组件**（Result、ExceptionHandler） → `cloud-common/src/main/java/com/inspur/common/`
- **业务代码**（Controller、Service、Mapper） → 对应服务模块，例如 `cloud-testa/src/main/java/com/inspur/`
    - Controller：`com.inspur.controller`
    - Service 接口：`com.inspur.service`
    - Service 实现：`com.inspur.service.impl`
    - Mapper：`com.inspur.mapper`
- **网关配置**（路由、过滤器） → `gateway/src/main/resources/application.yml`
- **配置类 / 启动类** → 各模块的 `src/main/java/com/inspur/xxxApplication.java`

**后续新增微服务（如订单服务）**：
1. 在父工程 `pom.xml` 的 `<modules>` 中新增 `<module>cloud-order-service</module>`
2. 复制 `cloud-testa` 整个模块，重命名为 `cloud-order-service`
3. 修改 artifactId、端口、应用名（例如 `orderservice`）
4. 在 `gateway` 中新增路由规则
5. 需要 Feign 调用时，在 `feign-api` 中新增对应 Client 接口

---

## 3. 配置修改位置

- **Nacos 服务发现 & 配置中心**（优先级最高）：
    - `bootstrap.yml`（各服务模块下）：`spring.cloud.nacos.discovery` 和 `spring.cloud.nacos.config`
- **应用特定配置**（端口、数据源、Sentinel 等）：
    - `application.yml`（各服务模块下）
- **动态配置**（推荐生产使用）：
    - 在 Nacos 控制台新建配置：
        - Data ID：`userservice-dev.yml`（或 `应用名-环境.yml`）
        - Group：`DEFAULT_GROUP`
        - 配置内容示例：
          ```yaml
          app:
            desc: "这是从 Nacos 动态刷新的配置"
          ```
    - 在 Controller 上加 `@RefreshScope`，使用 `@Value("${app.desc}")` 即可动态刷新。
- **Gateway 路由** → `gateway/src/main/resources/application.yml`
- **Sentinel 规则**（熔断、限流）：
    - 代码中通过 `@SentinelResource` 注解
    - 规则持久化：推送到 Nacos（推荐）或在 Sentinel Dashboard 手动配置
- **数据库、MyBatis** → `application.yml` 中的 `spring.datasource` 和 `mybatis`

**修改配置后**：
- 本地配置：重启服务生效
- Nacos 配置：调用带 `@RefreshScope` 的接口即可实时刷新（无需重启）

---

## 4. Nacos 配置指南

### Nacos 需要配置什么？

1. **服务注册发现**（自动）：服务启动时自动注册到 Nacos（`spring.cloud.nacos.discovery`）。
2. **配置中心**（强烈推荐）：
    - 所有可动态调整的参数（如数据库密码、开关、限流阈值、业务配置）都放到 Nacos。
    - Data ID 命名规范：`应用名-环境.yml`（例如 `userservice-dev.yml`、`gateway-prod.yml`）
3. **命名空间**（生产建议）：创建 dev、test、prod 命名空间，隔离环境。
4. **Sentinel 规则持久化**（可选高级）：把 Sentinel 流控/熔断规则也存到 Nacos。

**启动 Nacos**：
- 下载 Nacos 2.2.x 或 2.3.x（推荐 2.x 系列）
- Windows：`bin/startup.cmd -m standalone`
- Linux/Mac：`sh startup.sh -m standalone`
- 访问：http://localhost:8848 （默认账号/密码：nacos/nacos）

---

## 5. 启动方式

### 本地启动顺序（推荐）：

1. 启动 **Nacos Server**
2. 启动 **Sentinel Dashboard**（可选，监控熔断）：
   ```bash
   java -jar sentinel-dashboard-1.8.6.jar
   ```
   访问：http://localhost:8080 （sentinel/sentinel）
3. 启动 **MySQL**（创建 `maven_demo` 数据库和 `user` 表）
4. 在 IDEA 中依次启动（或命令行）：
    - `gateway`（端口 80）
    - `cloud-testa`（端口 1315）
    - `cloud-testb`（端口 1316，可选，用于演示负载均衡）

**测试地址**（全部通过网关访问）：
- 动态配置：`http://localhost/user/config`
- 本地查询：`http://localhost/user/id/1`
- Feign + 负载均衡 + 熔断：`http://localhost/user/feign/id/1`（停掉一台服务测试降级）
- 新增用户：POST `http://localhost/user` `{ "username": "张三" }`

---

## 6. 打包与部署
------------------------------------------------------------------------------------------------------------------------
### 方式一：打包成 JAR（推荐本地/简单部署）

在项目根目录（`spring-cloud-jdk8`）执行：

```bash
mvn clean package -DskipTests
```

- 打包后 JAR 位置：每个模块的 `target/` 目录下，例如 `cloud-testa/target/cloud-testa-0.0.1-SNAPSHOT.jar`
- 启动 JAR：
  ```bash
  java -jar cloud-testa-0.0.1-SNAPSHOT.jar
  ```

**注意**：生产环境建议为每个服务单独打包，避免一次性打包所有模块。

### 方式二：Docker 部署启动

#### 1. 为每个服务添加 Dockerfile（示例：cloud-testa）

在 `cloud-testa` 模块根目录新建 `Dockerfile`：

```dockerfile
FROM openjdk:8-jre-slim
VOLUME /tmp
ADD target/cloud-testa-0.0.1-SNAPSHOT.jar app.jar
RUN bash -c 'touch /app.jar'
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/app.jar"]
```

#### 2. 构建镜像（在 cloud-testa 目录下）：

```bash
mvn clean package -DskipTests
docker build -t userservice:1.0 .
```

#### 3. Docker Compose 一键部署（推荐）

在项目根目录新建 `docker-compose.yml`：

```yaml
version: '3.8'
services:
  nacos:
    image: nacos/nacos-server:v2.2.3
    container_name: nacos
    ports:
      - "8848:8848"
    environment:
      - MODE=standalone

  userservice-a:
    image: userservice:1.0
    container_name: userservice-a
    ports:
      - "1315:1315"
    depends_on:
      - nacos

  userservice-b:
    image: userservice:1.0
    container_name: userservice-b
    ports:
      - "1316:1316"
    depends_on:
      - nacos

  gateway:
    image: gateway:1.0   # 同理构建 gateway 镜像
    container_name: gateway
    ports:
      - "80:80"
    depends_on:
      - nacos
```

启动命令：

```bash
docker-compose up -d
```

---

## 7. 后续开发与扩展指南

### 新增功能常用操作

- **新增业务模块**：复制 `cloud-testa` → 修改名称、端口、应用名 → 在 gateway 添加路由。
- **新增 Feign 调用**：在 `feign-api` 新增 Client 接口 → 在需要调用的服务 pom 中依赖 `feign-api` → `@Autowired` 使用。
- **Sentinel 熔断/限流**：
    - Controller 方法上加 `@SentinelResource(value = "资源名", fallback = "降级方法")`
    - 在 Sentinel Dashboard 或 Nacos 中配置规则。
- **分布式事务（Seata）**：后续可添加 `spring-cloud-starter-alibaba-seata` 依赖 + Seata Server。
- **接口文档**：添加 Knife4j / Swagger 依赖。
- **链路追踪**：添加 SkyWalking 或 Zipkin。
- **日志**：统一使用 Logback + ELK（可选）。

### 生产级建议

- 使用 Nacos 命名空间区分环境（dev/test/prod）
- 配置中心化 + 敏感信息加密
- Sentinel 规则持久化到 Nacos
- Gateway + Sentinel 做网关限流
- Docker + Kubernetes 部署
- 监控：Actuator + Prometheus + Grafana

---

**文档使用提示**：
- 本文档已完全适配你当前项目结构和代码。
- 遇到问题时，先检查 Nacos 是否启动、Sentinel Dashboard 是否运行、bootstrap.yml 是否正确。
* 或 **新增订单服务的完整步骤**，请直接告诉我！