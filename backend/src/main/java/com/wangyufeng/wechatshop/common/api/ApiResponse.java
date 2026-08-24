package com.wangyufeng.wechatshop.common.api;

import org.jspecify.annotations.Nullable;

public record ApiResponse<T>(@Nullable T data, String requestId) {}
