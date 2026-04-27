package com.campus.search.mq;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Canal数据同步消息�?
 * Canal监听MySQL binlog后发送的消息格式
 */
@Data
public class CanalMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 数据库名�?*/
    private String database;

    /** 表名 */
    private String table;

    /** 操作类型: INSERT/UPDATE/DELETE */
    private String type;

    /** 执行时间 */
    private Long es;

    /** 数据列表 */
    private List<Map<String, String>> data;

    /** 旧数据（UPDATE操作时） */
    private List<Map<String, String>> old;
}
