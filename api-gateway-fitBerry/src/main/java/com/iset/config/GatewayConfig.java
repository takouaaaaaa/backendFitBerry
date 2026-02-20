package com.iset.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.resilience4j.core.registry.EntryAddedEvent;
import io.github.resilience4j.core.registry.EntryRemovedEvent;
import io.github.resilience4j.core.registry.EntryReplacedEvent;
import io.github.resilience4j.core.registry.RegistryEventConsumer;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class GatewayConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(GatewayConfig.class);
    
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // User Service Route with Circuit Breaker - UPPERCASE
                .route("user-service", r -> r
                        .path("/api/users/**", "/api/clients/**", "/api/admin/**", "/api/plans/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("userServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/user-service")))
                        .uri("lb://USER-SERVICE-FITBERRY"))
                
                // Article Service Route with Circuit Breaker - UPPERCASE
                .route("article-service", r -> r
                        .path("/api/articles/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("articleServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/article-service")))
                        .uri("lb://ARTICLE-SERVICE-FITBERRY"))
                
                // Uploads Route with Circuit Breaker - UPPERCASE
                .route("uploads-route", r -> r
                        .path("/uploads/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("articleServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/article-service")))
                        .uri("lb://ARTICLE-SERVICE-FITBERRY"))
                
                // Notification Service Route with Circuit Breaker - UPPERCASE
                .route("notification-service", r -> r
                        .path("/api/notifications/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("notificationServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/notification-service")))
                        .uri("lb://NOTIFICATION-SERVICE-FITBERRY"))
                
                .build();
    }
    
    @Bean
    public RegistryEventConsumer<CircuitBreaker> myCircuitBreakerRegistryEventConsumer() {
        return new RegistryEventConsumer<CircuitBreaker>() {
       
			@Override
			public void onEntryAddedEvent(EntryAddedEvent<CircuitBreaker> entryAddedEvent) {
				CircuitBreaker addedCircuitBreaker = entryAddedEvent.getAddedEntry();
                logger.info("Circuit Breaker '{}' ajouté avec état: {}", 
                        addedCircuitBreaker.getName(), 
                        addedCircuitBreaker.getState());
				
			}

			@Override
			public void onEntryRemovedEvent(EntryRemovedEvent<CircuitBreaker> entryRemovedEvent) {
				CircuitBreaker removedCircuitBreaker = entryRemovedEvent.getRemovedEntry();
                logger.info("Circuit Breaker '{}' supprimé", removedCircuitBreaker.getName());
				
			}

			@Override
			public void onEntryReplacedEvent(EntryReplacedEvent<CircuitBreaker> entryReplacedEvent) {
				// TODO Auto-generated method stub
				
			}
        };
    }
}