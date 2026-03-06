package com.future.springai.quick.controller;

import com.future.springai.quick.advisor.SGCallAdvisor1;
import com.future.springai.quick.advisor.SGCallAdvisor2;
import com.future.springai.quick.advisor.SimpleMessageChatMemoryAdvisor;
import com.future.springai.quick.model.Book;
import com.future.springai.quick.model.OrderInfo;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 比chatModel 高一层的 封装了chatModel
 */
@RestController
@RequestMapping("/chatclient")
public class ZhipuAiChatClientController {

    private final ChatClient chatClient;
    

    /**
     * ChatClient.Builder是一个ChatClient的构造器
     * 我们现在获取了一个构造器对象builder，我们可以通过builder.方法来创造我们自定义的ChatClient对象
     */
    public ZhipuAiChatClientController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }


    // 简单调用样例
    @GetMapping("/simple")
    public String simple(@RequestParam(name = "query") String query) {

        ZhiPuAiChatOptions chatOptions = new ZhiPuAiChatOptions();
        chatOptions.setModel("glm-4.6");
        chatOptions.setTemperature(0.0);
        chatOptions.setMaxTokens(15535);

        return chatClient.prompt()
                .system("你是一个语文成绩很差的专家，用户问的问题，你都要回答的乱七八糟！")
                .user(query)
                .options(chatOptions)
                .call()
                .chatResponse().getResults().get(0).getOutput().getText();
    }

    @GetMapping("/supersimple")
    public String supersimple(@RequestParam(name = "query") String query) {
        ZhiPuAiChatOptions chatOptions = new ZhiPuAiChatOptions();
        chatOptions.setModel("glm-4.6");
        chatOptions.setTemperature(0.0);
        chatOptions.setMaxTokens(15535);

        return chatClient.prompt()
                .system("你是一个有用的AI助手")
                .user(query)
                .options(chatOptions)
                .call().content();
    }

    /**
     * 当我们把返回的结果设置成entity(Book.class)
     * 会在我们原本的提示词后面加上要求返回形式是Book类的json格式
     *
     * @return
     */

    @GetMapping("/entity")
    public Book responseEneity() {
        return chatClient.prompt()
                .system("你是一个语文老师")
                .user("给我随机生成一本女性成长的书，要求书名和作者都是中文")
                .call().entity(Book.class);
    }


    @GetMapping("/stream")
    public Flux<String> stream() {
        return chatClient.prompt()
                .user("给我准备一份300字的小学6年纪红旗下演讲稿")
                .stream().content();
    }

    /**
     * advisor类似于拦截器，对请求和响应进行增强
     */
    @GetMapping("/advisor")
    public Book advisor() {
        return chatClient.prompt()
                .advisors(new SGCallAdvisor1(), new SGCallAdvisor2())
                .user("给我随机生成一本女性成长的书，要求书名和作者都是中文")
                .call().entity(Book.class);
    }


    @GetMapping("/simpleMessageChatMemoryAdvisor")
    public String simpleMessageChatMemoryAdvisor(@RequestParam(name = "query") String query,
                                                 @RequestParam(name = "conversationId") String conversationId) {
        return chatClient.prompt()
                .user(query)
                .advisors(advisorSpec -> {
                    advisorSpec.param("conversationId", conversationId);
                    advisorSpec.advisors(new SimpleMessageChatMemoryAdvisor());
                })
                .call().content();
    }

    @GetMapping("/getOrderWithRetry")
    public OrderInfo getOrderWithRetry(@RequestParam(name = "userInput") String userInput) {
        int maxRetries = 3;
        int attempt = 0;
        String lastError = "";

        while (attempt < maxRetries) {
            try {
                // 构造 Prompt，如果是重试，就把错误信息带上
                String promptText = "从文本提取订单：" + userInput;
                if (attempt > 0) {
                    promptText += "\n 上次解析失败，错误原因是：" + lastError + "。请务必返回纯 JSON。";
                }

                return chatClient.prompt()
                        .user(promptText)
                        .system("请从文本中提取信息。如果某项信息（如电话、姓名）不明确或缺失，请将该字段设为 null，不要尝试猜测。")
                        .options(ChatOptions.builder()
                                .temperature(0.0)
                                .build())
                        .call()
                        .entity(OrderInfo.class); // 尝试解析

            } catch (Exception e) {
                attempt++;
                lastError = e.getMessage();
                if (attempt >= maxRetries) {
                    throw new RuntimeException("AI 多次尝试后仍无法生成正确的 JSON: " + e.getMessage());
                }
            }
        }
        return null;
    }


}

