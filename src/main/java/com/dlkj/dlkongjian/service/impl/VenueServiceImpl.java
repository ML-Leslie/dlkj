package com.dlkj.dlkongjian.service.impl;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlkj.dlkongjian.dto.RedisDataDTO;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.Venue;
import com.dlkj.dlkongjian.mapper.VenueMapper;
import com.dlkj.dlkongjian.service.IVenueService;
import com.dlkj.dlkongjian.utils.RedisConstants;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

@Service
public class VenueServiceImpl extends ServiceImpl<VenueMapper, Venue> implements IVenueService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 根据id查询场地信息（缓存穿透）
     * @param id
     * @return
     */
    @Override
    public Result getVenueById(Long id) {
        // 查询 Redis 缓存
        // Venue venue = queryWithPassThrough(id);
        Venue venue = queryWithLogicalExpire(id);
        if(venue == null) {
            return Result.fail("场地不存在");
        }
        return Result.ok(venue);
    }

    private Venue queryWithPassThrough(Long id) {
        while(true) {
            // 从 Redis 查询
            String venueJson = stringRedisTemplate.opsForValue().get(RedisConstants.CACHE_VENUE_KEY + id);

            if(StrUtil.isNotBlank(venueJson)) {
                return JSONUtil.toBean(venueJson, Venue.class);
            }
            if(venueJson != null) {
                // 说明 Redis 中存在空值，直接返回 null
                return null;
            }

            RLock lock = redissonClient.getLock(RedisConstants.CACHE_VENUE_KEY + id + ":lock");
            boolean isLockAcquired = false;
            try{
                if(lock.tryLock(0, 30, TimeUnit.SECONDS)) {
                    isLockAcquired = true;
                    // 再次查询 Redis，防止缓存击穿
                    venueJson = stringRedisTemplate.opsForValue().get(RedisConstants.CACHE_VENUE_KEY + id);
                    if(StrUtil.isNotBlank(venueJson)) {
                        return JSONUtil.toBean(venueJson, Venue.class);
                    }
                    if(venueJson != null) {
                        return null;
                    }
                    // 从数据库查询
                    Venue venue = getById(id);
                    if(venue == null) {
                        // 将空值写入 Redis，设置过期时间，防止缓存穿透
                        stringRedisTemplate.opsForValue().set(RedisConstants.CACHE_VENUE_KEY  + id, "", RedisConstants.CACHE_VENUE_TTL, TimeUnit.MINUTES);
                        return null;
                    }
                    // 将查询结果写入 Redis，设置过期时间
                    stringRedisTemplate.opsForValue().set(RedisConstants.CACHE_VENUE_KEY  + id, JSONUtil.toJsonStr(venue), RedisConstants.CACHE_VENUE_TTL, TimeUnit.MINUTES);
                    return venue;
                }else {
                    // 获取锁失败，等待一段时间后重试
                    Thread.sleep(50);
                }
            }
            catch(InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
            finally {
                if(isLockAcquired && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        }
    }

    private static final ExecutorService CACHE_REBUILD_EXECUTOR = Executors.newFixedThreadPool(10);

    private Venue queryWithLogicalExpire(Long id) {
        String key = RedisConstants.CACHE_VENUE_KEY + id;
        // Redis 查询
        String json = stringRedisTemplate.opsForValue().get(key);

        if (StrUtil.isBlank(json)) {
            return null; 
        }

        // 命中
        RedisDataDTO redisData = JSONUtil.toBean(json, RedisDataDTO.class);
        Venue venue = JSONUtil.toBean((JSONObject)redisData.getData(), Venue.class);
        LocalDateTime expireTime = redisData.getExpireTime();

        // 判断是否过期
        if (expireTime.isAfter(LocalDateTime.now())) {
            return venue;
        }

        // 已过期，尝试重建缓存
        // 获取互斥锁
        String lockKey = RedisConstants.CACHE_VENUE_KEY + id + ":lock";
        RLock lock = redissonClient.getLock(lockKey);
        boolean isLock = lock.tryLock(); 

        if (isLock) {
            // 成功获取锁，开启独立线程进行重建
            // （Double Check）
            String json_ = stringRedisTemplate.opsForValue().get(key);

            RedisDataDTO redisData_ = JSONUtil.toBean(json_, RedisDataDTO.class);
            Venue venue_ = JSONUtil.toBean((JSONObject)redisData_.getData(), Venue.class);
            LocalDateTime expireTime_ = redisData_.getExpireTime();

            if (expireTime_.isAfter(LocalDateTime.now())) {
                return venue_;
            }
            // 重建缓存
            CACHE_REBUILD_EXECUTOR.submit(() -> {
                try {
                    // 查询数据库并写入缓存
                    this.saveVenue2Redis(id, 1800L); // 假设过期时间设为 30 分钟
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    // 释放锁
                    if(lock.isHeldByCurrentThread()){
                        lock.unlock();
                    }
                }
            });
        }

        // 6. 无论是否抢到锁，都直接返回过期的旧数据
        return venue;
    }

    /**
     * 缓存预热/重建逻辑
     */
    public void saveVenue2Redis(Long id, Long expireSeconds) {
        // 查询数据库
        Venue venue = getById(id);
        // 封装逻辑过期时间
        RedisDataDTO redisData = new RedisDataDTO();
        redisData.setData(venue);
        redisData.setExpireTime(LocalDateTime.now().plusSeconds(expireSeconds));
        stringRedisTemplate.opsForValue().set(RedisConstants.CACHE_VENUE_KEY + id, JSONUtil.toJsonStr(redisData));
    }

    @Transactional
    @Override
    public Result updateVenue(Venue venue) {
        if(venue == null || venue.getId() == null) {
            return Result.fail("场地信息不完整");
        }
        // 更新数据库
        boolean isSuccess = updateById(venue);
        if(isSuccess) {
            // 删除 Redis 缓存
            stringRedisTemplate.delete(RedisConstants.CACHE_VENUE_KEY + venue.getId());
        }
        return isSuccess ? Result.ok(venue.getId()) : Result.fail("更新场地失败");
    }
    
}
