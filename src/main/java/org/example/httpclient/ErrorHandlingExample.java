package org.example.httpclient;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import java.io.IOException;

/**
 * Apache HttpClient 错误处理示例
 */
public class ErrorHandlingExample {
    
    public static void main(String[] args) {
        // 示例1: 处理HTTP错误状态码
        System.out.println("=== 示例1: 处理HTTP错误状态码 ===");
        handleHttpError();
        
        // 示例2: 处理网络异常
        System.out.println("\n=== 示例2: 处理网络异常 ===");
        handleNetworkError();
    }
    
    /**
     * 处理HTTP错误状态码
     */
    private static void handleHttpError() {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // 测试404错误
            HttpGet httpGet = new HttpGet("https://api.github.com/users/nonexistentuser123456789");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                int statusCode = response.getCode();
                
                if (statusCode >= 200 && statusCode < 300) {
                    // 成功
                    try {
                        String responseBody = EntityUtils.toString(response.getEntity());
                        System.out.println("请求成功: " + responseBody);
                    } catch (org.apache.hc.core5.http.ParseException e) {
                        System.err.println("解析响应失败: " + e.getMessage());
                    }
                } else {
                    // 处理错误状态码
                    try {
                        String errorBody = EntityUtils.toString(response.getEntity());
                    
                    switch (statusCode) {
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
                            System.err.println("请求失败，状态码: " + statusCode);
                    }
                    } catch (org.apache.hc.core5.http.ParseException e) {
                        System.err.println("解析错误响应失败: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("网络错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 处理网络异常
     */
    private static void handleNetworkError() {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // 使用无效的URL测试网络错误
            HttpGet httpGet = new HttpGet("https://invalid-domain-12345.com/api");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                System.out.println("状态码: " + response.getCode());
            }
        } catch (java.net.UnknownHostException e) {
            System.err.println("无法解析主机名: " + e.getMessage());
        } catch (java.net.ConnectException e) {
            System.err.println("连接被拒绝: " + e.getMessage());
        } catch (java.net.SocketTimeoutException e) {
            System.err.println("连接超时: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("网络错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

