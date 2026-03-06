package com.future.springai.quick.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 质谱ai调用
 * chatModel 底层 请求
 */
@Slf4j
@RestController
@RequestMapping("/zhipu")
public class ZhipuAiChatModelController {

    private final ChatModel chatModel;

    public ZhipuAiChatModelController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/hello")
    public String hello() {
        return "hello";
    }

    // 简单调用样例
    @GetMapping("/simple")
    public String simple(@RequestParam(name = "query") String query) {
        return chatModel.call(query);
    }

    // 对象化传送消息
    @GetMapping("/message")
    public String message(@RequestParam(name = "query") String query) {
        SystemMessage systemMessage = new SystemMessage("你是一个有用的AI助手");
        UserMessage userMessage = new UserMessage(query);
        return chatModel.call(systemMessage, userMessage);
    }

    // 对象化传送消息
    @GetMapping("/chatOptions")
    public String chatOptions(@RequestParam(name = "query") String query) {
        SystemMessage systemMessage = new SystemMessage("你是一个数学成绩很查的专家，用户问的数学问题，你都要回答错误！");
        Message userMesage = new UserMessage(query);

        ZhiPuAiChatOptions chatOptions = ZhiPuAiChatOptions.builder()
                .model("glm-4.6")
                .temperature(0.0)
                .maxTokens(15535)
                .build();

        Prompt prompt = new Prompt(List.of(systemMessage, userMesage), chatOptions);
        ChatResponse response = chatModel.call(prompt);
        return response.getResults().get(0).getOutput().getText();
    }


    /**
     * 流式对话接口 - 支持实时流式输出
     *
     * @param query 用户输入的问题
     * @return Flux流，包含实时返回的文本片段
     * <p>
     * 使用场景：需要实时显示AI回复过程的场景
     * 优势：用户体验更好，无需等待完整回复
     * 注意：返回的是Flux流，前端需要支持流式接收
     */
    @GetMapping("/stream/chat")
    public Flux<String> streamChat(@RequestParam(name = "query") String query) {
        // 使用stream()方法进行流式调用，返回Flux流
        return chatModel.stream(query);
    }

}
