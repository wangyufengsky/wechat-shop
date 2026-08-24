package com.wangyufeng.wechatshop.common.api;

import java.util.List;

public record PageData<T>(List<T> items, long total, int page, int pageSize) {

    public PageData {
        items = List.copyOf(items);
        if (total < 0 || page < 1 || pageSize < 1) {
            throw new IllegalArgumentException("分页参数必须为正数，total 不能为负数");
        }
    }
}
