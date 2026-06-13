-- Redis + Lua 原子性库存扣减脚本
-- KEYS[1]: 库存key (goods:stock:{goodsId})
-- KEYS[2]: 防重key (goods:stock:lock:{orderId})
-- ARGV[1]: 扣减数量
-- ARGV[2]: 订单ID
-- ARGV[3]: 用户ID
--
-- 返回值: -3=库存key不存在 -2=重复扣减 -1=库存不足 >=0=扣减后剩余库存

-- 0. 库存 key 不存在，返回 -3 让 Java 从 DB 初始化
if redis.call('EXISTS', KEYS[1]) == 0 then
    return -3
end

-- 1. 检查库存
local stock = tonumber(redis.call('GET', KEYS[1]))
local deduct = tonumber(ARGV[1])

if stock < deduct then
    return -1
end

-- 2. 防重复扣减
if redis.call('EXISTS', KEYS[2]) == 1 then
    return -2
end

-- 3. 扣减
redis.call('DECRBY', KEYS[1], deduct)
redis.call('SET', KEYS[2], ARGV[2] .. ":" .. ARGV[3], 'EX', 86400)

-- 4. 返回剩余库存
return redis.call('GET', KEYS[1])
