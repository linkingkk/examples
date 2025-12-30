package org.example;

import java.nio.file.Path;

import com.fasterxml.jackson.databind.ObjectMapper;

public class ObjectMapperParserTest {

	static void main() throws Exception {

		Path jsonPath = Path.of("D:\\myWorkspace\\MyJavaProject\\object-mapper-use\\user.json");
		ObjectMapper objectMapper = new ObjectMapper();
		User user = objectMapper.readValue(jsonPath.toFile(), User.class);
		System.out.println(user.getName());
	}
}
