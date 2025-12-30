# Apache HttpClient 使用教程

## 目录
1. [简介](#简介)
2. [依赖配置](#依赖配置)
3. [基本使用](#基本使用)
4. [GET请求](#get请求)
5. [POST请求](#post请求)
6. [请求头设置](#请求头设置)
7. [请求参数](#请求参数)
8. [文件上传](#文件上传)
9. [文件下载](#文件下载)
10. [异步请求](#异步请求)
11. [连接管理](#连接管理)
12. [超时设置](#超时设置)
13. [认证](#认证)
14. [代理设置](#代理设置)
15. [错误处理](#错误处理)
16. [最佳实践](#最佳实践)

---

## 简介

Apache HttpClient 是 Apache 软件基金会提供的功能强大的 HTTP 客户端库，用于 Java 应用程序。它提供了完整的 HTTP 协议支持，包括 HTTP/1.1 和 HTTP/2。

### 主要特性
- **完整的 HTTP 协议支持**：支持 HTTP/1.1 和 HTTP/2
- **连接池管理**：高效的连接复用机制
- **认证支持**：支持多种认证方式（Basic、Digest、NTLM等）
- **代理支持**：支持 HTTP 和 SOCKS 代理
- **Cookie 管理**：自动管理 Cookie
- **重定向处理**：自动处理 HTTP 重定向
- **流式处理**：支持流式读取响应
- **异步支持**：支持异步请求处理

---

## 依赖配置

### Maven 依赖

```xml
<!-- HttpClient 5.x (推荐) -->
<dependency>
    <groupId>org.apache.httpcomponents.client5</groupId>
    <artifactId>httpclient5</artifactId>
    <version>5.3.1</version>
</dependency>

<!-- Fluent API (可选，提供更简洁的API) -->
<dependency>
    <groupId>org.apache.httpcomponents.client5</groupId>
    <artifactId>httpclient5-fluent</artifactId>
    <version>5.3.1</version>
</dependency>
```

### Gradle 依赖

```gradle
implementation 'org.apache.httpcomponents.client5:httpclient5:5.3.1'
implementation 'org.apache.httpcomponents.client5:httpclient5-fluent:5.3.1'
```

---

## 基本使用

### 创建 CloseableHttpClient 实例

```java
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;

// 方式1：使用默认配置（推荐用于简单场景）
CloseableHttpClient httpClient = HttpClients.createDefault();

// 方式2：使用自定义配置
CloseableHttpClient httpClient = HttpClients.custom()
    .setConnectionManager(connectionManager)
    .setDefaultRequestConfig(requestConfig)
    .build();

// 方式3：使用单例模式（线程安全，推荐）
public class HttpClientSingleton {
    private static final CloseableHttpClient INSTANCE = HttpClients.createDefault();
    
    public static CloseableHttpClient getInstance() {
        return INSTANCE;
    }
    
    private HttpClientSingleton() {}
}
```

### 使用 Fluent API（更简洁）

```java
import org.apache.hc.client5.http.fluent.Request;
import org.apache.hc.client5.http.fluent.Executor;

// Fluent API 使用 Executor
String response = Executor.newInstance()
    .execute(Request.Get("https://api.example.com/data"))
    .returnContent()
    .asString();
```

---

## GET请求

### 1. 基本GET请求

```java
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import java.io.IOException;

public class GetExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            // 创建GET请求
            HttpGet httpGet = new HttpGet("https://api.github.com/users/octocat");
            
            // 执行请求
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                // 获取状态码
                int statusCode = response.getCode();
                System.out.println("状态码: " + statusCode);
                
                // 获取响应体
                if (statusCode == 200) {
                    String responseBody = EntityUtils.toString(response.getEntity());
                    System.out.println("响应内容: " + responseBody);
                }
            }
        } finally {
            httpClient.close();
        }
    }
}
```

### 2. 使用Fluent API的GET请求

```java
import org.apache.hc.client5.http.fluent.Request;
import org.apache.hc.client5.http.fluent.Executor;
import java.io.IOException;

public class FluentGetExample {
    public static void main(String[] args) throws IOException {
        // 使用Fluent API，更简洁
        String response = Executor.newInstance()
            .execute(Request.Get("https://api.github.com/users/octocat"))
            .returnContent()
            .asString();
        
        System.out.println("响应内容: " + response);
    }
}
```

### 3. 带查询参数的GET请求

```java
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.net.URIBuilder;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class GetWithParamsExample {
    public static void main(String[] args) throws Exception {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            // 方式1：使用URIBuilder构建URL
            URI uri = new URIBuilder("https://api.github.com/search/repositories")
                .addParameter("q", "java")
                .addParameter("sort", "stars")
                .addParameter("order", "desc")
                .addParameter("per_page", "5")
                .build();
            
            HttpGet httpGet = new HttpGet(uri);
            System.out.println("请求URL: " + uri.toString());
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                int statusCode = response.getCode();
                System.out.println("状态码: " + statusCode);
                
                if (statusCode == 200) {
                    String responseBody = EntityUtils.toString(response.getEntity());
                    System.out.println("响应长度: " + responseBody.length() + " 字符");
                }
            }
        } finally {
            httpClient.close();
        }
    }
}
```

### 4. 获取响应头信息

```java
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.message.BasicHeader;

public class GetHeadersExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpGet httpGet = new HttpGet("https://api.github.com/users/octocat");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                // 获取所有响应头
                System.out.println("响应头:");
                for (Header header : response.getHeaders()) {
                    System.out.println("  " + header.getName() + ": " + header.getValue());
                }
                
                // 获取特定响应头
                Header contentType = response.getFirstHeader("Content-Type");
                if (contentType != null) {
                    System.out.println("\nContent-Type: " + contentType.getValue());
                }
                
                // 获取状态码
                System.out.println("状态码: " + response.getCode());
            }
        } finally {
            httpClient.close();
        }
    }
}
```

---

## POST请求

### 1. POST JSON数据

```java
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.ContentType;

public class PostJsonExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpPost httpPost = new HttpPost("https://httpbin.org/post");
            
            // 准备JSON数据
            String json = "{\"name\":\"张三\",\"age\":25,\"email\":\"zhangsan@example.com\"}";
            
            // 设置请求体
            StringEntity entity = new StringEntity(json, ContentType.APPLICATION_JSON);
            httpPost.setEntity(entity);
            
            // 设置请求头
            httpPost.setHeader("Content-Type", "application/json");
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getCode();
                System.out.println("状态码: " + statusCode);
                
                if (statusCode == 200) {
                    String responseBody = EntityUtils.toString(response.getEntity());
                    System.out.println("响应内容（前200字符）: " + 
                        responseBody.substring(0, Math.min(200, responseBody.length())));
                }
            }
        } finally {
            httpClient.close();
        }
    }
}
```

### 2. POST表单数据

```java
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.core5.http.io.entity.UrlEncodedFormEntity;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import java.util.ArrayList;
import java.util.List;

public class PostFormExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpPost httpPost = new HttpPost("https://httpbin.org/post");
            
            // 准备表单数据
            List<NameValuePair> params = new ArrayList<>();
            params.add(new BasicNameValuePair("username", "testuser"));
            params.add(new BasicNameValuePair("password", "test123"));
            params.add(new BasicNameValuePair("email", "test@example.com"));
            
            // 设置请求体
            httpPost.setEntity(new UrlEncodedFormEntity(params, StandardCharsets.UTF_8));
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getCode();
                System.out.println("表单提交成功，状态码: " + statusCode);
            }
        } finally {
            httpClient.close();
        }
    }
}
```

### 3. POST Multipart数据（文件上传）

```java
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.FileEntity;
import org.apache.hc.core5.http.io.entity.mime.MultipartEntityBuilder;
import java.io.File;

public class PostMultipartExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpPost httpPost = new HttpPost("https://httpbin.org/post");
            
            // 创建Multipart请求体
            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.addTextBody("username", "testuser");
            builder.addTextBody("description", "这是一个测试文件");
            
            // 添加文件（如果文件存在）
            File file = new File("test.txt");
            if (file.exists()) {
                builder.addBinaryBody("file", file, 
                    ContentType.APPLICATION_OCTET_STREAM, "test.txt");
            } else {
                // 如果文件不存在，使用文本内容模拟
                builder.addTextBody("file", "这是文件内容", ContentType.TEXT_PLAIN);
            }
            
            httpPost.setEntity(builder.build());
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getCode();
                System.out.println("Multipart上传成功，状态码: " + statusCode);
            }
        } finally {
            httpClient.close();
        }
    }
}
```

---

## 请求头设置

### 1. 设置请求头

```java
import org.apache.hc.core5.http.message.BasicHeader;

public class HeadersExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpGet httpGet = new HttpGet("https://api.example.com/data");
            
            // 设置请求头
            httpGet.setHeader("Authorization", "Bearer token123");
            httpGet.setHeader("User-Agent", "MyApp/1.0");
            httpGet.setHeader("Accept", "application/json");
            httpGet.setHeader("X-Custom-Header", "custom-value");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                System.out.println("状态码: " + response.getCode());
            }
        } finally {
            httpClient.close();
        }
    }
}
```

### 2. 使用Header数组

```java
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.message.BasicHeader;

public class HeadersArrayExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpGet httpGet = new HttpGet("https://api.example.com/data");
            
            // 使用Header数组
            Header[] headers = {
                new BasicHeader("Authorization", "Bearer token123"),
                new BasicHeader("Content-Type", "application/json"),
                new BasicHeader("X-Custom-Header", "custom-value")
            };
            httpGet.setHeaders(headers);
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                System.out.println("状态码: " + response.getCode());
            }
        } finally {
            httpClient.close();
        }
    }
}
```

---

## 请求参数

### 1. URL参数

```java
import org.apache.hc.core5.net.URIBuilder;
import java.net.URI;

public class UrlParamsExample {
    public static void main(String[] args) throws Exception {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            URI uri = new URIBuilder("https://api.example.com/search")
                .addParameter("keyword", "java")
                .addParameter("page", "1")
                .addParameter("size", "10")
                .addParameter("sort", "date")
                .build();
            
            HttpGet httpGet = new HttpGet(uri);
            System.out.println("请求URL: " + uri.toString());
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                System.out.println("状态码: " + response.getCode());
            }
        } finally {
            httpClient.close();
        }
    }
}
```

---

## 文件上传

### 1. 上传单个文件

```java
import org.apache.hc.core5.http.io.entity.FileEntity;
import java.io.File;

public class FileUploadExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpPost httpPost = new HttpPost("https://httpbin.org/post");
            
            File file = new File("document.pdf");
            if (file.exists()) {
                // 使用FileEntity上传文件
                FileEntity fileEntity = new FileEntity(file, ContentType.APPLICATION_OCTET_STREAM);
                httpPost.setEntity(fileEntity);
                httpPost.setHeader("Content-Disposition", 
                    "attachment; filename=\"" + file.getName() + "\"");
                
                try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                    int statusCode = response.getCode();
                    System.out.println("文件上传成功，状态码: " + statusCode);
                }
            } else {
                System.out.println("文件不存在: " + file.getAbsolutePath());
            }
        } finally {
            httpClient.close();
        }
    }
}
```

---

## 文件下载

### 1. 下载文件到本地

```java
import org.apache.hc.core5.http.io.entity.FileEntity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class FileDownloadExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpGet httpGet = new HttpGet("https://example.com/file.pdf");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                if (response.getCode() == 200) {
                    // 获取文件流
                    InputStream inputStream = response.getEntity().getContent();
                    
                    // 写入本地文件
                    File outputFile = new File("downloaded_file.pdf");
                    try (FileOutputStream outputStream = new FileOutputStream(outputFile)) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        
                        while ((bytesRead = inputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, bytesRead);
                        }
                    }
                    
                    System.out.println("文件下载完成: " + outputFile.getAbsolutePath());
                }
            }
        } finally {
            httpClient.close();
        }
    }
}
```

---

## 异步请求

### 1. 使用Future异步请求

```java
import org.apache.hc.client5.http.async.methods.SimpleHttpRequest;
import org.apache.hc.client5.http.async.methods.SimpleHttpResponse;
import org.apache.hc.client5.http.async.methods.SimpleRequestBuilder;
import org.apache.hc.client5.http.impl.async.CloseableHttpAsyncClient;
import org.apache.hc.client5.http.impl.async.HttpAsyncClients;
import org.apache.hc.core5.concurrent.FutureCallback;
import java.util.concurrent.Future;

public class AsyncRequestExample {
    public static void main(String[] args) throws Exception {
        CloseableHttpAsyncClient httpClient = HttpAsyncClients.createDefault();
        httpClient.start();
        
        try {
            // 创建异步请求
            SimpleHttpRequest request = SimpleRequestBuilder.get()
                .setUri("https://api.github.com/users/octocat")
                .build();
            
            // 执行异步请求
            Future<SimpleHttpResponse> future = httpClient.execute(
                request,
                new FutureCallback<SimpleHttpResponse>() {
                    @Override
                    public void completed(SimpleHttpResponse response) {
                        System.out.println("异步请求成功");
                        System.out.println("状态码: " + response.getCode());
                        System.out.println("响应长度: " + 
                            response.getBodyText().length() + " 字符");
                    }
                    
                    @Override
                    public void failed(Exception ex) {
                        System.err.println("异步请求失败: " + ex.getMessage());
                    }
                    
                    @Override
                    public void cancelled() {
                        System.out.println("异步请求被取消");
                    }
                }
            );
            
            // 等待完成
            future.get();
            
        } finally {
            httpClient.close();
        }
    }
}
```

---

## 连接管理

### 1. 连接池配置

```java
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import java.util.concurrent.TimeUnit;

public class ConnectionPoolExample {
    public static void main(String[] args) throws IOException {
        // 创建连接池管理器
        PoolingHttpClientConnectionManager connectionManager = 
            new PoolingHttpClientConnectionManager();
        
        // 设置最大连接数
        connectionManager.setMaxTotal(200);
        // 设置每个路由的最大连接数
        connectionManager.setDefaultMaxPerRoute(20);
        
        // 创建HttpClient
        CloseableHttpClient httpClient = HttpClients.custom()
            .setConnectionManager(connectionManager)
            .build();
        
        try {
            HttpGet httpGet = new HttpGet("https://api.github.com/users/octocat");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                System.out.println("状态码: " + response.getCode());
            }
        } finally {
            httpClient.close();
            connectionManager.close();
        }
    }
}
```

---

## 超时设置

### 1. 设置各种超时

```java
import org.apache.hc.client5.http.config.RequestConfig;
import java.util.concurrent.TimeUnit;

public class TimeoutExample {
    public static void main(String[] args) throws IOException {
        // 配置请求超时
        RequestConfig requestConfig = RequestConfig.custom()
            .setConnectTimeout(10, TimeUnit.SECONDS)      // 连接超时
            .setResponseTimeout(30, TimeUnit.SECONDS)     // 响应超时
            .setConnectionRequestTimeout(10, TimeUnit.SECONDS)  // 从连接池获取连接超时
            .build();
        
        CloseableHttpClient httpClient = HttpClients.custom()
            .setDefaultRequestConfig(requestConfig)
            .build();
        
        try {
            HttpGet httpGet = new HttpGet("https://api.example.com/data");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                System.out.println("状态码: " + response.getCode());
            }
        } catch (java.net.SocketTimeoutException e) {
            System.err.println("请求超时: " + e.getMessage());
        } finally {
            httpClient.close();
        }
    }
}
```

---

## 认证

### 1. Basic认证

```java
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.auth.BasicScheme;

public class BasicAuthExample {
    public static void main(String[] args) throws IOException {
        // 创建凭证提供者
        BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(
            new AuthScope("api.example.com", 443),
            new UsernamePasswordCredentials("username", "password".toCharArray())
        );
        
        CloseableHttpClient httpClient = HttpClients.custom()
            .setDefaultCredentialsProvider(credentialsProvider)
            .build();
        
        try {
            HttpGet httpGet = new HttpGet("https://api.example.com/protected");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                System.out.println("状态码: " + response.getCode());
            }
        } finally {
            httpClient.close();
        }
    }
}
```

### 2. Bearer Token认证

```java
public class BearerTokenExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpGet httpGet = new HttpGet("https://api.example.com/protected");
            
            // 设置Bearer Token
            httpGet.setHeader("Authorization", "Bearer your-token-here");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                System.out.println("状态码: " + response.getCode());
            }
        } finally {
            httpClient.close();
        }
    }
}
```

---

## 代理设置

### 1. HTTP代理

```java
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.routing.DefaultProxyRoutePlanner;
import org.apache.hc.core5.http.HttpHost;

public class ProxyExample {
    public static void main(String[] args) throws IOException {
        // 设置代理
        HttpHost proxy = new HttpHost("http", "proxy.example.com", 8080);
        DefaultProxyRoutePlanner routePlanner = new DefaultProxyRoutePlanner(proxy);
        
        CloseableHttpClient httpClient = HttpClients.custom()
            .setRoutePlanner(routePlanner)
            .build();
        
        try {
            HttpGet httpGet = new HttpGet("https://api.example.com/data");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                System.out.println("状态码: " + response.getCode());
            }
        } finally {
            httpClient.close();
        }
    }
}
```

---

## 错误处理

### 1. 处理HTTP错误状态码

```java
public class ErrorHandlingExample {
    public static void main(String[] args) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpGet httpGet = new HttpGet("https://api.example.com/data");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                int statusCode = response.getCode();
                
                if (statusCode >= 200 && statusCode < 300) {
                    // 成功
                    String responseBody = EntityUtils.toString(response.getEntity());
                    System.out.println("请求成功: " + responseBody);
                } else {
                    // 处理错误状态码
                    String errorBody = EntityUtils.toString(response.getEntity());
                    
                    switch (statusCode) {
                        case 400:
                            System.err.println("请求错误: " + errorBody);
                            break;
                        case 401:
                            System.err.println("未授权，请检查认证信息");
                            break;
                        case 403:
                            System.err.println("禁止访问");
                            break;
                        case 404:
                            System.err.println("资源不存在");
                            break;
                        case 500:
                            System.err.println("服务器错误: " + errorBody);
                            break;
                        default:
                            System.err.println("请求失败，状态码: " + statusCode);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("网络错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            httpClient.close();
        }
    }
}
```

### 2. 处理网络异常

```java
public class NetworkErrorHandlingExample {
    public static void main(String[] args) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        
        try {
            HttpGet httpGet = new HttpGet("https://invalid-domain-12345.com/api");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                System.out.println("状态码: " + response.getCode());
            }
        } catch (java.net.UnknownHostException e) {
            System.err.println("无法解析主机名: " + e.getMessage());
        } catch (java.net.ConnectException e) {
            System.err.println("连接被拒绝: " + e.getMessage());
        } catch (java.net.SocketTimeoutException e) {
            System.err.println("连接超时: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("网络错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                httpClient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
```

---

## 最佳实践

### 1. 使用单例HttpClient

```java
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import java.util.concurrent.TimeUnit;

public class HttpClientSingleton {
    private static final CloseableHttpClient INSTANCE;
    private static final PoolingHttpClientConnectionManager CONNECTION_MANAGER;
    
    static {
        // 创建连接池管理器
        CONNECTION_MANAGER = new PoolingHttpClientConnectionManager();
        CONNECTION_MANAGER.setMaxTotal(200);
        CONNECTION_MANAGER.setDefaultMaxPerRoute(20);
        
        // 配置请求超时
        RequestConfig requestConfig = RequestConfig.custom()
            .setConnectTimeout(10, TimeUnit.SECONDS)
            .setResponseTimeout(30, TimeUnit.SECONDS)
            .build();
        
        // 创建HttpClient
        INSTANCE = HttpClients.custom()
            .setConnectionManager(CONNECTION_MANAGER)
            .setDefaultRequestConfig(requestConfig)
            .build();
    }
    
    public static CloseableHttpClient getInstance() {
        return INSTANCE;
    }
    
    private HttpClientSingleton() {}
}
```

### 2. 工具类封装

```java
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.ContentType;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class HttpUtil {
    private static final CloseableHttpClient CLIENT = HttpClients.createDefault();
    
    private HttpUtil() {}
    
    /**
     * GET请求
     */
    public static String get(String url) throws IOException {
        HttpGet httpGet = new HttpGet(url);
        
        try (CloseableHttpResponse response = CLIENT.execute(httpGet)) {
            if (response.getCode() == 200) {
                return EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            } else {
                throw new IOException("请求失败: " + response.getCode());
            }
        }
    }
    
    /**
     * POST请求（JSON）
     */
    public static String postJson(String url, String json) throws IOException {
        HttpPost httpPost = new HttpPost(url);
        httpPost.setEntity(new StringEntity(json, ContentType.APPLICATION_JSON));
        
        try (CloseableHttpResponse response = CLIENT.execute(httpPost)) {
            if (response.getCode() == 200) {
                return EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            } else {
                throw new IOException("请求失败: " + response.getCode());
            }
        }
    }
}
```

### 3. 资源管理

```java
public class ResourceManagementExample {
    public static void main(String[] args) {
        // 使用try-with-resources确保资源被正确关闭
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet("https://api.example.com/data");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                // 处理响应
                System.out.println("状态码: " + response.getCode());
            }
        } catch (IOException e) {
            System.err.println("请求失败: " + e.getMessage());
        }
        // httpClient会自动关闭
    }
}
```

---

## 总结

Apache HttpClient 是一个功能强大的 HTTP 客户端库。主要特点：

1. **功能完整**：支持完整的 HTTP 协议和多种认证方式
2. **连接池**：高效的连接复用机制
3. **灵活配置**：丰富的配置选项
4. **异步支持**：支持异步请求处理
5. **稳定可靠**：Apache 基金会维护，稳定可靠

### 常用方法速查

| 方法 | 说明 |
|------|------|
| `HttpClients.createDefault()` | 创建默认HttpClient |
| `httpClient.execute(httpGet)` | 执行请求 |
| `response.getCode()` | 获取状态码 |
| `EntityUtils.toString(entity)` | 将实体转换为字符串 |
| `RequestConfig.custom()` | 创建请求配置 |
| `PoolingHttpClientConnectionManager` | 连接池管理器 |

---

## 参考资源

- [Apache HttpClient官方文档](https://hc.apache.org/httpcomponents-client-5.2.x/)
- [Apache HttpClient GitHub仓库](https://github.com/apache/httpcomponents-client)
- [Apache HttpClient API文档](https://hc.apache.org/httpcomponents-client-5.2.x/apidocs/)

