package com.future.springai.quick.controller;

import com.future.springai.quick.advisor.SimpleMessageChatMemoryAdvisor;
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
 * 质谱ai调用
 * chatModel 底层 请求
 */
@Slf4j
@RestController
@RequestMapping("/chatMemory")
public class ZhipuAiChatMemoryController {

    private final ChatClient chatClient;

    public ZhipuAiChatMemoryController(ChatClient.Builder builder) {

        // 创建 MessageWindowChatMemory
        MessageWindowChatMemory memory = MessageWindowChatMemory.builder().build();

        // 创建 messageChatMemoryAdvisor
        MessageChatMemoryAdvisor chatMemoryAdvisor = MessageChatMemoryAdvisor.builder(memory).build();

        // 构建
        this.chatClient = builder.defaultAdvisors(chatMemoryAdvisor).build();
    }

    @GetMapping("/simpleMessageChatMemoryAdvisor")
    public String simpleMessageChatMemoryAdvisor(@RequestParam(name = "query") String query,
                                                 @RequestParam(name = "conversationId") String conversationId) {
        return chatClient.prompt()
                .user(query)
                .advisors(advisorSpec -> advisorSpec.param("conversationId", conversationId))
                .advisors(new SimpleMessageChatMemoryAdvisor())
                .call().content();
    }


    // 框架的
    @GetMapping("/chatMessageChatMemoryAdvisor")
    public String messageChatMemoryAdvisor(@RequestParam(name = "query") String query,
                                           @RequestParam(name = "conversationId") String conversationId) {
        return chatClient.prompt()
                .user(query)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call().content();
    }


}
