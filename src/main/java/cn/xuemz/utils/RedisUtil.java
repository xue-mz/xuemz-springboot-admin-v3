package cn.xuemz.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * redis工具类
 *
 * @author xmz
 */
@Slf4j
@Component
public class RedisUtil {

    private static final long SCAN_COUNT = 500;

    @Resource(name = "commonRedisTemplate")
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 判断 key 是否存在
     *
     * @param key 键
     * @return true 存在 false 不存在
     */
    public boolean hasKey(String key) {
        if (key == null) {
            return false;
        }
        return Boolean.TRUE.equals(execute(() -> redisTemplate.hasKey(key), false));
    }

    /**
     * 判断 list 类型 key 是否存在且非空
     *
     * @param key 键
     * @return true 存在 false 不存在
     */
    public boolean hasListKey(String key) {
        if (key == null) {
            return false;
        }
        Long size = execute(() -> redisTemplate.opsForList().size(key), null);
        return size != null && size > 0;
    }

    /**
     * 判断 set 类型 key 是否存在且非空
     *
     * @param key 键
     * @return true 存在 false 不存在
     */
    public boolean hasSetKey(String key) {
        if (key == null) {
            return false;
        }
        Long size = execute(() -> redisTemplate.opsForSet().size(key), null);
        return size != null && size > 0;
    }

    /**
     * 根据 key 获取过期时间
     *
     * @param key 键，不能为 null
     * @return 时间(秒)，返回 0 代表永久有效，-1 表示 key 不存在或异常
     */
    public long getExpire(String key) {
        if (key == null) {
            return -1;
        }
        Long expire = execute(() -> redisTemplate.getExpire(key, TimeUnit.SECONDS), null);
        return expire == null ? -1 : expire;
    }

    /**
     * 指定缓存失效时间
     *
     * @param key  键
     * @param time 时间(秒)
     * @return 是否成功
     */
    public boolean expire(String key, long time) {
        if (key == null) {
            return false;
        }
        if (time <= 0) {
            return true;
        }
        return Boolean.TRUE.equals(execute(() -> redisTemplate.expire(key, time, TimeUnit.SECONDS), false));
    }

    /**
     * 自增计数
     *
     * @param key 键
     * @return 自增后的值
     */
    public long increment(String key) {
        if (key == null) {
            return 0;
        }
        Long value = execute(() -> redisTemplate.opsForValue().increment(key), null);
        return value == null ? 0 : value;
    }

    /**
     * 普通缓存获取
     *
     * @param key 键
     * @return 值
     */
    public Object get(String key) {
        if (key == null) {
            return null;
        }
        return execute(() -> redisTemplate.opsForValue().get(key), null);
    }

    /**
     * list 缓存获取
     *
     * @param key 键
     * @return 值列表
     */
    public List<Object> getList(String key) {
        if (key == null) {
            return null;
        }
        return execute(() -> redisTemplate.opsForList().range(key, 0, -1), null);
    }

    /**
     * 普通缓存放入
     *
     * @param key   键
     * @param value 值
     */
    public void set(String key, Object value) {
        if (key == null) {
            return;
        }
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 普通缓存放入并设置时间
     *
     * @param key   键
     * @param value 值
     * @param time  时间(秒)，time 大于 0 时设置过期时间，否则永久有效
     */
    public void set(String key, Object value, long time) {
        if (key == null) {
            return;
        }
        if (time > 0) {
            redisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
        } else {
            set(key, value);
        }
    }

    /**
     * list 缓存放入
     *
     * @param key    键
     * @param value1 值
     * @param value2 值
     * @return true 成功 false 失败
     */
    public boolean setList(String key, Object value1, Object value2) {
        if (key == null) {
            return false;
        }
        return Boolean.TRUE.equals(execute(() -> {
            redisTemplate.opsForList().leftPushAll(key, value1, value2);
            return true;
        }, false));
    }

    /**
     * set 添加成员并设置过期时间
     *
     * @param key   键
     * @param value 值
     * @param time  时间(秒)，time 大于 0 时设置过期时间
     */
    public void sAdd(String key, Object value, long time) {
        if (key == null || value == null) {
            return;
        }
        execute(() -> {
            redisTemplate.opsForSet().add(key, value);
            if (time > 0) {
                redisTemplate.expire(key, time, TimeUnit.SECONDS);
            }
            return true;
        }, false);
    }

    /**
     * set 获取全部成员
     *
     * @param key 键
     * @return 成员集合
     */
    public Set<Object> sMembers(String key) {
        if (key == null) {
            return Collections.emptySet();
        }
        Set<Object> members = execute(() -> redisTemplate.opsForSet().members(key), null);
        return members == null ? Collections.emptySet() : members;
    }

    /**
     * set 移除成员
     *
     * @param key   键
     * @param value 值
     */
    public void sRem(String key, Object value) {
        if (key == null || value == null) {
            return;
        }
        execute(() -> redisTemplate.opsForSet().remove(key, value), 0L);
    }

    /**
     * 删除缓存
     *
     * @param key 键
     */
    public void del(String key) {
        if (key == null) {
            return;
        }
        execute(() -> redisTemplate.delete(key), false);
    }

    /**
     * 按前缀批量删除缓存
     *
     * @param cacheKey 键前缀
     */
    public void delKeysByCacheKey(String cacheKey) {
        Set<String> keys = fuzzySearchKeys(cacheKey);
        if (!CollectionUtils.isEmpty(keys)) {
            redisTemplate.delete(keys);
        }
    }

    /**
     * 模糊查询键
     *
     * @param cacheKey 键前缀
     * @return 匹配的 key 集合
     */
    public Set<String> fuzzySearchKeys(String cacheKey) {
        if (cacheKey == null) {
            return Collections.emptySet();
        }
        return execute(() -> scanKeys(cacheKey + "*"), Collections.emptySet());
    }

    private Set<String> scanKeys(String pattern) {
        Set<String> keys = redisTemplate.execute((RedisCallback<Set<String>>) connection -> {
            try {
                return scanKeysOnConnection(connection, pattern);
            } catch (IOException e) {
                log.warn("Redis scan 失败", e);
                return Collections.emptySet();
            }
        });
        return keys == null ? Collections.emptySet() : keys;
    }

    private Set<String> scanKeysOnConnection(RedisConnection connection, String pattern) throws IOException {
        Set<String> result = new HashSet<>();
        ScanOptions options = ScanOptions.scanOptions().match(pattern).count(SCAN_COUNT).build();
        RedisSerializer<String> keySerializer = redisTemplate.getStringSerializer();
        try (Cursor<byte[]> cursor = connection.scan(options)) {
            while (cursor.hasNext()) {
                result.add(keySerializer.deserialize(cursor.next()));
            }
        }
        return result;
    }

    private <T> T execute(Supplier<T> action, T defaultValue) {
        try {
            return action.get();
        } catch (Exception e) {
            log.error("Redis 操作异常", e);
            return defaultValue;
        }
    }

}
