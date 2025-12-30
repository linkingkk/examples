package org.example.okhttp;

import okhttp3.*;
import java.io.IOException;

/**
 * 使用 EventListener 监听连接事件，包括GOAWAY相关的事件
 */
public class ConnectionEventListenerExample {
    
    public static void main(String[] args) throws IOException {
        // 创建自定义事件监听器
        EventListener eventListener = new EventListener() {
            @Override
            public void connectionAcquired(Call call, Connection connection) {
                System.out.println("[事件] 连接已获取: " + 
                    connection.route().address().url().host());
                System.out.println("  协议: " + connection.protocol());
            }
            
            @Override
            public void connectionReleased(Call call, Connection connection) {
                System.out.println("[事件] 连接已释放");
            }
            
            
            @Override
            public void callStart(Call call) {
                System.out.println("[事件] 调用开始: " + call.request().url());
            }
            
            @Override
            public void callEnd(Call call) {
                System.out.println("[事件] 调用结束");
            }
            
            @Override
            public void callFailed(Call call, IOException ioe) {
                System.out.println("[事件] 调用失败: " + ioe.getMessage());
                if (ioe.getMessage() != null && 
                    ioe.getMessage().contains("stream")) {
                    System.out.println("  可能是GOAWAY导致的连接关闭");
                }
            }
            
            @Override
            public void requestHeadersStart(Call call) {
                System.out.println("[事件] 开始发送请求头");
            }
            
            @Override
            public void requestBodyStart(Call call) {
                System.out.println("[事件] 开始发送请求体");
            }
            
            @Override
            public void responseHeadersStart(Call call) {
                System.out.println("[事件] 开始接收响应头");
            }
            
            @Override
            public void responseBodyStart(Call call) {
                System.out.println("[事件] 开始接收响应体");
            }
        };
        
        OkHttpClient client = new OkHttpClient.Builder()
            .eventListener(eventListener)
            .retryOnConnectionFailure(true)
            .build();
        
        System.out.println("=== 发送请求并监听连接事件 ===\n");
        
        Request request = new Request.Builder()
            .url("https://api.github.com/users/octocat")
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            System.out.println("\n请求成功！");
            System.out.println("状态码: " + response.code());
            System.out.println("协议: " + response.protocol());
            System.out.println("响应体长度: " + 
                (response.body() != null ? response.body().contentLength() : 0) + " 字节");
        } catch (IOException e) {
            System.err.println("\n请求失败: " + e.getMessage());
        }
    }
}

