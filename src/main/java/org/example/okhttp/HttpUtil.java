package org.example.okhttp;

import okhttp3.*;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * OkHttp 工具类
 * 提供常用的HTTP请求方法
 */
public class HttpUtil {
    
    // 单例OkHttpClient实例（线程安全）
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build();
    
    private HttpUtil() {}  // 私有构造函数
    
    /**
     * GET请求
     */
    public static String get(String url) throws IOException {
        return get(url, null);
    }
    
    /**
     * GET请求（带请求头）
     */
    public static String get(String url, Map<String, String> headers) throws IOException {
        Request.Builder builder = new Request.Builder().url(url);
        
        if (headers != null) {
            headers.forEach(builder::addHeader);
        }
        
        Request request = builder.build();
        
        try (Response response = CLIENT.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                return response.body().string();
            } else {
                throw new IOException("请求失败: " + response.code());
            }
        }
    }
    
    /**
     * POST请求（JSON）
     */
    public static String postJson(String url, String json) throws IOException {
        return postJson(url, json, null);
    }
    
    /**
     * POST请求（JSON，带请求头）
     */
    public static String postJson(String url, String json, Map<String, String> headers) 
            throws IOException {
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(json, JSON);
        
        Request.Builder builder = new Request.Builder()
            .url(url)
            .post(body);
        
        if (headers != null) {
            headers.forEach(builder::addHeader);
        }
        
        Request request = builder.build();
        
        try (Response response = CLIENT.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                return response.body().string();
            } else {
                throw new IOException("请求失败: " + response.code());
            }
        }
    }
    
    /**
     * POST请求（表单）
     */
    public static String postForm(String url, Map<String, String> formData) throws IOException {
        FormBody.Builder formBuilder = new FormBody.Builder();
        
        if (formData != null) {
            formData.forEach(formBuilder::add);
        }
        
        RequestBody body = formBuilder.build();
        
        Request request = new Request.Builder()
            .url(url)
            .post(body)
            .build();
        
        try (Response response = CLIENT.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                return response.body().string();
            } else {
                throw new IOException("请求失败: " + response.code());
            }
        }
    }
    
    /**
     * 验证URL是否可访问
     */
    public static boolean isUrlAccessible(String url) {
        try {
            Request request = new Request.Builder()
                .url(url)
                .head()  // 使用HEAD请求，只获取响应头，不下载内容
                .build();
            
            try (Response response = CLIENT.newCall(request).execute()) {
                return response.isSuccessful();
            }
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * 获取ObjectMapper实例
     */
    public static OkHttpClient getClient() {
        return CLIENT;
    }
}


