package com.future.springai.rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Collections;

@SpringBootApplication
public class RedisVectorStoreApplication {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(RedisVectorStoreApplication.class);
        // 设置优雅停机
        application.setDefaultProperties(Collections.singletonMap("server.shutdown", "graceful"));
        application.run(args);
    }
}