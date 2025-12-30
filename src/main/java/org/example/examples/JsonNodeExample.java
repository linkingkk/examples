package org.example.examples;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * JsonNode 使用示例
 */
public class JsonNodeExample {
    
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // 示例1: 读取JsonNode
        System.out.println("=== 示例1: 读取JsonNode ===");
        String json = "{\"name\":\"测试用户\",\"age\":25,\"address\":{\"city\":\"上海\",\"street\":\"南京路\"}}";
        JsonNode rootNode = mapper.readTree(json);
        
        String name = rootNode.get("name").asText();
        int age = rootNode.get("age").asInt();
        JsonNode addressNode = rootNode.get("address");
        String city = addressNode.get("city").asText();
        
        System.out.println("姓名: " + name);
        System.out.println("年龄: " + age);
        System.out.println("城市: " + city);
        
        // 示例2: 处理JSON数组
        System.out.println("\n=== 示例2: 处理JSON数组 ===");
        String jsonArray = "[{\"name\":\"用户1\",\"age\":20},{\"name\":\"用户2\",\"age\":25}]";
        JsonNode arrayNode = mapper.readTree(jsonArray);
        
        if (arrayNode.isArray()) {
            for (JsonNode node : arrayNode) {
                String userName = node.get("name").asText();
                int userAge = node.get("age").asInt();
                System.out.println("姓名: " + userName + ", 年龄: " + userAge);
            }
        }
        
        // 示例3: 安全获取值
        System.out.println("\n=== 示例3: 安全获取值 ===");
        JsonNode emailNode = rootNode.get("email");
        if (emailNode != null && !emailNode.isNull()) {
            System.out.println("邮箱: " + emailNode.asText());
        } else {
            System.out.println("email字段不存在");
        }
        
        // 使用has()方法检查字段是否存在
        if (rootNode.has("name")) {
            System.out.println("name字段存在: " + rootNode.get("name").asText());
        }
        
        // 使用path()方法（字段不存在时返回默认值）
        String defaultCity = rootNode.path("address").path("city").asText("默认城市");
        System.out.println("城市（带默认值）: " + defaultCity);
    }
}




