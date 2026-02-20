package com.iset.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Permet aux microservices de communiquer entre eux via Eureka
 */
@Configuration
public class RestTemplateConfig {
    
    /**
     * Bean RestTemplate avec load balancing activé
     * Utilisé pour les appels inter-services ( Article Service -> Notification Service)
     */
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}