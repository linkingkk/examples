# ObjectMapper 使用教程

## 目录
1. [简介](#简介)
2. [依赖配置](#依赖配置)
3. [基本使用](#基本使用)
4. [对象与JSON转换](#对象与json转换)
5. [读取和写入JSON文件](#读取和写入json文件)
6. [使用JsonNode处理JSON](#使用jsonnode处理json)
7. [配置选项](#配置选项)
8. [常见场景示例](#常见场景示例)
9. [最佳实践](#最佳实践)

---

## 简介

`ObjectMapper` 是 Jackson 库的核心类，用于在 Java 对象和 JSON 之间进行序列化和反序列化。它是处理 JSON 数据最常用的工具之一。

### 主要功能
- **序列化（Serialization）**：将 Java 对象转换为 JSON 字符串
- **反序列化（Deserialization）**：将 JSON 字符串转换为 Java 对象
- **树模型（Tree Model）**：使用 `JsonNode` 动态处理 JSON 数据
- **流式API**：支持流式读写 JSON 数据

---

## 依赖配置

### Maven 依赖

```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.20.1</version>
</dependency>
```

### Gradle 依赖

```gradle
implementation 'com.fasterxml.jackson.core:jackson-databind:2.20.1'
```

---

## 基本使用

### 创建 ObjectMapper 实例

```java
// 方式1：直接创建（推荐）
ObjectMapper objectMapper = new ObjectMapper();

// 方式2：使用单例模式（线程安全）
private static final ObjectMapper objectMapper = new ObjectMapper();
```

---

## 对象与JSON转换

### 1. 对象转JSON字符串

```java
import com.fasterxml.jackson.databind.ObjectMapper;

public class ObjectToJsonExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // 创建对象
        User user = new User("张三", 25, "zhangsan@example.com");
        
        // 对象转JSON字符串
        String json = mapper.writeValueAsString(user);
        System.out.println(json);
        // 输出: {"name":"张三","age":25,"email":"zhangsan@example.com"}
    }
}

// 示例实体类
class User {
    private String name;
    private int age;
    private String email;
    
    // 构造函数、getter和setter
    public User(String name, int age, String email) {
        this.name = name;
        this.age = age;
        this.email = email;
    }
    
    // 必须有无参构造函数和getter/setter方法
    public User() {}
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
```

### 2. JSON字符串转对象

```java
public class JsonToObjectExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        String json = "{\"name\":\"李四\",\"age\":30,\"email\":\"lisi@example.com\"}";
        
        // JSON字符串转对象
        User user = mapper.readValue(json, User.class);
        
        System.out.println("姓名: " + user.getName());
        System.out.println("年龄: " + user.getAge());
        System.out.println("邮箱: " + user.getEmail());
    }
}
```

### 3. 处理集合类型

```java
public class CollectionExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // List转JSON
        List<User> users = Arrays.asList(
            new User("用户1", 20, "user1@example.com"),
            new User("用户2", 25, "user2@example.com")
        );
        
        String json = mapper.writeValueAsString(users);
        System.out.println(json);
        
        // JSON转List
        String jsonArray = "[{\"name\":\"用户1\",\"age\":20,\"email\":\"user1@example.com\"}," +
                          "{\"name\":\"用户2\",\"age\":25,\"email\":\"user2@example.com\"}]";
        
        TypeReference<List<User>> typeRef = new TypeReference<List<User>>() {};
        List<User> userList = mapper.readValue(jsonArray, typeRef);
        
        userList.forEach(u -> System.out.println(u.getName()));
    }
}
```

### 4. 处理Map类型

```java
public class MapExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // Map转JSON
        Map<String, Object> map = new HashMap<>();
        map.put("name", "王五");
        map.put("age", 28);
        map.put("city", "北京");
        
        String json = mapper.writeValueAsString(map);
        System.out.println(json);
        
        // JSON转Map
        String jsonString = "{\"name\":\"王五\",\"age\":28,\"city\":\"北京\"}";
        Map<String, Object> resultMap = mapper.readValue(jsonString, Map.class);
        
        System.out.println("姓名: " + resultMap.get("name"));
    }
}
```

---

## 读取和写入JSON文件

### 1. 从文件读取JSON

```java
import java.io.File;
import java.nio.file.Path;

public class FileReadExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // 方式1：使用File对象
        File file = new File("data.json");
        User user = mapper.readValue(file, User.class);
        
        // 方式2：使用Path对象
        Path jsonPath = Path.of("data.json");
        User user2 = mapper.readValue(jsonPath.toFile(), User.class);
        
        // 方式3：使用InputStream
        InputStream inputStream = new FileInputStream("data.json");
        User user3 = mapper.readValue(inputStream, User.class);
        inputStream.close();
    }
}
```

### 2. 写入JSON到文件

```java
public class FileWriteExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        User user = new User("赵六", 32, "zhaoliu@example.com");
        
        // 方式1：写入文件
        mapper.writeValue(new File("output.json"), user);
        
        // 方式2：使用Path
        Path outputPath = Path.of("output.json");
        mapper.writeValue(outputPath.toFile(), user);
        
        // 方式3：使用OutputStream
        FileOutputStream fos = new FileOutputStream("output.json");
        mapper.writeValue(fos, user);
        fos.close();
    }
}
```

### 3. 格式化输出（美化JSON）

```java
public class PrettyPrintExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        User user = new User("格式化用户", 25, "pretty@example.com");
        
        // 启用格式化输出
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        String json = mapper.writeValueAsString(user);
        System.out.println(json);
        /*
        输出:
        {
          "name" : "格式化用户",
          "age" : 25,
          "email" : "pretty@example.com"
        }
        */
    }
}
```

---

## 使用JsonNode处理JSON

`JsonNode` 提供了一种灵活的方式来处理未知结构的JSON数据。

### 1. 读取JsonNode

```java
import com.fasterxml.jackson.databind.JsonNode;

public class JsonNodeExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        String json = "{\"name\":\"测试用户\",\"age\":25,\"address\":{\"city\":\"上海\",\"street\":\"南京路\"}}";
        
        // 读取为JsonNode
        JsonNode rootNode = mapper.readTree(json);
        
        // 获取字段值
        String name = rootNode.get("name").asText();
        int age = rootNode.get("age").asInt();
        
        // 获取嵌套对象
        JsonNode addressNode = rootNode.get("address");
        String city = addressNode.get("city").asText();
        
        System.out.println("姓名: " + name);
        System.out.println("年龄: " + age);
        System.out.println("城市: " + city);
    }
}
```

### 2. 从文件读取JsonNode

```java
public class JsonNodeFileExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // 从文件读取JsonNode
        Path jsonPath = Path.of("data.json");
        JsonNode rootNode = mapper.readTree(jsonPath.toFile());
        
        // 遍历JSON节点
        if (rootNode.isObject()) {
            rootNode.fields().forEachRemaining(entry -> {
                System.out.println("键: " + entry.getKey() + ", 值: " + entry.getValue());
            });
        }
    }
}
```

### 3. 处理JSON数组

```java
public class JsonNodeArrayExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        String json = "[{\"name\":\"用户1\",\"age\":20},{\"name\":\"用户2\",\"age\":25}]";
        
        JsonNode arrayNode = mapper.readTree(json);
        
        if (arrayNode.isArray()) {
            for (JsonNode node : arrayNode) {
                String name = node.get("name").asText();
                int age = node.get("age").asInt();
                System.out.println("姓名: " + name + ", 年龄: " + age);
            }
        }
    }
}
```

### 4. 安全获取JsonNode值

```java
public class SafeJsonNodeExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String json = "{\"name\":\"测试\",\"age\":25}";
        JsonNode rootNode = mapper.readTree(json);
        
        // 安全获取值（字段不存在时返回null）
        JsonNode emailNode = rootNode.get("email");
        if (emailNode != null && !emailNode.isNull()) {
            String email = emailNode.asText();
        } else {
            System.out.println("email字段不存在");
        }
        
        // 使用has()方法检查字段是否存在
        if (rootNode.has("name")) {
            String name = rootNode.get("name").asText();
        }
        
        // 使用path()方法（字段不存在时返回MissingNode，不会抛异常）
        String city = rootNode.path("address").path("city").asText("默认城市");
    }
}
```

---

## 配置选项

### 1. 常用配置

```java
public class ObjectMapperConfigExample {
    public static void main(String[] args) {
        ObjectMapper mapper = new ObjectMapper();
        
        // 忽略未知属性（反序列化时）
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        // 忽略空值（序列化时）
        mapper.setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);
        
        // 格式化输出
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        // 允许单引号
        mapper.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
        
        // 允许注释
        mapper.configure(JsonParser.Feature.ALLOW_COMMENTS, true);
        
        // 日期格式
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        
        // 时区设置
        mapper.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
    }
}
```

### 2. 创建配置好的ObjectMapper

```java
public class ConfiguredObjectMapper {
    private static final ObjectMapper mapper = new ObjectMapper()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .configure(SerializationFeature.INDENT_OUTPUT, true)
        .setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL)
        .setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"))
        .setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
    
    public static ObjectMapper getInstance() {
        return mapper;
    }
}
```

---

## 常见场景示例

### 1. 处理日期时间

```java
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public class DateExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // 方式1：使用注解
        Event event = new Event("会议", LocalDateTime.now());
        String json = mapper.writeValueAsString(event);
        System.out.println(json);
    }
}

class Event {
    private String name;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;
    
    // 构造函数和getter/setter
    public Event(String name, LocalDateTime time) {
        this.name = name;
        this.time = time;
    }
    
    // getter/setter...
}
```

### 2. 忽略字段

```java
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties({"password", "secret"})  // 类级别忽略
class User {
    private String username;
    
    @JsonIgnore  // 字段级别忽略
    private String password;
    
    private String email;
}
```

### 3. 字段重命名

```java
import com.fasterxml.jackson.annotation.JsonProperty;

class User {
    @JsonProperty("user_name")  // JSON中使用user_name
    private String username;
    
    @JsonProperty("user_age")
    private int age;
}
```

### 4. 处理空值

```java
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)  // 忽略null值
class User {
    private String name;
    private String email;  // 如果为null，不会出现在JSON中
}
```

### 5. 自定义序列化/反序列化

```java
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.core.JsonGenerator;

public class CustomSerializerExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        SimpleModule module = new SimpleModule();
        module.addSerializer(User.class, new UserSerializer());
        mapper.registerModule(module);
        
        User user = new User("测试", 25, "test@example.com");
        String json = mapper.writeValueAsString(user);
    }
}

class UserSerializer extends JsonSerializer<User> {
    @Override
    public void serialize(User user, JsonGenerator gen, SerializerProvider serializers) 
            throws IOException {
        gen.writeStartObject();
        gen.writeStringField("fullName", user.getName());
        gen.writeNumberField("years", user.getAge());
        gen.writeEndObject();
    }
}
```

### 6. 处理泛型类型

```java
import com.fasterxml.jackson.core.type.TypeReference;

public class GenericExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        // 处理List
        String json = "[{\"name\":\"用户1\"},{\"name\":\"用户2\"}]";
        List<User> users = mapper.readValue(json, new TypeReference<List<User>>() {});
        
        // 处理Map
        String mapJson = "{\"key1\":{\"name\":\"用户1\"},\"key2\":{\"name\":\"用户2\"}}";
        Map<String, User> userMap = mapper.readValue(mapJson, 
            new TypeReference<Map<String, User>>() {});
    }
}
```

---

## 最佳实践

### 1. 使用单例模式

```java
public class ObjectMapperSingleton {
    private static final ObjectMapper INSTANCE = new ObjectMapper()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);
    
    public static ObjectMapper getInstance() {
        return INSTANCE;
    }
    
    private ObjectMapperSingleton() {}  // 私有构造函数
}
```

### 2. 异常处理

```java
public class SafeJsonExample {
    public static User parseUser(String json) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(json, User.class);
        } catch (JsonProcessingException e) {
            System.err.println("JSON解析失败: " + e.getMessage());
            return null;
        }
    }
    
    public static String toJson(User user) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.writeValueAsString(user);
        } catch (JsonProcessingException e) {
            System.err.println("JSON序列化失败: " + e.getMessage());
            return null;
        }
    }
}
```

### 3. 性能优化

```java
// ObjectMapper是线程安全的，可以重用
public class JsonUtil {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON解析失败", e);
        }
    }
    
    public static String toJson(Object obj) {
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON序列化失败", e);
        }
    }
}
```

### 4. 验证JSON格式

```java
public class JsonValidationExample {
    public static boolean isValidJson(String json) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            mapper.readTree(json);
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }
}
```

---

## 总结

`ObjectMapper` 是处理JSON数据的强大工具，主要特点：

1. **简单易用**：提供直观的API进行对象和JSON之间的转换
2. **功能丰富**：支持多种数据类型、配置选项和自定义序列化
3. **性能优秀**：线程安全，可以安全地重用实例
4. **灵活性强**：支持树模型、流式API等多种处理方式

### 常用方法速查

| 方法 | 说明 |
|------|------|
| `writeValueAsString(Object)` | 对象转JSON字符串 |
| `readValue(String, Class)` | JSON字符串转对象 |
| `readTree(String)` | JSON字符串转JsonNode |
| `writeValue(File, Object)` | 对象写入文件 |
| `readValue(File, Class)` | 从文件读取对象 |
| `convertValue(Object, Class)` | 对象类型转换 |

---

## 参考资源

- [Jackson官方文档](https://github.com/FasterXML/jackson-databind)
- [Jackson注解参考](https://github.com/FasterXML/jackson-annotations)

