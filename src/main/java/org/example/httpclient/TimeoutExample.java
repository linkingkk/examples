package org.example.httpclient;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Apache HttpClient 超时设置示例
 */
public class TimeoutExample {
    
    public static void main(String[] args) throws IOException, java.net.URISyntaxException {
        // 配置请求超时
        RequestConfig requestConfig = RequestConfig.custom()
            .setConnectTimeout(10, TimeUnit.SECONDS)      // 连接超时
            .setResponseTimeout(30, TimeUnit.SECONDS)     // 响应超时
            .setConnectionRequestTimeout(10, TimeUnit.SECONDS)  // 从连接池获取连接超时
            .build();
        
        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .build()) {
            
            System.out.println("=== 超时设置示例 ===\n");
            System.out.println("连接超时: 10秒");
            System.out.println("响应超时: 30秒");
            System.out.println("连接请求超时: 10秒\n");
            
            HttpGet httpGet = new HttpGet("https://api.github.com/users/octocat");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                int statusCode = response.getCode();
                System.out.println("请求成功，状态码: " + statusCode);
                
                if (statusCode == 200) {
                    try {
                        String responseBody = EntityUtils.toString(response.getEntity());
                        System.out.println("响应长度: " + responseBody.length() + " 字符");
                    } catch (org.apache.hc.core5.http.ParseException e) {
                        System.err.println("解析响应失败: " + e.getMessage());
                    }
                }
            } catch (java.net.SocketTimeoutException e) {
                System.err.println("请求超时: " + e.getMessage());
            }
        }
    }
}

