package com.campus.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.admin.dto.FeaturedDTO;
import com.campus.admin.entity.FeaturedGoods;

import java.util.List;

public interface FeaturedGoodsService extends IService<FeaturedGoods> {

    /** 添加精选商品 */
    void addFeatured(FeaturedDTO dto);

    /** 移除精选 */
    void removeFeatured(Long id);

    /** 按商品ID取消精选 */
    void removeByGoodsId(Long goodsId);

    /** 精选列表 */
    List<FeaturedGoods> listActive();
}
