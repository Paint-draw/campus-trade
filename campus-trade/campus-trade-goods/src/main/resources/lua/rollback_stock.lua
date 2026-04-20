-- Redis + Lua 原子性库存回滚脚本
-- 用于订单取消时恢复库存
-- KEYS[1]: 库存key (goods:stock:{goodsId})
-- KEYS[2]: 订单ID key
-- ARGV[1]: 回滚数量
-- ARGV[2]: 订单ID

-- 1. 检查是否有扣减记录
local orderKey = KEYS[2]
if redis.call('EXISTS', orderKey) == 0 then
    -- 没有扣减记录，不需要回滚
    return -1
end

-- 2. 删除扣减记录
redis.call('DEL', orderKey)

-- 3. 恢复库存
redis.call('INCRBY', KEYS[1], ARGV[1])

-- 4. 返回恢复后的库存
return redis.call('GET', KEYS[1])
