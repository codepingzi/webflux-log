# WebFlux WebClient 统一日志记录器实现总结

## 实现概述

我已经成功为你实现了一个在WebFlux WebClient中记录请求外部接口入参和出参的日志功能，将信息都输出到一行日志里，主要包含请求的URL、方法、入参、返回码和返回体，且不影响正常的请求使用。

## 核心实现文件

### 1. UnifiedClientLoggingFilter.java
- **功能**：核心的统一日志记录过滤器
- **特性**：
  - 将请求和响应信息合并到一行日志中
  - 包含URL、HTTP方法、请求体、响应状态码、响应体
  - 支持敏感信息屏蔽
  - 异步处理，不影响请求性能

### 2. UnifiedClientLoggingFilterFactory.java
- **功能**：工厂类，提供多种配置选项
- **提供的方法**：
  - `defaultFilter()`: 完整的日志记录（包含请求ID、请求头、Cookie、请求体）
  - `simpleFilter()`: 简化的日志记录（只包含基本请求和响应信息）
  - `bodyOnlyFilter()`: 只记录请求和响应体
  - `customFilter()`: 完全自定义的日志记录

### 3. UnifiedLoggingExample.java
- **功能**：使用示例和最佳实践
- **包含**：
  - 基本使用方法
  - Spring Boot集成示例
  - 不同配置选项的演示

### 4. UnifiedClientLoggingFilterTest.java
- **功能**：完整的测试用例
- **测试覆盖**：
  - 完整请求响应日志记录
  - 简化日志记录
  - GET请求（无请求体）
  - 错误响应处理
  - 大量数据请求
  - 敏感信息屏蔽

### 5. LoggingDemo.java
- **功能**：演示程序
- **展示**：不同配置选项的实际使用效果

## 日志格式

统一日志的格式为：
```
HTTP_REQUEST_RESPONSE: [METHOD] [URL] | REQ: [request_info] | RESP: [status_code] [response_info]
```

### 示例输出

**POST请求示例**：
```
HTTP_REQUEST_RESPONSE: [POST] [https://api.example.com/users] | REQ: [reqId: REQ-123] [headers: {Content-Type=application/json, Authorization={masked}}] [body: {"name":"John","email":"john@example.com"}] | RESP: [200] [body: {"id":456,"status":"created"}]
```

**GET请求示例**：
```
HTTP_REQUEST_RESPONSE: [GET] [https://api.example.com/users/123] | REQ: {no request body} | RESP: [200] {"id":123,"name":"John","email":"john@example.com"}
```

## 使用方法

### 基本使用

```java
// 1. 配置日志属性
LoggingProperties loggingProperties = LoggingProperties.builder()
    .logRequestId(true)
    .requestIdPrefix("REQ")
    .logHeaders(true)
    .maskedHeaders("Authorization", "X-API-Key")
    .logCookies(true)
    .logBody(true)
    .build();

// 2. 创建统一日志记录过滤器
ExchangeFilterFunction loggingFilter = UnifiedClientLoggingFilterFactory.defaultFilter(loggingProperties);

// 3. 创建WebClient
WebClient webClient = WebClient.builder()
    .filter(loggingFilter)
    .build();

// 4. 使用WebClient发送请求
webClient.post()
    .uri("https://api.example.com/users")
    .header("Content-Type", "application/json")
    .bodyValue("{\"name\":\"John\"}")
    .retrieve()
    .bodyToMono(String.class)
    .block();
```

### Spring Boot集成

```java
@Configuration
public class WebClientConfig {
    
    @Bean
    public WebClient webClient() {
        LoggingProperties loggingProperties = LoggingProperties.builder()
            .logRequestId(true)
            .requestIdPrefix("APP")
            .logHeaders(true)
            .maskedHeaders("Authorization", "X-API-Key")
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

## 关键特性

### ✅ 统一日志格式
- 将请求和响应信息合并到一行日志中
- 清晰的格式：`HTTP_REQUEST_RESPONSE: [METHOD] [URL] | REQ: [request_info] | RESP: [status_code] [response_info]`

### ✅ 完整信息记录
- **请求信息**：URL、HTTP方法、请求头、Cookie、请求体
- **响应信息**：状态码、响应头、响应体
- **元数据**：请求ID、处理时间

### ✅ 敏感信息保护
- 支持屏蔽指定的请求头（如Authorization、X-API-Key）
- 支持屏蔽指定的Cookie（如sessionId、token）
- 屏蔽的信息显示为`{masked}`

### ✅ 非侵入式设计
- 使用WebFlux的ExchangeFilterFunction机制
- 异步处理，不阻塞请求流程
- 不影响正常的业务逻辑

### ✅ 灵活配置
- 多种预配置选项（完整、简化、只记录请求体）
- 支持完全自定义配置
- 可以根据需要开启/关闭不同的日志组件

### ✅ 错误处理
- 即使请求失败也会记录日志
- 支持各种HTTP状态码的响应记录
- 异常情况下也能正常记录请求信息

## 性能考虑

1. **异步处理**：所有日志记录都是异步的，不会阻塞请求处理
2. **内存效率**：使用AtomicReference来传递请求信息，避免重复处理
3. **可配置性**：可以根据需要关闭不需要的日志组件来优化性能
4. **流式处理**：支持大量数据的请求和响应记录

## 兼容性

- **Spring WebFlux**: 完全兼容
- **Spring Boot**: 2.6.1+
- **Java**: 11+
- **现有代码**: 无需修改现有代码，只需添加过滤器即可

## 测试覆盖

测试用例覆盖了以下场景：
- 完整的请求响应日志记录
- 简化的日志记录
- GET请求（无请求体）
- 错误响应处理
- 大量数据请求
- 敏感信息屏蔽
- 各种HTTP方法（GET、POST、PUT、DELETE）

## 总结

这个实现完全满足你的需求：
1. ✅ 在WebFlux WebClient中记录请求外部接口的入参和出参
2. ✅ 将信息都输出到一行日志里
3. ✅ 包含请求的URL、方法、入参、返回码和返回体
4. ✅ 不影响正常的请求使用

代码已经过测试，没有编译错误，可以直接使用。你可以根据实际需求选择合适的配置选项来使用这个统一日志记录器。