package com.rishabh.cryptopulse.chat;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tool schemas passed to the Anthropic Messages API so the model can decide
 * when to pull live crypto/news data instead of guessing from its own
 * training data. This is the core "AI engineering" piece of the project:
 * the model plans which tool(s) to call, we execute them, and feed the
 * results back for a grounded final answer.
 */
public class ToolDefinitions {

    public static ArrayNode all() {
        JsonNodeFactory f = JsonNodeFactory.instance;
        ArrayNode tools = f.arrayNode();

        tools.add(tool("get_crypto_price",
                "Get the current USD price, 24h % change, and market cap for a cryptocurrency.",
                props -> props.set("coin_id", param("The CoinGecko coin id, e.g. 'bitcoin', 'ethereum'."))));

        tools.add(tool("get_crypto_trend",
                "Get historical USD price trend for a cryptocurrency over a number of days.",
                props -> {
                    props.set("coin_id", param("The CoinGecko coin id, e.g. 'bitcoin'."));
                    props.set("days", param("Number of days of history to fetch, e.g. 7, 30, 90."));
                }));

        tools.add(tool("get_latest_news",
                "Get the latest news articles matching a search query (e.g. a coin name or 'crypto regulation').",
                props -> props.set("query", param("Search keywords for the news query."))));

        tools.add(tool("summarize_text",
                "Summarize a piece of text (e.g. a news article) in a few sentences.",
                props -> props.set("text", param("The text to summarize."))));

        tools.add(tool("translate_text",
                "Translate a piece of text into a target language.",
                props -> {
                    props.set("text", param("The text to translate."));
                    props.set("target_language", param("The language to translate into, e.g. 'Hindi', 'Spanish'."));
                }));

        return tools;
    }

    private static ObjectNode tool(String name, String description, java.util.function.Consumer<ObjectNode> propsBuilder) {
        JsonNodeFactory f = JsonNodeFactory.instance;
        ObjectNode t = f.objectNode();
        t.put("name", name);
        t.put("description", description);

        ObjectNode schema = f.objectNode();
        schema.put("type", "object");
        ObjectNode props = f.objectNode();
        propsBuilder.accept(props);
        schema.set("properties", props);

        t.set("input_schema", schema);
        return t;
    }

    private static ObjectNode param(String description) {
        JsonNodeFactory f = JsonNodeFactory.instance;
        ObjectNode p = f.objectNode();
        p.put("type", "string");
        p.put("description", description);
        return p;
    }
}
