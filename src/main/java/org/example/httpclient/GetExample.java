package org.example.httpclient;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.net.URIBuilder;
import java.io.IOException;
import java.net.URI;

/**
 * Apache HttpClient GET请求示例
 */
public class GetExample {
    
    public static void main(String[] args) throws Exception {
        // 示例1: 基本GET请求
        System.out.println("=== 示例1: 基本GET请求 ===");
        basicGet();
        
        // 示例2: 带查询参数的GET请求
        System.out.println("\n=== 示例2: 带查询参数的GET请求 ===");
        getWithParams();
        
        // 示例3: 获取响应头信息
        System.out.println("\n=== 示例3: 获取响应头信息 ===");
        getHeaders();
    }
    
    /**
     * 基本GET请求
     */
    private static void basicGet() throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet("https://api.github.com/users/octocat");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                int statusCode = response.getCode();
                System.out.println("状态码: " + statusCode);
                
                if (statusCode == 200) {
                    try {
                        String responseBody = EntityUtils.toString(response.getEntity());
                        System.out.println("响应内容长度: " + responseBody.length() + " 字符");
                    } catch (org.apache.hc.core5.http.ParseException e) {
                        System.err.println("解析响应失败: " + e.getMessage());
                    }
                }
            }
        }
    }
    
    /**
     * 带查询参数的GET请求
     */
    private static void getWithParams() throws Exception, java.net.URISyntaxException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // 使用URIBuilder构建URL
            URI uri = new URIBuilder("https://api.github.com/search/repositories")
                .addParameter("q", "java")
                .addParameter("sort", "stars")
                .addParameter("order", "desc")
                .addParameter("per_page", "5")
                .build();
            
            HttpGet httpGet = new HttpGet(uri);
            System.out.println("请求URL: " + uri.toString());
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                int statusCode = response.getCode();
                System.out.println("状态码: " + statusCode);
                
                if (statusCode == 200) {
                    try {
                        String responseBody = EntityUtils.toString(response.getEntity());
                        System.out.println("响应长度: " + responseBody.length() + " 字符");
                    } catch (org.apache.hc.core5.http.ParseException e) {
                        System.err.println("解析响应失败: " + e.getMessage());
                    }
                }
            }
        }
    }
    
    /**
     * 获取响应头信息
     */
    private static void getHeaders() throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet("https://api.github.com/users/octocat");
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                // 获取所有响应头
                System.out.println("响应头:");
                for (org.apache.hc.core5.http.Header header : response.getHeaders()) {
                    System.out.println("  " + header.getName() + ": " + header.getValue());
                }
                
                // 获取特定响应头
                org.apache.hc.core5.http.Header contentType = response.getFirstHeader("Content-Type");
                if (contentType != null) {
                    System.out.println("\nContent-Type: " + contentType.getValue());
                }
                
                // 获取状态码
                System.out.println("状态码: " + response.getCode());
            }
        }
    }
}

