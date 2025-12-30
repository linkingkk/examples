package org.example.httpclient;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Apache HttpClient POST请求示例
 */
public class PostExample {
    
    public static void main(String[] args) throws IOException, java.net.URISyntaxException {
        // 示例1: POST JSON数据
        System.out.println("=== 示例1: POST JSON数据 ===");
        postJson();
        
        // 示例2: POST表单数据
        System.out.println("\n=== 示例2: POST表单数据 ===");
        postForm();
        
        // 示例3: POST Multipart数据
        System.out.println("\n=== 示例3: POST Multipart数据（模拟） ===");
        postMultipart();
    }
    
    /**
     * POST JSON数据
     */
    private static void postJson() throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost("https://httpbin.org/post");
            
            // 准备JSON数据
            String json = "{\"name\":\"测试用户\",\"age\":25,\"email\":\"test@example.com\"}";
            
            // 设置请求体
            StringEntity entity = new StringEntity(json, ContentType.APPLICATION_JSON);
            httpPost.setEntity(entity);
            
            // 设置请求头
            httpPost.setHeader("Content-Type", "application/json");
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getCode();
                System.out.println("POST成功，状态码: " + statusCode);
                
                if (statusCode == 200) {
                    try {
                        String responseBody = EntityUtils.toString(response.getEntity());
                        System.out.println("响应内容（前200字符）: " + 
                            responseBody.substring(0, Math.min(200, responseBody.length())));
                    } catch (org.apache.hc.core5.http.ParseException e) {
                        System.err.println("解析响应失败: " + e.getMessage());
                    }
                }
            }
        }
    }
    
    /**
     * POST表单数据
     */
    private static void postForm() throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost("https://httpbin.org/post");
            
            // 准备表单数据
            List<NameValuePair> params = new ArrayList<>();
            params.add(new BasicNameValuePair("username", "testuser"));
            params.add(new BasicNameValuePair("password", "test123"));
            params.add(new BasicNameValuePair("email", "test@example.com"));
            
            // 设置请求体（使用StringEntity模拟表单）
            StringBuilder formData = new StringBuilder();
            for (int i = 0; i < params.size(); i++) {
                if (i > 0) formData.append("&");
                formData.append(params.get(i).getName())
                        .append("=")
                        .append(java.net.URLEncoder.encode(params.get(i).getValue(), StandardCharsets.UTF_8));
            }
            httpPost.setEntity(new StringEntity(formData.toString(), ContentType.APPLICATION_FORM_URLENCODED));
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getCode();
                System.out.println("表单提交成功，状态码: " + statusCode);
            }
        }
    }
    
    /**
     * POST Multipart数据（文件上传模拟）
     */
    private static void postMultipart() throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost("https://httpbin.org/post");
            
            // 创建Multipart请求体（使用StringEntity模拟）
            String multipartData = "--boundary\r\n" +
                "Content-Disposition: form-data; name=\"username\"\r\n\r\n" +
                "testuser\r\n" +
                "--boundary\r\n" +
                "Content-Disposition: form-data; name=\"description\"\r\n\r\n" +
                "这是一个测试文件\r\n" +
                "--boundary\r\n" +
                "Content-Disposition: form-data; name=\"file\"\r\n\r\n" +
                "这是文件内容\r\n" +
                "--boundary--";
            
            httpPost.setEntity(new StringEntity(multipartData, 
                ContentType.create("multipart/form-data; boundary=boundary")));
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getCode();
                System.out.println("Multipart上传成功，状态码: " + statusCode);
            }
        }
    }
}

