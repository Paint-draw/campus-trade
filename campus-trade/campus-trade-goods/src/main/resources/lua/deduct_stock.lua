-- Redis + Lua 原子性库存扣减脚本
-- KEYS[1]: 库存key (goods:stock:{goodsId})
-- KEYS[2]: 订单ID key (用于记录扣减记录，防止重复扣减)
-- ARGV[1]: 扣减数量
-- ARGV[2]: 订单ID
-- ARGV[3]: 用户ID

-- 1. 检查库存是否足够
local stock = tonumber(redis.call('GET', KEYS[1]) or "0")
local deduct = tonumber(ARGV[1])

if stock < deduct then
    -- 库存不足
    return -1
end

-- 2. 检查是否已经扣减过（防止重复扣减）
local orderKey = KEYS[2]
if redis.call('EXISTS', orderKey) == 1 then
    -- 已经扣减过
    return -2
end

-- 3. 执行扣减
redis.call('DECRBY', KEYS[1], deduct)

-- 4. 记录扣减记录（设置过期时间24小时）
redis.call('SET', orderKey, ARGV[2] .. ":" .. ARGV[3], 'EX', 86400)

-- 5. 返回剩余库存
return redis.call('GET', KEYS[1])
