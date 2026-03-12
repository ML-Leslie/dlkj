package com.dlkj.dlkongjian.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class RedisDataDTO {
    private Object data; // 存储的实际数据
    private LocalDateTime expireTime; // 逻辑过期时间

}
