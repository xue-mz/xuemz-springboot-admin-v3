package cn.xuemz.config;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

/**
 * 设置全局数据转换
 * 1、 日期类型统一为“yyyy-MM-dd HH:mm:ss”格式
 * 2、 设置时区为上海时区（GMT+8）
 * 3、 js中Number最多显示15位，导致long类型的id精度丢失，这里统一转为string
 *
 * @author xue_mz
 */
@Configuration
public class JacksonConfig {

    private final ToStringSerializer STRING_SERIALIZER = ToStringSerializer.instance;
    private final String DATA_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private final TimeZone TIMEZONE = TimeZone.getTimeZone("GMT+8");

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer builderCustomizer() {
        return jacksonObjectMapperBuilder -> {
            //设置全局日期格式
            jacksonObjectMapperBuilder.simpleDateFormat(DATA_FORMAT);
            //设置全局日期时区
            jacksonObjectMapperBuilder.timeZone(TIMEZONE);
            // 全局转换 long/Long 为 String，解决 JS Number 精度丢失问题
            jacksonObjectMapperBuilder.serializerByType(Long.class, STRING_SERIALIZER);
            jacksonObjectMapperBuilder.serializerByType(long.class, STRING_SERIALIZER);
        };
    }
}
