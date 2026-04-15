package com.campus.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.goods.entity.Category;
import com.campus.goods.mapper.CategoryMapper;
import com.campus.goods.service.CategoryService;
import com.campus.goods.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<CategoryVO> listTree() {
        // 查询所有启用的分类，按sort排序
        List<Category> all = list(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort));
        
        // 直接转换为VO列表（不再需要树形结构）
        return all.stream()
                .map(c -> {
                    CategoryVO vo = new CategoryVO();
                    BeanUtil.copyProperties(c, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
