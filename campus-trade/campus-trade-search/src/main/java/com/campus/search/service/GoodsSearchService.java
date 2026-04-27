package com.campus.search.service;

import com.campus.search.dto.GoodsSearchDTO;
import com.campus.search.entity.GoodsDoc;
import com.campus.common.result.PageResult;

/**
 * 商品搜索服务接口
 */
public interface GoodsSearchService {

    /**
     * 添加商品到ES
     */
    void addGoods(GoodsDoc goodsDoc);

    /**
     * 更新ES中的商品
     */
    void updateGoods(GoodsDoc goodsDoc);

    /**
     * 从ES删除商品
     */
    void deleteGoods(Long goodsId);

    /**
     * 搜索商品
     */
    PageResult<GoodsDoc> searchGoods(GoodsSearchDTO searchDTO);

    /**
     * 根据ID获取商品
     */
    GoodsDoc getGoodsById(Long goodsId);
}
