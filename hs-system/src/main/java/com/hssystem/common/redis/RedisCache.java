package com.hssystem.common.redis;

import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.BoundSetOperations;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.hssystem.common.constant.RedisConstants.REDIS_ASTERISK;
import static com.hssystem.common.constant.RedisConstants.REDIS_COLON;

/**
 * redis工具类
 *
 * @author xvmengwei
 */
@SuppressWarnings(value = {"unchecked", "rawtpeys"})
@Component
@Slf4j
public class RedisCache {

    @Resource
    public RedisTemplate redisTemplate;

    /**
     * 缓存对象，Integer、string、实体类等
     *
     * @param key   缓存键
     * @param value 值
     */
    public <T> void setCacheObject(final String key, final T value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 缓存对象、Integer、string、实体类等
     *
     * @param key      键
     * @param value    值
     * @param timeout  时间
     * @param timeUnit 时间颗粒度
     */
    public <T> void setCacheObject(final String key, final T value, final Integer timeout, final TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    /**
     * 设置缓存有效时间
     *
     * @param key      键
     * @param timeout  时间
     * @param timeUnit 时间类型
     * @return
     */
    public boolean expire(final String key, final long timeout, final TimeUnit timeUnit) {
        return redisTemplate.expire(key, timeout, timeUnit);
    }

    /**
     * 获取有效时间
     *
     * @param key 键
     * @return
     */
    public long getExpire(final String key) {
        return redisTemplate.getExpire(key);
    }

    /**
     * 获取对象
     *
     * @param key 值
     * @param <T>
     * @return
     */
    public <T> T getCacheObject(final String key) {
        ValueOperations<String, T> valueOperations = redisTemplate.opsForValue();
        return valueOperations.get(key);
    }

    /**
     * 根据前缀获取List数据
     * @param prefix
     * @return
     * @param <T>
     */
    public <T> List<T> getMultiCacheObject(final String prefix) {
        if (StringUtils.isEmpty(prefix))return new ArrayList<>();
        Collection<String> keys = this.keys(prefix.concat(REDIS_COLON).concat(REDIS_ASTERISK));
        ValueOperations<String, T> valueOperations = redisTemplate.opsForValue();
        return valueOperations.multiGet(keys);
    }

    /**
     * 判断key是否存在
     *
     * @param key
     * @return
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 删除基本对象
     *
     * @param key
     * @return
     */
    public boolean deleteObject(final String key) {
        if (StringUtils.isEmpty(key))return false;
        return redisTemplate.delete(key);
    }

    /**
     * 根据前缀删除对象
     * @param prefix
     * @return
     */
    public Long deleteObjects(final String prefix) {
        if (StringUtils.isEmpty(prefix))return null;
        Collection<String> keys = this.keys(prefix.concat(REDIS_COLON).concat(REDIS_ASTERISK));
        return redisTemplate.delete(keys);
    }

    /**
     * 删除集合对象
     *
     * @param collection
     * @return
     */
    public boolean deleteObject(final Collection collection) {
        return redisTemplate.delete(collection) > 0;
    }

    /**
     * 删除所有的数据
     */
    public Boolean deleteAll() {
        try {
            redisTemplate.getConnectionFactory().getConnection().flushAll();
            return true;
        }catch (Exception e){
            log.error("RedisCache deleteAll Exception",e);
            return false;
        }
    }


    /**
     * 缓存List数据
     *
     * @param key      键
     * @param dataList List数据
     * @return
     */
    public <T> long setCacheList(final String key, final List<T> dataList) {
        Long count = redisTemplate.opsForList().rightPushAll(key, dataList);
        return count == null ? 0 : count;
    }

    /**
     * 获取集合对象
     *
     * @param key 键
     * @param <T>
     * @return 集合数据
     */
    public <T> List<T> getCacheList(final String key) {
        return redisTemplate.opsForList().range(key, 0, -1);
    }

    /**
     * 缓存set
     *
     * @param key     键
     * @param dataSet 值
     * @param <T>
     * @return
     */
    public <T> BoundSetOperations<String, T> setCacheSet(final String key, final Set<T> dataSet) {
        BoundSetOperations<String, T> setOperations = redisTemplate.boundSetOps(key);
        Iterator<T> iterator = dataSet.iterator();
        while (iterator.hasNext()) {
            setOperations.add(iterator.next());
        }
        return setOperations;
    }

    /**
     * 获取缓存set
     *
     * @param key 键
     * @param <T>
     * @return
     */
    public <T> Set<T> getCacheSet(final String key) {
        return redisTemplate.opsForSet().members(key);
    }

    /**
     * 缓存Map
     *
     * @param key     键
     * @param dataMap 值
     */
    public <T> void setCacheMap(final String key, final Map<String, T> dataMap) {
        if (null != dataMap) {
            redisTemplate.opsForHash().putAll(key, dataMap);
        }
    }

    /**
     * 获取Map
     *
     * @param key 键
     * @return
     */
    public <T> Map<String, T> getCacheMap(final String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * Map中写入数据
     *
     * @param key   redis键
     * @param hKey  map键
     * @param value map值
     * @param <T>
     */
    public <T> void setCacheMapValue(final String key, final String hKey, final T value) {
        redisTemplate.opsForHash().put(key, hKey, value);
    }

    /**
     * 获取Map中的单条数据
     *
     * @param key  redis键
     * @param hKey map键
     * @return
     */
    public <T> T getCacheMapValue(final String key, final String hKey) {
        HashOperations<String, String, T> hashOperations = redisTemplate.opsForHash();
        return hashOperations.get(key, hKey);
    }

    /**
     * 获取Map中的多条数据
     *
     * @param key   redis键
     * @param hKeys map键
     * @return
     */
    public <T> List<T> getMultiCacheMapValue(final String key, final Collection<Object> hKeys) {
        return redisTemplate.opsForHash().multiGet(key, hKeys);
    }

    /**
     * 删除map中的某条数据
     *
     * @param key  redis键
     * @param hKey map键
     * @return
     */
    public boolean deleteCacheMapValue(final String key, final String hKey) {
        return redisTemplate.opsForHash().delete(key, hKey) > 0;
    }


    /**
     * 获取缓存的基本对象列表
     * @param prefix 字符串前缀
     * @return
     */
    public Collection<String> keys(final String prefix){
        return redisTemplate.keys(prefix);
    }


}
