-- KEYS[1]: redisKey
-- ARGV[1]: threshold
local current = redis.call('INCR', KEYS[1])
if tonumber(current) >= tonumber(ARGV[1]) then
    redis.call('DEL', KEYS[1])
    return 1  -- 返回 1 表示达到阈值
end
return 0      -- 返回 0 表示未达到