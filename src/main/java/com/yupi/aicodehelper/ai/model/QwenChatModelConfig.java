package com.yupi.aicodehelper.ai.model;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 百炼 OpenAI 兼容端点配置。
 * 清单里的新模型（qwen4-max 等）只走兼容端点，原生 DashScope 端点会报 url error。
 */
@Configuration
@ConfigurationProperties(prefix = "app.ai-model")
@Data
public class QwenChatModelConfig {

    private String baseUrl;

    private String modelName;

    private String apiKey;

    @Resource
    private ChatModelListener chatModelListener;

    /**
     * 非流式对话模型。两个别名供 AiCodeHelper 与 AiCodeHelperServiceFactory 注入。
     */
    @Bean(name = {"qwenChatModel", "myQwenChatModel"})
    public ChatModel qwenChatModel() {
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .listeners(List.of(chatModelListener))
                .build();
    }

    /**
     * 流式对话模型，支撑打字机效果。
     */
    @Bean
    public StreamingChatModel qwenStreamingChatModel() {
        return OpenAiStreamingChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .listeners(List.of(chatModelListener))
                .build();
    }
}
