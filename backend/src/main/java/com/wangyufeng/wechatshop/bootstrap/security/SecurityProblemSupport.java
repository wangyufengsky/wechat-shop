package com.wangyufeng.wechatshop.bootstrap.security;

import tools.jackson.databind.ObjectMapper;
import com.wangyufeng.wechatshop.common.web.ProblemDetailFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

@Component
public final class SecurityProblemSupport implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;
    private final ProblemDetailFactory problemDetailFactory;

    public SecurityProblemSupport(ObjectMapper objectMapper, ProblemDetailFactory problemDetailFactory) {
        this.objectMapper = objectMapper;
        this.problemDetailFactory = problemDetailFactory;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authenticationException)
            throws IOException, ServletException {
        writeProblem(response, HttpStatus.UNAUTHORIZED, "COMMON_1401", "未认证", "请先完成身份认证", request);
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException)
            throws IOException, ServletException {
        writeProblem(response, HttpStatus.FORBIDDEN, "COMMON_1403", "无权访问", "当前身份无权执行此操作", request);
    }

    private void writeProblem(
            HttpServletResponse response,
            HttpStatus status,
            String code,
            String title,
            String detail,
            HttpServletRequest request)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(
                response.getOutputStream(),
                problemDetailFactory.create(status, code, title, detail, false, request));
    }
}
