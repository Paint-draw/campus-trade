-- 秒杀预扣脚本 — Redis 原子执行，0.1ms 延迟
-- KEYS[1]: goods:stock:{goodsId}       库存key
-- KEYS[2]: seckill:user:{goodsId}:{userId}  用户去重key
-- KEYS[3]: seckill:orders                   订单缓存list
-- ARGV[1]: 购买数量
-- ARGV[2]: userId
-- ARGV[3]: goodsId
-- ARGV[4]: 时间戳（用于list排序）
-- 返回: -3=库存key缺失 -2=已抢过 -1=库存不足 >=0=剩余库存

-- 1. 库存key存在性检查
if redis.call('EXISTS', KEYS[1]) == 0 then return -3 end

-- 2. 用户去重（一人一单）
if redis.call('EXISTS', KEYS[2]) == 1 then return -2 end

-- 3. 库存检查 + 扣减
local stock = tonumber(redis.call('GET', KEYS[1]))
if stock < tonumber(ARGV[1]) then return -1 end
redis.call('DECRBY', KEYS[1], tonumber(ARGV[1]))

-- 4. 记录用户（防重复抢，订单完成/取消时主动删除；24h过期兜底）
redis.call('SET', KEYS[2], ARGV[4], 'EX', 86400)

-- 5. 订单数据写入list，异步消费者处理
redis.call('LPUSH', KEYS[3], ARGV[2] .. ":" .. ARGV[3] .. ":" .. ARGV[4])

return tonumber(redis.call('GET', KEYS[1]))
