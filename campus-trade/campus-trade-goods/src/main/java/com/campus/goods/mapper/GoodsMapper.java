package com.campus.goods.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.goods.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {

    /** 直接 MySQL +1（已废弃，改为 Redis INCR，保留用于补偿兜底） */
    @Deprecated
    @Update("UPDATE tb_goods SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(Long id);

    /** Redis 浏览数同步到 MySQL */
    @Update("UPDATE tb_goods SET view_count = #{count} WHERE id = #{id}")
    void syncViewCount(Long id, int count);

    /** Redis 售出数同步到 MySQL */
    @Update("UPDATE tb_goods SET sold_count = #{count} WHERE id = #{id}")
    void syncSoldCount(Long id, int count);

    @Update("UPDATE tb_goods SET status = 0 WHERE id = #{id} AND status = 1")
    void autoOffShelf(Long id);
}
