package com.future.springai.graph.jokenodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

/**
 * 笑话评估节点（流程第二步）
 * 功能：接收上一节点（生成笑话节点）输出的笑话，通过AI模型评估搞笑程度，返回二分类评价结果
 * 核心逻辑：AI评分（0-10分）→ 规则映射（≥3分=优秀，<3分=不够优秀）→ 结果存入全局状态供后续节点使用
 */
public class EvaluateJokeNode implements NodeAction {

    // 日志对象：使用当前类作为日志名，便于定位日志来源
    private static final Logger log = LoggerFactory.getLogger(EvaluateJokeNode.class);

    /** AI聊天客户端，用于调用大模型执行笑话评估 */
    private final ChatClient chatClient;

    /**
     * 构造方法：通过ChatClient.Builder构建客户端实例
     * 依赖注入说明：Builder由Spring容器自动注入，确保与项目中配置的AI模型（如通义千问、GPT等）关联
     * @param builder ChatClient构建器，用于创建具备模型配置（API密钥、端点、模型名称等）的客户端
     */
    public EvaluateJokeNode(ChatClient.Builder builder) {
        this.chatClient = builder.build();
        log.info("EvaluateJokeNode 初始化完成，已创建AI聊天客户端");
    }

    /**
     * 节点核心执行方法（实现NodeAction接口）
     * 触发时机：当状态图流程流转至当前节点时自动调用
     * @param state 全局状态对象，存储流程中所有节点的输入/输出数据，支持跨节点数据共享
     * @return 节点执行结果映射，key为"result"，value为评价结果（"优秀"或"不够优秀"），结果会自动存入state
     * @throws Exception 执行过程中可能抛出的异常（如模型调用失败、数据格式异常等）
     */
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        log.info("===== 开始执行笑话评估节点 =====");

        // 1. 从全局状态中获取上一节点（GenerateJokeNode）生成的笑话内容
        // 键"joke"与生成节点存入的key一致，默认值为空字符串避免空指针
        String joke = state.value("joke", "");

        // 2. 构建评估提示词模板：定义AI的角色、评估规则和输入格式
        // 明确要求仅返回评价结果（无多余内容），确保后续节点可直接解析
        PromptTemplate promptTemplate = new PromptTemplate(
                "你是专业的笑话评分专家，仅需完成以下两步：" +
                        "1. 对给定笑话的搞笑程度打0-10分（无需输出分数）；" +
                        "2. 按规则输出评价：评分≥3分返回'优秀'，<3分返回'不够优秀'；" +
                        "3. 仅返回评价结果，不要任何额外解释或内容。" +
                        "待评分笑话：{joke}"
        );

        // 3. 向提示词模板中填充笑话参数，替换{joke}占位符
        promptTemplate.add("joke", joke);
        String prompt = promptTemplate.render();

        // 4. 调用AI模型执行评估：通过ChatClient发送提示词并获取响应
        log.info("开始调用AI模型进行笑话评估...");
        String content = chatClient.prompt()  // 构建提示词请求
                .user(prompt)                 // 设置用户提示词
                .call()                       // 发送请求并执行调用
                .content();                   // 提取模型返回的文本内容
        log.info("AI模型评估完成，原始返回内容：{}", content);

        // 5. 处理响应结果：去除首尾空格，存入结果映射（key为"result"）
        String evaluationResult = content.trim();
        log.debug("处理后的评估结果：{}", evaluationResult);
        log.info("===== 笑话评估节点执行结束 =====");

        // 返回的Map会自动同步至OverAllState，供后续条件边（ConditionalEdge）判断分支
        return Map.of("result", evaluationResult);
    }
}