package com.campus.goods.service;

/**
 * 商品库存服务接口
 */
public interface GoodsStockService {

    /**
     * 初始化商品库存到Redis
     * @param goodsId 商品ID
     * @param stock 库存数量
     */
    void initStock(Long goodsId, Integer stock);

    /**
     * 扣减库存（使用Redis+Lua原子操作）
     * @param goodsId 商品ID
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param quantity 扣减数量
     * @return 剩余库存，-1表示库存不足，-2表示重复扣减
     */
    Long deductStock(Long goodsId, Long orderId, Long userId, Integer quantity);

    /**
     * 回滚库存（订单取消时）
     * @param goodsId 商品ID
     * @param orderId 订单ID
     * @param quantity 回滚数量
     * @return 恢复后的库存
     */
    Long rollbackStock(Long goodsId, Long orderId, Integer quantity);

    /**
     * 获取商品库存
     * @param goodsId 商品ID
     * @return 库存数量
     */
    Integer getStock(Long goodsId);

    /**
     * 同步库存到数据库
     * @param goodsId 商品ID
     * @return 商品存在并完成同步返回 true；商品已删除返回 false
     */
    boolean syncStockToDb(Long goodsId);
}
