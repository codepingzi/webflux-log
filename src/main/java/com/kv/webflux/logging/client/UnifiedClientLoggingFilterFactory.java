package com.kv.webflux.logging.client;

import com.kv.webflux.logging.client.request.message.BaseRequestMessageCreator;
import com.kv.webflux.logging.client.request.message.RequestMessageCreator;
import com.kv.webflux.logging.client.request.message.formatter.*;
import com.kv.webflux.logging.client.response.message.BaseResponseMessageCreator;
import com.kv.webflux.logging.client.response.message.ResponseMessageCreator;
import com.kv.webflux.logging.client.response.message.formatter.*;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;

import java.util.ArrayList;
import java.util.List;

/**
 * 统一WebClient日志记录过滤器工厂
 * 提供便捷的方法来创建统一的请求响应日志记录器
 */
public class UnifiedClientLoggingFilterFactory {

    /**
     * 创建默认的统一日志记录过滤器
     * 包含请求ID、请求头、Cookie和请求/响应体的记录
     */
    public static ExchangeFilterFunction defaultFilter(LoggingProperties loggingProperties) {
        // 创建请求消息格式化器
        List<RequestMetadataMessageFormatter> requestFormatters = new ArrayList<>();
        requestFormatters.add(new ReqIdClientRequestFormatter());
        requestFormatters.add(new HeaderClientRequestFormatter());
        requestFormatters.add(new CookieClientRequestFormatter());
        
        RequestMessageCreator requestMessageCreator = new BaseRequestMessageCreator(
            loggingProperties, 
            requestFormatters, 
            new BodyClientRequestFormatter()
        );

        // 创建响应消息格式化器
        List<ResponseMetadataMessageFormatter> responseFormatters = new ArrayList<>();
        responseFormatters.add(new ReqIdClientResponseFormatter());
        responseFormatters.add(new HeaderClientResponseFormatter());
        responseFormatters.add(new CookieClientResponseFormatter());
        
        ResponseMessageCreator responseMessageCreator = new BaseResponseMessageCreator(
            loggingProperties, 
            responseFormatters, 
            new BodyClientResponseFormatter()
        );

        return new UnifiedClientLoggingFilter(requestMessageCreator, responseMessageCreator, loggingProperties);
    }

    /**
     * 创建简化的统一日志记录过滤器
     * 只记录基本的请求和响应信息，不包含请求头、Cookie等详细信息
     */
    public static ExchangeFilterFunction simpleFilter(LoggingProperties loggingProperties) {
        // 创建简化的请求消息格式化器（只包含请求体）
        RequestMessageCreator requestMessageCreator = new BaseRequestMessageCreator(
            loggingProperties, 
            new ArrayList<>(), 
            new BodyClientRequestFormatter()
        );

        // 创建简化的响应消息格式化器（只包含响应体）
        ResponseMessageCreator responseMessageCreator = new BaseResponseMessageCreator(
            loggingProperties, 
            new ArrayList<>(), 
            new BodyClientResponseFormatter()
        );

        return new UnifiedClientLoggingFilter(requestMessageCreator, responseMessageCreator, loggingProperties);
    }

    /**
     * 创建自定义的统一日志记录过滤器
     * 允许完全自定义请求和响应消息的格式化
     */
    public static ExchangeFilterFunction customFilter(RequestMessageCreator requestMessageCreator,
                                                    ResponseMessageCreator responseMessageCreator,
                                                    LoggingProperties loggingProperties) {
        return new UnifiedClientLoggingFilter(requestMessageCreator, responseMessageCreator, loggingProperties);
    }

    /**
     * 创建只记录请求和响应体的统一日志记录过滤器
     * 适用于只需要记录数据交换的场景
     */
    public static ExchangeFilterFunction bodyOnlyFilter(LoggingProperties loggingProperties) {
        // 只记录请求体
        RequestMessageCreator requestMessageCreator = new BaseRequestMessageCreator(
            loggingProperties, 
            new ArrayList<>(), 
            new BodyClientRequestFormatter()
        );

        // 只记录响应体
        ResponseMessageCreator responseMessageCreator = new BaseResponseMessageCreator(
            loggingProperties, 
            new ArrayList<>(), 
            new BodyClientResponseFormatter()
        );

        return new UnifiedClientLoggingFilter(requestMessageCreator, responseMessageCreator, loggingProperties);
    }
}