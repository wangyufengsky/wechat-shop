package com.wangyufeng.wechatshop.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RequestIdFilterTest {

    @Test
    void keepsSafeRequestId() {
        assertThat(RequestIdFilter.resolveRequestId("client-request-0001"))
                .isEqualTo("client-request-0001");
    }

    @Test
    void replacesUnsafeRequestIdWithUlid() {
        assertThat(RequestIdFilter.resolveRequestId("bad header\nvalue"))
                .matches("[0-9A-HJKMNP-TV-Z]{26}");
    }
}
