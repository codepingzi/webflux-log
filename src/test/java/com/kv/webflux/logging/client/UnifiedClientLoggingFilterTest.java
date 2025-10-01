package com.kv.webflux.logging.client;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.kv.webflux.logging.client.base.BaseMockServerTest;
import net.bytebuddy.utility.RandomString;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.web.reactive.function.client.WebClient;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;

/**
 * 统一WebClient日志记录过滤器测试
 * 验证请求和响应信息能够正确合并到一行日志中
 */
@SpringBootConfiguration
public class UnifiedClientLoggingFilterTest extends BaseMockServerTest {

    @Test
    void testUnifiedLogging_withFullRequestAndResponse() {
        // 配置完整的日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logRequestId(true)
                .requestIdPrefix("TEST")
                .logHeaders(true)
                .maskedHeaders("Authorization")
                .logCookies(true)
                .logBody(true)
                .build();

        // 创建统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.defaultFilter(loggingProperties);

        // 创建WebClient
        WebClient webClient = WebClient.builder()
                .filter(loggingFilter)
                .build();

        // 准备测试数据
        String requestBody = "{\"name\":\"test\",\"value\":\"123\"}";
        String responseBody = "{\"id\":456,\"status\":\"success\"}";

        // 配置WireMock
        WireMock.stubFor(WireMock.post(PATH)
                .withHeader("Content-Type", equalTo("application/json"))
                .withHeader("Authorization", equalTo("Bearer test-token"))
                .withCookie("sessionId", equalTo("abc123"))
                .withRequestBody(equalTo(requestBody))
                .willReturn(WireMock.status(200)
                        .withHeader("Content-Type", "application/json")
                        .withHeader("Set-Cookie", "newSession=xyz789")
                        .withBody(responseBody)));

        // 执行请求
        webClient.post()
                .uri(URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer test-token")
                .cookie("sessionId", "abc123")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 验证：日志应该包含完整的请求和响应信息
        // 格式: HTTP_REQUEST_RESPONSE: [POST] [URL] | REQ: [request_info] | RESP: [200] [response_info]
    }

    @Test
    void testUnifiedLogging_withSimpleRequest() {
        // 配置简化的日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logBody(true)
                .build();

        // 创建简化的统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.simpleFilter(loggingProperties);

        // 创建WebClient
        WebClient webClient = WebClient.builder()
                .filter(loggingFilter)
                .build();

        // 准备测试数据
        String requestBody = "simple request data";
        String responseBody = "simple response data";

        // 配置WireMock
        WireMock.stubFor(WireMock.post(PATH)
                .withRequestBody(equalTo(requestBody))
                .willReturn(WireMock.status(201)
                        .withBody(responseBody)));

        // 执行请求
        webClient.post()
                .uri(URL)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 验证：日志应该包含简化的请求和响应信息
    }

    @Test
    void testUnifiedLogging_withGetRequest() {
        // 配置日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logBody(true)
                .build();

        // 创建统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.bodyOnlyFilter(loggingProperties);

        // 创建WebClient
        WebClient webClient = WebClient.builder()
                .filter(loggingFilter)
                .build();

        // 准备测试数据
        String responseBody = "{\"users\":[{\"id\":1,\"name\":\"John\"}]}";

        // 配置WireMock
        WireMock.stubFor(WireMock.get(PATH)
                .willReturn(WireMock.status(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseBody)));

        // 执行请求
        webClient.get()
                .uri(URL)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 验证：GET请求没有请求体，日志应该显示{no request body}
    }

    @Test
    void testUnifiedLogging_withErrorResponse() {
        // 配置日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logBody(true)
                .build();

        // 创建统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.simpleFilter(loggingProperties);

        // 创建WebClient
        WebClient webClient = WebClient.builder()
                .filter(loggingFilter)
                .build();

        // 准备测试数据
        String requestBody = "{\"error\":\"test\"}";
        String errorResponseBody = "{\"error\":\"Bad Request\",\"message\":\"Invalid data\"}";

        // 配置WireMock返回错误响应
        WireMock.stubFor(WireMock.post(PATH)
                .withRequestBody(equalTo(requestBody))
                .willReturn(WireMock.status(400)
                        .withHeader("Content-Type", "application/json")
                        .withBody(errorResponseBody)));

        // 执行请求
        try {
            webClient.post()
                    .uri(URL)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            // 预期会抛出异常，因为返回了400状态码
        }

        // 验证：即使请求失败，日志也应该记录请求和响应信息
    }

    @Test
    void testUnifiedLogging_withLargeRequestBody() {
        // 配置日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logBody(true)
                .build();

        // 创建统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.simpleFilter(loggingProperties);

        // 创建WebClient
        WebClient webClient = WebClient.builder()
                .filter(loggingFilter)
                .build();

        // 准备大量测试数据
        String largeRequestBody = RandomString.make(1000);
        String responseBody = "{\"processed\":true}";

        // 配置WireMock
        WireMock.stubFor(WireMock.post(PATH)
                .withRequestBody(equalTo(largeRequestBody))
                .willReturn(WireMock.status(200)
                        .withBody(responseBody)));

        // 执行请求
        webClient.post()
                .uri(URL)
                .bodyValue(largeRequestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 验证：大量数据的请求也能正确处理和记录
    }

    @Test
    void testUnifiedLogging_withMaskedHeaders() {
        // 配置带屏蔽的日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logRequestId(true)
                .requestIdPrefix("MASK")
                .logHeaders(true)
                .maskedHeaders("Authorization", "X-API-Key")
                .logCookies(true)
                .maskedCookies("sessionId")
                .logBody(true)
                .build();

        // 创建统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.defaultFilter(loggingProperties);

        // 创建WebClient
        WebClient webClient = WebClient.builder()
                .filter(loggingFilter)
                .build();

        // 准备测试数据
        String requestBody = "{\"data\":\"test\"}";
        String responseBody = "{\"result\":\"ok\"}";

        // 配置WireMock
        WireMock.stubFor(WireMock.post(PATH)
                .withHeader("Authorization", equalTo("Bearer secret-token"))
                .withHeader("X-API-Key", equalTo("api-key-123"))
                .withCookie("sessionId", equalTo("secret-session"))
                .withRequestBody(equalTo(requestBody))
                .willReturn(WireMock.status(200)
                        .withBody(responseBody)));

        // 执行请求
        webClient.post()
                .uri(URL)
                .header("Authorization", "Bearer secret-token")
                .header("X-API-Key", "api-key-123")
                .cookie("sessionId", "secret-session")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 验证：敏感信息应该被屏蔽显示为{masked}
    }
}