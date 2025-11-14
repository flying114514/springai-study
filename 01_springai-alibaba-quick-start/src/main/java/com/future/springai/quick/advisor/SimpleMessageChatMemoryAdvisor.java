package com.future.springai.quick.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.*;

/**
 * 简单消息存储 拦截器
 */
@Slf4j
public class SimpleMessageChatMemoryAdvisor implements BaseAdvisor {

    private static Map<String, List<Message>> chatMemory = new HashMap<>();

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        // 通过会话id 查询之前的对话记录
        String conversationId = chatClientRequest.context().get("conversationId").toString();
        List<Message> historyMessages = chatMemory.getOrDefault(conversationId, new ArrayList<>());

        // 把 这次请求的消息添加到对话记录中
        List<Message> requestMessages = chatClientRequest.prompt().getInstructions();
        historyMessages.addAll(requestMessages);
        chatMemory.put(conversationId, historyMessages);

        // 把添加了历史记录的list 放入请求中
        Prompt oldPrompt = chatClientRequest.prompt();
        Prompt newPrompt = oldPrompt.mutate().messages(historyMessages).build();
        ChatClientRequest request = chatClientRequest.mutate().prompt(newPrompt).build();
        return request;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        //  通过 会话id查询之前的对话记录
        String conversationId = chatClientResponse.context().get("conversationId").toString();
        List<Message> historyMessages = chatMemory.getOrDefault(conversationId, new ArrayList<>());

        // 获取response中ai的消息 添加到对话记录中
        if (Objects.isNull(chatClientResponse)) {
            return chatClientResponse;
        }

        AssistantMessage assistantMessage = chatClientResponse.chatResponse().getResult().getOutput();
        historyMessages.add(assistantMessage);
        chatMemory.put(conversationId, historyMessages);
        return chatClientResponse;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
