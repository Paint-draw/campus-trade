package com.campus.common.result;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果封装
 */
@Data
public class PageResult<T> implements Serializable {

    /** 当前页 */
    private Long current;
    /** 每页数量 */
    private Long size;
    /** 总记录数 */
    private Long total;
    /** 总页数 */
    private Long pages;
    /** 数据列表 */
    private List<T> records;

    public static <T> PageResult<T> of(Long current, Long size, Long total, List<T> records) {
        PageResult<T> page = new PageResult<>();
        page.setCurrent(current);
        page.setSize(size);
        page.setTotal(total);
        page.setPages(size > 0 ? (total + size - 1) / size : 0);
        page.setRecords(records);
        return page;
    }
}
