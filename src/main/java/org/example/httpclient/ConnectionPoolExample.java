package org.example.httpclient;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import java.io.IOException;

/**
 * Apache HttpClient 连接池示例
 */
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
        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .build()) {
            
            System.out.println("=== 连接池示例 ===\n");
            System.out.println("发送多个请求测试连接池...");
            
            // 多个请求，测试连接池
            for (int i = 0; i < 5; i++) {
                HttpGet httpGet = new HttpGet("https://api.github.com/users/octocat");
                
                try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                    int statusCode = response.getCode();
                    System.out.println("请求 " + (i + 1) + " 成功: " + statusCode);
                } catch (IOException e) {
                    System.err.println("请求 " + (i + 1) + " 失败: " + e.getMessage());
                }
            }
            
            // 查看连接池状态
            System.out.println("\n连接池统计:");
            System.out.println("  总连接数: " + connectionManager.getTotalStats().getMax());
            System.out.println("  每个路由最大连接数: " + 
                connectionManager.getDefaultMaxPerRoute());
        } finally {
            connectionManager.close();
        }
    }
}

