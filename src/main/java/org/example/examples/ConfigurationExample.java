package org.example.examples;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * ObjectMapper 配置示例
 */
public class ConfigurationExample {
    
    public static void main(String[] args) throws Exception {
        // 创建并配置ObjectMapper
        ObjectMapper mapper = new ObjectMapper();
        
        // 配置1: 忽略未知属性（反序列化时）
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        // 配置2: 忽略空值（序列化时）
        mapper.setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);
        
        // 配置3: 格式化输出
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        // 配置4: 允许单引号
        mapper.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
        
        System.out.println("=== 配置示例 ===");
        
        // 测试忽略空值
        User user = new User("测试用户", 25, null);
        String json = mapper.writeValueAsString(user);
        System.out.println("忽略null值后的JSON:");
        System.out.println(json);
        
        // 测试忽略未知属性
        String jsonWithExtra = "{\"name\":\"用户\",\"age\":25,\"unknownField\":\"未知值\"}";
        User user2 = mapper.readValue(jsonWithExtra, User.class);
        System.out.println("\n忽略未知属性后读取的用户:");
        System.out.println("  姓名: " + user2.getName());
        System.out.println("  年龄: " + user2.getAge());
    }
    
    static class User {
        private String name;
        private int age;
        private String email;
        
        public User() {}
        
        public User(String name, int age, String email) {
            this.name = name;
            this.age = age;
            this.email = email;
        }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
}

