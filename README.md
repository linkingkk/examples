# Java HTTP 和 JSON 处理教程项目

这是一个演示 Jackson ObjectMapper、OkHttp 和 Apache HttpClient 使用的 Java 项目，包含详细的教程文档和实际示例代码。

## 项目结构

```
object-mapper-use/
├── ObjectMapper使用教程.md    # 完整的ObjectMapper使用教程
├── OkHttp使用教程.md          # 完整的OkHttp使用教程
├── ApacheHttpClient使用教程.md # 完整的Apache HttpClient使用教程
├── README.md                  # 项目说明文件
├── pom.xml                    # Maven配置文件
└── src/
    └── main/
        └── java/
            └── org/
                └── example/
                    ├── Main.java                    # 主类
                    ├── ObjectMapperParserTest.java  # 原始测试类
                    ├── examples/                    # ObjectMapper示例代码目录
                    │   ├── BasicExample.java        # 基本使用示例
                    │   ├── JsonNodeExample.java     # JsonNode使用示例
                    │   ├── FileExample.java         # 文件读写示例
                    │   ├── ConfigurationExample.java # 配置示例
                    │   └── UtilityClass.java        # 工具类示例
                    ├── okhttp/                      # OkHttp示例代码目录
                    │   ├── GetExample.java          # GET请求示例
                    │   ├── PostExample.java         # POST请求示例
                    │   ├── AsyncExample.java        # 异步请求示例
                    │   ├── InterceptorExample.java  # 拦截器示例
                    │   ├── ErrorHandlingExample.java # 错误处理示例
                    │   ├── GoawayExample.java      # GOAWAY处理示例
                    │   ├── ConnectionEventListenerExample.java # 连接事件监听示例
                    │   └── HttpUtil.java            # HTTP工具类
                    └── httpclient/                   # Apache HttpClient示例代码目录
                        ├── GetExample.java          # GET请求示例
                        ├── PostExample.java         # POST请求示例
                        ├── AsyncExample.java        # 异步请求示例
                        ├── ConnectionPoolExample.java # 连接池示例
                        ├── TimeoutExample.java      # 超时设置示例
                        ├── ErrorHandlingExample.java # 错误处理示例
                        └── HttpUtil.java            # HTTP工具类
```

## 快速开始

### 1. 安装依赖

首先需要下载项目依赖：

```bash
mvn clean install
```

### 2. 查看教程

- **ObjectMapper教程**：打开 `ObjectMapper使用教程.md` 文件
- **OkHttp教程**：打开 `OkHttp使用教程.md` 文件
- **Apache HttpClient教程**：打开 `ApacheHttpClient使用教程.md` 文件

### 3. 运行示例

#### ObjectMapper 示例

```bash
# 编译项目
mvn compile

# 运行基本示例
mvn exec:java -Dexec.mainClass="org.example.examples.BasicExample"

# 运行JsonNode示例
mvn exec:java -Dexec.mainClass="org.example.examples.JsonNodeExample"

# 运行文件操作示例
mvn exec:java -Dexec.mainClass="org.example.examples.FileExample"

# 运行配置示例
mvn exec:java -Dexec.mainClass="org.example.examples.ConfigurationExample"
```

#### OkHttp 示例

```bash
# 运行GET请求示例
mvn exec:java -Dexec.mainClass="org.example.okhttp.GetExample"

# 运行POST请求示例
mvn exec:java -Dexec.mainClass="org.example.okhttp.PostExample"

# 运行异步请求示例
mvn exec:java -Dexec.mainClass="org.example.okhttp.AsyncExample"

# 运行拦截器示例
mvn exec:java -Dexec.mainClass="org.example.okhttp.InterceptorExample"

# 运行错误处理示例
mvn exec:java -Dexec.mainClass="org.example.okhttp.ErrorHandlingExample"

# 运行GOAWAY处理示例
mvn exec:java -Dexec.mainClass="org.example.okhttp.GoawayExample"

# 运行连接事件监听示例
mvn exec:java -Dexec.mainClass="org.example.okhttp.ConnectionEventListenerExample"
```

#### Apache HttpClient 示例

```bash
# 运行GET请求示例
mvn exec:java -Dexec.mainClass="org.example.httpclient.GetExample"

# 运行POST请求示例
mvn exec:java -Dexec.mainClass="org.example.httpclient.PostExample"

# 运行异步请求示例
mvn exec:java -Dexec.mainClass="org.example.httpclient.AsyncExample"

# 运行连接池示例
mvn exec:java -Dexec.mainClass="org.example.httpclient.ConnectionPoolExample"

# 运行超时设置示例
mvn exec:java -Dexec.mainClass="org.example.httpclient.TimeoutExample"

# 运行错误处理示例
mvn exec:java -Dexec.mainClass="org.example.httpclient.ErrorHandlingExample"
```

## 教程内容

### ObjectMapper 教程

`ObjectMapper使用教程.md` 包含以下主题：

1. **简介** - ObjectMapper 的基本介绍
2. **依赖配置** - Maven 和 Gradle 依赖配置
3. **基本使用** - 创建 ObjectMapper 实例
4. **对象与JSON转换** - 对象、集合、Map 的转换
5. **读取和写入JSON文件** - 文件操作示例
6. **使用JsonNode处理JSON** - 动态处理 JSON 数据
7. **配置选项** - 常用配置说明
8. **常见场景示例** - 日期时间、字段忽略、重命名等
9. **最佳实践** - 单例模式、异常处理、性能优化

### OkHttp 教程

`OkHttp使用教程.md` 包含以下主题：

1. **简介** - OkHttp 的基本介绍和特性
2. **依赖配置** - Maven 和 Gradle 依赖配置
3. **基本使用** - 创建 OkHttpClient 实例
4. **GET请求** - 基本GET、带参数、获取响应头
5. **POST请求** - JSON、表单、Multipart数据
6. **请求头设置** - 设置和构建请求头
7. **请求参数** - URL参数和路径参数
8. **文件上传** - 单文件和多文件上传
9. **文件下载** - 下载文件到本地
10. **异步请求** - 异步请求和CompletableFuture
11. **拦截器** - 日志拦截器、自定义拦截器、重试拦截器
12. **超时设置** - 各种超时配置
13. **错误处理** - HTTP错误和网络异常处理
14. **HTTP/2 GOAWAY处理** - GOAWAY帧检测、连接监控、重试机制
15. **最佳实践** - 单例模式、工具类封装、缓存、Cookie管理

### Apache HttpClient 教程

`ApacheHttpClient使用教程.md` 包含以下主题：

1. **简介** - Apache HttpClient 的基本介绍和特性
2. **依赖配置** - Maven 和 Gradle 依赖配置
3. **基本使用** - 创建 CloseableHttpClient 实例
4. **GET请求** - 基本GET、带参数、获取响应头
5. **POST请求** - JSON、表单、Multipart数据
6. **请求头设置** - 设置和构建请求头
7. **请求参数** - URL参数和路径参数
8. **文件上传** - 单文件和多文件上传
9. **文件下载** - 下载文件到本地
10. **异步请求** - 使用Future异步请求
11. **连接管理** - 连接池配置和管理
12. **超时设置** - 各种超时配置
13. **认证** - Basic认证和Bearer Token
14. **代理设置** - HTTP代理配置
15. **错误处理** - HTTP错误和网络异常处理
16. **最佳实践** - 单例模式、工具类封装、资源管理

## 示例代码说明

### ObjectMapper 示例

#### BasicExample.java
演示最基本的 ObjectMapper 使用方法：
- 对象转 JSON 字符串
- JSON 字符串转对象
- List 和 Map 的转换

#### JsonNodeExample.java
演示使用 JsonNode 处理 JSON：
- 读取和访问 JSON 节点
- 处理 JSON 数组
- 安全获取值的方法

#### FileExample.java
演示文件操作：
- 写入 JSON 到文件
- 从文件读取 JSON
- 格式化输出

#### ConfigurationExample.java
演示 ObjectMapper 的配置：
- 忽略未知属性
- 忽略空值
- 格式化输出

#### UtilityClass.java
提供一个实用的工具类，包含常用的 JSON 处理方法：
- `toJson()` - 对象转 JSON
- `fromJson()` - JSON 转对象
- `isValidJson()` - 验证 JSON 格式
- `prettyJson()` - 格式化 JSON

### OkHttp 示例

#### GetExample.java
演示 GET 请求的使用：
- 基本 GET 请求
- 带查询参数的 GET 请求
- 获取响应头信息

#### PostExample.java
演示 POST 请求的使用：
- POST JSON 数据
- POST 表单数据
- POST Multipart 数据（文件上传）

#### AsyncExample.java
演示异步请求：
- 基本异步请求
- 多个异步请求并发处理

#### InterceptorExample.java
演示拦截器的使用：
- 日志拦截器
- 自定义拦截器（添加认证头）

#### ErrorHandlingExample.java
演示错误处理：
- HTTP 错误状态码处理
- 网络异常处理

#### GoawayExample.java
演示 HTTP/2 GOAWAY 处理：
- GOAWAY 帧检测
- 连接监控
- GOAWAY 后的重试
- 连接池处理 GOAWAY

#### ConnectionEventListenerExample.java
演示连接事件监听：
- 使用 EventListener 监听连接事件
- 监控连接获取和释放
- 检测可能的 GOAWAY 事件

#### HttpUtil.java
提供一个实用的 HTTP 工具类：
- `get()` - GET 请求
- `postJson()` - POST JSON 数据
- `postForm()` - POST 表单数据
- `isUrlAccessible()` - 验证 URL 可访问性

### Apache HttpClient 示例

#### GetExample.java
演示 GET 请求的使用：
- 基本 GET 请求
- 带查询参数的 GET 请求
- 获取响应头信息

#### PostExample.java
演示 POST 请求的使用：
- POST JSON 数据
- POST 表单数据
- POST Multipart 数据（文件上传）

#### AsyncExample.java
演示异步请求：
- 使用Future异步请求
- 回调处理

#### ConnectionPoolExample.java
演示连接池管理：
- 连接池配置
- 连接复用

#### TimeoutExample.java
演示超时设置：
- 连接超时
- 响应超时
- 连接请求超时

#### ErrorHandlingExample.java
演示错误处理：
- HTTP 错误状态码处理
- 网络异常处理

#### HttpUtil.java
提供一个实用的 HTTP 工具类：
- `get()` - GET 请求
- `postJson()` - POST JSON 数据
- `isUrlAccessible()` - 验证 URL 可访问性

## 依赖

项目使用以下依赖：

### Jackson (JSON处理)
```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.20.1</version>
</dependency>
```

### OkHttp (HTTP客户端)
```xml
<dependency>
    <groupId>com.squareup.okhttp3</groupId>
    <artifactId>okhttp</artifactId>
    <version>4.12.0</version>
</dependency>
<dependency>
    <groupId>com.squareup.okhttp3</groupId>
    <artifactId>logging-interceptor</artifactId>
    <version>4.12.0</version>
</dependency>
```

### Apache HttpClient (HTTP客户端)
```xml
<dependency>
    <groupId>org.apache.httpcomponents.client5</groupId>
    <artifactId>httpclient5</artifactId>
    <version>5.3.1</version>
</dependency>
<dependency>
    <groupId>org.apache.httpcomponents.client5</groupId>
    <artifactId>httpclient5-fluent</artifactId>
    <version>5.3.1</version>
</dependency>
<dependency>
    <groupId>org.apache.httpcomponents.core5</groupId>
    <artifactId>httpcore5</artifactId>
    <version>5.2.4</version>
</dependency>
```

## 系统要求

- Java 25+
- Maven 3.6+

## 许可证

本项目仅用于学习和演示目的。



