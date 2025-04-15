package dev.alex6.bridget.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class NotionJsonUtils {
    public static ObjectNode buildRichText(String text) {
        return buildTextBlock(text, "rich_text");
    }

    public static ObjectNode buildTextBlock(String text, String type) {
        ObjectMapper mapper = JacksonUtils.createMapper();
        return mapper.createObjectNode()
                .set(type, mapper.createArrayNode()
                        .add(mapper.createObjectNode()
                                .set("text", mapper.createObjectNode()
                                        .put("content", text))));
    }
}
