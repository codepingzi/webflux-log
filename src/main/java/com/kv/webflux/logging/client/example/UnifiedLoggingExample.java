package com.kv.webflux.logging.client.example;

import com.kv.webflux.logging.client.LoggingProperties;
import com.kv.webflux.logging.client.UnifiedClientLoggingFilterFactory;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * 统一WebClient日志记录使用示例
 * 展示如何使用UnifiedClientLoggingFilter来记录外部接口的请求和响应信息
 */
public class UnifiedLoggingExample {

    /**
     * 创建带有完整日志记录的WebClient
     * 包含请求ID、请求头、Cookie、请求体和响应体的记录
     */
    public static WebClient createFullLoggingWebClient() {
        // 配置日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logRequestId(true)
                .requestIdPrefix("REQ")
                .logHeaders(true)
                .maskedHeaders("Authorization", "X-API-Key") // 屏蔽敏感请求头
                .logCookies(true)
                .maskedCookies("sessionId", "token") // 屏蔽敏感Cookie
                .logBody(true)
                .build();

        // 创建统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.defaultFilter(loggingProperties);

        // 创建WebClient并添加日志过滤器
        return WebClient.builder()
                .filter(loggingFilter)
                .build();
    }

    /**
     * 创建简化的日志记录WebClient
     * 只记录基本的请求和响应信息
     */
    public static WebClient createSimpleLoggingWebClient() {
        // 配置简化的日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logBody(true)
                .build();

        // 创建简化的统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.simpleFilter(loggingProperties);

        // 创建WebClient并添加日志过滤器
        return WebClient.builder()
                .filter(loggingFilter)
                .build();
    }

    /**
     * 创建只记录请求和响应体的WebClient
     * 适用于只需要记录数据交换的场景
     */
    public static WebClient createBodyOnlyLoggingWebClient() {
        // 配置只记录请求体的日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logBody(true)
                .build();

        // 创建只记录请求体的统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.bodyOnlyFilter(loggingProperties);

        // 创建WebClient并添加日志过滤器
        return WebClient.builder()
                .filter(loggingFilter)
                .build();
    }

    /**
     * 使用示例：调用外部API
     */
    public static void exampleUsage() {
        // 创建带有完整日志记录的WebClient
        WebClient webClient = createFullLoggingWebClient();

        // 示例1：GET请求
        webClient.get()
                .uri("https://api.example.com/users/123")
                .header("Accept", "application/json")
                .header("Authorization", "Bearer your-token-here")
                .cookie("sessionId", "abc123")
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(
                    response -> System.out.println("Response: " + response),
                    error -> System.err.println("Error: " + error.getMessage())
                );

        // 示例2：POST请求
        String requestBody = "{\"name\":\"John Doe\",\"email\":\"john@example.com\"}";
        webClient.post()
                .uri("https://api.example.com/users")
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer your-token-here")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(
                    response -> System.out.println("Response: " + response),
                    error -> System.err.println("Error: " + error.getMessage())
                );

        // 示例3：PUT请求
        String updateBody = "{\"name\":\"Jane Doe\"}";
        webClient.put()
                .uri("https://api.example.com/users/123")
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer your-token-here")
                .bodyValue(updateBody)
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(
                    response -> System.out.println("Response: " + response),
                    error -> System.err.println("Error: " + error.getMessage())
                );
    }

    /**
     * 在Spring Boot应用中的配置示例
     */
    public static class SpringBootConfiguration {
        
        /**
         * 配置全局的WebClient Bean，带有统一日志记录
         */
        public WebClient webClient() {
            // 配置日志属性
            LoggingProperties loggingProperties = LoggingProperties.builder()
                    .logRequestId(true)
                    .requestIdPrefix("APP")
                    .logHeaders(true)
                    .maskedHeaders("Authorization", "X-API-Key", "Cookie")
                    .logCookies(true)
                    .logBody(true)
                    .build();

            // 创建统一日志记录过滤器
            ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.defaultFilter(loggingProperties);

            // 创建WebClient
            return WebClient.builder()
                    .filter(loggingFilter)
                    .build();
        }
    }
}