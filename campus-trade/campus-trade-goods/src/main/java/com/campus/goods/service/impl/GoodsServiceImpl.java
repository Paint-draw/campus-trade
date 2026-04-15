package com.campus.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.goods.dto.GoodsPublishDTO;
import com.campus.goods.dto.GoodsQueryDTO;
import com.campus.goods.entity.Category;
import com.campus.goods.entity.Goods;
import com.campus.goods.mapper.GoodsMapper;
import com.campus.goods.service.CategoryService;
import com.campus.goods.service.GoodsService;
import com.campus.goods.vo.GoodsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    private final CategoryService categoryService;

    private static final String[] CONDITION_DESC = {"", "全新", "几乎全新", "轻微使用痕迹", "明显使用痕迹", "有破损"};

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(Long userId, GoodsPublishDTO dto) {
        // 验证分类ID是否在1-7范围内
        if (!dto.isValidCategory()) {
            throw new BusinessException(400, "商品分类无效，请选择正确的分类");
        }
        
        Goods goods = new Goods();
        BeanUtil.copyProperties(dto, goods);
        goods.setUserId(userId);
        goods.setStatus(1);
        goods.setViewCount(0);
        save(goods);
        return goods.getId();
    }

    @Override
    public GoodsVO getGoodsDetail(Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) {
            throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        }
        // 异步增加浏览量
        baseMapper.incrementViewCount(goodsId);
        return convertToVO(goods);
    }

    @Override
    public PageResult<GoodsVO> queryGoods(GoodsQueryDTO dto) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<Goods>()
                .eq(Goods::getStatus, 1)
                .eq(dto.getCategoryId() != null, Goods::getCategoryId, dto.getCategoryId())
                .ge(dto.getMinPrice() != null, Goods::getPrice, dto.getMinPrice())
                .le(dto.getMaxPrice() != null, Goods::getPrice, dto.getMaxPrice())
                .eq(dto.getCondition() != null, Goods::getCondition, dto.getCondition())
                .like(StringUtils.hasText(dto.getKeyword()), Goods::getTitle, dto.getKeyword());

        if ("price".equals(dto.getSortField())) {
            wrapper.orderBy(true, "asc".equalsIgnoreCase(dto.getSortOrder()), Goods::getPrice);
        } else if ("viewCount".equals(dto.getSortField())) {
            wrapper.orderByDesc(Goods::getViewCount);
        } else {
            wrapper.orderByDesc(Goods::getCreateTime);
        }

        Page<Goods> page = page(new Page<>(dto.getPage(), dto.getSize()), wrapper);
        List<GoodsVO> records = page.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    public PageResult<GoodsVO> getMyGoods(Long userId, Integer page, Integer size) {
        Page<Goods> p = page(new Page<>(page, size),
                new LambdaQueryWrapper<Goods>()
                        .eq(Goods::getUserId, userId)
                        .orderByDesc(Goods::getCreateTime));
        List<GoodsVO> records = p.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGoods(Long userId, Long goodsId, GoodsPublishDTO dto) {
        Goods goods = getById(goodsId);
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        if (!goods.getUserId().equals(userId)) throw new BusinessException(ResultCode.GOODS_OWNER_NOT_MATCH);
        BeanUtil.copyProperties(dto, goods, true);
        updateById(goods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offShelf(Long userId, Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        if (!goods.getUserId().equals(userId)) throw new BusinessException(ResultCode.GOODS_OWNER_NOT_MATCH);
        goods.setStatus(0);
        updateById(goods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onShelf(Long userId, Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        if (!goods.getUserId().equals(userId)) throw new BusinessException(ResultCode.GOODS_OWNER_NOT_MATCH);
        goods.setStatus(1);
        updateById(goods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markSold(Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        goods.setStatus(2);
        updateById(goods);
    }

    private GoodsVO convertToVO(Goods goods) {
        GoodsVO vo = new GoodsVO();
        BeanUtil.copyProperties(goods, vo);
        if (StringUtils.hasText(goods.getImages())) {
            vo.setImageList(Arrays.asList(goods.getImages().split(",")));
        }
        if (goods.getCondition() != null && goods.getCondition() >= 1 && goods.getCondition() <= 5) {
            vo.setConditionDesc(CONDITION_DESC[goods.getCondition()]);
        }
        Category category = categoryService.getById(goods.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        return vo;
    }
}
