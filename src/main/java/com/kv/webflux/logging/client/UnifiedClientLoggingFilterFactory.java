package com.kv.webflux.logging.client;

import com.kv.webflux.logging.client.message.UnifiedLogMessageCreator;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;

/**
 * 统一客户端日志过滤器工厂类
 * 提供简单的配置和使用方式
 */
public class UnifiedClientLoggingFilterFactory {

    /**
     * 创建默认的统一日志过滤器
     * 记录所有信息：URL、方法、请求头、请求体、响应状态码、响应头、响应体
     */
    public static ExchangeFilterFunction defaultFilter() {
        LoggingProperties properties = LoggingProperties.builder()
                .logHeaders(true)
                .logBody(true)
                .logRequestId(false)
                .logCookies(false)
                .build();
        
        return new UnifiedClientLoggingFilter(new UnifiedLogMessageCreator(properties));
    }

    /**
     * 创建自定义的统一日志过滤器
     * 
     * @param properties 日志配置属性
     * @return 统一日志过滤器
     */
    public static ExchangeFilterFunction customFilter(LoggingProperties properties) {
        return new UnifiedClientLoggingFilter(new UnifiedLogMessageCreator(properties));
    }

    /**
     * 创建只记录基础信息的统一日志过滤器
     * 记录：URL、方法、响应状态码、耗时
     */
    public static ExchangeFilterFunction basicFilter() {
        LoggingProperties properties = LoggingProperties.builder()
                .logHeaders(false)
                .logBody(false)
                .logRequestId(false)
                .logCookies(false)
                .build();
        
        return new UnifiedClientLoggingFilter(new UnifiedLogMessageCreator(properties));
    }

    /**
     * 创建记录请求和响应体的统一日志过滤器
     * 记录：URL、方法、请求体、响应状态码、响应体、耗时
     */
    public static ExchangeFilterFunction bodyOnlyFilter() {
        LoggingProperties properties = LoggingProperties.builder()
                .logHeaders(false)
                .logBody(true)
                .logRequestId(false)
                .logCookies(false)
                .build();
        
        return new UnifiedClientLoggingFilter(new UnifiedLogMessageCreator(properties));
    }

    /**
     * 创建记录请求头但掩码敏感信息的统一日志过滤器
     * 
     * @param maskedHeaders 需要掩码的请求头名称
     * @return 统一日志过滤器
     */
    public static ExchangeFilterFunction secureFilter(String... maskedHeaders) {
        LoggingProperties properties = LoggingProperties.builder()
                .logHeaders(true)
                .maskedHeaders(maskedHeaders)
                .logBody(true)
                .logRequestId(false)
                .logCookies(false)
                .build();
        
        return new UnifiedClientLoggingFilter(new UnifiedLogMessageCreator(properties));
    }
}