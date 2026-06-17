package cn.xuemz.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 日志脱敏工具
 */
public final class LogDesensitizeUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String MASK = "******";

    private static final Set<String> SENSITIVE_FIELDS = new HashSet<>(Arrays.asList(
            "password", "oldpassword", "newpassword", "pwd", "token",
            "accesstoken", "refreshtoken", "authorization", "secret"
    ));

    private static final Set<String> SENSITIVE_HEADERS = new HashSet<>(Arrays.asList(
            "token", "authorization", "cookie", "x-access-token"
    ));

    private LogDesensitizeUtils() {
    }

    public static String maskHeader(String headerName, String headerValue) {
        return isSensitive(headerName, SENSITIVE_HEADERS) ? MASK : headerValue;
    }

    public static String maskForLog(Object object) {
        if (object == null) {
            return null;
        }
        try {
            String json = object instanceof String ? (String) object : MAPPER.writeValueAsString(object);
            return maskJsonString(json);
        } catch (Exception e) {
            return object.toString();
        }
    }

    public static String maskJsonString(String json) {
        if (json == null || json.isEmpty()) {
            return json;
        }
        try {
            JsonNode parsed = MAPPER.readTree(json);
            maskNode(parsed);
            return MAPPER.writeValueAsString(parsed);
        } catch (Exception e) {
            return json;
        }
    }

    private static void maskNode(JsonNode node) {
        if (node instanceof ObjectNode) {
            ObjectNode obj = (ObjectNode) node;
            Iterator<Map.Entry<String, JsonNode>> fields = obj.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                if (isSensitive(entry.getKey(), SENSITIVE_FIELDS)) {
                    obj.put(entry.getKey(), MASK);
                } else {
                    maskNode(entry.getValue());
                }
            }
        } else if (node instanceof ArrayNode) {
            ArrayNode array = (ArrayNode) node;
            for (JsonNode item : array) {
                maskNode(item);
            }
        }
    }

    private static boolean isSensitive(String name, Set<String> fields) {
        return name != null && fields.contains(name.toLowerCase(Locale.ROOT));
    }

}
