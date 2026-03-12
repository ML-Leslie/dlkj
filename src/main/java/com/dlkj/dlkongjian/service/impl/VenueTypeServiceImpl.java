package com.dlkj.dlkongjian.service.impl;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.VenueType;
import com.dlkj.dlkongjian.mapper.VenueTypeMapper;
import com.dlkj.dlkongjian.service.IVenueTypeService;
import com.dlkj.dlkongjian.utils.RedisConstants;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;

@Service
public class VenueTypeServiceImpl extends ServiceImpl<VenueTypeMapper, VenueType> implements IVenueTypeService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate; 

    @Autowired
    private RedissonClient redissonClient; 

    @Override
    public Result getVenueType() {
        // 从 Redis 中获取
        String shopTypeJson = stringRedisTemplate.opsForValue().get(RedisConstants.CACHE_VENUE_TYPE_KEY);

        // 命中：直接续期并返回
        if (StrUtil.isNotBlank(shopTypeJson)) {
            stringRedisTemplate.expire(RedisConstants.CACHE_VENUE_TYPE_KEY, RedisConstants.CACHE_VENUE_TYPE_TTL, TimeUnit.MINUTES);
            return Result.ok(JSONUtil.toList(shopTypeJson, VenueType.class));
        }

        // 未命中：尝试加锁同步
        RLock lock = redissonClient.getLock(RedisConstants.CACHE_VENUE_TYPE_KEY + ":lock");
        try {
            // 尝试加锁
            if (lock.tryLock(10, 30, TimeUnit.SECONDS)) {
                // 双重检查
                shopTypeJson = stringRedisTemplate.opsForValue().get(RedisConstants.CACHE_VENUE_TYPE_KEY);
                if (StrUtil.isNotBlank(shopTypeJson)) {
                    return Result.ok(JSONUtil.toList(shopTypeJson, VenueType.class));
                }

                // 查询数据库
                List<VenueType> venueTypeList = query().orderByAsc("sort").list();
                if (CollUtil.isEmpty(venueTypeList)) {
                    return Result.fail("没有场地类型");
                }

                // 写入 Redis
                stringRedisTemplate.opsForValue().set(
                    RedisConstants.CACHE_VENUE_TYPE_KEY, 
                    JSONUtil.toJsonStr(venueTypeList), 
                    RedisConstants.CACHE_VENUE_TYPE_TTL, 
                    TimeUnit.MINUTES
                );
                
                return Result.ok(venueTypeList);
            } else {
                // 获取锁失败，等待，重试
                Thread.sleep(100);
                return getVenueType(); 
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.fail("系统繁忙");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
        
    }
    
}
