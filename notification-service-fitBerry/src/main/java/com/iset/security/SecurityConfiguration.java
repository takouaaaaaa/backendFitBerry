package com.iset.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfiguration {
    
    private final JwtAuthConverter jwtAuthConverter;

    public SecurityConfiguration(JwtAuthConverter jwtAuthConverter) {
        this.jwtAuthConverter = jwtAuthConverter;
    }

    @Bean
    public SecurityFilterChain configure(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable());
        
        // Configure authorization
        http.authorizeHttpRequests(auth -> auth
            // ✅ NOUVEAU: Endpoint public pour les appels inter-services
            .requestMatchers(HttpMethod.POST, "/api/notifications/internal/**").permitAll()
            
            // Tous les autres endpoints de notification nécessitent une authentification
            .requestMatchers("/api/notifications/**").authenticated()
            
            // Default: require authentication
            .anyRequest().authenticated()
        );
        
        http.oauth2ResourceServer(ors -> {
            ors.jwt(jwtConfigurer -> jwtConfigurer.jwtAuthenticationConverter(jwtAuthConverter));
        });
        
        http.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        
        return http.build();
    }
}