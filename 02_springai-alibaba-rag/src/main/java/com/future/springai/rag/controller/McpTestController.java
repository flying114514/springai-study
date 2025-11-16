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


/**
 * MCP（Model Context Protocol）测试控制器
 * 用于测试和演示基于MCP协议的远程工具调用功能
 *
 * 主要功能：
 * 1. 测试MCP工具调用（如网页抓取等远程服务）
 * 2. 演示Function Calling能力
 * 3. 集成外部服务到AI对话中
 *
 * @author Your Name
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/mcptest")
public class McpTestController {

    private final ChatClient chatClient;


    public McpTestController(ChatClient.Builder builder, ToolCallbackProvider toolcallbackProvider) {
        // 构建ChatClient，配置MCP工具调用
        this.chatClient = builder
                .defaultToolCallbacks(toolcallbackProvider.getToolCallbacks()) // 启用MCP工具调用，可以获取MCP服务
                .build();

        log.info("McpTestController初始化完成，MCP工具调用已启用");
    }




    /**
     * 网页抓取测试接口
     * 通过MCP工具调用localhost:3000的网页抓取服务
     *
     * 使用场景：
     * - 抓取网页内容并总结
     * - 提取网页关键信息
     * - 分析网页结构
     *
     * @param question 用户请求，应包含目标URL或抓取指令
     *                示例："请抓取https://example.com的内容并总结"
     * @return 抓取结果的总结或处理后的信息
     */
    @PostMapping("/fetcher")
    public String fetcher(@RequestParam("question") String question) {
        log.info("收到网页抓取请求: {}", question);

        // 参数验证
        if (question == null || question.trim().isEmpty()) {
            log.warn("收到空问题参数");
            return "请提供有效的抓取请求，例如：请抓取https://example.com的内容";
        }

        long startTime = System.currentTimeMillis();

        try {
            String result = chatClient
                    .prompt()
                    .system("""
                            你是一个专业的网页爬取专家，你可以运用工具爬取网页信息并进行智能总结。
                            
                            你的能力包括：
                            1. 抓取指定网页的完整内容
                            2. 提取网页中的关键信息
                            3. 对网页内容进行结构化总结
                            4. 识别和过滤无关内容
                            
                            注意事项：
                            - 确保抓取的URL格式正确
                            - 对抓取内容进行去重和精炼
                            - 如果遇到无法访问的网页，请明确告知用户
                            - 遵守robots.txt和网站使用条款
                            """) // 多行字符串，更清晰的系统提示
                    .user(question)
                    .call()
                    .content();

            long responseTime = System.currentTimeMillis() - startTime;
            log.info("网页抓取完成，响应时间: {}ms", responseTime);
            log.debug("原始请求: {} -> 处理结果: {}", question, result);

            return result;

        } catch (Exception e) {
            // 处理MCP服务调用异常
            log.error("调用网页抓取MCP服务时发生异常: {}", question, e);
            long errorTime = System.currentTimeMillis() - startTime;
            log.error("MCP请求失败，耗时: {}ms", errorTime);

            // 根据异常类型返回不同的错误信息
            if (e.getMessage().contains("Connection") || e.getMessage().contains("timeout")) {
                return "网页抓取服务暂时不可用，请检查MCP服务是否正常运行在localhost:3000";
            } else if (e.getMessage().contains("URL") || e.getMessage().contains("invalid")) {
                return "提供的URL格式可能不正确，请检查后重试";
            } else {
                return "网页抓取过程中发生错误: " + e.getMessage();
            }
        }
    }


    /**
     * 通用MCP工具测试接口
     * 用于测试各种MCP工具的功能
     *
     * @param question 用户请求，可以包含各种工具调用指令
     * @return MCP工具调用的结果
     */
    @PostMapping("/tool-test")
    public String testMcpTools(@RequestParam("question") String question) {
        log.info("收到MCP工具测试请求: {}", question);

        if (question == null || question.trim().isEmpty()) {
            return "请提供要测试的工具指令";
        }

        try {
            String result = chatClient
                    .prompt()
                    .system("""
                            你是一个多功能的AI助手，可以调用各种MCP工具来帮助用户。
                            
                            可用的工具可能包括：
                            - 网页抓取和内容提取
                            - 数据查询和分析
                            - 文件操作和处理
                            - 其他外部服务集成
                            
                            请根据用户需求智能选择合适的工具，并提供清晰的结果。
                            """)
                    .user(question)
                    .call()
                    .content();

            log.info("MCP工具测试完成: {}", question);
            return result;

        } catch (Exception e) {
            log.error("MCP工具测试失败: {}", question, e);
            return "工具调用失败: " + e.getMessage();
        }
    }


    /**
     * MCP服务健康检查
     * 检查MCP工具服务的可用性
     *
     * @return 服务状态信息
     */
    @PostMapping("/health")
    public String healthCheck() {
        log.info("执行MCP服务健康检查");

        try {
            // 尝试一个简单的工具调用来验证服务状态
            String result = chatClient
                    .prompt()
                    .system("请简单回复'服务正常'来确认MCP工具可用")
                    .user("健康检查")
                    .call()
                    .content();

            log.info("MCP服务健康检查通过");
            return "MCP服务状态: 正常 - " + result;

        } catch (Exception e) {
            log.error("MCP服务健康检查失败", e);
            return "MCP服务状态: 异常 - " + e.getMessage();
        }
    }

    /**
     * 获取支持的MCP工具列表
     * 演示如何发现可用的工具
     *
     * @return 可用工具信息
     */
    @PostMapping("/tools")
    public String listAvailableTools() {
        log.info("请求获取可用MCP工具列表");

        try {
            String result = chatClient
                    .prompt()
                    .system("""
                            请列出你现在可以使用的所有工具，并简要说明每个工具的功能和用途。
                            请以结构化的方式返回信息。
                            """)
                    .user("你现在可以使用哪些工具？请详细列出并说明每个工具的功能。")
                    .call()
                    .content();

            log.info("MCP工具列表获取成功");
            return result;

        } catch (Exception e) {
            log.error("获取MCP工具列表失败", e);
            return "无法获取工具列表: " + e.getMessage();
        }
    }

}
