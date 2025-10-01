package com.kv.webflux.logging.client;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.kv.webflux.logging.client.base.BaseMockServerTest;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;

/**
 * 统一日志记录集成测试
 * 展示完整的使用流程和日志输出效果
 */
public class UnifiedLoggingIntegrationTest extends BaseMockServerTest {

    @Test
    void testCompleteLoggingFlow() {
        // 创建带完整日志记录的WebClient
        WebClient webClient = WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.defaultFilter())
                .build();

        // 模拟外部API的各种响应场景
        setupMockResponses();

        // 测试场景1：GET请求
        testGetRequest(webClient);

        // 测试场景2：POST请求带请求体
        testPostRequest(webClient);

        // 测试场景3：带认证头的请求
        testAuthenticatedRequest(webClient);

        // 测试场景4：错误响应
        testErrorResponse(webClient);
    }

    private void setupMockResponses() {
        // GET请求响应
        WireMock.stubFor(WireMock.get(PATH)
                .willReturn(WireMock.status(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"users\":[{\"id\":1,\"name\":\"Alice\"},{\"id\":2,\"name\":\"Bob\"}]}")));

        // POST请求响应
        WireMock.stubFor(WireMock.post(PATH + "/create")
                .withRequestBody(equalTo("{\"name\":\"Charlie\",\"email\":\"charlie@example.com\"}"))
                .willReturn(WireMock.status(201)
                        .withHeader("Content-Type", "application/json")
                        .withHeader("Location", "/users/3")
                        .withBody("{\"id\":3,\"name\":\"Charlie\",\"email\":\"charlie@example.com\"}")));

        // 认证请求响应
        WireMock.stubFor(WireMock.get(PATH + "/profile")
                .withHeader("Authorization", equalTo("Bearer valid-token"))
                .willReturn(WireMock.status(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":1,\"name\":\"John Doe\",\"role\":\"admin\"}")));

        // 错误响应
        WireMock.stubFor(WireMock.get(PATH + "/error")
                .willReturn(WireMock.status(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\":\"Resource not found\",\"code\":404}")));
    }

    private void testGetRequest(WebClient webClient) {
        System.out.println("\n=== 测试GET请求 ===");
        
        webClient.get()
                .uri(URL)
                .header("Accept", "application/json")
                .header("User-Agent", "TestClient/1.0")
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 预期日志输出：
        // HTTP_CLIENT [2024-01-15T10:30:45.123Z] [45ms] [GET] [http://localhost:8088/some/test/path] 
        // [Headers: {Accept=application/json, User-Agent=TestClient/1.0}] [Request: {no body}] 
        // -> [200] [ResponseHeaders: {Content-Type=application/json}] 
        // [Response: {"users":[{"id":1,"name":"Alice"},{"id":2,"name":"Bob"}]}]
    }

    private void testPostRequest(WebClient webClient) {
        System.out.println("\n=== 测试POST请求 ===");
        
        String requestBody = "{\"name\":\"Charlie\",\"email\":\"charlie@example.com\"}";
        
        webClient.post()
                .uri(URL + "/create")
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 预期日志输出：
        // HTTP_CLIENT [2024-01-15T10:30:45.168Z] [32ms] [POST] [http://localhost:8088/some/test/path/create] 
        // [Headers: {Content-Type=application/json, Accept=application/json}] 
        // [Request: {"name":"Charlie","email":"charlie@example.com"}] 
        // -> [201] [ResponseHeaders: {Content-Type=application/json, Location=/users/3}] 
        // [Response: {"id":3,"name":"Charlie","email":"charlie@example.com"}]
    }

    private void testAuthenticatedRequest(WebClient webClient) {
        System.out.println("\n=== 测试认证请求 ===");
        
        webClient.get()
                .uri(URL + "/profile")
                .header("Authorization", "Bearer valid-token")
                .header("Accept", "application/json")
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 预期日志输出：
        // HTTP_CLIENT [2024-01-15T10:30:45.200Z] [28ms] [GET] [http://localhost:8088/some/test/path/profile] 
        // [Headers: {Authorization=Bearer valid-token, Accept=application/json}] [Request: {no body}] 
        // -> [200] [ResponseHeaders: {Content-Type=application/json}] 
        // [Response: {"id":1,"name":"John Doe","role":"admin"}]
    }

    private void testErrorResponse(WebClient webClient) {
        System.out.println("\n=== 测试错误响应 ===");
        
        try {
            webClient.get()
                    .uri(URL + "/error")
                    .header("Accept", "application/json")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            // 预期会抛出异常
        }

        // 预期日志输出：
        // HTTP_CLIENT [2024-01-15T10:30:45.228Z] [15ms] [GET] [http://localhost:8088/some/test/path/error] 
        // [Headers: {Accept=application/json}] [Request: {no body}] 
        // -> [404] [ResponseHeaders: {Content-Type=application/json}] 
        // [Response: {"error":"Resource not found","code":404}]
    }

    @Test
    void testSecureLoggingWithMaskedHeaders() {
        System.out.println("\n=== 测试安全日志记录（掩码敏感信息） ===");
        
        // 创建带敏感信息掩码的WebClient
        WebClient webClient = WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.secureFilter("Authorization", "X-API-Key"))
                .build();

        WireMock.stubFor(WireMock.get(PATH)
                .withHeader("Authorization", equalTo("Bearer secret-token"))
                .withHeader("X-API-Key", equalTo("api-key-123"))
                .willReturn(WireMock.status(200)
                        .withBody("{\"message\":\"success\"}")));

        webClient.get()
                .uri(URL)
                .header("Authorization", "Bearer secret-token")
                .header("X-API-Key", "api-key-123")
                .header("Accept", "application/json")
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 预期日志输出（敏感信息被掩码）：
        // HTTP_CLIENT [2024-01-15T10:30:45.250Z] [25ms] [GET] [http://localhost:8088/some/test/path] 
        // [Headers: {Authorization={masked}, X-API-Key={masked}, Accept=application/json}] [Request: {no body}] 
        // -> [200] [ResponseHeaders: {Content-Type=application/json}] [Response: {"message":"success"}]
    }
}