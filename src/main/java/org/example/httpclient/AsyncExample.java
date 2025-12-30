package org.example.httpclient;

import org.apache.hc.client5.http.async.methods.SimpleHttpRequest;
import org.apache.hc.client5.http.async.methods.SimpleHttpResponse;
import org.apache.hc.client5.http.async.methods.SimpleRequestBuilder;
import org.apache.hc.client5.http.impl.async.CloseableHttpAsyncClient;
import org.apache.hc.client5.http.impl.async.HttpAsyncClients;
import org.apache.hc.core5.concurrent.FutureCallback;
import java.util.concurrent.Future;

/**
 * Apache HttpClient 异步请求示例
 */
public class AsyncExample {
    
    public static void main(String[] args) throws Exception {
        try (CloseableHttpAsyncClient httpClient = HttpAsyncClients.createDefault()) {
            // 启动异步客户端
            httpClient.start();
            
            System.out.println("=== 异步请求示例 ===\n");
            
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
                        ex.printStackTrace();
                    }
                    
                    @Override
                    public void cancelled() {
                        System.out.println("异步请求被取消");
                    }
                }
            );
            
            // 等待完成
            System.out.println("等待异步请求完成...");
            future.get();
            System.out.println("\n异步请求处理完成");
        }
    }
}

