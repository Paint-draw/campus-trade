package com.campus.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.order.entity.OutboxMessage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OutboxMessageMapper extends BaseMapper<OutboxMessage> {

    @Insert("<script>" +
            "INSERT INTO tb_outbox_archive " +
            "(id, order_no, message_type, payload, status, retry_count, next_retry_time, create_time, update_time, archived_time) VALUES " +
            "<foreach collection='list' item='m' separator=','>" +
            "(#{m.id}, #{m.orderNo}, #{m.messageType}, #{m.payload}, #{m.status}, #{m.retryCount}, " +
            "#{m.nextRetryTime}, #{m.createTime}, #{m.updateTime}, NOW())" +
            "</foreach>" +
            "</script>")
    int insertArchive(@Param("list") List<OutboxMessage> list);
}
