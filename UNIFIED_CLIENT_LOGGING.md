# WebFlux WebClient 统一日志记录

这个功能为Spring WebFlux的WebClient提供了统一的日志记录能力，将请求和响应信息合并到一行日志中，包含URL、方法、入参、返回码和返回体等信息。

## 功能特性

- ✅ **单行日志输出**：将请求和响应信息合并到一行日志中
- ✅ **完整信息记录**：包含URL、HTTP方法、请求头、请求体、响应状态码、响应头、响应体、耗时等
- ✅ **灵活配置**：支持自定义日志记录内容，可选择记录哪些信息
- ✅ **敏感信息保护**：支持掩码敏感请求头和Cookie
- ✅ **性能友好**：不影响正常的请求处理流程
- ✅ **易于使用**：提供多种预设配置和简单的API

## 日志格式

```
HTTP_CLIENT [时间戳] [耗时ms] [HTTP方法] [URL] [请求头] [请求体] -> [状态码] [响应头] [响应体]
```

### 示例日志输出

```
HTTP_CLIENT [2024-01-15T10:30:45.123Z] [156ms] [GET] [https://api.example.com/users/123] [Headers: {Authorization=Bearer your-token, Accept=application/json}] [Request: {no body}] -> [200] [ResponseHeaders: {Content-Type=application/json}] [Response: {"id":123,"name":"John Doe"}]
```

## 快速开始

### 1. 使用默认配置（推荐）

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

### 2. 使用基础配置（只记录关键信息）

```java
WebClient webClient = WebClient.builder()
        .filter(UnifiedClientLoggingFilterFactory.basicFilter())
        .build();
```

### 3. 只记录请求和响应体

```java
WebClient webClient = WebClient.builder()
        .filter(UnifiedClientLoggingFilterFactory.bodyOnlyFilter())
        .build();
```

### 4. 安全配置（掩码敏感信息）

```java
WebClient webClient = WebClient.builder()
        .filter(UnifiedClientLoggingFilterFactory.secureFilter("Authorization", "X-API-Key"))
        .build();
```

### 5. 自定义配置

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

## 配置选项

### LoggingProperties 配置项

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| `logHeaders` | boolean | false | 是否记录请求头和响应头 |
| `maskedHeaders` | String[] | [] | 需要掩码的请求头名称 |
| `logBody` | boolean | false | 是否记录请求体和响应体 |
| `logRequestId` | boolean | false | 是否记录请求ID |
| `requestIdPrefix` | String | null | 请求ID前缀 |
| `logCookies` | boolean | false | 是否记录Cookie |
| `maskedCookies` | String[] | [] | 需要掩码的Cookie名称 |

## 使用场景

### 1. 微服务间调用日志记录

```java
@Service
public class UserService {
    
    private final WebClient userApiClient;
    
    public UserService() {
        this.userApiClient = WebClient.builder()
                .baseUrl("https://user-service/api")
                .filter(UnifiedClientLoggingFilterFactory.defaultFilter())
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

### 2. 第三方API调用监控

```java
@Component
public class ExternalApiClient {
    
    private final WebClient externalClient;
    
    public ExternalApiClient() {
        this.externalClient = WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.secureFilter("Authorization", "X-API-Key"))
                .build();
    }
    
    public Mono<PaymentResult> processPayment(PaymentRequest request) {
        return externalClient.post()
                .uri("https://payment-gateway.com/process")
                .header("Authorization", "Bearer " + paymentToken)
                .header("X-API-Key", apiKey)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(PaymentResult.class);
    }
}
```

### 3. 开发环境调试

```java
@Configuration
public class WebClientConfig {
    
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .filter(UnifiedClientLoggingFilterFactory.defaultFilter())
                .build();
    }
}
```

## 性能考虑

- 日志记录是异步进行的，不会阻塞请求处理
- 请求体和响应体的读取是流式的，不会将整个内容加载到内存中
- 可以通过配置选择性地记录信息，减少日志输出量
- 建议在生产环境中使用`basicFilter()`或`secureFilter()`以减少日志量

## 注意事项

1. **敏感信息保护**：确保在生产环境中使用`secureFilter()`掩码敏感信息
2. **日志级别**：确保日志级别设置为INFO或DEBUG以查看日志输出
3. **性能影响**：虽然影响很小，但在高并发场景下建议使用基础配置
4. **错误处理**：日志记录过程中的错误不会影响正常的请求处理

## 扩展和自定义

如果需要自定义日志格式或添加额外的信息，可以：

1. 继承`UnifiedLogMessageCreator`类
2. 重写`createUnifiedLogMessage`方法
3. 使用`UnifiedClientLoggingFilterFactory.customFilter()`创建自定义过滤器

```java
public class CustomLogMessageCreator extends UnifiedLogMessageCreator {
    
    public CustomLogMessageCreator(LoggingProperties properties) {
        super(properties);
    }
    
    @Override
    public Mono<String> createUnifiedLogMessage(ClientRequest request, ClientResponse response, 
                                               Instant requestTime, long elapsedTimeMs) {
        // 自定义日志格式
        return super.createUnifiedLogMessage(request, response, requestTime, elapsedTimeMs)
                .map(logMessage -> "[CUSTOM] " + logMessage);
    }
}
```