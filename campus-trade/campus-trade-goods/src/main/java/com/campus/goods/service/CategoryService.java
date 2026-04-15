package com.campus.goods.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.goods.entity.Category;
import com.campus.goods.vo.CategoryVO;

import java.util.List;

public interface CategoryService extends IService<Category> {

    List<CategoryVO> listTree();
}
