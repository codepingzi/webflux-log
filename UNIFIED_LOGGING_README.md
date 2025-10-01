# WebFlux WebClient 统一日志记录器

这个统一日志记录器为WebFlux WebClient提供了将请求和响应信息合并到一行日志中的功能，包含URL、方法、入参、返回码和返回体，且不影响正常的请求使用。

## 功能特性

- ✅ **统一日志格式**：将请求和响应信息合并到一行日志中
- ✅ **完整信息记录**：包含URL、HTTP方法、请求体、响应状态码、响应体
- ✅ **敏感信息屏蔽**：支持屏蔽请求头、Cookie等敏感信息
- ✅ **请求ID追踪**：支持请求ID生成和追踪
- ✅ **非侵入式**：不影响正常的请求处理流程
- ✅ **灵活配置**：支持多种配置选项

## 日志格式

统一日志的格式如下：

```
HTTP_REQUEST_RESPONSE: [METHOD] [URL] | REQ: [request_info] | RESP: [status_code] [response_info]
```

### 示例日志输出

```
HTTP_REQUEST_RESPONSE: [POST] [https://api.example.com/users] | REQ: [reqId: REQ-123] [headers: {Content-Type=application/json, Authorization={masked}}] [cookies: {sessionId={masked}}] [body: {"name":"John","email":"john@example.com"}] | RESP: [200] [headers: {Content-Type=application/json}] [body: {"id":456,"status":"created"}]
```

## 快速开始

### 1. 基本使用

```java
import com.kv.webflux.logging.client.LoggingProperties;
import com.kv.webflux.logging.client.UnifiedClientLoggingFilterFactory;
import org.springframework.web.reactive.function.client.WebClient;

// 配置日志属性
LoggingProperties loggingProperties = LoggingProperties.builder()
    .logRequestId(true)
    .requestIdPrefix("REQ")
    .logHeaders(true)
    .maskedHeaders("Authorization", "X-API-Key")
    .logCookies(true)
    .logBody(true)
    .build();

// 创建统一日志记录过滤器
ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.defaultFilter(loggingProperties);

// 创建WebClient
WebClient webClient = WebClient.builder()
    .filter(loggingFilter)
    .build();

// 使用WebClient发送请求
webClient.post()
    .uri("https://api.example.com/users")
    .header("Content-Type", "application/json")
    .header("Authorization", "Bearer your-token")
    .bodyValue("{\"name\":\"John\"}")
    .retrieve()
    .bodyToMono(String.class)
    .block();
```

### 2. 简化配置

```java
// 只记录请求和响应体
LoggingProperties simpleProperties = LoggingProperties.builder()
    .logBody(true)
    .build();

ExchangeFilterFunction simpleFilter = UnifiedClientLoggingFilterFactory.simpleFilter(simpleProperties);

WebClient simpleWebClient = WebClient.builder()
    .filter(simpleFilter)
    .build();
```

### 3. 只记录请求体

```java
// 只记录请求和响应体，不记录其他信息
LoggingProperties bodyOnlyProperties = LoggingProperties.builder()
    .logBody(true)
    .build();

ExchangeFilterFunction bodyOnlyFilter = UnifiedClientLoggingFilterFactory.bodyOnlyFilter(bodyOnlyProperties);

WebClient bodyOnlyWebClient = WebClient.builder()
    .filter(bodyOnlyFilter)
    .build();
```

## 配置选项

### LoggingProperties 配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| `logRequestId` | boolean | false | 是否记录请求ID |
| `requestIdPrefix` | String | null | 请求ID前缀 |
| `logHeaders` | boolean | false | 是否记录请求头 |
| `maskedHeaders` | String[] | [] | 需要屏蔽的请求头名称 |
| `logCookies` | boolean | false | 是否记录Cookie |
| `maskedCookies` | String[] | [] | 需要屏蔽的Cookie名称 |
| `logBody` | boolean | false | 是否记录请求/响应体 |

### 工厂方法

| 方法 | 说明 |
|------|------|
| `defaultFilter(LoggingProperties)` | 创建默认的完整日志记录过滤器 |
| `simpleFilter(LoggingProperties)` | 创建简化的日志记录过滤器 |
| `bodyOnlyFilter(LoggingProperties)` | 创建只记录请求体的过滤器 |
| `customFilter(RequestMessageCreator, ResponseMessageCreator, LoggingProperties)` | 创建自定义过滤器 |

## Spring Boot 集成

### 1. 配置全局WebClient Bean

```java
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClient() {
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
}
```

### 2. 在Service中使用

```java
@Service
public class UserService {

    private final WebClient webClient;

    public UserService(WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<User> createUser(User user) {
        return webClient.post()
            .uri("https://api.example.com/users")
            .header("Content-Type", "application/json")
            .bodyValue(user)
            .retrieve()
            .bodyToMono(User.class);
    }
}
```

## 日志输出示例

### GET请求示例

```
HTTP_REQUEST_RESPONSE: [GET] [https://api.example.com/users/123] | REQ: {no request body} | RESP: [200] {"id":123,"name":"John","email":"john@example.com"}
```

### POST请求示例

```
HTTP_REQUEST_RESPONSE: [POST] [https://api.example.com/users] | REQ: [reqId: REQ-456] [headers: {Content-Type=application/json, Authorization={masked}}] [body: {"name":"Jane","email":"jane@example.com"}] | RESP: [201] [headers: {Location=https://api.example.com/users/789}] [body: {"id":789,"status":"created"}]
```

### 错误响应示例

```
HTTP_REQUEST_RESPONSE: [PUT] [https://api.example.com/users/123] | REQ: [body: {"name":"Updated Name"}] | RESP: [400] {"error":"Bad Request","message":"Invalid name format"}
```

## 注意事项

1. **性能影响**：日志记录会轻微影响性能，建议在生产环境中根据需要调整日志级别
2. **敏感信息**：务必配置`maskedHeaders`和`maskedCookies`来屏蔽敏感信息
3. **日志大小**：大量请求体可能产生较大的日志，建议监控日志文件大小
4. **异步处理**：所有日志记录都是异步的，不会阻塞请求处理

## 测试

运行测试用例来验证功能：

```bash
mvn test -Dtest=UnifiedClientLoggingFilterTest
```

## 依赖

- Spring WebFlux
- Spring Boot 2.6.1+
- Java 11+

## 许可证

本项目使用与主项目相同的许可证。