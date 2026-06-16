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

    /** 同步点赞数 */
    @Update("UPDATE tb_goods_comment SET like_count = #{count} WHERE id = #{id}")
    void syncLikeCount(Long id, int count);

    /** 同步回复数 */
    @Update("UPDATE tb_goods_comment SET reply_count = #{count} WHERE id = #{id}")
    void syncReplyCount(Long id, int count);
}
