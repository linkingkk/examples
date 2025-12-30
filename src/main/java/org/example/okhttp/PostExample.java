package org.example.okhttp;

import okhttp3.*;
import java.io.IOException;

/**
 * OkHttp POST请求示例
 */
public class PostExample {
    
    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();
        
        // 示例1: POST JSON数据
        System.out.println("=== 示例1: POST JSON数据 ===");
        postJson(client);
        
        // 示例2: POST表单数据
        System.out.println("\n=== 示例2: POST表单数据 ===");
        postForm(client);
        
        // 示例3: POST Multipart数据
        System.out.println("\n=== 示例3: POST Multipart数据（模拟） ===");
        postMultipart(client);
    }
    
    /**
     * POST JSON数据
     */
    private static void postJson(OkHttpClient client) throws IOException {
        // 准备JSON数据
        String json = "{\"name\":\"测试用户\",\"age\":25,\"email\":\"test@example.com\"}";
        
        // 创建请求体
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(json, JSON);
        
        // 创建请求
        Request request = new Request.Builder()
            .url("https://httpbin.org/post")
            .post(body)
            .addHeader("Content-Type", "application/json")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                System.out.println("POST成功，状态码: " + response.code());
                String responseBody = response.body().string();
                System.out.println("响应内容（前200字符）: " + 
                    responseBody.substring(0, Math.min(200, responseBody.length())));
            } else {
                System.out.println("POST失败: " + response.code());
            }
        }
    }
    
    /**
     * POST表单数据
     */
    private static void postForm(OkHttpClient client) throws IOException {
        // 创建表单请求体
        RequestBody formBody = new FormBody.Builder()
            .add("username", "testuser")
            .add("password", "test123")
            .add("email", "test@example.com")
            .build();
        
        Request request = new Request.Builder()
            .url("https://httpbin.org/post")
            .post(formBody)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                System.out.println("表单提交成功，状态码: " + response.code());
            }
        }
    }
    
    /**
     * POST Multipart数据（文件上传模拟）
     */
    private static void postMultipart(OkHttpClient client) throws IOException {
        // 创建Multipart请求体（这里使用文本模拟文件）
        RequestBody requestBody = new MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("username", "testuser")
            .addFormDataPart("description", "这是一个测试文件")
            .addFormDataPart("file", "test.txt",
                RequestBody.create("这是文件内容", MediaType.parse("text/plain")))
            .build();
        
        Request request = new Request.Builder()
            .url("https://httpbin.org/post")
            .post(requestBody)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                System.out.println("Multipart上传成功，状态码: " + response.code());
            }
        }
    }
}


