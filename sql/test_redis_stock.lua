-- ============================================
-- Redis库存功能测试脚本
-- 使用方法：在Redis客户端中逐步执行
-- ============================================

-- 1. 初始化库存（模拟商品上架）
SET goods:stock:1001 10
GET goods:stock:1001
-- 预期结果: "10"

-- 2. 模拟正常扣减（使用Lua脚本）
-- 在应用层调用，这里模拟结果
DECRBY goods:stock:1001 1
GET goods:stock:1001
-- 预期结果: "9"

-- 3. 模拟并发扣减（测试原子性）
-- 开启两个客户端同时执行
-- 客户端A: DECRBY goods:stock:1001 1
-- 客户端B: DECRBY goods:stock:1001 1
-- 最终结果应该是 7（如果初始是9）

-- 4. 测试库存不足
DECRBY goods:stock:1001 100
-- 应该失败或变为负数（实际应用中Lua脚本会阻止）

-- 5. 查看扣减记录
GET goods:stock:lock:ORDER_001
-- 预期结果: "ORDER_001:USER_001" 或 nil

-- 6. 模拟回滚
INCRBY goods:stock:1001 1
GET goods:stock:1001
-- 预期结果: 增加1

-- 7. 清理测试数据
DEL goods:stock:1001
DEL goods:stock:lock:ORDER_001

-- ============================================
-- Lua脚本测试（需要在应用层执行）
-- ============================================

-- 扣减脚本测试参数：
-- KEYS[1] = "goods:stock:1001"
-- KEYS[2] = "goods:stock:lock:ORDER_002"
-- ARGV[1] = "1"     (扣减数量)
-- ARGV[2] = "ORDER_002" (订单ID)
-- ARGV[3] = "USER_002" (用户ID)

-- 回滚脚本测试参数：
-- KEYS[1] = "goods:stock:1001"
-- KEYS[2] = "goods:stock:lock:ORDER_002"
-- ARGV[1] = "1"     (回滚数量)
-- ARGV[2] = "ORDER_002" (订单ID)

-- ============================================
-- 压力测试命令（使用redis-benchmark）
-- ============================================

-- 测试SET性能
-- redis-benchmark -h 192.168.62.134 -p 6379 -t set -n 100000 -c 100

-- 测试GET性能
-- redis-benchmark -h 192.168.62.134 -p 6379 -t get -n 100000 -c 100

-- ============================================
-- 监控命令
-- ============================================

-- 查看库存
GET goods:stock:1001

-- 查看所有库存key
KEYS goods:stock:*

-- 查看扣减记录
KEYS goods:stock:lock:*

-- 查看key的过期时间
TTL goods:stock:lock:ORDER_001

-- 统计key数量
DBSIZE
