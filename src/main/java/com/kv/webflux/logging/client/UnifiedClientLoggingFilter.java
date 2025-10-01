package com.kv.webflux.logging.client;

import com.kv.webflux.logging.client.request.message.RequestMessageCreator;
import com.kv.webflux.logging.client.response.message.ResponseData;
import com.kv.webflux.logging.client.response.message.ResponseMessageCreator;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicReference;

/**
 * 统一的WebClient日志记录过滤器
 * 将请求和响应信息合并到一行日志中，包含URL、方法、入参、返回码和返回体
 */
public class UnifiedClientLoggingFilter implements ExchangeFilterFunction {

    private static final Log log = LogFactory.getLog(UnifiedClientLoggingFilter.class);
    
    private final RequestMessageCreator requestMessageCreator;
    private final ResponseMessageCreator responseMessageCreator;
    private final LoggingProperties loggingProperties;

    public UnifiedClientLoggingFilter(RequestMessageCreator requestMessageCreator, 
                                    ResponseMessageCreator responseMessageCreator,
                                    LoggingProperties loggingProperties) {
        this.requestMessageCreator = requestMessageCreator;
        this.responseMessageCreator = responseMessageCreator;
        this.loggingProperties = loggingProperties;
    }

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        // 使用AtomicReference来存储请求信息，以便在响应时使用
        AtomicReference<String> requestInfo = new AtomicReference<>();
        
        return requestMessageCreator.createMessage(request)
                .doOnNext(requestInfo::set)
                .then(next.exchange(request))
                .elapsed()
                .flatMap(tuple -> {
                    Long responseTimeMillis = tuple.getT1();
                    ClientResponse response = tuple.getT2();
                    
                    return responseMessageCreator.formatMessage(responseTimeMillis, response)
                            .map(responseData -> {
                                // 合并请求和响应信息到一行日志
                                String unifiedLogMessage = createUnifiedLogMessage(
                                    requestInfo.get(), 
                                    responseData.getLogMessage(),
                                    request.method().name(),
                                    request.url().toString(),
                                    response.rawStatusCode()
                                );
                                
                                log.info(unifiedLogMessage);
                                return responseData.getResponse();
                            });
                });
    }

    /**
     * 创建统一的日志消息
     * 格式: HTTP_REQUEST_RESPONSE: [METHOD] [URL] | REQ: [request_info] | RESP: [response_info]
     */
    private String createUnifiedLogMessage(String requestInfo, String responseInfo, 
                                         String method, String url, int statusCode) {
        StringBuilder unifiedMessage = new StringBuilder();
        
        // 基本信息
        unifiedMessage.append("HTTP_REQUEST_RESPONSE: [")
                     .append(method)
                     .append("] [")
                     .append(url)
                     .append("] | ");
        
        // 请求信息
        unifiedMessage.append("REQ: ");
        if (requestInfo != null && !requestInfo.isEmpty()) {
            // 提取请求体信息（去掉"REQUEST: METHOD URL"前缀）
            String requestBody = extractRequestBody(requestInfo, method, url);
            unifiedMessage.append(requestBody);
        } else {
            unifiedMessage.append("{no request body}");
        }
        
        // 响应信息
        unifiedMessage.append(" | RESP: [")
                     .append(statusCode)
                     .append("] ");
        
        if (responseInfo != null && !responseInfo.isEmpty()) {
            // 提取响应体信息（去掉"RESPONSE:"前缀和时间信息）
            String responseBody = extractResponseBody(responseInfo);
            unifiedMessage.append(responseBody);
        } else {
            unifiedMessage.append("{no response body}");
        }
        
        return unifiedMessage.toString();
    }

    /**
     * 从请求日志中提取请求体信息
     */
    private String extractRequestBody(String requestInfo, String method, String url) {
        String prefix = "REQUEST: " + method + " " + url;
        if (requestInfo.startsWith(prefix)) {
            String bodyInfo = requestInfo.substring(prefix.length()).trim();
            return bodyInfo.isEmpty() ? "{no request body}" : bodyInfo;
        }
        return requestInfo;
    }

    /**
     * 从响应日志中提取响应体信息
     */
    private String extractResponseBody(String responseInfo) {
        // 去掉"RESPONSE:"前缀和状态码信息
        String bodyInfo = responseInfo;
        if (bodyInfo.startsWith("RESPONSE:")) {
            bodyInfo = bodyInfo.substring("RESPONSE:".length()).trim();
        }
        
        // 去掉时间信息（格式: [time: XXXms]）
        int timeIndex = bodyInfo.indexOf("[time:");
        if (timeIndex != -1) {
            int endIndex = bodyInfo.indexOf("]", timeIndex);
            if (endIndex != -1) {
                bodyInfo = bodyInfo.substring(0, timeIndex).trim() + 
                          bodyInfo.substring(endIndex + 1).trim();
            }
        }
        
        // 去掉状态码信息（格式: [status: XXX]）
        int statusIndex = bodyInfo.indexOf("[status:");
        if (statusIndex != -1) {
            int endIndex = bodyInfo.indexOf("]", statusIndex);
            if (endIndex != -1) {
                bodyInfo = bodyInfo.substring(0, statusIndex).trim() + 
                          bodyInfo.substring(endIndex + 1).trim();
            }
        }
        
        return bodyInfo.isEmpty() ? "{no response body}" : bodyInfo;
    }
}