package com.future.springai.graph.config;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.future.springai.graph.jokenodes.EnhancejokeQualityNode;
import com.future.springai.graph.jokenodes.EvaluateJokeNode;
import com.future.springai.graph.jokenodes.GenerateJokeNode;
import com.future.springai.graph.jokenodes.LoopEvaluateJokeNode;
import com.future.springai.graph.stnodes.SentenceConstructionNode;
import com.future.springai.graph.stnodes.TranslationNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

import static com.alibaba.cloud.ai.graph.StateGraph.END;
import static com.alibaba.cloud.ai.graph.StateGraph.START;

/**
 * 定义一个图
 */
@Slf4j
@Configuration
public class GraphConfig {

    @Bean("quickStartGraph")
    public CompiledGraph quickStartGraph() throws GraphStateException {
        KeyStrategyFactory stateFactory = () -> Map.of("input1", new ReplaceStrategy(), "input2", new ReplaceStrategy());
        //-- 定义状态图
        StateGraph stateGraph = new StateGraph("quickStartGraph", stateFactory);

        //-- 定义节点
        stateGraph.addNode("node1", AsyncNodeAction.node_async(new NodeAction() {
            @Override
            public Map<String, Object> apply(OverAllState t) throws Exception {
                log.info("state:{}", stateGraph);
                return Map.of("input1", 1, "input2", 1);
            }
        }));

        stateGraph.addNode("node2", AsyncNodeAction.node_async(new NodeAction() {
            @Override
            public Map<String, Object> apply(OverAllState t) throws Exception {
                log.info("state:{}", stateGraph);
                return Map.of("input1", 2, "input2", 2);
            }
        }));

        //-- 定义边
        stateGraph.addEdge(StateGraph.START, "node1");
        stateGraph.addEdge("node1", "node2");
        stateGraph.addEdge("node2", END);

        // 编译状态图
        return stateGraph.compile();
    }


    /**
     * 根据单词造句 再翻译 流程
     *
     * @param clientBuilder
     * @return
     * @throws GraphStateException
     */
    @Bean("sentenceAndtranslationGraph")
    public CompiledGraph sentenceAndTranslationGraph(ChatClient.Builder clientBuilder) throws GraphStateException {

        // 定义流程中需要使用到的变量
        KeyStrategyFactory keyStrategyFactory = () -> Map.of(
                "word", new ReplaceStrategy(),
                "sentence", new ReplaceStrategy(),
                "translation", new ReplaceStrategy()
        );
        // 创建状态图
        StateGraph stateGraph = new StateGraph("sentenceAndtranslationGraph", keyStrategyFactory);
        // 添加 造句节点
        stateGraph.addNode("sentenceConstructionNode",
                AsyncNodeAction.node_async(new SentenceConstructionNode(clientBuilder))
        );
        // 添加翻译节点
        stateGraph.addNode("translationNode",
                AsyncNodeAction.node_async(new TranslationNode(clientBuilder))
        );

        // 定义边
        stateGraph.addEdge(START, "sentenceConstructionNode");
        stateGraph.addEdge("sentenceConstructionNode", "translationNode");
        stateGraph.addEdge("translationNode", END);

        // 编译
        return stateGraph.compile();
    }


    /**
     * 生成及笑话优化流程 只有一轮，就是一次不优秀会优化 优化的还不行也结束了
     *
     * @param clientBuilder
     * @return
     * @throws GraphStateException
     */
    @Bean("jokeGraph")
    public CompiledGraph jokeGraph(ChatClient.Builder clientBuilder) throws GraphStateException {

        // 定义流程中需要使用到的变量
        KeyStrategyFactory keyStrategyFactory = () -> Map.of(
                "joke", new ReplaceStrategy(),
                "newJoke", new ReplaceStrategy()
        );

        // 创建状态图
        StateGraph stateGraph = new StateGraph("jokeGraph", keyStrategyFactory);
        // 添加 生成笑话节点
        stateGraph.addNode("generateJokeNode", AsyncNodeAction.node_async(new GenerateJokeNode(clientBuilder)));
        //添加评估笑话节点
        stateGraph.addNode("evaluateJokeNode", AsyncNodeAction.node_async(new EvaluateJokeNode(clientBuilder)));
        //添加优化笑话节点
        stateGraph.addNode("enhanceJokeQualityNode", AsyncNodeAction.node_async(new EnhancejokeQualityNode(clientBuilder)));

        // 定义边
        stateGraph.addEdge(START, "generateJokeNode");
        stateGraph.addEdge("generateJokeNode", "evaluateJokeNode");
        stateGraph.addConditionalEdges("evaluateJokeNode", AsyncEdgeAction.edge_async(new EdgeAction() {
                    @Override
                    public String apply(OverAllState state) throws Exception {
                        return state.value("result", "优秀");// 获取评估节点返回的评价结果
                    }
                })
                , Map.of("优秀", END, "不够优秀", "enhanceJokeQualityNode"));// 根据评价结果 判断是结束还是重新生成
        stateGraph.addEdge("enhanceJokeQualityNode", END);

        // 编译
        return stateGraph.compile();
    }


    /**
     * 循环生成及笑话优化流程 一直生成，直到优秀为止
     *
     * @param clientBuilder
     * @return
     * @throws GraphStateException
     */
    @Bean("loopJokeGraph")
    public CompiledGraph loopJokeGraph(ChatClient.Builder clientBuilder) throws GraphStateException {

        // 定义流程中需要使用到的变量
        KeyStrategyFactory keyStrategyFactory = () -> Map.of(
                "joke", new ReplaceStrategy(),
                "newJoke", new ReplaceStrategy()
        );

        // 创建状态图
        StateGraph stateGraph = new StateGraph("loopJokeGraph", keyStrategyFactory);
        // 添加 生成笑话节点
        stateGraph.addNode("generateJokeNode", AsyncNodeAction.node_async(new GenerateJokeNode(clientBuilder)));
        //添加评估笑话节点
        stateGraph.addNode("loopEvaluateJokeNode", AsyncNodeAction.node_async(new LoopEvaluateJokeNode(clientBuilder)));

        // 定义边
        stateGraph.addEdge(START, "generateJokeNode");
        stateGraph.addEdge("generateJokeNode", "loopEvaluateJokeNode");
        stateGraph.addConditionalEdges("loopEvaluateJokeNode", AsyncEdgeAction.edge_async(new EdgeAction() {
                    @Override
                    public String apply(OverAllState state) throws Exception {
                        return state.value("result", "loop");// 获取评估节点返回的评价结果
                    }
                })
                , Map.of("break", END, "loop", "generateJokeNode"));// 根据评价结果 判断是结束还是重新生成

        // 编译
        return stateGraph.compile();
    }
}
