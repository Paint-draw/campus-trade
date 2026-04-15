package com.campus.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.message.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    @Update("UPDATE tb_message SET is_read = 1 WHERE session_id = #{sessionId} AND receiver_id = #{receiverId} AND is_read = 0")
    void markSessionRead(String sessionId, Long receiverId);
}
