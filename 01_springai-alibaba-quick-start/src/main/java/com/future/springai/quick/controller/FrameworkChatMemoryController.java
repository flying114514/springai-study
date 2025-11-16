package com.future.springai.quick.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 框架内置聊天记忆控制器
 * 使用Spring AI框架提供的MessageChatMemoryAdvisor实现聊天记忆
 * 适用于标准的、基于窗口的聊天记忆管理
 *
 * @author future
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/framework/memory")
public class FrameworkChatMemoryController {

    private final ChatClient chatClient;

    /**
     * 构造函数 - 初始化带有框架内置记忆顾问的ChatClient
     *
     * @param builder ChatClient构建器
     */
    public FrameworkChatMemoryController(ChatClient.Builder builder) {
        // 创建 MessageWindowChatMemory，设置消息窗口容量
        MessageWindowChatMemory memory = MessageWindowChatMemory.builder().build();

        // 创建框架内置的 MessageChatMemoryAdvisor
        MessageChatMemoryAdvisor chatMemoryAdvisor = MessageChatMemoryAdvisor.builder(memory).build();

        // 构建带有框架内置记忆顾问的ChatClient
        this.chatClient = builder.defaultAdvisors(chatMemoryAdvisor).build();
    }

    /**
     * 框架内置记忆聊天接口
     * 使用Spring AI框架提供的标准记忆管理实现
     *
     * @param query          用户输入的问题
     * @param conversationId 会话ID，用于区分不同的对话会话
     * @return AI模型的回复内容
     * @apiNote 适用于需要标准聊天记忆功能的场景
     * 优势：框架原生支持，稳定可靠
     * 特性：基于消息窗口的记忆管理
     * @example GET /framework/memory/chat?query=刚才我们聊了什么&conversationId=123
     */
    @GetMapping("/chat")
    public String chatWithFrameworkMemory(@RequestParam(name = "query") String query,
                                          @RequestParam(name = "conversationId") String conversationId) {
        log.info("收到框架记忆聊天请求，会话ID: {}, 查询内容: {}", conversationId, query);

        return chatClient.prompt()
                .user(query)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    /**
     * 获取聊天历史接口
     * 可用于查看指定会话的记忆内容（需要扩展实现）
     *
     * @param conversationId 会话ID
     * @return 聊天历史信息
     */
    @GetMapping("/history")
    public String getChatHistory(@RequestParam(name = "conversationId") String conversationId) {
        log.info("获取聊天历史，会话ID: {}", conversationId);
        // 这里可以扩展实现返回具体的聊天历史
        return "聊天历史功能待实现 - 会话ID: " + conversationId;
    }
}