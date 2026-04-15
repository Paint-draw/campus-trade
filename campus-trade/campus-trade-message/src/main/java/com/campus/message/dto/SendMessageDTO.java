package com.campus.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SendMessageDTO {

    @NotNull(message = "接收者不能为空")
    private Long receiverId;

    @NotBlank(message = "消息内容不能为空")
    private String content;

    /** TEXT / IMAGE */
    private String type = "TEXT";

    /** 关联商品ID（可选） */
    private Long goodsId;
}
