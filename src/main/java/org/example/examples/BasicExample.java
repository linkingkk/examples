package org.example.examples;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ObjectMapper 基本使用示例
 */
public class BasicExample {
    
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // 示例1: 对象转JSON字符串
        System.out.println("=== 示例1: 对象转JSON ===");
        User user = new User("张三", 25, "zhangsan@example.com");
        String json = mapper.writeValueAsString(user);
        System.out.println(json);
        
        // 示例2: JSON字符串转对象
        System.out.println("\n=== 示例2: JSON转对象 ===");
        String jsonString = "{\"name\":\"李四\",\"age\":30,\"email\":\"lisi@example.com\"}";
        User user2 = mapper.readValue(jsonString, User.class);
        System.out.println("姓名: " + user2.getName());
        System.out.println("年龄: " + user2.getAge());
        
        // 示例3: List转JSON
        System.out.println("\n=== 示例3: List转JSON ===");
        List<User> users = Arrays.asList(
            new User("用户1", 20, "user1@example.com"),
            new User("用户2", 25, "user2@example.com")
        );
        String listJson = mapper.writeValueAsString(users);
        System.out.println(listJson);
        
        // 示例4: Map转JSON
        System.out.println("\n=== 示例4: Map转JSON ===");
        Map<String, Object> map = new HashMap<>();
        map.put("name", "王五");
        map.put("age", 28);
        map.put("city", "北京");
        String mapJson = mapper.writeValueAsString(map);
        System.out.println(mapJson);
    }
    
    // 示例实体类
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




