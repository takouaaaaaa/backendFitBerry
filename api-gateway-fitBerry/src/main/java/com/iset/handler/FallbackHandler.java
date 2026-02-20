package com.iset.handler;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Component
public class FallbackHandler {
    
    public Mono<ServerResponse> userServiceFallback(ServerRequest request) {
        return buildFallbackResponse("User Service", "Le service utilisateur est temporairement indisponible");
    }
    
    public Mono<ServerResponse> articleServiceFallback(ServerRequest request) {
        return buildFallbackResponse("Article Service", "Le service articles est temporairement indisponible");
    }
    
    public Mono<ServerResponse> notificationServiceFallback(ServerRequest request) {
        return buildFallbackResponse("Notification Service", "Le service notifications est temporairement indisponible");
    }
    
    private Mono<ServerResponse> buildFallbackResponse(String service, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "SERVICE_UNAVAILABLE");
        response.put("service", service);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        
        return ServerResponse
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .bodyValue(response);
    }
}