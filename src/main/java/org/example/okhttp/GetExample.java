package org.example.okhttp;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.HttpUrl;
import java.io.IOException;

/**
 * OkHttp GET请求示例
 */
public class GetExample {
    
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        // 示例1: 基本GET请求
        System.out.println("=== 示例1: 基本GET请求 ===");
        basicGet(client);
        
        // 示例2: 带查询参数的GET请求
        System.out.println("\n=== 示例2: 带查询参数的GET请求 ===");
        getWithParams(client);
        
        // 示例3: 获取响应头信息
        System.out.println("\n=== 示例3: 获取响应头信息 ===");
        getHeaders(client);
    }
    
    /**
     * 基本GET请求
     */
    private static void basicGet(OkHttpClient client) throws IOException {
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String body = response.body().string();
                System.out.println("响应内容长度: " + body.length() + " 字符");
                System.out.println("状态码: " + response.code());
            } else {
                System.out.println("请求失败: " + response.code());
            }
        }
    }
    
    /**
     * 带查询参数的GET请求
     */
    private static void getWithParams(OkHttpClient client) throws IOException {
        // 使用HttpUrl.Builder构建URL
        HttpUrl httpUrl = HttpUrl.parse("https://api.github.com/search/repositories")
            .newBuilder()
            .addQueryParameter("q", "java")
            .addQueryParameter("sort", "stars")
            .addQueryParameter("order", "desc")
            .addQueryParameter("per_page", "5")
            .build();
        
        System.out.println("请求URL: " + httpUrl.toString());
        
        Request request = new Request.Builder()
            .url(httpUrl)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                System.out.println("请求成功，状态码: " + response.code());
                System.out.println("响应体大小: " + response.body().contentLength() + " 字节");
            }
        }
    }
    
    /**
     * 获取响应头信息
     */
    private static void getHeaders(OkHttpClient client) throws IOException {
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println("状态码: " + response.code());
            System.out.println("状态消息: " + response.message());
            System.out.println("\n响应头:");
            
            // 获取所有响应头
            response.headers().forEach(header -> {
                System.out.println("  " + header.getFirst() + ": " + header.getSecond());
            });
            
            // 获取特定响应头
            String contentType = response.header("Content-Type");
            System.out.println("\nContent-Type: " + contentType);
        }
    }
}


