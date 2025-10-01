package com.kv.webflux.logging.client.message;

import com.kv.webflux.logging.client.LoggingProperties;
import com.kv.webflux.logging.client.LoggingUtils;
import com.kv.webflux.logging.provider.BodyProvider;
import com.kv.webflux.logging.provider.HeaderProvider;
import com.kv.webflux.logging.provider.HttpStatusProvider;
import com.kv.webflux.logging.provider.ProviderUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 统一日志消息创建器，将请求和响应信息合并到一行日志中
 */
public class UnifiedLogMessageCreator {

    private final LoggingProperties properties;
    private final BodyProvider bodyProvider;
    private final HeaderProvider headerProvider;
    private final HttpStatusProvider httpStatusProvider;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ISO_INSTANT;

    public UnifiedLogMessageCreator(LoggingProperties properties) {
        this.properties = properties;
        this.bodyProvider = new BodyProvider();
        this.headerProvider = new HeaderProvider();
        this.httpStatusProvider = new HttpStatusProvider();
    }

    /**
     * 创建统一的日志消息
     * 格式：HTTP_CLIENT [时间] [耗时] [方法] [URL] [请求头] [请求体] -> [状态码] [响应头] [响应体]
     */
    public Mono<String> createUnifiedLogMessage(ClientRequest request, ClientResponse response, 
                                               Instant requestTime, long elapsedTimeMs) {
        
        StringBuilder logMessage = new StringBuilder();
        
        // 基础信息
        logMessage.append("HTTP_CLIENT [")
                  .append(timeFormatter.format(requestTime))
                  .append("] [")
                  .append(elapsedTimeMs)
                  .append("ms] [")
                  .append(request.method().name())
                  .append("] [")
                  .append(request.url())
                  .append("]");
        
        // 请求头信息
        if (properties.isLogHeaders()) {
            String headersInfo = formatHeaders(request.headers(), properties.getMaskedHeaders());
            logMessage.append(" [Headers: ").append(headersInfo).append("]");
        }
        
        // 请求体信息
        if (properties.isLogBody()) {
            return extractRequestBody(request)
                    .flatMap(requestBody -> {
                        logMessage.append(" [Request: ").append(requestBody).append("]");
                        return formatResponse(response, logMessage);
                    });
        } else {
            return formatResponse(response, logMessage);
        }
    }

    private Mono<String> formatResponse(ClientResponse response, StringBuilder logMessage) {
        // 响应状态码
        logMessage.append(" -> [")
                  .append(response.rawStatusCode())
                  .append("]");
        
        // 响应头信息
        if (properties.isLogHeaders()) {
            String responseHeadersInfo = formatHeaders(response.headers().asHttpHeaders(), properties.getMaskedHeaders());
            logMessage.append(" [ResponseHeaders: ").append(responseHeadersInfo).append("]");
        }
        
        // 响应体信息
        if (properties.isLogBody()) {
            return extractResponseBody(response)
                    .map(responseBody -> {
                        logMessage.append(" [Response: ").append(responseBody).append("]");
                        return logMessage.toString();
                    });
        } else {
            return Mono.just(logMessage.toString());
        }
    }

    private String formatHeaders(HttpHeaders headers, String[] maskedHeaders) {
        if (headers.isEmpty()) {
            return "{}";
        }
        
        StringBuilder headerInfo = new StringBuilder("{");
        boolean first = true;
        
        for (Map.Entry<String, java.util.List<String>> entry : headers.entrySet()) {
            if (!first) {
                headerInfo.append(", ");
            }
            first = false;
            
            String headerName = entry.getKey();
            String headerValue = entry.getValue().toString();
            
            // 检查是否需要掩码
            if (ProviderUtils.shouldMask(headerName, maskedHeaders)) {
                headerValue = LoggingUtils.DEFAULT_MASK;
            }
            
            headerInfo.append(headerName).append("=").append(headerValue);
        }
        
        headerInfo.append("}");
        return headerInfo.toString();
    }

    private Mono<String> extractRequestBody(ClientRequest request) {
        return bodyProvider.createMessage(request.body())
                .map(body -> body.isEmpty() ? LoggingUtils.NO_BODY_MESSAGE : body)
                .onErrorReturn(LoggingUtils.EMPTY_MESSAGE);
    }

    private Mono<String> extractResponseBody(ClientResponse response) {
        return bodyProvider.createMessage(response.bodyToMono(String.class))
                .map(body -> body.isEmpty() ? LoggingUtils.NO_BODY_MESSAGE : body)
                .onErrorReturn(LoggingUtils.EMPTY_MESSAGE);
    }
}