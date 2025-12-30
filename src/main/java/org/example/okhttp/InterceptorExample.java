package org.example.okhttp;

import okhttp3.*;
import okhttp3.logging.HttpLoggingInterceptor;
import java.io.IOException;

/**
 * OkHttp 拦截器示例
 */
public class InterceptorExample {
    
    public static void main(String[] args) throws IOException {
        // 示例1: 日志拦截器
        System.out.println("=== 示例1: 日志拦截器 ===");
        loggingInterceptor();
        
        // 示例2: 自定义拦截器（添加认证头）
        System.out.println("\n=== 示例2: 自定义拦截器（添加认证头） ===");
        authInterceptor();
    }
    
    /**
     * 日志拦截器
     */
    private static void loggingInterceptor() throws IOException {
        // 创建日志拦截器
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BASIC);
        
        // 创建带拦截器的客户端
        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(logging)
            .build();
        
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println("请求完成，状态码: " + response.code());
        }
    }
    
    /**
     * 自定义拦截器（添加认证头）
     */
    private static void authInterceptor() throws IOException {
        // 创建认证拦截器
        Interceptor authInterceptor = chain -> {
            Request original = chain.request();
            
            // 添加认证头
            Request authenticated = original.newBuilder()
                .header("Authorization", "Bearer your-token-here")
                .header("User-Agent", "MyApp/1.0")
                .build();
            
            System.out.println("添加认证头: Authorization: Bearer your-token-here");
            
            return chain.proceed(authenticated);
        };
        
        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build();
        
        Request request = new Request.Builder()
            .url("https://httpbin.org/headers")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String body = response.body().string();
                System.out.println("响应内容（前300字符）: " + 
                    body.substring(0, Math.min(300, body.length())));
            }
        }
    }
}


