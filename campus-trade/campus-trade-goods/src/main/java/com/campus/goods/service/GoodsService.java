package com.campus.goods.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.result.PageResult;
import com.campus.goods.dto.GoodsPublishDTO;
import com.campus.goods.dto.GoodsQueryDTO;
import com.campus.goods.entity.Goods;
import com.campus.goods.vo.GoodsVO;

import java.util.List;
import java.util.Map;

public interface GoodsService extends IService<Goods> {

    Long publish(Long userId, GoodsPublishDTO dto);

    GoodsVO getGoodsDetail(Long goodsId);

    PageResult<GoodsVO> queryGoods(GoodsQueryDTO dto);

    PageResult<GoodsVO> getMyGoods(Long userId, Integer status, Integer page, Integer size);

    void updateGoods(Long userId, Long goodsId, GoodsPublishDTO dto);

    void offShelf(Long userId, Long goodsId);

    /** 管理员强制下架（不校验所有权） */
    void adminOffShelf(Long goodsId);

    void onShelf(Long userId, Long goodsId);

    void markSold(Long goodsId);

    /**
     * 预扣减库存（检查库存）
     * @param goodsId 商品ID
     * @return 库存数量
     */
    Integer checkStock(Long goodsId);

    /**
     * 自动下架商品（库存为0时）
     * @param goodsId 商品ID
     */
    void autoOffShelf(Long goodsId);

    /**
     * 获取所有商品数据（用于ES初始化）
     * @param status 商品状态
     * @return 商品数据列表
     */
    List<Map<String, Object>> getAllGoodsForES(Integer status);
}
