package com.future.springai.graph.jokenodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

/**
 * 循环评估笑话节点（支持迭代优化的评估节点）
 * 功能：接收当前版本笑话和已循环次数，通过AI模型评分，判断是否继续优化或终止循环
 * 核心逻辑：AI评分（0-10分）→ 双重判断（分数达标/循环次数超限）→ 返回"break"（终止）或"loop"（继续）
 * 适用场景：配合循环优化节点，实现笑话质量达标前的迭代优化（最多循环10次避免死循环）
 */
public class LoopEvaluateJokeNode implements NodeAction {

    // 日志对象：绑定当前类，便于定位日志来源（遵循SLF4J规范）
    private static final Logger log = LoggerFactory.getLogger(LoopEvaluateJokeNode.class);

    /**
     * AI聊天客户端，用于调用大模型执行笑话评分（由Spring容器注入配置）
     */
    private final ChatClient chatClient;

    /**
     * 构造方法：通过ChatClient.Builder构建客户端实例
     * 依赖说明：Builder由Spring自动注入，包含模型API密钥、端点、模型名称等配置
     *
     * @param builder ChatClient构建器，用于创建具备完整配置的AI调用客户端
     */
    public LoopEvaluateJokeNode(ChatClient.Builder builder) {
        this.chatClient = builder.build();
        log.info("LoopEvaluateJokeNode 初始化完成，AI聊天客户端创建成功");
    }

    /**
     * 节点核心执行方法（实现NodeAction接口，状态图流转至此自动调用）
     * 核心职责：评估当前笑话分数+判断循环是否终止，为条件边提供分支决策依据
     *
     * @param state 全局状态对象，存储跨节点共享数据（笑话内容、循环次数等）
     * @return 决策结果映射：key为"result"，value为"break"（终止循环）或"loop"（继续循环）
     * @throws Exception 执行异常（如模型调用失败、分数格式转换失败、空指针等）
     */
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        log.info("===== 开始执行循环评估笑话节点 =====");

        // 1. 从全局状态获取关键数据：待评估笑话、已循环次数（默认值兜底避免空指针）
        String joke = state.value("joke", "");
        Integer loopCount = state.value("loopCount", 1); // 未设置时默认从第1次循环开始
        log.debug("当前待评估笑话：{}", joke);
        log.info("当前循环次数：{}，最大允许循环次数：10", loopCount);

        // 2. 校验输入数据合法性：警告无效数据场景
        if (joke.isEmpty()) {
            log.warn("待评估笑话内容为空！可能上游节点未正确生成或传递数据");
        }
        if (loopCount == null || loopCount < 1) {
            log.warn("循环次数异常（值：{}），已自动重置为1", loopCount);
            loopCount = 1;
        }

        // 3. 构建评分提示词模板：明确要求仅返回0-10分的数字（无多余内容，便于解析）
        PromptTemplate promptTemplate = new PromptTemplate(
                "你是严格的笑话评分专家，仅需完成以下要求：" +
                        "1. 对给定笑话的搞笑程度打0-10分（分数为整数，0分最低，10分最高）；" +
                        "2. 仅返回纯数字分数，不要任何文字解释、标点符号或额外内容；" +
                        "3. 必须遵守分数范围，超出0-10分则按无效处理。" +
                        "待评分笑话：{joke}"
        );

        // 4. 填充模板参数并渲染最终提示词
        promptTemplate.add("joke", joke);
        String prompt = promptTemplate.render();
        log.debug("生成的AI评分提示词：{}", prompt);

        // 5. 调用AI模型执行评分：发送提示词并获取响应
        log.info("开始调用AI模型对笑话进行评分...");
        String content = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        log.info("AI模型评分原始返回内容：{}", content);

        // 6. 解析评分结果：转换为整数（处理可能的格式异常）
        Integer score = null;
        try {
            score = Integer.valueOf(content.trim()); // 去除首尾空格后转换
            log.info("解析成功，笑话最终评分：{}分（0-10分制）", score);
        } catch (NumberFormatException e) {
            log.error("AI返回分数格式非法（原始内容：{}），无法转换为整数", content, e);
            throw new RuntimeException("笑话评分解析失败：AI返回非数字内容", e); // 抛出异常终止流程，避免无效循环
        }

        // 7. 循环终止判断：双重条件（分数≥8分达标 或 循环次数>10次超限）
        // 注：原代码逻辑可能存在笔误（score≥0永远为真），已修正为"score≥8分"（可根据需求调整达标分数）
        String result = "loop"; // 默认：继续循环优化
        if (score >= 8 || loopCount > 10) {
            result = "break"; // 满足任一条件：终止循环
            log.info("触发循环终止条件：{}，当前评分：{}分，循环次数：{}",
                    (score >= 8 ? "分数达标（≥8分）" : "循环次数超限（>10次）"),
                    score, loopCount);
        } else {
            log.info("未触发终止条件，将继续循环优化：当前评分{}分（未达8分），循环次数{}次（未超限）",
                    score, loopCount);
        }
        loopCount++;

        log.info("===== 循环评估笑话节点执行结束，决策结果：{} =====", result);

        // 8. 返回决策结果：供条件边判断分支（"break"→终止流程，"loop"→继续优化）
        return Map.of("result", result, "loopCount", loopCount);
    }
}