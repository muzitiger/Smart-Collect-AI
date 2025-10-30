package com.ai.collection.common.config;

import com.ai.collection.common.event.AIServiceCallEvent;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * AI服务监控配置
 */
@Configuration
public class AIServiceMonitoringConfig {

    /**
     * AI服务调用计数器
     */
    @Bean
    public Counter aiServiceCallCounter(MeterRegistry meterRegistry) {
        return Counter.builder("ai.service.calls.total")
                .description("Total number of AI service calls")
                .register(meterRegistry);
    }

    /**
     * AI服务响应时间计时器
     */
    @Bean
    public Timer aiServiceResponseTimer(MeterRegistry meterRegistry) {
        return Timer.builder("ai.service.response.time")
                .description("AI service response time")
                .register(meterRegistry);
    }

    /**
     * AI服务错误计数器
     */
    @Bean
    public Counter aiServiceErrorCounter(MeterRegistry meterRegistry) {
        return Counter.builder("ai.service.errors.total")
                .description("Total number of AI service errors")
                .register(meterRegistry);
    }
}

/**
 * AI服务监控事件监听器
 */
@Component
class AIServiceMonitor {

    private final MeterRegistry meterRegistry;

    public AIServiceMonitor(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    /**
     * 监听AI服务调用事件
     */
    @EventListener
    public void handleAIServiceCall(AIServiceCallEvent event) {
        // 记录AI服务调用次数
        Counter.builder("ai.service.calls")
                .tag("service", event.getServiceName())
                .tag("status", event.getStatus())
                .tag("model", event.getModelName())
                .register(meterRegistry)
                .increment();

        // 记录响应时间
        Timer.builder("ai.service.response.time")
                .tag("service", event.getServiceName())
                .tag("model", event.getModelName())
                .register(meterRegistry)
                .record(event.getResponseTime(), TimeUnit.MILLISECONDS);

        // 记录错误
        if ("error".equals(event.getStatus())) {
            Counter.builder("ai.service.errors")
                    .tag("service", event.getServiceName())
                    .tag("error_type", event.getErrorType())
                    .register(meterRegistry)
                    .increment();
        }
    }
}

