package com.kv.webflux.logging.client.demo;

import com.kv.webflux.logging.client.LoggingProperties;
import com.kv.webflux.logging.client.UnifiedClientLoggingFilterFactory;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * 统一日志记录功能演示
 * 展示如何使用WebClient记录外部接口调用的完整信息
 */
public class LoggingDemo {

    public static void main(String[] args) {
        System.out.println("=== WebFlux WebClient 统一日志记录演示 ===\n");

        // 演示1：默认配置
        demonstrateDefaultLogging();

        // 演示2：基础配置
        demonstrateBasicLogging();

        // 演示3：安全配置
        demonstrateSecureLogging();

        // 演示4：自定义配置
        demonstrateCustomLogging();
    }

    /**
     * 演示1：使用默认配置记录所有信息
     */
    private static void demonstrateDefaultLogging() {
        System.out.println("1. 默认配置 - 记录所有信息");
        System.out.println("   日志格式：HTTP_CLIENT [时间] [耗时] [方法] [URL] [请求头] [请求体] -> [状态码] [响应头] [响应体]");
        
        WebClient webClient = WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.defaultFilter())
                .build();

        // 模拟GET请求
        System.out.println("   示例GET请求：");
        System.out.println("   webClient.get().uri(\"https://api.example.com/users/123\")");
        System.out.println("   .header(\"Authorization\", \"Bearer token123\")");
        System.out.println("   .header(\"Accept\", \"application/json\")");
        System.out.println("   .retrieve().bodyToMono(String.class)");
        System.out.println("   预期日志输出：");
        System.out.println("   HTTP_CLIENT [2024-01-15T10:30:45.123Z] [156ms] [GET] [https://api.example.com/users/123]");
        System.out.println("   [Headers: {Authorization=Bearer token123, Accept=application/json}] [Request: {no body}]");
        System.out.println("   -> [200] [ResponseHeaders: {Content-Type=application/json}] [Response: {\"id\":123,\"name\":\"John\"}]");
        System.out.println();
    }

    /**
     * 演示2：使用基础配置只记录关键信息
     */
    private static void demonstrateBasicLogging() {
        System.out.println("2. 基础配置 - 只记录关键信息");
        System.out.println("   日志格式：HTTP_CLIENT [时间] [耗时] [方法] [URL] -> [状态码]");
        
        WebClient webClient = WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.basicFilter())
                .build();

        System.out.println("   示例请求：");
        System.out.println("   webClient.post().uri(\"https://api.example.com/users\")");
        System.out.println("   .bodyValue(\"{\\\"name\\\":\\\"Alice\\\"}\")");
        System.out.println("   .retrieve().bodyToMono(String.class)");
        System.out.println("   预期日志输出：");
        System.out.println("   HTTP_CLIENT [2024-01-15T10:30:45.200Z] [89ms] [POST] [https://api.example.com/users] -> [201]");
        System.out.println();
    }

    /**
     * 演示3：使用安全配置掩码敏感信息
     */
    private static void demonstrateSecureLogging() {
        System.out.println("3. 安全配置 - 掩码敏感信息");
        System.out.println("   日志格式：HTTP_CLIENT [时间] [耗时] [方法] [URL] [请求头(敏感信息掩码)] [请求体] -> [状态码] [响应头] [响应体]");
        
        WebClient webClient = WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.secureFilter("Authorization", "X-API-Key"))
                .build();

        System.out.println("   示例请求：");
        System.out.println("   webClient.get().uri(\"https://api.example.com/profile\")");
        System.out.println("   .header(\"Authorization\", \"Bearer secret-token\")");
        System.out.println("   .header(\"X-API-Key\", \"api-key-123\")");
        System.out.println("   .header(\"Accept\", \"application/json\")");
        System.out.println("   .retrieve().bodyToMono(String.class)");
        System.out.println("   预期日志输出：");
        System.out.println("   HTTP_CLIENT [2024-01-15T10:30:45.300Z] [45ms] [GET] [https://api.example.com/profile]");
        System.out.println("   [Headers: {Authorization={masked}, X-API-Key={masked}, Accept=application/json}] [Request: {no body}]");
        System.out.println("   -> [200] [ResponseHeaders: {Content-Type=application/json}] [Response: {\"id\":1,\"name\":\"John\"}]");
        System.out.println();
    }

    /**
     * 演示4：使用自定义配置
     */
    private static void demonstrateCustomLogging() {
        System.out.println("4. 自定义配置 - 灵活配置日志内容");
        System.out.println("   可以自定义记录哪些信息，哪些需要掩码等");
        
        LoggingProperties properties = LoggingProperties.builder()
                .logHeaders(true)
                .maskedHeaders("Authorization", "Cookie")
                .logBody(true)
                .logRequestId(true)
                .requestIdPrefix("REQ-")
                .logCookies(true)
                .maskedCookies("sessionId")
                .build();

        WebClient webClient = WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.customFilter(properties))
                .build();

        System.out.println("   配置说明：");
        System.out.println("   - 记录请求头和响应头");
        System.out.println("   - 掩码Authorization和Cookie请求头");
        System.out.println("   - 记录请求体和响应体");
        System.out.println("   - 记录请求ID，前缀为'REQ-'");
        System.out.println("   - 记录Cookie，掩码sessionId");
        System.out.println();
    }

    /**
     * 实际使用示例
     */
    public static void realWorldExample() {
        System.out.println("=== 实际使用示例 ===");
        
        // 创建微服务客户端
        WebClient userServiceClient = WebClient.builder()
                .baseUrl("https://user-service/api")
                .filter(UnifiedClientLoggingFilterFactory.secureFilter("Authorization"))
                .build();

        WebClient paymentServiceClient = WebClient.builder()
                .baseUrl("https://payment-service/api")
                .filter(UnifiedClientLoggingFilterFactory.defaultFilter())
                .build();

        // 调用用户服务
        Mono<String> userResult = userServiceClient.get()
                .uri("/users/123")
                .header("Authorization", "Bearer user-token")
                .retrieve()
                .bodyToMono(String.class);

        // 调用支付服务
        Mono<String> paymentResult = paymentServiceClient.post()
                .uri("/payments")
                .header("Content-Type", "application/json")
                .bodyValue("{\"amount\":100,\"currency\":\"USD\"}")
                .retrieve()
                .bodyToMono(String.class);

        System.out.println("微服务调用示例完成，查看日志输出了解详细信息");
    }
}