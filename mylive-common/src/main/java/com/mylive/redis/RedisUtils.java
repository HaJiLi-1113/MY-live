package com.mylive.redis;


import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.slf4j.Logger;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Component("redisUtils")
public class RedisUtils<V> {

    @Resource
    private RedisTemplate<String, V> redisTemplate;

    private static final Logger logger = LoggerFactory.getLogger(RedisUtils.class);

    /**
     * 删除缓存
     *
     * @param key 可以传一个值 或多个
     */
    public void delete(String... key) {
        if (key != null && key.length > 0) {
            if (key.length == 1) {
                redisTemplate.delete(key[0]);
            } else {
                redisTemplate.delete((Collection<String>) CollectionUtils.arrayToList(key));
            }
        }
    }

    public V get(String key) {
        return key == null ? null : redisTemplate.opsForValue().get(key);
    }

    /**
     * 普通缓存放入
     *
     * @param key   键
     * @param value 值
     * @return true成功 false失败
     */
    public boolean set(String key, V value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            logger.error("设置redisKey:{},value:{}失败", key, value);
            return false;
        }
    }

    public boolean keyExists(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 普通缓存放入并设置时间
     *
     * @param key   键
     * @param value 值
     * @param time  时间(秒) time要大于0 如果time小于等于0 将设置无限期
     * @return true成功 false 失败
     */
    public boolean setex(String key, V value, long time) {
        try {
            if (time > 0) {
                redisTemplate.opsForValue().set(key, value, time, TimeUnit.MILLISECONDS);
            } else {
                set(key, value);
            }
            return true;
        } catch (Exception e) {
            logger.error("设置redisKey:{},value:{}失败", key, value);
            return false;
        }
    }

    public boolean expire(String key, long time) {
        try {
            if (time > 0) {
                redisTemplate.expire(key, time, TimeUnit.MILLISECONDS);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public List<V> getQueueList(String key) {
        return redisTemplate.opsForList().range(key, 0, -1);
    }


    public boolean lpush(String key, V value, Long time) {
        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                logger.warn("RedisTemplate或连接工厂为空，无法执行lpush操作，key: {}", key);
                return false;
            }
            redisTemplate.opsForList().leftPush(key, value);
            if (time != null && time > 0) {
                expire(key, time);
            }
            return true;
        } catch (IllegalStateException e) {
            if (e.getMessage() != null && e.getMessage().contains("was destroyed")) {
                logger.warn("Redis连接工厂已被销毁，无法执行lpush操作，key: {}", key);
                return false;
            }
            logger.error("执行lpush操作时发生IllegalStateException，key: {}", key, e);
            return false;
        } catch (Exception e) {
            logger.error("执行lpush操作时发生异常，key: {}", key, e);
            return false;
        }
    }

    public long remove(String key, Object value) {
        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                logger.warn("RedisTemplate或连接工厂为空，无法执行remove操作，key: {}", key);
                return 0;
            }
            Long remove = redisTemplate.opsForList().remove(key, 1, value);
            return remove;
        } catch (IllegalStateException e) {
            if (e.getMessage() != null && e.getMessage().contains("was destroyed")) {
                logger.warn("Redis连接工厂已被销毁，无法执行remove操作，key: {}", key);
                return 0;
            }
            logger.error("执行remove操作时发生IllegalStateException，key: {}", key, e);
            return 0;
        } catch (Exception e) {
            logger.error("执行remove操作时发生异常，key: {}", key, e);
            return 0;
        }
    }

    public boolean lpushAll(String key, List<V> values, long time) {
        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                logger.warn("RedisTemplate或连接工厂为空，无法执行lpushAll操作，key: {}", key);
                return false;
            }
            redisTemplate.opsForList().leftPushAll(key, values);
            if (time > 0) {
                expire(key, time);
            }
            return true;
        } catch (IllegalStateException e) {
            if (e.getMessage() != null && e.getMessage().contains("was destroyed")) {
                logger.warn("Redis连接工厂已被销毁，无法执行lpushAll操作，key: {}", key);
                return false;
            }
            logger.error("执行lpushAll操作时发生IllegalStateException，key: {}", key, e);
            return false;
        } catch (Exception e) {
            logger.error("执行lpushAll操作时发生异常，key: {}", key, e);
            return false;
        }
    }

    public V rpop(String key) {
        try {
            // 检查RedisTemplate和连接工厂状态
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                logger.warn("RedisTemplate或连接工厂为空，无法执行rpop操作，key: {}", key);
                return null;
            }
            
            return redisTemplate.opsForList().rightPop(key);
        } catch (IllegalStateException e) {
            // 处理连接工厂被销毁的异常
            if (e.getMessage() != null && e.getMessage().contains("was destroyed")) {
                logger.warn("Redis连接工厂已被销毁，无法执行rpop操作，key: {}", key);
                return null;
            }
            logger.error("执行rpop操作时发生IllegalStateException，key: {}", key, e);
            return null;
        } catch (Exception e) {
            logger.error("执行rpop操作时发生异常，key: {}", key, e);
            return null;
        }
    }

    public Long increment(String key) {
        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                logger.warn("RedisTemplate或连接工厂为空，无法执行increment操作，key: {}", key);
                return 0L;
            }
            Long count = redisTemplate.opsForValue().increment(key, 1);
            return count;
        } catch (IllegalStateException e) {
            if (e.getMessage() != null && e.getMessage().contains("was destroyed")) {
                logger.warn("Redis连接工厂已被销毁，无法执行increment操作，key: {}", key);
                return 0L;
            }
            logger.error("执行increment操作时发生IllegalStateException，key: {}", key, e);
            return 0L;
        } catch (Exception e) {
            logger.error("执行increment操作时发生异常，key: {}", key, e);
            return 0L;
        }
    }

    public Long incrementex(String key, long milliseconds) {
        Long count = redisTemplate.opsForValue().increment(key, 1);
        if (count == 1) {
            //设置过期时间1天
            expire(key, milliseconds);
        }
        return count;
    }

    public Long decrement(String key) {
        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                logger.warn("RedisTemplate或连接工厂为空，无法执行decrement操作，key: {}", key);
                return 0L;
            }
            Long count = redisTemplate.opsForValue().increment(key, -1);
            if (count <= 0) {
                redisTemplate.delete(key);
            }
            logger.info("key:{},减少数量{}", key, count);
            return count;
        } catch (IllegalStateException e) {
            if (e.getMessage() != null && e.getMessage().contains("was destroyed")) {
                logger.warn("Redis连接工厂已被销毁，无法执行decrement操作，key: {}", key);
                return 0L;
            }
            logger.error("执行decrement操作时发生IllegalStateException，key: {}", key, e);
            return 0L;
        } catch (Exception e) {
            logger.error("执行decrement操作时发生异常，key: {}", key, e);
            return 0L;
        }
    }


    public Set<String> getByKeyPrefix(String keyPrifix) {
        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                logger.warn("RedisTemplate或连接工厂为空，无法执行getByKeyPrefix操作，prefix: {}", keyPrifix);
                return Collections.emptySet();
            }
            Set<String> keyList = redisTemplate.keys(keyPrifix + "*");
            return keyList != null ? keyList : Collections.emptySet();
        } catch (IllegalStateException e) {
            if (e.getMessage() != null && e.getMessage().contains("was destroyed")) {
                logger.warn("Redis连接工厂已被销毁，无法执行getByKeyPrefix操作，prefix: {}", keyPrifix);
                return Collections.emptySet();
            }
            logger.error("执行getByKeyPrefix操作时发生IllegalStateException，prefix: {}", keyPrifix, e);
            return Collections.emptySet();
        } catch (Exception e) {
            logger.error("执行getByKeyPrefix操作时发生异常，prefix: {}", keyPrifix, e);
            return Collections.emptySet();
        }
    }


    public Map<String, V> getBatch(String keyPrifix) {
        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                logger.warn("RedisTemplate或连接工厂为空，无法执行getBatch操作，prefix: {}", keyPrifix);
                return Collections.emptyMap();
            }
            Set<String> keySet = redisTemplate.keys(keyPrifix + "*");
            if (keySet == null || keySet.isEmpty()) {
                return Collections.emptyMap();
            }
            List<String> keyList = new ArrayList<>(keySet);
            List<V> keyValueList = redisTemplate.opsForValue().multiGet(keyList);
            if (keyValueList == null || keyValueList.isEmpty()) {
                return Collections.emptyMap();
            }
            Map<String, V> resultMap = keyList.stream()
                .filter(key -> keyList.indexOf(key) < keyValueList.size())
                .collect(Collectors.toMap(key -> key, value -> keyValueList.get(keyList.indexOf(value))));
            return resultMap;
        } catch (IllegalStateException e) {
            if (e.getMessage() != null && e.getMessage().contains("was destroyed")) {
                logger.warn("Redis连接工厂已被销毁，无法执行getBatch操作，prefix: {}", keyPrifix);
                return Collections.emptyMap();
            }
            logger.error("执行getBatch操作时发生IllegalStateException，prefix: {}", keyPrifix, e);
            return Collections.emptyMap();
        } catch (Exception e) {
            logger.error("执行getBatch操作时发生异常，prefix: {}", keyPrifix, e);
            return Collections.emptyMap();
        }
    }

    public void zaddCount(String key, V v) {
        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                logger.warn("RedisTemplate或连接工厂为空，无法执行zaddCount操作，key: {}", key);
                return;
            }
            redisTemplate.opsForZSet().incrementScore(key, v, 1);
        } catch (IllegalStateException e) {
            if (e.getMessage() != null && e.getMessage().contains("was destroyed")) {
                logger.warn("Redis连接工厂已被销毁，无法执行zaddCount操作，key: {}", key);
                return;
            }
            logger.error("执行zaddCount操作时发生IllegalStateException，key: {}", key, e);
        } catch (Exception e) {
            logger.error("执行zaddCount操作时发生异常，key: {}", key, e);
        }
    }


    public List<V> getZSetList(String key, Integer count) {
        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                logger.warn("RedisTemplate或连接工厂为空，无法执行getZSetList操作，key: {}", key);
                return Collections.emptyList();
            }
            Set<V> topElements = redisTemplate.opsForZSet().reverseRange(key, 0, count);
            if (topElements == null) {
                return Collections.emptyList();
            }
            List<V> list = new ArrayList<>(topElements);
            return list;
        } catch (IllegalStateException e) {
            if (e.getMessage() != null && e.getMessage().contains("was destroyed")) {
                logger.warn("Redis连接工厂已被销毁，无法执行getZSetList操作，key: {}", key);
                return Collections.emptyList();
            }
            logger.error("执行getZSetList操作时发生IllegalStateException，key: {}", key, e);
            return Collections.emptyList();
        } catch (Exception e) {
            logger.error("执行getZSetList操作时发生异常，key: {}", key, e);
            return Collections.emptyList();
        }
    }

}
