package com.campus.goods.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.goods.entity.GoodsComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface GoodsCommentMapper extends BaseMapper<GoodsComment> {

    /** 增加回复数 */
    @Update("UPDATE tb_goods_comment SET reply_count = reply_count + 1 WHERE id = #{id}")
    void incrementReplyCount(Long id);
}
