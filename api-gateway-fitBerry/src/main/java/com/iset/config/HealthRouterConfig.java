package com.iset.config;

import com.iset.handler.CircuitBreakerHealthHandler;
import com.iset.handler.FallbackHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;

@Configuration
public class HealthRouterConfig {
    
    @Bean
    public RouterFunction<ServerResponse> healthRoutes(CircuitBreakerHealthHandler healthHandler, 
                                                        FallbackHandler fallbackHandler) {
        return RouterFunctions
                // Health check routes
                .route(GET("/api/health/circuit-breakers"), healthHandler::getAllCircuitBreakers)
                .andRoute(GET("/api/circuit-breaker/{name}"), healthHandler::getCircuitBreakerByName)
                
                // Fallback routes
                .andRoute(GET("/fallback/user-service"), fallbackHandler::userServiceFallback)
                .andRoute(GET("/fallback/article-service"), fallbackHandler::articleServiceFallback)
                .andRoute(GET("/fallback/notification-service"), fallbackHandler::notificationServiceFallback);
    }
}