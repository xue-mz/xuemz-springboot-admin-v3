package cn.xuemz.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.TimeZone;

/**
 * 字符串转换工具类
 *
 * @author xue_mz
 */
@Slf4j
public final class StringConvertUtils {

    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    private static final ObjectMapper SNAKE_CASE_MAPPER = createSnakeCaseMapper();

    private StringConvertUtils() {
    }

    private static ObjectMapper createSnakeCaseMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setPropertyNamingStrategy(PropertyNamingStrategy.SNAKE_CASE);
        mapper.setDateFormat(new SimpleDateFormat(DATE_FORMAT));
        mapper.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        SimpleModule module = new SimpleModule();
        module.addSerializer(Long.class, ToStringSerializer.instance);
        module.addSerializer(Long.TYPE, ToStringSerializer.instance);
        mapper.registerModule(module);
        return mapper;
    }

    /**
     * 驼峰转下划线
     *
     * @param object 对象
     * @return 下划线 key 的 ObjectNode，转换失败或入参为 null 时返回 null
     */
    public static ObjectNode conversionUnderline(Object object) {
        if (object == null) {
            return null;
        }
        try {
            return (ObjectNode) SNAKE_CASE_MAPPER.readTree(SNAKE_CASE_MAPPER.writeValueAsString(object));
        } catch (Exception e) {
            log.warn("驼峰转下划线失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 批量驼峰转下划线
     *
     * @param object 集合对象
     * @return 下划线 key 的 ArrayNode，入参为 null 时返回 null
     */
    public static ArrayNode conversionUnderlineList(Object object) {
        if (object == null) {
            return null;
        }
        if (!(object instanceof Collection)) {
            log.warn("批量驼峰转下划线失败: 参数类型非 Collection, type={}", object.getClass().getName());
            return SNAKE_CASE_MAPPER.createArrayNode();
        }
        ArrayNode jsonArray = SNAKE_CASE_MAPPER.createArrayNode();
        for (Object obj : (Collection<?>) object) {
            ObjectNode item = conversionUnderline(obj);
            if (item != null) {
                jsonArray.add(item);
            }
        }
        return jsonArray;
    }
}
