# WebFlux WebClient 统一日志记录 - 快速开始

## 概述

这个功能为Spring WebFlux的WebClient提供了统一的日志记录能力，将请求和响应信息合并到一行日志中，包含URL、方法、入参、返回码和返回体等信息。

## 核心特性

- ✅ **单行日志输出**：所有信息合并到一行，便于日志分析和监控
- ✅ **完整信息记录**：URL、HTTP方法、请求头、请求体、响应状态码、响应头、响应体、耗时
- ✅ **敏感信息保护**：支持掩码敏感请求头和Cookie
- ✅ **性能友好**：不影响正常请求处理流程
- ✅ **易于使用**：提供多种预设配置

## 快速使用

### 1. 最简单的使用方式

```java
import com.kv.webflux.logging.client.UnifiedClientLoggingFilterFactory;
import org.springframework.web.reactive.function.client.WebClient;

// 创建带日志记录的WebClient
WebClient webClient = WebClient.builder()
        .filter(UnifiedClientLoggingFilterFactory.defaultFilter())
        .build();

// 使用WebClient调用外部API
webClient.get()
        .uri("https://api.example.com/users/123")
        .header("Authorization", "Bearer your-token")
        .retrieve()
        .bodyToMono(String.class)
        .subscribe(response -> System.out.println("响应: " + response));
```

### 2. 日志输出示例

```
HTTP_CLIENT [2024-01-15T10:30:45.123Z] [156ms] [GET] [https://api.example.com/users/123] [Headers: {Authorization=Bearer your-token, Accept=application/json}] [Request: {no body}] -> [200] [ResponseHeaders: {Content-Type=application/json}] [Response: {"id":123,"name":"John Doe"}]
```

## 常用配置

### 基础配置（只记录关键信息）

```java
WebClient webClient = WebClient.builder()
        .filter(UnifiedClientLoggingFilterFactory.basicFilter())
        .build();
```

### 安全配置（掩码敏感信息）

```java
WebClient webClient = WebClient.builder()
        .filter(UnifiedClientLoggingFilterFactory.secureFilter("Authorization", "X-API-Key"))
        .build();
```

### 只记录请求和响应体

```java
WebClient webClient = WebClient.builder()
        .filter(UnifiedClientLoggingFilterFactory.bodyOnlyFilter())
        .build();
```

## 实际应用场景

### 微服务间调用

```java
@Service
public class UserService {
    
    private final WebClient userApiClient;
    
    public UserService() {
        this.userApiClient = WebClient.builder()
                .baseUrl("https://user-service/api")
                .filter(UnifiedClientLoggingFilterFactory.secureFilter("Authorization"))
                .build();
    }
    
    public Mono<User> getUserById(String userId) {
        return userApiClient.get()
                .uri("/users/{id}", userId)
                .header("Authorization", "Bearer " + getToken())
                .retrieve()
                .bodyToMono(User.class);
    }
}
```

### 第三方API调用

```java
@Component
public class PaymentClient {
    
    private final WebClient paymentClient;
    
    public PaymentClient() {
        this.paymentClient = WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.defaultFilter())
                .build();
    }
    
    public Mono<PaymentResult> processPayment(PaymentRequest request) {
        return paymentClient.post()
                .uri("https://payment-gateway.com/process")
                .header("Authorization", "Bearer " + paymentToken)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(PaymentResult.class);
    }
}
```

## 自定义配置

如果需要更精细的控制，可以使用自定义配置：

```java
import com.kv.webflux.logging.client.LoggingProperties;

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
```

## 配置选项说明

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| `logHeaders` | boolean | false | 是否记录请求头和响应头 |
| `maskedHeaders` | String[] | [] | 需要掩码的请求头名称 |
| `logBody` | boolean | false | 是否记录请求体和响应体 |
| `logRequestId` | boolean | false | 是否记录请求ID |
| `requestIdPrefix` | String | null | 请求ID前缀 |
| `logCookies` | boolean | false | 是否记录Cookie |
| `maskedCookies` | String[] | [] | 需要掩码的Cookie名称 |

## 注意事项

1. **敏感信息保护**：生产环境建议使用`secureFilter()`掩码敏感信息
2. **性能考虑**：高并发场景建议使用`basicFilter()`减少日志量
3. **日志级别**：确保日志级别设置为INFO或DEBUG
4. **错误处理**：日志记录错误不会影响正常请求处理

## 完整示例

查看 `src/main/java/com/kv/webflux/logging/client/example/WebClientLoggingExample.java` 获取更多使用示例。

查看 `src/main/java/com/kv/webflux/logging/client/demo/LoggingDemo.java` 获取演示程序。

查看 `UNIFIED_CLIENT_LOGGING.md` 获取详细文档。