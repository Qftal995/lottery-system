package com.example.lotterysystem.common.utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import java.util.Collection;


@Configuration
public class RedisUtil {

    private static final Logger logger = LoggerFactory.getLogger(RedisUtil.class);


    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public boolean set(String key, String value) {
        try {
            stringRedisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            logger.error("RedisUtil error,set({},{})",key,value, e);
           return false;

        }
    }
    public String get(String key) {
        try {
            return StringUtils.hasText( key)
                    ?stringRedisTemplate.opsForValue().get(key)
                    :null;
        } catch (Exception e) {
            logger.error("RedisUtil error,get({})",key, e);
            return null;
        }
    }
    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key   缓存的键值
     * @param value 缓存的值
     * @param time  时间 单位：秒
     * @return  true or false
     */
    public boolean set(String key, String value, long time)  {
        try {
            stringRedisTemplate.opsForValue().set(key, value, time);
            return true;
        } catch (Exception e) {
            logger.error("RedisUtil error,set({},{},{})",key,value,time, e);
            return false;
        }
    }

    public boolean del(String...key){
        try {
            if(key!=null && key.length>0){
                if(key.length==1){
                    stringRedisTemplate.delete(key[0]);
                }else {
                    stringRedisTemplate.delete(
                            (Collection<String>) CollectionUtils.arrayToList(key));
                }
            }
            return true;
        }catch (Exception e){
            logger.error("RedisUtil error,del({})",key, e);
            return false;
        }
    }

    /**
     * 判断key是否存在
     * @param key
     * @return
     */
    public boolean hasKey(String key){
        try {
            return stringRedisTemplate.hasKey(key)
                    ?stringRedisTemplate.hasKey(key)
                    :false;
        } catch (Exception e) {
            logger.error("RedisUtil error,hasKey({})",key, e);
            return false;
        }
    }
}
