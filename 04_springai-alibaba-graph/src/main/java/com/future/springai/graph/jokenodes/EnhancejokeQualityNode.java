package com.future.springai.graph.jokenodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

/**
 * step_2 重新生成笑话
 */
public class EnhancejokeQualityNode implements NodeAction {

    private final ChatClient chatClient;

    public EnhancejokeQualityNode(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // 从state 中获取 获取上个节点生成的笑话
        String joke = state.value("joke", "");

        PromptTemplate promptTemplate = new PromptTemplate(
                "你是一个笑话优化专家，你能够优化笑话，让它更加搞笑。要求只返回优化的笑话结果。要优化的笑话：{joke}"
        );
        promptTemplate.add("joke", joke);
        // 渲染
        String prompt = promptTemplate.render();

        //模型调用
        String content = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        // 评分结果存入state
        return Map.of("newjoke", content.trim());
    }
}
