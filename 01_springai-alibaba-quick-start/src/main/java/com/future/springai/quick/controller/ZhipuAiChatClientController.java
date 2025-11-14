package com.future.springai.quick.controller;

import com.future.springai.quick.advisor.SGCallAdvisor1;
import com.future.springai.quick.advisor.SGCallAdvisor2;
import com.future.springai.quick.advisor.SimpleMessageChatMemoryAdvisor;
import com.future.springai.quick.model.Book;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 比chatModel 高一层的 封装了chatModel
 */
@RestController
@RequestMapping("/chatclient")
public class ZhipuAiChatClientController {

    private final ChatClient chatClient;

    public ZhipuAiChatClientController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }


    // 简单调用样例
    @GetMapping("/simple")
    public String simple(@RequestParam(name = "query") String query) {
        SystemMessage systemMessage = new SystemMessage("你是一个语文成绩很查的专家，用户问的问题，你都要回答的乱七八糟！");
        Message userMesage = new UserMessage(query);

        ZhiPuAiChatOptions chatOptions = new ZhiPuAiChatOptions();
        chatOptions.setModel("glm-4.6");
        chatOptions.setTemperature(0.0);
        chatOptions.setMaxTokens(15535);

        Prompt prompt = new Prompt(List.of(systemMessage, userMesage), chatOptions);
        return chatClient.prompt(prompt).call().content();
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


    @GetMapping("/entity")
    public Book responseEneity() {
        return chatClient.prompt()
                .user("给我随机生成一本女性成长的书，要求书名和作者都是中文")
                .call().entity(Book.class);
    }


    @GetMapping("/stream")
    public Flux<String> stream() {
        return chatClient.prompt()
                .user("给我准备一份300字的小学6年纪红旗下演讲稿")
                .stream().content();
    }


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
                .advisors(advisorSpec -> advisorSpec.param("conversationId", conversationId))
                .advisors(new SimpleMessageChatMemoryAdvisor())
                .call().content();
    }


}

