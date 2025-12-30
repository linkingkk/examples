package org.example.okhttp;

import okhttp3.*;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;

/**
 * OkHttp 异步请求示例
 */
public class AsyncExample {
    
    public static void main(String[] args) throws InterruptedException {
        OkHttpClient client = new OkHttpClient();
        
        // 示例1: 基本异步请求
        System.out.println("=== 示例1: 基本异步请求 ===");
        basicAsync(client);
        
        // 等待异步请求完成
        Thread.sleep(3000);
        
        // 示例2: 多个异步请求
        System.out.println("\n=== 示例2: 多个异步请求 ===");
        multipleAsync(client);
        
        // 等待所有请求完成
        Thread.sleep(5000);
    }
    
    /**
     * 基本异步请求
     */
    private static void basicAsync(OkHttpClient client) {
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
                try {
                    if (response.isSuccessful()) {
                        String body = response.body().string();
                        System.out.println("异步请求成功");
                        System.out.println("响应长度: " + body.length() + " 字符");
                        System.out.println("状态码: " + response.code());
                    } else {
                        System.out.println("请求失败: " + response.code());
                    }
                } finally {
                    response.close();
                }
            }
        });
    }
    
    /**
     * 多个异步请求
     */
    private static void multipleAsync(OkHttpClient client) throws InterruptedException {
        String[] users = {"octocat", "defunkt", "mojombo"};
        CountDownLatch latch = new CountDownLatch(users.length);
        
        for (String user : users) {
            Request request = new Request.Builder()
                .url("https://api.github.com/users/" + user)
                .build();
            
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    System.err.println("请求 " + user + " 失败: " + e.getMessage());
                    latch.countDown();
                }
                
                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    try {
                        if (response.isSuccessful()) {
                            System.out.println("用户 " + user + " 请求成功，状态码: " + response.code());
                        } else {
                            System.out.println("用户 " + user + " 请求失败: " + response.code());
                        }
                    } finally {
                        response.close();
                        latch.countDown();
                    }
                }
            });
        }
        
        // 等待所有请求完成
        latch.await();
        System.out.println("所有异步请求完成");
    }
}


