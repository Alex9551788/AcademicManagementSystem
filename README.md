# 教务管理系统 2.0

本项目由原 Java Swing + MySQL 教务管理系统升级而来，现为一个同时覆盖 **数据库编程、网络编程、MQTT 编程、Web 编程和 Spring Boot 编程** 的综合课程设计。

## 技术对应关系

| 课程知识 | 项目实现 |
|---|---|
| Java 数据库编程 | MySQL 8.0、JDBC、Spring `JdbcTemplate`、连接池、预编译参数、事务型 CRUD |
| Java 网络编程 | `ServerSocket` 多线程 TCP 服务和 `Socket` 客户端 |
| MQTT 编程 | Eclipse Paho 客户端、QoS 1、自动重连、发布/订阅、业务事件通知 |
| Web 编程 | HTTP、Session、REST API、HTML/CSS/JavaScript、Canvas 图表 |
| Spring Boot | 自动配置、依赖注入、MVC、REST Controller、Service、配置文件、内嵌 Tomcat |

## 已实现功能

- Spring Boot Web 登录和 Session 权限管理。
- 学院、专业、教研室、班级、教师、学生、课程、任课、选课成绩、系统用户的通用 CRUD。
- 管理员、教务人员、教师、只读用户四级权限。
- MySQL 统计查询：学生/教师/课程数量、平均分、及格率、课程成绩图表。
- REST API：网页前后端通过 JSON 通信。
- TCP 服务：9090 端口支持 `PING`、`STATS`、`STUDENT <学号>`、`HELP`、`QUIT`。
- TCP Java 客户端：`com.wan.ems.network.TcpClientDemo`。
- MQTT：订阅 `academic/command/#`，数据变化时发布 `academic/events`。
- MQTT Web 控制台：查看连接状态、发布消息、显示最近收到的消息。
- 保留原 Swing 桌面版代码，可在 IDEA 中运行 `com.wan.ems.App` 对比 C/S 与 B/S。

## 本机环境

- MySQL Server 8.0.43，Windows 服务名 `MySQL80`
- Eclipse Mosquitto 2.1.2，Windows 服务名 `mosquitto`
- IntelliJ IDEA 自带 JDK 21 和 Maven 3.9.11
- Spring Boot 4.1.0

## 一键运行

确认 `MySQL80` 和 `mosquitto` 两个服务正在运行，然后双击：

```text
run-web.bat
```

脚本会构建并启动项目，随后打开：

```text
http://localhost:8080
```

若服务器已经启动，可直接在浏览器访问该地址。按 `Ctrl+C` 停止服务器。

## IntelliJ IDEA 运行

1. 用 IDEA 打开项目根目录（含 `pom.xml`）。
2. Project SDK 选择 IDEA 自带的 JDK 21。
3. 等待 Maven 加载完成。
4. 运行 `com.wan.ems.AcademicManagementApplication`。
5. 浏览器打开 `http://localhost:8080`。

## 系统登录账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | admin | admin123 |
| 教务人员 | academic | academic123 |
| 教师 | teacher | teacher123 |
| 只读用户 | viewer | viewer123 |

这些是教务系统业务账号，不是 MySQL 账号。

## MySQL 配置

配置位于 `src/main/resources/application.properties`：

```properties
spring.datasource.username=academic_app
spring.datasource.password=Academic@2026!
```

首次在其他电脑部署时，先执行 `database/schema.sql`，再创建并授权应用用户：

```sql
CREATE USER 'academic_app'@'localhost' IDENTIFIED BY 'Academic@2026!';
GRANT ALL PRIVILEGES ON academic_management.* TO 'academic_app'@'localhost';
```

## TCP 网络编程演示

保持 Web 服务运行，双击 `run-tcp-client.bat`，然后逐行输入：

```text
PING
STATS
STUDENT 20250001
HELP
QUIT
```

服务端位于 `TcpCommandServer.java`，客户端位于 `TcpClientDemo.java`。协议采用 UTF-8 文本，一行一条命令；服务端通过线程池支持多个客户端。

## MQTT 编程演示

保持 Mosquitto 服务运行，登录系统并进入“MQTT 中心”：

- 发布主题：`academic/command/demo`
- 订阅通配主题：`academic/command/#`
- 业务事件主题：`academic/events`

新增、修改或删除业务数据后，后端会自动向 `academic/events` 发布 JSON，例如：

```json
{
  "time": "2026-07-02T14:30:00",
  "action": "UPDATED",
  "entity": "enrollments",
  "id": 1,
  "operator": "admin"
}
```

## 主要 REST API

| 方法 | 地址 | 作用 |
|---|---|---|
| POST | `/api/auth/login` | 登录 |
| GET | `/api/auth/me` | 当前用户 |
| GET | `/api/dashboard` | 统计数据 |
| GET | `/api/entities` | 业务实体定义 |
| GET | `/api/entities/{entity}` | 查询记录 |
| POST | `/api/entities/{entity}` | 新增记录 |
| PUT | `/api/entities/{entity}/{id}` | 修改记录 |
| DELETE | `/api/entities/{entity}/{id}` | 删除记录 |
| GET | `/api/mqtt/status` | MQTT 状态及消息 |
| POST | `/api/mqtt/publish` | 发布 MQTT 消息 |

## 构建和测试

```bash
mvn test
mvn package
java -jar target/教务管理系统-Web.jar
```

详细架构和答辩说明见 `docs/综合技术说明.md`。
