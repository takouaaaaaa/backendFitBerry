package com.iset.handler;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CircuitBreakerHealthHandler {
    
    private final CircuitBreakerRegistry circuitBreakerRegistry;
    
    public CircuitBreakerHealthHandler(CircuitBreakerRegistry circuitBreakerRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }
    
    public Mono<ServerResponse> getAllCircuitBreakers(ServerRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        List<Map<String, Object>> breakers = circuitBreakerRegistry.getAllCircuitBreakers()
                .stream()
                .map(this::buildCircuitBreakerInfo)
                .collect(Collectors.toList());
        
        response.put("total", breakers.size());
        response.put("circuitBreakers", breakers);
        
        return ServerResponse.ok().bodyValue(response);
    }
    
    public Mono<ServerResponse> getCircuitBreakerByName(ServerRequest request) {
        String name = request.pathVariable("name");
        
        return circuitBreakerRegistry.find(name)
                .map(this::buildCircuitBreakerInfo)
                .map(info -> ServerResponse.ok().bodyValue(info))
                .orElseGet(() -> ServerResponse.notFound().build());
    }
    
    private Map<String, Object> buildCircuitBreakerInfo(CircuitBreaker cb) {
        Map<String, Object> info = new HashMap<>();
        info.put("name", cb.getName());
        info.put("state", cb.getState().toString());
        info.put("metrics", buildMetrics(cb));
        info.put("config", buildConfig(cb));
        
        return info;
    }
    
    private Map<String, Object> buildMetrics(CircuitBreaker cb) {
        Map<String, Object> metrics = new HashMap<>();
        var stats = cb.getMetrics();
        
        metrics.put("numberOfSuccessfulCalls", stats.getNumberOfSuccessfulCalls());
        metrics.put("numberOfFailedCalls", stats.getNumberOfFailedCalls());
        metrics.put("numberOfNotPermittedCalls", stats.getNumberOfNotPermittedCalls());
        metrics.put("failureRate", String.format("%.2f%%", stats.getFailureRate()));
        metrics.put("slowCallRate", String.format("%.2f%%", stats.getSlowCallRate()));
        
        return metrics;
    }
    
    private Map<String, Object> buildConfig(CircuitBreaker cb) {
        Map<String, Object> config = new HashMap<>();
        var cbConfig = cb.getCircuitBreakerConfig();
        
        config.put("failureRateThreshold", cbConfig.getFailureRateThreshold() + "%");
        config.put("slidingWindowSize", cbConfig.getSlidingWindowSize());
        config.put("minimumNumberOfCalls", cbConfig.getMinimumNumberOfCalls());
        config.put("permittedNumberOfCallsInHalfOpenState", cbConfig.getPermittedNumberOfCallsInHalfOpenState());
        
        return config;
    }
}