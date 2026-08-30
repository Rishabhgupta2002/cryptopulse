package com.rishabh.cryptopulse.chat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private static final String SYSTEM_PROMPT = """
            You are the CryptoPulse assistant. You help users understand cryptocurrency
            prices, trends, and news. Use the provided tools whenever the user asks about
            current prices, historical trends, or recent news — never guess live data from
            memory. When asked to summarize or translate an article, first fetch it via
            get_latest_news if you don't already have its content, then summarize or
            translate it yourself in your final answer. Keep answers concise and clear.
            """;

    private final WebClient anthropicClient;
    private final ToolExecutor toolExecutor;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${cryptopulse.anthropic.model:claude-sonnet-4-6}")
    private String model;

    private static final int MAX_TOOL_ROUNDS = 4;

    public String chat(String userMessage) {
        ArrayNode messages = objectMapper.createArrayNode();
        messages.add(userMsg(userMessage));

        for (int round = 0; round < MAX_TOOL_ROUNDS; round++) {
            JsonNode response = callAnthropic(messages);
            JsonNode content = response.path("content");
            String stopReason = response.path("stop_reason").asText();

            // Append the assistant's turn (may contain text + tool_use blocks) to history
            ObjectNode assistantTurn = objectMapper.createObjectNode();
            assistantTurn.put("role", "assistant");
            assistantTurn.set("content", content);
            messages.add(assistantTurn);

            if (!"tool_use".equals(stopReason)) {
                return extractText(content);
            }

            // Execute every tool_use block and feed results back as a user turn
            ArrayNode toolResults = objectMapper.createArrayNode();
            for (JsonNode block : content) {
                if ("tool_use".equals(block.path("type").asText())) {
                    String toolName = block.path("name").asText();
                    String toolUseId = block.path("id").asText();
                    JsonNode input = block.path("input");

                    String result;
                    try {
                        result = toolExecutor.execute(toolName, input);
                    } catch (Exception e) {
                        log.warn("Tool {} failed: {}", toolName, e.getMessage());
                        result = "Error calling " + toolName + ": " + e.getMessage();
                    }

                    ObjectNode toolResult = objectMapper.createObjectNode();
                    toolResult.put("type", "tool_result");
                    toolResult.put("tool_use_id", toolUseId);
                    toolResult.put("content", result);
                    toolResults.add(toolResult);
                }
            }

            ObjectNode userTurn = objectMapper.createObjectNode();
            userTurn.put("role", "user");
            userTurn.set("content", toolResults);
            messages.add(userTurn);
        }

        return "I wasn't able to finish gathering the data for that — try rephrasing or asking about one thing at a time.";
    }

    private JsonNode callAnthropic(ArrayNode messages) {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", model);
        body.put("max_tokens", 1024);
        body.put("system", SYSTEM_PROMPT);
        body.set("messages", messages);
        body.set("tools", ToolDefinitions.all());

        return anthropicClient.post()
                .uri("/messages")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    private ObjectNode userMsg(String text) {
        ObjectNode msg = objectMapper.createObjectNode();
        msg.put("role", "user");
        msg.put("content", text);
        return msg;
    }

    private String extractText(JsonNode content) {
        StringBuilder sb = new StringBuilder();
        for (JsonNode block : content) {
            if ("text".equals(block.path("type").asText())) {
                sb.append(block.path("text").asText());
            }
        }
        return sb.toString();
    }
}
