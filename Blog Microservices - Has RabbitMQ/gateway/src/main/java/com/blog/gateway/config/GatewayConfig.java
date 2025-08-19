package com.blog.gateway.config;

import com.blog.gateway.filters.AuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {

    private final AuthFilter authFilter;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder){
        return builder.routes()
                .route("users", predicateSpec -> predicateSpec.path("/api/users/**").filters(f -> f.filter(authFilter)).uri("lb://USERS"))
                .route("posts", predicateSpec -> predicateSpec.path("/api/posts/**", "/api/posts").filters(f -> f.filter(authFilter)).uri("lb://POSTS"))
                .route("comments", predicateSpec -> predicateSpec.path("/api/comments/**", "/api/comments").filters(f -> f.filter(authFilter)).uri("lb://COMMENTS"))
                .build();
    }
}
