package com.campus.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.constant.CommonConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.goods.entity.Category;
import com.campus.goods.entity.Goods;
import com.campus.goods.entity.GoodsFavorite;
import com.campus.goods.feign.UserFeignClient;
import com.campus.goods.mapper.GoodsFavoriteMapper;
import com.campus.goods.service.CategoryService;
import com.campus.goods.service.GoodsFavoriteService;
import com.campus.goods.service.GoodsService;
import com.campus.goods.service.GoodsStockService;
import com.campus.goods.vo.GoodsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsFavoriteServiceImpl extends ServiceImpl<GoodsFavoriteMapper, GoodsFavorite>
        implements GoodsFavoriteService {

    private final GoodsService goodsService;
    private final CategoryService categoryService;
    private final GoodsStockService goodsStockService;
    private final UserFeignClient userFeignClient;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String[] CONDITION_DESC = {"", "全新", "几乎全新", "轻微使用痕迹", "明显使用痕迹", "有破损"};

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void favorite(Long userId, Long goodsId) {
        Goods goods = goodsService.getById(goodsId);
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);

        // 查有效收藏（deleted=0）
        GoodsFavorite exist = getOne(new LambdaQueryWrapper<GoodsFavorite>()
                .eq(GoodsFavorite::getUserId, userId)
                .eq(GoodsFavorite::getGoodsId, goodsId)
                .eq(GoodsFavorite::getDeleted, 0)
                .last("LIMIT 1"));
        if (exist != null) throw new BusinessException(ResultCode.FAVORITE_ALREADY);

        // 查软删记录（deleted=1），有则恢复
        GoodsFavorite softDeleted = getOne(new LambdaQueryWrapper<GoodsFavorite>()
                .eq(GoodsFavorite::getUserId, userId)
                .eq(GoodsFavorite::getGoodsId, goodsId)
                .eq(GoodsFavorite::getDeleted, 1)
                .last("LIMIT 1"));
        if (softDeleted != null) {
            // 恢复软删记录
            update(new LambdaUpdateWrapper<GoodsFavorite>()
                    .eq(GoodsFavorite::getId, softDeleted.getId())
                    .set(GoodsFavorite::getDeleted, 0));
        } else {
            GoodsFavorite favorite = new GoodsFavorite();
            favorite.setUserId(userId);
            favorite.setGoodsId(goodsId);
            favorite.setDeleted(0);
            save(favorite);
        }

        // Redis
        redisTemplate.opsForValue().increment(CommonConstants.FAVORITE_COUNT_KEY + goodsId);
        redisTemplate.opsForSet().add(CommonConstants.USER_FAVORITE_KEY + userId, goodsId.toString());
        log.debug("收藏成功: userId={}, goodsId={}", userId, goodsId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfavorite(Long userId, Long goodsId) {
        GoodsFavorite exist = getOne(new LambdaQueryWrapper<GoodsFavorite>()
                .eq(GoodsFavorite::getUserId, userId)
                .eq(GoodsFavorite::getGoodsId, goodsId)
                .eq(GoodsFavorite::getDeleted, 0));
        if (exist == null) throw new BusinessException(ResultCode.FAVORITE_NOT_EXIST);

        // 手动设 deleted=1，不经过 @TableLogic
        update(new LambdaUpdateWrapper<GoodsFavorite>()
                .eq(GoodsFavorite::getId, exist.getId())
                .set(GoodsFavorite::getDeleted, 1));

        // Redis
        redisTemplate.opsForValue().decrement(CommonConstants.FAVORITE_COUNT_KEY + goodsId);
        redisTemplate.opsForSet().remove(CommonConstants.USER_FAVORITE_KEY + userId, goodsId.toString());
        log.debug("取消收藏: userId={}, goodsId={}", userId, goodsId);
    }

    @Override
    public Boolean isFavorite(Long userId, Long goodsId) {
        // 先查Redis
        String userFavKey = CommonConstants.USER_FAVORITE_KEY + userId;
        Boolean cached = redisTemplate.opsForSet().isMember(userFavKey, goodsId.toString());
        if (Boolean.TRUE.equals(cached) && redisTemplate.opsForSet().size(userFavKey) > 0) return true;

        // 回源MySQL（仅查deleted=0）
        long count = count(new LambdaQueryWrapper<GoodsFavorite>()
                .eq(GoodsFavorite::getUserId, userId)
                .eq(GoodsFavorite::getGoodsId, goodsId)
                .eq(GoodsFavorite::getDeleted, 0));
        return count > 0;
    }

    @Override
    public PageResult<GoodsVO> getMyFavorites(Long userId, Integer page, Integer size) {
        Page<GoodsFavorite> p = page(new Page<>(page, size),
                new LambdaQueryWrapper<GoodsFavorite>()
                        .eq(GoodsFavorite::getUserId, userId)
                        .eq(GoodsFavorite::getDeleted, 0)
                        .orderByDesc(GoodsFavorite::getCreateTime));

        if (p.getRecords().isEmpty()) {
            return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), Collections.emptyList());
        }

        List<Long> goodsIds = p.getRecords().stream()
                .map(GoodsFavorite::getGoodsId).distinct().collect(Collectors.toList());
        List<Goods> goodsList = goodsService.listByIds(goodsIds);
        Map<Long, Goods> goodsMap = goodsList.stream().collect(Collectors.toMap(Goods::getId, g -> g));

        List<GoodsVO> records = p.getRecords().stream()
                .filter(f -> goodsMap.containsKey(f.getGoodsId()))
                .map(f -> convertToVO(goodsMap.get(f.getGoodsId()), null))
                .collect(Collectors.toList());

        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    public Long getFavoriteCount(Long goodsId) {
        String countKey = CommonConstants.FAVORITE_COUNT_KEY + goodsId;
        Object cached = redisTemplate.opsForValue().get(countKey);
        if (cached != null) return Long.valueOf(cached.toString());

        long count = count(new LambdaQueryWrapper<GoodsFavorite>()
                .eq(GoodsFavorite::getGoodsId, goodsId)
                .eq(GoodsFavorite::getDeleted, 0));
        redisTemplate.opsForValue().set(countKey, count);
        return count;
    }

    private GoodsVO convertToVO(Goods goods, Map<Long, Category> categoryMap) {
        GoodsVO vo = new GoodsVO();
        BeanUtil.copyProperties(goods, vo);
        if (StringUtils.hasText(goods.getImages())) {
            vo.setImageList(Arrays.asList(goods.getImages().split(",")));
        }
        if (goods.getCondition() != null && goods.getCondition() >= 1 && goods.getCondition() <= 5) {
            vo.setConditionDesc(CONDITION_DESC[goods.getCondition()]);
        }

        if (categoryMap != null && categoryMap.containsKey(goods.getCategoryId())) {
            vo.setCategoryName(categoryMap.get(goods.getCategoryId()).getName());
        } else {
            Category cat = categoryService.getById(goods.getCategoryId());
            if (cat != null) vo.setCategoryName(cat.getName());
        }

        vo.setStock(goodsStockService.getStock(goods.getId()));

        try {
            var result = userFeignClient.getUserInfo(goods.getUserId());
            if (result != null && result.getData() != null) {
                Map<String, Object> userInfo = result.getData();
                vo.setSellerNickname((String) userInfo.get("nickname"));
                vo.setSellerAvatar((String) userInfo.get("avatar"));
                vo.setSellerSchool((String) userInfo.get("school"));
            }
        } catch (Exception e) {
            log.error("获取卖家信息失败: userId={}", goods.getUserId(), e);
        }
        return vo;
    }
}
