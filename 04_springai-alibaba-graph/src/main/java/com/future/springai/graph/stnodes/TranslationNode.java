package com.future.springai.graph.stnodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

/**
 * 翻译节点
 */
public class TranslationNode implements NodeAction {

    private final ChatClient chatClient;

    public TranslationNode(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // 从state 中获取 要翻译的句子
        String sentence = state.value("sentence", "");

        PromptTemplate promptTemplate = new PromptTemplate(
                "你是一个英语翻译专家，能对句子进行翻译。要求只返回翻译的结果，不要返回其他信息。要翻译的句子:{sentence}"
        );
        promptTemplate.add("sentence", sentence);
        // 渲染
        String prompt = promptTemplate.render();

        //模型调用
        String content = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        // 翻译结果存入state
        return Map.of("translation", content);
    }
}
