package com.kv.webflux.logging.client.demo;

import com.kv.webflux.logging.client.LoggingProperties;
import com.kv.webflux.logging.client.UnifiedClientLoggingFilterFactory;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * 统一WebClient日志记录演示程序
 * 展示如何使用UnifiedClientLoggingFilter来记录外部接口的请求和响应信息
 */
public class LoggingDemo {

    public static void main(String[] args) {
        // 演示不同的配置选项
        demonstrateFullLogging();
        demonstrateSimpleLogging();
        demonstrateBodyOnlyLogging();
    }

    /**
     * 演示完整的日志记录功能
     */
    private static void demonstrateFullLogging() {
        System.out.println("=== 完整日志记录演示 ===");
        
        // 配置完整的日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logRequestId(true)
                .requestIdPrefix("DEMO")
                .logHeaders(true)
                .maskedHeaders("Authorization", "X-API-Key")
                .logCookies(true)
                .maskedCookies("sessionId", "token")
                .logBody(true)
                .build();

        // 创建统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.defaultFilter(loggingProperties);

        // 创建WebClient
        WebClient webClient = WebClient.builder()
                .filter(loggingFilter)
                .build();

        // 模拟请求（这里使用一个不存在的URL，但会记录请求信息）
        try {
            webClient.post()
                    .uri("https://httpbin.org/post")
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer demo-token")
                    .header("X-API-Key", "demo-api-key")
                    .cookie("sessionId", "demo-session-123")
                    .bodyValue("{\"name\":\"Demo User\",\"email\":\"demo@example.com\"}")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            System.out.println("请求完成（可能因为网络问题失败，但日志已记录）");
        }
        
        System.out.println();
    }

    /**
     * 演示简化的日志记录功能
     */
    private static void demonstrateSimpleLogging() {
        System.out.println("=== 简化日志记录演示 ===");
        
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

        // 模拟GET请求
        try {
            webClient.get()
                    .uri("https://httpbin.org/json")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            System.out.println("请求完成（可能因为网络问题失败，但日志已记录）");
        }
        
        System.out.println();
    }

    /**
     * 演示只记录请求体的日志记录功能
     */
    private static void demonstrateBodyOnlyLogging() {
        System.out.println("=== 只记录请求体演示 ===");
        
        // 配置只记录请求体的日志属性
        LoggingProperties loggingProperties = LoggingProperties.builder()
                .logBody(true)
                .build();

        // 创建只记录请求体的统一日志记录过滤器
        ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.bodyOnlyFilter(loggingProperties);

        // 创建WebClient
        WebClient webClient = WebClient.builder()
                .filter(loggingFilter)
                .build();

        // 模拟PUT请求
        try {
            webClient.put()
                    .uri("https://httpbin.org/put")
                    .header("Content-Type", "application/json")
                    .bodyValue("{\"id\":123,\"name\":\"Updated User\"}")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            System.out.println("请求完成（可能因为网络问题失败，但日志已记录）");
        }
        
        System.out.println();
    }

    /**
     * 演示在Spring Boot应用中的使用方式
     */
    public static class SpringBootDemo {
        
        /**
         * 配置WebClient Bean的示例
         */
        public WebClient createWebClient() {
            LoggingProperties loggingProperties = LoggingProperties.builder()
                    .logRequestId(true)
                    .requestIdPrefix("APP")
                    .logHeaders(true)
                    .maskedHeaders("Authorization", "X-API-Key", "Cookie")
                    .logCookies(true)
                    .logBody(true)
                    .build();

            ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.defaultFilter(loggingProperties);

            return WebClient.builder()
                    .filter(loggingFilter)
                    .build();
        }

        /**
         * 在Service中使用WebClient的示例
         */
        public Mono<String> callExternalApi(String url, String requestBody) {
            WebClient webClient = createWebClient();
            
            return webClient.post()
                    .uri(url)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class);
        }
    }
}