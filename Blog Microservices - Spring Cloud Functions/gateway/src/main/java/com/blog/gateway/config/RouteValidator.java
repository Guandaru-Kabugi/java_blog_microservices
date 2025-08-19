package com.blog.gateway.config;

import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Component
public class RouteValidator {

    public static final List<String> routes = List.of(
            "/api/users/register",
            "/api/users/login",
            "/eureka",
            "/api/internal/user/**",
            "/internal/posts/**"
    );
    public Predicate<ServerHttpRequest> isSecured =
            request -> routes.stream()
                    .noneMatch(uri -> request.getURI().getPath().contains(uri));
}