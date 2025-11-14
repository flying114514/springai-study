package com.future.springai.mcpserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Collections;

@SpringBootApplication
public class McpServerStartApplication {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(McpServerStartApplication.class);
        // 设置优雅停机
        application.setDefaultProperties(Collections.singletonMap("server.shutdown", "graceful"));
        application.run(args);
    }
}