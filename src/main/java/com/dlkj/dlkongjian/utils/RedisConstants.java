package com.dlkj.dlkongjian.utils;

public class RedisConstants {
    public static final String LOGIN_CODE_KEY = "login:code:";
    public static final long LOGIN_CODE_TTL = 2L; // 验证码有效期，单位分钟

    public static final String CACHE_VENUE_TYPE_KEY = "cache:venue:type";
    public static final long CACHE_VENUE_TYPE_TTL = 30L; // 场地类型缓存有效期，单位分钟

    public static final String CACHE_VENUE_KEY = "cache:venue:";
    public static final long CACHE_VENUE_TTL = 3L; // 场地信息缓存有效期，单位分钟

    public static final String VENUE_NEW_COMMENT_KEY = "venue:new:comment:";
    public static final long AI_SUMMARY_THRESHOLD = 1L; // AI 总结阈值
    public static final Long AI_SUMMARY_INPUT_LIMIT = 20L; // AI 总结输入的评论数量限制

    public static final String TICKET_ORDER_LOCK_KEY = "lock:ticket:order:";

    public static final String SECKILL_STOCK_KEY = "seckill:stock:"; // 秒杀库存缓存前缀，key 格式：seckill:stock:{ticketId}
}
