package org.example.examples;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.nio.file.Path;

/**
 * 文件读写示例
 */
public class FileExample {
    
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // 启用格式化输出
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        // 示例1: 写入JSON到文件
        System.out.println("=== 示例1: 写入JSON到文件 ===");
        User user = new User("文件用户", 28, "file@example.com");
        File outputFile = new File("output.json");
        mapper.writeValue(outputFile, user);
        System.out.println("JSON已写入到: " + outputFile.getAbsolutePath());
        
        // 示例2: 从文件读取JSON
        System.out.println("\n=== 示例2: 从文件读取JSON ===");
        if (outputFile.exists()) {
            User readUser = mapper.readValue(outputFile, User.class);
            System.out.println("从文件读取的用户:");
            System.out.println("  姓名: " + readUser.getName());
            System.out.println("  年龄: " + readUser.getAge());
            System.out.println("  邮箱: " + readUser.getEmail());
        }
        
        // 示例3: 使用Path对象
        System.out.println("\n=== 示例3: 使用Path对象 ===");
        Path jsonPath = Path.of("output2.json");
        mapper.writeValue(jsonPath.toFile(), user);
        System.out.println("使用Path写入完成");
        
        // 示例4: 格式化输出到字符串
        System.out.println("\n=== 示例4: 格式化输出 ===");
        String prettyJson = mapper.writeValueAsString(user);
        System.out.println(prettyJson);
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




