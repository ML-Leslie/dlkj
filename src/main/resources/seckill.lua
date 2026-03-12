--- 优惠券 ID
local voucherId = ARGV[1]
--- 用户 ID
local userId = ARGV[2]
--- 库存 key
local stockKey = 'seckill:stock:' .. voucherId
--- 订单 key
local orderKey = 'seckill:order:' .. voucherId


-- 库存存在，继续处理
local stock = tonumber(redis.call("get", stockKey))
if(stock <= 0 ) then
    -- 库存不足，返回 1
    return 1
end
-- 库存充足，判断是否已经下单
if(redis.call("sismember", orderKey, userId) == 1) then
    -- 已经下单，返回 2
    return 2
end
-- 没有下单，扣库存
redis.call("incrby", stockKey, -1)
-- 记录用户下单信息
redis.call("sadd", orderKey, userId)
-- 下单成功，返回 0
return 0