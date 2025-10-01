package com.kv.webflux.logging.client.example;

import com.kv.webflux.logging.client.LoggingProperties;
import com.kv.webflux.logging.client.UnifiedClientLoggingFilterFactory;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * WebClient日志记录使用示例
 * 展示如何使用统一日志过滤器记录外部接口调用信息
 */
public class WebClientLoggingExample {

    /**
     * 示例1：使用默认配置记录所有信息
     */
    public static WebClient createDefaultLoggingWebClient() {
        return WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.defaultFilter())
                .build();
    }

    /**
     * 示例2：使用基础配置，只记录关键信息
     */
    public static WebClient createBasicLoggingWebClient() {
        return WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.basicFilter())
                .build();
    }

    /**
     * 示例3：只记录请求和响应体
     */
    public static WebClient createBodyOnlyLoggingWebClient() {
        return WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.bodyOnlyFilter())
                .build();
    }

    /**
     * 示例4：记录所有信息但掩码敏感请求头
     */
    public static WebClient createSecureLoggingWebClient() {
        return WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.secureFilter("Authorization", "X-API-Key"))
                .build();
    }

    /**
     * 示例5：使用自定义配置
     */
    public static WebClient createCustomLoggingWebClient() {
        LoggingProperties properties = LoggingProperties.builder()
                .logHeaders(true)
                .maskedHeaders("Authorization", "Cookie")
                .logBody(true)
                .logRequestId(true)
                .requestIdPrefix("REQ-")
                .logCookies(true)
                .maskedCookies("sessionId")
                .build();

        return WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.customFilter(properties))
                .build();
    }

    /**
     * 示例6：实际使用场景 - 调用外部API
     */
    public static void exampleUsage() {
        // 创建带日志记录的WebClient
        WebClient webClient = createDefaultLoggingWebClient();

        // 调用外部API
        webClient.get()
                .uri("https://api.example.com/users/123")
                .header("Authorization", "Bearer your-token")
                .header("Accept", "application/json")
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(
                        response -> System.out.println("API调用成功: " + response),
                        error -> System.err.println("API调用失败: " + error.getMessage())
                );

        // 日志输出示例：
        // HTTP_CLIENT [2024-01-15T10:30:45.123Z] [156ms] [GET] [https://api.example.com/users/123] 
        // [Headers: {Authorization=Bearer your-token, Accept=application/json}] [Request: {no body}] 
        // -> [200] [ResponseHeaders: {Content-Type=application/json}] [Response: {"id":123,"name":"John Doe"}]
    }
}