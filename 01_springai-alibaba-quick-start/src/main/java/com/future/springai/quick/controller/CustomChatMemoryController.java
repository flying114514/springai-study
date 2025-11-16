package com.future.springai.quick.controller;

import com.future.springai.quick.advisor.SimpleMessageChatMemoryAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 自定义聊天记忆控制器
 * 使用自定义的SimpleMessageChatMemoryAdvisor实现聊天记忆
 * 适用于需要特殊记忆逻辑或自定义记忆策略的场景
 *
 * @author future
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/custom/memory")
public class CustomChatMemoryController {

    private final ChatClient chatClient;

    /**
     * 构造函数 - 初始化不包含默认记忆顾问的ChatClient
     *
     * @param builder ChatClient构建器
     */
    public CustomChatMemoryController(ChatClient.Builder builder) {
        // 构建不包含默认记忆顾问的ChatClient，为自定义记忆实现留出空间
        this.chatClient = builder.defaultAdvisors().build();
    }

    /**
     * 自定义记忆聊天接口
     * 使用自定义的SimpleMessageChatMemoryAdvisor实现记忆管理
     *
     * @param query 用户输入的问题
     * @param conversationId 会话ID，用于区分不同的对话会话
     * @return AI模型的回复内容
     *
     * @apiNote 适用于需要特殊记忆处理逻辑的场景
     *          优势：灵活性高，可完全自定义记忆策略
     *          适用场景：特殊的记忆清理规则、跨会话记忆、记忆持久化等
     * @example GET /custom/memory/chat?query=你好&conversationId=123
     */
    @GetMapping("/chat")
    public String chatWithCustomMemory(@RequestParam(name = "query") String query,
                                       @RequestParam(name = "conversationId") String conversationId) {
        log.info("收到自定义记忆聊天请求，会话ID: {}, 查询内容: {}", conversationId, query);

        return chatClient.prompt()
                .user(query)
                .advisors(advisorSpec -> advisorSpec.param("conversationId", conversationId))
                .advisors(new SimpleMessageChatMemoryAdvisor())
                .call()
                .content();
    }

    /**
     * 带参数的自定义记忆聊天接口
     * 可传递额外的参数给自定义记忆顾问
     *
     * @param query 用户输入的问题
     * @param conversationId 会话ID
     * @param memorySize 记忆大小限制（可选）
     * @return AI模型的回复内容
     */
    @GetMapping("/chat/advanced")
    public String chatWithCustomMemoryAdvanced(@RequestParam(name = "query") String query,
                                               @RequestParam(name = "conversationId") String conversationId,
                                               @RequestParam(name = "memorySize", required = false) Integer memorySize) {
        log.info("收到高级自定义记忆请求，会话ID: {}, 记忆大小: {}, 查询内容: {}",
                conversationId, memorySize, query);

        // 创建自定义记忆顾问，可传入配置参数
        SimpleMessageChatMemoryAdvisor advisor = new SimpleMessageChatMemoryAdvisor();
        if (memorySize != null) {
            // 这里可以扩展SimpleMessageChatMemoryAdvisor以支持参数配置
        }

        return chatClient.prompt()
                .user(query)
                .advisors(advisorSpec -> advisorSpec.param("conversationId", conversationId))
                .advisors(advisor)
                .call()
                .content();
    }
}