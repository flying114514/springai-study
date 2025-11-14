package com.future.springai.rag.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/mcptest")
public class McpTestController {

    private final ChatClient chatClient;


    public McpTestController(ChatClient.Builder builder, ToolCallbackProvider toolcallbackProvider) {
        this.chatClient = builder
                .defaultToolCallbacks(toolcallbackProvider.getToolCallbacks()) // 添加工具调用 function calling  可以获取mcp服务
                .build();
    }


    /**
     *  会调用 localhost:3000 的网页抓取mcp
     */
    @PostMapping("/fetcher")
    public String fetcher(@RequestParam("question") String question) {
        return chatClient
                .prompt()
                .system("你是一个网页爬取专家，你可以运用工具爬取网页信息并进行总结")
                .user(question)
                .call()
                .content();
    }

}
