package com.future.springai.graph.controller;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/graph")
public class GraphController {

    private static final Logger log = LoggerFactory.getLogger(GraphController.class);
    private final CompiledGraph quickStartGraph;
    private final CompiledGraph sentenceAndtranslationGraph;
    private final CompiledGraph jokeGraph;
    private final CompiledGraph loopJokeGraph;

    public GraphController(@Qualifier("quickStartGraph") CompiledGraph quickStartGraph,
                           @Qualifier("sentenceAndtranslationGraph") CompiledGraph sentenceAndtranslationGraph,
                           @Qualifier("jokeGraph") CompiledGraph jokeGraph,
                           @Qualifier("loopJokeGraph")
                           CompiledGraph loopJokeGraph) {
        this.quickStartGraph = quickStartGraph;
        this.sentenceAndtranslationGraph = sentenceAndtranslationGraph;
        this.jokeGraph = jokeGraph;
        this.loopJokeGraph = loopJokeGraph;
    }


    /**
     * 入门案例
     */
    @GetMapping("/quickStartGraph")
    public String quickStartGraph() {
        Optional<OverAllState> overAllState = quickStartGraph.call(Map.of("input", "你是谁？"));
        OverAllState state = overAllState.get();
        log.info("state:{}", state);
        return "ok";
    }


    /**
     * 简单流程 根据单词造句再翻译
     */
    @GetMapping("/sentenceAndtranslationGraph")
    public Map<String, Object> sentenceAndtranslationGraph(@RequestParam("word") String word) {
        Optional<OverAllState> overAllState = sentenceAndtranslationGraph.call(Map.of("word", word));
        Map<String, Object> data = overAllState.map(OverAllState::data).orElse(Map.of());
        return data;
    }


    /**
     * 简单流程 根据主题生成笑话并评估知道笑话搞笑再返回  包含条件边
     */
    @GetMapping("/jokeGraph")
    public Map<String, Object> jokeGraph(@RequestParam("topic") String topic) {
        Optional<OverAllState> overAllState = jokeGraph.call(Map.of("topic", topic));
        Map<String, Object> data = overAllState.map(OverAllState::data).orElse(Map.of());
        return data;
    }

    /**
     * 简单流程 根据主题生成笑话并评估知道笑话搞笑再返回  包含条件边 自己循环
     */
    @GetMapping("/loopJokeGraph")
    public Map<String, Object> loopJokeGraph(@RequestParam("topic") String topic) {
        Optional<OverAllState> overAllState = loopJokeGraph.call(Map.of("topic", topic));
        Map<String, Object> data = overAllState.map(OverAllState::data).orElse(Map.of());
        return data;
    }
}
