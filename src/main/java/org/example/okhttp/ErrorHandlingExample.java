package org.example.okhttp;

import okhttp3.*;
import java.io.IOException;

/**
 * OkHttp 错误处理示例
 */
public class ErrorHandlingExample {
    
    public static void main(String[] args) {
        OkHttpClient client = new OkHttpClient();
        
        // 示例1: 处理HTTP错误状态码
        System.out.println("=== 示例1: 处理HTTP错误状态码 ===");
        handleHttpError(client);
        
        // 示例2: 处理网络异常
        System.out.println("\n=== 示例2: 处理网络异常（异步） ===");
        handleNetworkError(client);
    }
    
    /**
     * 处理HTTP错误状态码
     */
    private static void handleHttpError(OkHttpClient client) {
        // 测试404错误
        Request request = new Request.Builder()
            .url("https://api.github.com/users/nonexistentuser123456789")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                System.out.println("请求成功: " + response.body().string());
            } else {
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
                        System.err.println("资源不存在（404）");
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
        }
    }
    
    /**
     * 处理网络异常（异步）
     */
    private static void handleNetworkError(OkHttpClient client) {
        // 使用无效的URL测试网络错误
        Request request = new Request.Builder()
            .url("https://invalid-domain-12345.com/api")
            .build();
        
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (e instanceof java.net.SocketTimeoutException) {
                    System.err.println("连接超时");
                } else if (e instanceof java.net.UnknownHostException) {
                    System.err.println("无法解析主机名: " + e.getMessage());
                } else if (e instanceof java.net.ConnectException) {
                    System.err.println("连接被拒绝");
                } else {
                    System.err.println("网络错误: " + e.getMessage());
                }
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
        
        // 等待异步请求完成
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}


