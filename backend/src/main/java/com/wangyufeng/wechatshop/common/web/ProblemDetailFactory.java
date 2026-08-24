package com.wangyufeng.wechatshop.common.web;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

@Component
public final class ProblemDetailFactory {

    private static final String TYPE_BASE = "https://api.wechat-shop.invalid/problems/";

    public ProblemDetail create(
            HttpStatus status,
            String code,
            String title,
            String detail,
            boolean retryable,
            HttpServletRequest request,
            List<FieldErrorDetail> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create(TYPE_BASE + code.toLowerCase(Locale.ROOT).replace('_', '-')));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("code", code);
        problem.setProperty("requestId", requestId(request));
        problem.setProperty("retryable", retryable);
        problem.setProperty("errors", List.copyOf(errors));
        return problem;
    }

    public ProblemDetail create(
            HttpStatus status,
            String code,
            String title,
            String detail,
            boolean retryable,
            HttpServletRequest request) {
        return create(status, code, title, detail, retryable, request, List.of());
    }

    private String requestId(HttpServletRequest request) {
        Object value = request.getAttribute(RequestIdFilter.ATTRIBUTE_NAME);
        return value instanceof String requestId ? requestId : "unknown";
    }
}
