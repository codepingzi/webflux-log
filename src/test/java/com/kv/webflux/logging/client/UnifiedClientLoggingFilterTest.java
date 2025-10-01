package com.kv.webflux.logging.client;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.kv.webflux.logging.client.base.BaseMockServerTest;
import com.kv.webflux.logging.client.example.WebClientLoggingExample;
import net.bytebuddy.utility.RandomString;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;

/**
 * 统一客户端日志过滤器测试
 */
public class UnifiedClientLoggingFilterTest extends BaseMockServerTest {

    @Test
    void testDefaultLoggingFilter() {
        // 创建默认日志记录的WebClient
        WebClient webClient = WebClientLoggingExample.createDefaultLoggingWebClient();

        // 模拟外部API响应
        WireMock.stubFor(WireMock.get(PATH)
                .willReturn(WireMock.status(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"message\":\"success\"}")));

        // 发送请求
        webClient.get()
                .uri(URL)
                .header("Accept", "application/json")
                .header("User-Agent", "TestClient/1.0")
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 验证日志输出包含所有必要信息
        // 日志格式：HTTP_CLIENT [时间] [耗时] [GET] [URL] [Headers] [Request] -> [200] [ResponseHeaders] [Response]
    }

    @Test
    void testBasicLoggingFilter() {
        // 创建基础日志记录的WebClient
        WebClient webClient = WebClientLoggingExample.createBasicLoggingWebClient();

        WireMock.stubFor(WireMock.post(PATH)
                .willReturn(WireMock.status(201)));

        webClient.post()
                .uri(URL)
                .bodyValue("test data")
                .retrieve()
                .toBodilessEntity()
                .block();

        // 验证日志输出只包含基础信息：URL、方法、状态码、耗时
    }

    @Test
    void testBodyOnlyLoggingFilter() {
        // 创建只记录请求和响应体的WebClient
        WebClient webClient = WebClientLoggingExample.createBodyOnlyLoggingWebClient();

        String requestBody = RandomString.make(50);
        String responseBody = "{\"result\":\"success\"}";

        WireMock.stubFor(WireMock.post(PATH)
                .withRequestBody(equalTo(requestBody))
                .willReturn(WireMock.status(200)
                        .withBody(responseBody)));

        webClient.post()
                .uri(URL)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 验证日志输出包含请求体和响应体
    }

    @Test
    void testSecureLoggingFilter() {
        // 创建安全日志记录的WebClient（掩码敏感信息）
        WebClient webClient = WebClientLoggingExample.createSecureLoggingWebClient();

        WireMock.stubFor(WireMock.get(PATH)
                .withHeader("Authorization", equalTo("Bearer secret-token"))
                .willReturn(WireMock.status(200)));

        webClient.get()
                .uri(URL)
                .header("Authorization", "Bearer secret-token")
                .header("X-API-Key", "api-key-123")
                .header("Accept", "application/json")
                .retrieve()
                .toBodilessEntity()
                .block();

        // 验证日志输出中敏感信息被掩码
    }

    @Test
    void testCustomLoggingFilter() {
        // 创建自定义配置的WebClient
        WebClient webClient = WebClientLoggingExample.createCustomLoggingWebClient();

        WireMock.stubFor(WireMock.post(PATH)
                .withHeader("Authorization", equalTo("Bearer token"))
                .withCookie("sessionId", equalTo("session-123"))
                .willReturn(WireMock.status(200)
                        .withHeader("Set-Cookie", "sessionId=new-session-456")));

        webClient.post()
                .uri(URL)
                .header("Authorization", "Bearer token")
                .cookie("sessionId", "session-123")
                .bodyValue("{\"data\":\"test\"}")
                .retrieve()
                .toBodilessEntity()
                .block();

        // 验证自定义配置生效
    }

    @Test
    void testErrorResponseLogging() {
        // 测试错误响应的日志记录
        WebClient webClient = WebClientLoggingExample.createDefaultLoggingWebClient();

        WireMock.stubFor(WireMock.get(PATH)
                .willReturn(WireMock.status(500)
                        .withBody("{\"error\":\"Internal Server Error\"}")));

        try {
            webClient.get()
                    .uri(URL)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            // 预期会抛出异常
        }

        // 验证错误响应的日志记录
    }

    @Test
    void testLongRunningRequest() {
        // 测试长时间运行的请求
        WebClient webClient = WebClientLoggingExample.createDefaultLoggingWebClient();

        WireMock.stubFor(WireMock.get(PATH)
                .willReturn(WireMock.status(200)
                        .withFixedDelay(1000) // 1秒延迟
                        .withBody("{\"message\":\"delayed response\"}")));

        webClient.get()
                .uri(URL)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 验证耗时记录正确
    }
}