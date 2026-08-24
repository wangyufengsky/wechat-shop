package com.wangyufeng.wechatshop;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wangyufeng.wechatshop.common.web.RequestIdFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:wechat_shop;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.data.redis.repositories.enabled=false"
})
@AutoConfigureMockMvc
class HttpFoundationIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void livenessIsPublicAndKeepsSafeRequestId() throws Exception {
        mockMvc.perform(get("/internal/health/liveness")
                        .header(RequestIdFilter.HEADER_NAME, "client-request-0001"))
                .andExpect(status().isOk())
                .andExpect(header().string(RequestIdFilter.HEADER_NAME, "client-request-0001"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void invalidRequestIdIsReplaced() throws Exception {
        mockMvc.perform(get("/internal/health/liveness").header(RequestIdFilter.HEADER_NAME, "short"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        RequestIdFilter.HEADER_NAME, matchesPattern("[0-9A-HJKMNP-TV-Z]{26}")));
    }

    @Test
    void readinessIsPublic() throws Exception {
        mockMvc.perform(get("/internal/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        RequestIdFilter.HEADER_NAME, matchesPattern("[0-9A-HJKMNP-TV-Z]{26}")))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void unknownBusinessEndpointFailsClosedWithProblemDetails() throws Exception {
        mockMvc.perform(get("/api/app/v1/not-implemented"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(
                        RequestIdFilter.HEADER_NAME, matchesPattern("[0-9A-HJKMNP-TV-Z]{26}")))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("COMMON_1401"))
                .andExpect(jsonPath("$.requestId").isNotEmpty())
                .andExpect(jsonPath("$.retryable").value(false))
                .andExpect(jsonPath("$.errors").isArray());
    }
}
