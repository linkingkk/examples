package org.example.httpclient;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Apache HttpClient 工具类
 * 提供常用的HTTP请求方法
 */
public class HttpUtil {
    
    // 单例HttpClient实例（线程安全）
    private static final CloseableHttpClient CLIENT = HttpClients.createDefault();
    
    private HttpUtil() {}  // 私有构造函数
    
    /**
     * GET请求
     */
    public static String get(String url) throws IOException, java.net.URISyntaxException {
        HttpGet httpGet = new HttpGet(url);
        
        try (CloseableHttpResponse response = CLIENT.execute(httpGet)) {
            if (response.getCode() == 200) {
                try {
                    return EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                } catch (org.apache.hc.core5.http.ParseException e) {
                    throw new IOException("解析响应失败", e);
                }
            } else {
                throw new IOException("请求失败: " + response.getCode());
            }
        }
    }
    
    /**
     * POST请求（JSON）
     */
    public static String postJson(String url, String json) throws IOException, java.net.URISyntaxException {
        HttpPost httpPost = new HttpPost(url);
        httpPost.setEntity(new StringEntity(json, ContentType.APPLICATION_JSON));
        
        try (CloseableHttpResponse response = CLIENT.execute(httpPost)) {
            if (response.getCode() == 200) {
                try {
                    return EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                } catch (org.apache.hc.core5.http.ParseException e) {
                    throw new IOException("解析响应失败", e);
                }
            } else {
                throw new IOException("请求失败: " + response.getCode());
            }
        }
    }
    
    /**
     * 验证URL是否可访问
     */
    public static boolean isUrlAccessible(String url) {
        try {
            HttpGet httpGet = new HttpGet(url);
            httpGet.setHeader("Connection", "close");  // 使用HEAD请求
            
            try (CloseableHttpResponse response = CLIENT.execute(httpGet)) {
                return response.getCode() >= 200 && response.getCode() < 300;
            }
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * 获取HttpClient实例
     */
    public static CloseableHttpClient getClient() {
        return CLIENT;
    }
}

