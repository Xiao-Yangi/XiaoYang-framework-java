package com.xiaoyang.commonredis.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.xiaoyang.commoncore.utils.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedisService {

    @Autowired
    private RedisTemplate redisTemplate;

    /**---------- 基本操作 ----------**/

    /**---------- string操作 ----------**/

    /**
     * 缓存string数据(将数据转为Json字符串存储)
     * @param key key
     * @param value value
     * @param <T>
     */
    public <T> void setCacheObject(final String key, final T value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 缓存string数据,并设置过期时间(将数据转为Json字符串存储)
     * @param key key
     * @param value value
     * @param timeout 过期时间
     * @param unit 时间单位
     * @param <T>
     */
    public <T> void setCacheObject(final String key, final T value, final long timeout, final TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * 缓存string数据,如果不存在则存储,存在则不存储(将数据转为Json字符串存储)
     * @param key key
     * @param value value
     * @return
     * @param <T>
     */
    public <T> Boolean setCacheObjectIfAbsent(final String key, final T value) {
        return redisTemplate.opsForValue().setIfAbsent(key, value);
    }

    /**
     * 缓存string数据,如果不存在则存储,存在则不存储,并设置过期时间(将数据转为Json字符串存储)
     * @param key key
     * @param value value
     * @param timeout 过期时间
     * @param unit  时间单位
     * @return
     * @param <T>
     */
    public <T> Boolean setCacheObjectIfAbsent(final String key, final T value, long timeout, TimeUnit unit) {
        return redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
    }

    /**
     * 获得缓存的数据（将缓存的数据反序列化为指定类型返回）
     * @param key key
     * @param clazz 对应数据的类
     * @return
     * @param <T>
     */
    public <T> T getCacheObject(final String key, Class<T> clazz) {
        Object o = redisTemplate.opsForValue().get(key);
        if (o == null) {
            return null;
        }
        // 将缓存的数据反序列化为指定类型返回
        return JsonUtil.string2Obj(JsonUtil.obj2String(o), clazz);
    }

    /**
     * 获得缓存的数据 （将缓存的数据反序列化为指定类型返回，支持复杂的泛型）
     * @param key
     * @param typeReference
     * @return
     * @param <T>
     */
    public <T> T getCacheObject(final String key, TypeReference<T> typeReference) {
        Object o = redisTemplate.opsForValue().get(key);
        if (o == null) {
            return null;
        }
        // 将缓存的数据反序列化为指定类型返回
        return JsonUtil.string2Obj(JsonUtil.obj2String(o), typeReference);
    }
}
