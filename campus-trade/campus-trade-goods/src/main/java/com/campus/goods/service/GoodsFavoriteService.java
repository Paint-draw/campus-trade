package com.campus.goods.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.result.PageResult;
import com.campus.goods.entity.GoodsFavorite;
import com.campus.goods.vo.GoodsVO;

public interface GoodsFavoriteService extends IService<GoodsFavorite> {

    /** 收藏商品 */
    void favorite(Long userId, Long goodsId);

    /** 取消收藏 */
    void unfavorite(Long userId, Long goodsId);

    /** 是否已收藏 */
    Boolean isFavorite(Long userId, Long goodsId);

    /** 我的收藏列表 */
    PageResult<GoodsVO> getMyFavorites(Long userId, Integer page, Integer size);

    /** 获取商品收藏数 */
    Long getFavoriteCount(Long goodsId);
}
