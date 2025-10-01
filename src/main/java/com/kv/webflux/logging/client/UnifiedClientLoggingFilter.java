package com.kv.webflux.logging.client;

import com.kv.webflux.logging.client.message.UnifiedLogMessageCreator;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * 统一的客户端日志过滤器，将请求和响应信息合并到一行日志中
 * 包含：URL、方法、入参、返回码、返回体、耗时等信息
 */
public class UnifiedClientLoggingFilter implements ExchangeFilterFunction {

    private static final Log log = LogFactory.getLog(UnifiedClientLoggingFilter.class);
    private final UnifiedLogMessageCreator messageCreator;

    public UnifiedClientLoggingFilter(UnifiedLogMessageCreator messageCreator) {
        this.messageCreator = messageCreator;
    }

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        long startTime = System.currentTimeMillis();
        Instant requestTime = Instant.now();
        
        return next.exchange(request)
                .elapsed()
                .flatMap(tuple -> {
                    long elapsedTime = tuple.getT1();
                    ClientResponse response = tuple.getT2();
                    
                    return messageCreator.createUnifiedLogMessage(request, response, requestTime, elapsedTime)
                            .doOnNext(logMessage -> log.info(logMessage))
                            .map(logMessage -> response);
                });
    }
}