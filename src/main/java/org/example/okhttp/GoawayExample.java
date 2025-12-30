package org.example.okhttp;

import okhttp3.*;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * OkHttp HTTP/2 GOAWAY 处理示例
 * 
 * GOAWAY 是 HTTP/2 协议中的一个控制帧，用于服务器优雅地关闭连接。
 * OkHttp 会自动处理 GOAWAY 帧，但我们可以通过多种方式来检测和处理这种情况。
 */
public class GoawayExample {
    
    public static void main(String[] args) throws IOException {
        // 示例1: 基本GOAWAY检测
        System.out.println("=== 示例1: 基本GOAWAY检测 ===");
        basicGoawayDetection();
        
        // 示例2: 使用连接监控
        System.out.println("\n=== 示例2: 使用连接监控 ===");
        connectionMonitoring();
        
        // 示例3: GOAWAY后的重试
        System.out.println("\n=== 示例3: GOAWAY后的重试 ===");
        goawayRetry();
        
        // 示例4: 连接池处理GOAWAY
        System.out.println("\n=== 示例4: 连接池处理GOAWAY ===");
        connectionPoolGoaway();
    }
    
    /**
     * 基本GOAWAY检测
     * GOAWAY可能导致连接重置或流错误
     */
    private static void basicGoawayDetection() {
        OkHttpClient client = new OkHttpClient.Builder()
            .retryOnConnectionFailure(true)  // 启用连接失败重试
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println("请求成功，状态码: " + response.code());
            System.out.println("使用的协议: " + response.protocol());
        } catch (IOException e) {
            // GOAWAY 可能导致连接重置或流错误
            if (e.getMessage() != null && 
                (e.getMessage().contains("stream") || 
                 e.getMessage().contains("connection"))) {
                System.out.println("可能收到GOAWAY帧，连接已关闭");
                System.out.println("错误信息: " + e.getMessage());
            } else {
                System.out.println("其他错误: " + e.getMessage());
            }
        }
    }
    
    /**
     * 使用连接监控拦截器
     */
    private static void connectionMonitoring() throws IOException {
        // 创建连接监控拦截器
        Interceptor connectionMonitor = chain -> {
            Request request = chain.request();
            
            try {
                Response response = chain.proceed(request);
                
                // 检查协议版本
                Protocol protocol = response.protocol();
                System.out.println("使用的协议: " + protocol);
                
                // HTTP/2 连接信息
                if (protocol == Protocol.HTTP_2) {
                    System.out.println("使用HTTP/2协议，连接可能收到GOAWAY帧");
                }
                
                return response;
            } catch (IOException e) {
                // 连接错误可能是GOAWAY导致的
                if (e.getMessage() != null && 
                    e.getMessage().contains("stream")) {
                    System.out.println("可能的GOAWAY事件: " + e.getMessage());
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
    
    /**
     * GOAWAY后的重试处理
     */
    private static void goawayRetry() {
        OkHttpClient client = new OkHttpClient.Builder()
            .retryOnConnectionFailure(true)  // 启用自动重试
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        // 手动重试逻辑
        int maxRetries = 3;
        int retryCount = 0;
        
        while (retryCount < maxRetries) {
            try {
                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful()) {
                        System.out.println("请求成功，状态码: " + response.code());
                        break;
                    }
                }
            } catch (IOException e) {
                retryCount++;
                System.out.println("请求失败，重试 " + retryCount + "/" + maxRetries);
                System.out.println("错误: " + e.getMessage());
                
                if (retryCount >= maxRetries) {
                    System.err.println("达到最大重试次数");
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
    
    /**
     * 连接池处理GOAWAY
     * OkHttp的连接池会自动处理GOAWAY帧，移除失效连接
     */
    private static void connectionPoolGoaway() throws IOException {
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
        System.out.println("发送多个请求测试连接池...");
        for (int i = 0; i < 5; i++) {
            Request request = new Request.Builder()
                .url("https://api.github.com/users/octocat")
                .build();
            
            try (Response response = client.newCall(request).execute()) {
                System.out.println("请求 " + (i + 1) + " 成功: " + response.code() + 
                    ", 协议: " + response.protocol());
            } catch (IOException e) {
                System.err.println("请求 " + (i + 1) + " 失败: " + e.getMessage());
            }
        }
        
        // 查看连接池状态
        System.out.println("连接池空闲连接数: " + connectionPool.idleConnectionCount());
    }
}


