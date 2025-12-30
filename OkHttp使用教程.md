# OkHttp 使用教程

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
11. [拦截器](#拦截器)
12. [超时设置](#超时设置)
13. [错误处理](#错误处理)
14. [HTTP/2 GOAWAY处理](#http2-goaway处理)
15. [最佳实践](#最佳实践)

---

## 简介

OkHttp 是一个高效的 HTTP 客户端库，用于 Android 和 Java 应用程序。它支持 HTTP/2、连接池、透明 GZIP 压缩、响应缓存等功能。

### 主要特性
- **HTTP/2 支持**：多路复用连接，减少延迟
- **连接池**：重用连接以减少延迟并节省带宽
- **透明 GZIP**：自动压缩和解压缩响应体
- **响应缓存**：避免重复请求网络
- **自动重试**：网络故障时自动重试
- **拦截器**：强大的请求/响应拦截机制

---

## 依赖配置

### Maven 依赖

```xml
<dependency>
    <groupId>com.squareup.okhttp3</groupId>
    <artifactId>okhttp</artifactId>
    <version>4.12.0</version>
</dependency>
```

### Gradle 依赖

```gradle
implementation 'com.squareup.okhttp3:okhttp:4.12.0'
```

---

## 基本使用

### 创建 OkHttpClient 实例

```java
// 方式1：使用默认配置（推荐用于简单场景）
OkHttpClient client = new OkHttpClient();

// 方式2：使用 Builder 自定义配置（推荐用于生产环境）
OkHttpClient client = new OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(10, TimeUnit.SECONDS)
    .writeTimeout(10, TimeUnit.SECONDS)
    .build();

// 方式3：使用单例模式（线程安全，推荐）
public class HttpClient {
    private static final OkHttpClient INSTANCE = new OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build();
    
    public static OkHttpClient getInstance() {
        return INSTANCE;
    }
}
```

---

## GET请求

### 1. 基本GET请求

```java
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;

public class GetExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        // 创建请求
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        // 执行请求
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String body = response.body().string();
                System.out.println("响应内容: " + body);
            } else {
                System.out.println("请求失败: " + response.code());
            }
        }
    }
}
```

### 2. 带查询参数的GET请求

```java
public class GetWithParamsExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        // 方式1：直接在URL中添加参数
        String url = "https://api.example.com/search?q=java&page=1";
        Request request = new Request.Builder()
            .url(url)
            .build();
        
        // 方式2：使用HttpUrl.Builder构建URL
        HttpUrl httpUrl = HttpUrl.parse("https://api.example.com/search")
            .newBuilder()
            .addQueryParameter("q", "java")
            .addQueryParameter("page", "1")
            .build();
        
        Request request2 = new Request.Builder()
            .url(httpUrl)
            .build();
        
        try (Response response = client.newCall(request2).execute()) {
            if (response.isSuccessful()) {
                System.out.println(response.body().string());
            }
        }
    }
}
```

### 3. 获取响应头信息

```java
public class GetHeadersExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            // 获取所有响应头
            Headers headers = response.headers();
            for (int i = 0; i < headers.size(); i++) {
                System.out.println(headers.name(i) + ": " + headers.value(i));
            }
            
            // 获取特定响应头
            String contentType = response.header("Content-Type");
            System.out.println("Content-Type: " + contentType);
            
            // 获取响应码
            System.out.println("状态码: " + response.code());
            System.out.println("状态消息: " + response.message());
        }
    }
}
```

---

## POST请求

### 1. POST JSON数据

```java
import okhttp3.MediaType;
import okhttp3.RequestBody;

public class PostJsonExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        // 准备JSON数据
        String json = "{\"name\":\"张三\",\"age\":25,\"email\":\"zhangsan@example.com\"}";
        
        // 创建请求体
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(json, JSON);
        
        // 创建请求
        Request request = new Request.Builder()
            .url("https://api.example.com/users")
            .post(body)
            .build();
        
        // 执行请求
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                System.out.println("创建成功: " + response.body().string());
            } else {
                System.out.println("创建失败: " + response.code());
            }
        }
    }
}
```

### 2. POST表单数据

```java
import okhttp3.FormBody;

public class PostFormExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        // 创建表单请求体
        RequestBody formBody = new FormBody.Builder()
            .add("username", "zhangsan")
            .add("password", "123456")
            .add("email", "zhangsan@example.com")
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/login")
            .post(formBody)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                System.out.println("登录成功: " + response.body().string());
            }
        }
    }
}
```

### 3. POST Multipart数据（文件上传）

```java
import okhttp3.MultipartBody;

public class PostMultipartExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        // 创建Multipart请求体
        RequestBody requestBody = new MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("username", "zhangsan")
            .addFormDataPart("file", "avatar.jpg",
                RequestBody.create(new File("avatar.jpg"), 
                    MediaType.parse("image/jpeg")))
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/upload")
            .post(requestBody)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                System.out.println("上传成功: " + response.body().string());
            }
        }
    }
}
```

---

## 请求头设置

### 1. 设置请求头

```java
public class HeadersExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/data")
            .addHeader("Authorization", "Bearer token123")
            .addHeader("User-Agent", "MyApp/1.0")
            .addHeader("Accept", "application/json")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.body().string());
        }
    }
}
```

### 2. 使用Headers.Builder

```java
import okhttp3.Headers;

public class HeadersBuilderExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        Headers headers = new Headers.Builder()
            .add("Authorization", "Bearer token123")
            .add("Content-Type", "application/json")
            .add("X-Custom-Header", "custom-value")
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/data")
            .headers(headers)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.body().string());
        }
    }
}
```

---

## 请求参数

### 1. URL参数

```java
import okhttp3.HttpUrl;

public class UrlParamsExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        HttpUrl url = HttpUrl.parse("https://api.example.com/search")
            .newBuilder()
            .addQueryParameter("keyword", "java")
            .addQueryParameter("page", "1")
            .addQueryParameter("size", "10")
            .addQueryParameter("sort", "date")
            .build();
        
        Request request = new Request.Builder()
            .url(url)
            .build();
        
        System.out.println("请求URL: " + url.toString());
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.body().string());
        }
    }
}
```

### 2. 路径参数

```java
public class PathParamsExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        // 路径参数直接拼接在URL中
        String userId = "12345";
        String url = "https://api.example.com/users/" + userId;
        
        Request request = new Request.Builder()
            .url(url)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.body().string());
        }
    }
}
```

---

## 文件上传

### 1. 上传单个文件

```java
import java.io.File;

public class FileUploadExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        File file = new File("document.pdf");
        RequestBody requestBody = new MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", file.getName(),
                RequestBody.create(file, MediaType.parse("application/pdf")))
            .addFormDataPart("description", "项目文档")
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/upload")
            .post(requestBody)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                System.out.println("文件上传成功");
                System.out.println(response.body().string());
            }
        }
    }
}
```

### 2. 上传多个文件

```java
public class MultiFileUploadExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        MultipartBody.Builder builder = new MultipartBody.Builder()
            .setType(MultipartBody.FORM);
        
        // 添加多个文件
        builder.addFormDataPart("file1", "image1.jpg",
            RequestBody.create(new File("image1.jpg"), 
                MediaType.parse("image/jpeg")));
        builder.addFormDataPart("file2", "image2.jpg",
            RequestBody.create(new File("image2.jpg"), 
                MediaType.parse("image/jpeg")));
        
        RequestBody requestBody = builder.build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/upload/multiple")
            .post(requestBody)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.body().string());
        }
    }
}
```

---

## 文件下载

### 1. 下载文件到本地

```java
import java.io.FileOutputStream;
import java.io.InputStream;

public class FileDownloadExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        Request request = new Request.Builder()
            .url("https://example.com/file.pdf")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                // 获取文件流
                InputStream inputStream = response.body().byteStream();
                
                // 写入本地文件
                FileOutputStream outputStream = new FileOutputStream("downloaded_file.pdf");
                byte[] buffer = new byte[4096];
                int bytesRead;
                
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                
                outputStream.close();
                System.out.println("文件下载完成");
            }
        }
    }
}
```

### 2. 下载文件并显示进度

```java
import okhttp3.ResponseBody;
import okio.Buffer;
import okio.BufferedSink;
import okio.Okio;
import okio.Source;

public class FileDownloadWithProgressExample {
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        Request request = new Request.Builder()
            .url("https://example.com/large-file.zip")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                ResponseBody body = response.body();
                long contentLength = body.contentLength();
                
                // 创建带进度的响应体
                ProgressResponseBody progressBody = new ProgressResponseBody(
                    body, contentLength, (bytesRead, contentLength1, done) -> {
                        double percent = (100.0 * bytesRead) / contentLength1;
                        System.out.printf("下载进度: %.2f%%\n", percent);
                    });
                
                // 写入文件
                try (Source source = Okio.buffer(progressBody.source());
                     BufferedSink sink = Okio.buffer(Okio.sink(new File("downloaded.zip")))) {
                    sink.writeAll(source);
                }
                
                System.out.println("下载完成");
            }
        }
    }
}
```

---

## 异步请求

### 1. 基本异步请求

```java
import okhttp3.Call;
import okhttp3.Callback;

public class AsyncRequestExample {
    public static void main(String[] args) {
        OkHttpClient client = new OkHttpClient();
        
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        // 异步执行请求
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                System.err.println("请求失败: " + e.getMessage());
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String body = response.body().string();
                    System.out.println("响应内容: " + body);
                } else {
                    System.out.println("请求失败: " + response.code());
                }
            }
        });
        
        // 等待异步请求完成（实际应用中不需要）
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
```

### 2. 使用CompletableFuture包装异步请求

```java
import java.util.concurrent.CompletableFuture;

public class CompletableFutureExample {
    public static void main(String[] args) throws Exception {
        OkHttpClient client = new OkHttpClient();
        
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        CompletableFuture<String> future = new CompletableFuture<>();
        
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                future.completeExceptionally(e);
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    if (response.isSuccessful()) {
                        future.complete(response.body().string());
                    } else {
                        future.completeExceptionally(
                            new IOException("请求失败: " + response.code()));
                    }
                } finally {
                    response.close();
                }
            }
        });
        
        // 等待结果
        String result = future.get();
        System.out.println("结果: " + result);
    }
}
```

---

## 拦截器

### 1. 日志拦截器

```java
import okhttp3.Interceptor;
import okhttp3.logging.HttpLoggingInterceptor;

public class LoggingInterceptorExample {
    public static void main(String[] args) throws IOException {
        // 创建日志拦截器
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        // 创建带拦截器的客户端
        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(logging)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.body().string());
        }
    }
}
```

### 2. 自定义拦截器（添加认证头）

```java
public class AuthInterceptorExample {
    public static void main(String[] args) throws IOException {
        // 创建认证拦截器
        Interceptor authInterceptor = chain -> {
            Request original = chain.request();
            Request authenticated = original.newBuilder()
                .header("Authorization", "Bearer your-token-here")
                .build();
            return chain.proceed(authenticated);
        };
        
        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/protected")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.body().string());
        }
    }
}
```

### 3. 重试拦截器

```java
public class RetryInterceptorExample {
    public static void main(String[] args) throws IOException {
        Interceptor retryInterceptor = chain -> {
            Request request = chain.request();
            Response response = null;
            IOException exception = null;
            
            // 重试3次
            for (int i = 0; i < 3; i++) {
                try {
                    response = chain.proceed(request);
                    if (response.isSuccessful()) {
                        return response;
                    }
                } catch (IOException e) {
                    exception = e;
                    if (i == 2) throw e;
                }
                
                // 等待后重试
                try {
                    Thread.sleep(1000 * (i + 1));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            
            return response;
        };
        
        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(retryInterceptor)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/data")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.body().string());
        }
    }
}
```

---

## 超时设置

### 1. 设置各种超时

```java
import java.util.concurrent.TimeUnit;

public class TimeoutExample {
    public static void main(String[] args) {
        OkHttpClient client = new OkHttpClient.Builder()
            // 连接超时：10秒
            .connectTimeout(10, TimeUnit.SECONDS)
            // 读取超时：30秒
            .readTimeout(30, TimeUnit.SECONDS)
            // 写入超时：30秒
            .writeTimeout(30, TimeUnit.SECONDS)
            // 调用超时：60秒（整个请求的超时时间）
            .callTimeout(60, TimeUnit.SECONDS)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/data")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.body().string());
        } catch (IOException e) {
            System.err.println("请求超时或失败: " + e.getMessage());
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
        OkHttpClient client = new OkHttpClient();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/data")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                // 2xx状态码
                System.out.println("请求成功: " + response.body().string());
            } else {
                // 处理错误状态码
                int code = response.code();
                String errorBody = response.body() != null ? 
                    response.body().string() : "无错误信息";
                
                switch (code) {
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
                        System.err.println("请求失败，状态码: " + code);
                }
            }
        } catch (IOException e) {
            System.err.println("网络错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
```

### 2. 处理网络异常

```java
public class NetworkErrorHandlingExample {
    public static void main(String[] args) {
        OkHttpClient client = new OkHttpClient();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/data")
            .build();
        
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (e instanceof java.net.SocketTimeoutException) {
                    System.err.println("连接超时");
                } else if (e instanceof java.net.UnknownHostException) {
                    System.err.println("无法解析主机名");
                } else if (e instanceof java.net.ConnectException) {
                    System.err.println("连接被拒绝");
                } else {
                    System.err.println("网络错误: " + e.getMessage());
                }
                e.printStackTrace();
            }
            
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    if (response.isSuccessful()) {
                        System.out.println("请求成功");
                    } else {
                        System.err.println("HTTP错误: " + response.code());
                    }
                } finally {
                    response.close();
                }
            }
        });
        
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
```

---

## HTTP/2 GOAWAY处理

### 什么是GOAWAY

GOAWAY 是 HTTP/2 协议中的一个控制帧，用于服务器优雅地关闭连接。当服务器发送 GOAWAY 帧时，它表示：

1. **连接即将关闭**：服务器不会再接受新的请求
2. **处理中的请求**：服务器会继续处理已经接受的请求
3. **错误码**：GOAWAY 帧包含一个错误码，说明关闭连接的原因

### OkHttp 自动处理GOAWAY

OkHttp 内置了对 HTTP/2 和 GOAWAY 帧的支持，会自动处理以下情况：

1. **自动重连**：当收到 GOAWAY 帧时，OkHttp 会自动建立新连接
2. **连接池管理**：从连接池中移除已关闭的连接
3. **请求重试**：失败的请求会在新连接上自动重试

### 1. 检测GOAWAY情况

虽然 OkHttp 会自动处理 GOAWAY，但我们可以通过异常和日志来检测这种情况：

```java
import okhttp3.*;
import java.io.IOException;

public class GoawayDetectionExample {
    public static void main(String[] args) {
        OkHttpClient client = new OkHttpClient.Builder()
            .retryOnConnectionFailure(true)  // 启用连接失败重试
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/data")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println("请求成功: " + response.code());
        } catch (IOException e) {
            // GOAWAY 可能导致连接重置或流错误
            if (e.getMessage() != null && 
                (e.getMessage().contains("stream") || 
                 e.getMessage().contains("connection"))) {
                System.out.println("可能收到GOAWAY帧，连接已关闭");
                System.out.println("错误信息: " + e.getMessage());
            }
            e.printStackTrace();
        }
    }
}
```

### 2. 使用拦截器监控连接状态

可以通过自定义拦截器来监控连接状态和GOAWAY事件：

```java
import okhttp3.*;
import java.io.IOException;
import java.util.logging.Logger;

public class ConnectionMonitoringExample {
    private static final Logger logger = Logger.getLogger(
        ConnectionMonitoringExample.class.getName());
    
    public static void main(String[] args) throws IOException {
        // 创建连接监控拦截器
        Interceptor connectionMonitor = chain -> {
            Request request = chain.request();
            
            try {
                Response response = chain.proceed(request);
                
                // 检查协议版本
                Protocol protocol = response.protocol();
                logger.info("使用的协议: " + protocol);
                
                // HTTP/2 连接信息
                if (protocol == Protocol.HTTP_2) {
                    logger.info("使用HTTP/2协议，连接可能收到GOAWAY帧");
                }
                
                return response;
            } catch (IOException e) {
                // 连接错误可能是GOAWAY导致的
                if (e.getMessage() != null && 
                    e.getMessage().contains("stream")) {
                    logger.warning("可能的GOAWAY事件: " + e.getMessage());
                }
                throw e;
            }
        };
        
        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(connectionMonitor)
            .retryOnConnectionFailure(true)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println("协议: " + response.protocol());
            System.out.println("状态码: " + response.code());
        }
    }
}
```

### 3. 处理GOAWAY后的重试

OkHttp 默认会重试连接失败，但我们可以自定义重试逻辑：

```java
import okhttp3.*;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class GoawayRetryExample {
    public static void main(String[] args) {
        OkHttpClient client = new OkHttpClient.Builder()
            .retryOnConnectionFailure(true)  // 启用自动重试
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/data")
            .build();
        
        // 手动重试逻辑
        int maxRetries = 3;
        int retryCount = 0;
        
        while (retryCount < maxRetries) {
            try {
                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful()) {
                        System.out.println("请求成功: " + response.body().string());
                        break;
                    }
                }
            } catch (IOException e) {
                retryCount++;
                System.out.println("请求失败，重试 " + retryCount + "/" + maxRetries);
                
                if (retryCount >= maxRetries) {
                    System.err.println("达到最大重试次数: " + e.getMessage());
                    break;
                }
                
                // 等待后重试
                try {
                    Thread.sleep(1000 * retryCount);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
}
```

### 4. 配置连接池处理GOAWAY

OkHttp 的连接池会自动处理 GOAWAY 帧，移除失效连接：

```java
import okhttp3.*;
import okhttp3.ConnectionPool;
import java.util.concurrent.TimeUnit;

public class ConnectionPoolGoawayExample {
    public static void main(String[] args) throws IOException {
        // 配置连接池
        ConnectionPool connectionPool = new ConnectionPool(
            5,      // 最大空闲连接数
            5,      // 保持连接时间（分钟）
            TimeUnit.MINUTES
        );
        
        OkHttpClient client = new OkHttpClient.Builder()
            .connectionPool(connectionPool)
            .retryOnConnectionFailure(true)
            .build();
        
        // 多个请求，测试连接池和GOAWAY处理
        for (int i = 0; i < 10; i++) {
            Request request = new Request.Builder()
                .url("https://api.github.com/users/octocat")
                .build();
            
            try (Response response = client.newCall(request).execute()) {
                System.out.println("请求 " + (i + 1) + " 成功: " + response.code());
            } catch (IOException e) {
                System.err.println("请求 " + (i + 1) + " 失败: " + e.getMessage());
            }
        }
        
        // 查看连接池状态
        System.out.println("连接池空闲连接数: " + connectionPool.idleConnectionCount());
    }
}
```

### 5. 监听连接事件

使用 EventListener 可以监听连接事件，包括GOAWAY相关的事件：

```java
import okhttp3.*;
import okhttp3.EventListener;
import java.io.IOException;
import java.net.InetSocketAddress;

public class ConnectionEventListenerExample {
    public static void main(String[] args) throws IOException {
        EventListener eventListener = new EventListener() {
            @Override
            public void connectionAcquired(Call call, Connection connection) {
                System.out.println("连接已获取: " + connection.route().address());
            }
            
            @Override
            public void connectionReleased(Call call, Connection connection) {
                System.out.println("连接已释放");
            }
            
            @Override
            public void connectionClosed(Call call, Connection connection) {
                System.out.println("连接已关闭（可能是GOAWAY）");
            }
            
            @Override
            public void callFailed(Call call, IOException ioe) {
                System.out.println("调用失败: " + ioe.getMessage());
                if (ioe.getMessage() != null && 
                    ioe.getMessage().contains("stream")) {
                    System.out.println("可能是GOAWAY导致的连接关闭");
                }
            }
        };
        
        OkHttpClient client = new OkHttpClient.Builder()
            .eventListener(eventListener)
            .retryOnConnectionFailure(true)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println("请求成功: " + response.code());
        }
    }
}
```

### GOAWAY 常见错误码

HTTP/2 GOAWAY 帧可能包含以下错误码：

- **NO_ERROR (0x0)**：正常关闭，没有错误
- **PROTOCOL_ERROR (0x1)**：协议错误
- **INTERNAL_ERROR (0x2)**：内部错误
- **FLOW_CONTROL_ERROR (0x3)**：流控制错误
- **SETTINGS_TIMEOUT (0x4)**：设置超时
- **STREAM_CLOSED (0x5)**：流已关闭
- **FRAME_SIZE_ERROR (0x6)**：帧大小错误
- **REFUSED_STREAM (0x7)**：拒绝流
- **CANCEL (0x8)**：取消
- **COMPRESSION_ERROR (0x9)**：压缩错误
- **CONNECT_ERROR (0xa)**：连接错误
- **ENHANCE_YOUR_CALM (0xb)**：增强你的冷静（速率限制）
- **INADEQUATE_SECURITY (0xc)**：安全性不足
- **HTTP_1_1_REQUIRED (0xd)**：需要HTTP/1.1

### 最佳实践

1. **启用自动重试**：使用 `retryOnConnectionFailure(true)` 让 OkHttp 自动处理GOAWAY
2. **使用连接池**：连接池会自动管理连接，移除失效连接
3. **监控连接状态**：使用 EventListener 监控连接事件
4. **处理异常**：捕获 IOException 并实现重试逻辑
5. **设置合理的超时**：避免长时间等待已关闭的连接

---

## 最佳实践

### 1. 使用单例OkHttpClient

```java
public class HttpClientSingleton {
    private static final OkHttpClient INSTANCE = new OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(new HttpLoggingInterceptor()
            .setLevel(HttpLoggingInterceptor.Level.BASIC))
        .build();
    
    public static OkHttpClient getInstance() {
        return INSTANCE;
    }
    
    private HttpClientSingleton() {}
}
```

### 2. 工具类封装

```java
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class HttpUtil {
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build();
    
    /**
     * GET请求
     */
    public static String get(String url) throws IOException {
        return get(url, null);
    }
    
    /**
     * GET请求（带请求头）
     */
    public static String get(String url, Map<String, String> headers) throws IOException {
        Request.Builder builder = new Request.Builder().url(url);
        
        if (headers != null) {
            headers.forEach(builder::addHeader);
        }
        
        Request request = builder.build();
        
        try (Response response = CLIENT.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                return response.body().string();
            } else {
                throw new IOException("请求失败: " + response.code());
            }
        }
    }
    
    /**
     * POST请求（JSON）
     */
    public static String postJson(String url, String json) throws IOException {
        return postJson(url, json, null);
    }
    
    /**
     * POST请求（JSON，带请求头）
     */
    public static String postJson(String url, String json, Map<String, String> headers) 
            throws IOException {
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(json, JSON);
        
        Request.Builder builder = new Request.Builder()
            .url(url)
            .post(body);
        
        if (headers != null) {
            headers.forEach(builder::addHeader);
        }
        
        Request request = builder.build();
        
        try (Response response = CLIENT.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                return response.body().string();
            } else {
                throw new IOException("请求失败: " + response.code());
            }
        }
    }
}
```

### 3. 响应缓存

```java
import okhttp3.Cache;
import java.io.File;

public class CacheExample {
    public static void main(String[] args) throws IOException {
        // 创建缓存目录
        File cacheDirectory = new File("cache");
        int cacheSize = 10 * 1024 * 1024; // 10MB
        
        Cache cache = new Cache(cacheDirectory, cacheSize);
        
        OkHttpClient client = new OkHttpClient.Builder()
            .cache(cache)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/data")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println("响应来源: " + 
                (response.cacheResponse() != null ? "缓存" : "网络"));
            System.out.println(response.body().string());
        }
    }
}
```

### 4. Cookie管理

```java
import okhttp3.CookieJar;
import okhttp3.Cookie;
import okhttp3.HttpUrl;
import java.util.ArrayList;
import java.util.List;

public class CookieExample {
    public static void main(String[] args) throws IOException {
        CookieJar cookieJar = new CookieJar() {
            private final List<Cookie> cookies = new ArrayList<>();
            
            @Override
            public void saveFromResponse(HttpUrl url, List<Cookie> cookies) {
                this.cookies.addAll(cookies);
            }
            
            @Override
            public List<Cookie> loadForRequest(HttpUrl url) {
                return cookies;
            }
        };
        
        OkHttpClient client = new OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.example.com/login")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.body().string());
        }
    }
}
```

---

## 总结

OkHttp 是一个功能强大且易于使用的 HTTP 客户端库。主要特点：

1. **简单易用**：API 设计直观，易于上手
2. **功能丰富**：支持同步/异步请求、文件上传下载、拦截器等
3. **性能优秀**：支持连接池、HTTP/2、自动压缩等优化
4. **可扩展性强**：通过拦截器可以轻松扩展功能

### 常用方法速查

| 方法 | 说明 |
|------|------|
| `newCall(request).execute()` | 同步执行请求 |
| `newCall(request).enqueue(callback)` | 异步执行请求 |
| `Request.Builder().url()` | 设置请求URL |
| `Request.Builder().post(body)` | 设置POST请求体 |
| `Request.Builder().addHeader()` | 添加请求头 |
| `Response.body().string()` | 获取响应体字符串 |
| `Response.isSuccessful()` | 判断请求是否成功 |

---

## 参考资源

- [OkHttp官方文档](https://square.github.io/okhttp/)
- [OkHttp GitHub仓库](https://github.com/square/okhttp)
- [OkHttp API文档](https://square.github.io/okhttp/4.x/okhttp/)

