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
            // Public endpoints - anyone can view articles and images
            .requestMatchers(HttpMethod.GET, "/api/articles").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/articles/{articleId}").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/articles/{articleId}/commentaires").permitAll()
            .requestMatchers("/uploads/**").permitAll() // Public access to uploaded files
            
            // Nutritionist endpoints - only nutritionists can create/edit/delete articles
            .requestMatchers(HttpMethod.POST, "/api/articles/nutritionniste/**").hasRole("NUTRITIONNISTE")
            .requestMatchers(HttpMethod.PUT, "/api/articles/*/nutritionniste/**").hasRole("NUTRITIONNISTE")
            .requestMatchers(HttpMethod.DELETE, "/api/articles/*/nutritionniste/**").hasRole("NUTRITIONNISTE")
            .requestMatchers(HttpMethod.POST, "/api/articles/upload-image").hasRole("NUTRITIONNISTE")
            
            // Comment endpoints - authenticated users can comment
            .requestMatchers(HttpMethod.POST, "/api/articles/*/commentaires").authenticated()
            .requestMatchers(HttpMethod.DELETE, "/api/articles/commentaires/**").authenticated()
            
            // Admin endpoints - only admins
            .requestMatchers("/api/articles/admin/**").hasRole("ADMIN")
            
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