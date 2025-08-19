package com.blog.gateway.filters;

import com.blog.gateway.config.RolePermissionConfig;
import com.blog.gateway.config.RouteValidator;
import com.blog.gateway.service.JwtService;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
public class AuthFilter implements GatewayFilter {

    private final RouteValidator routeValidator;
    private final JwtService jwtService;
    private final RolePermissionConfig rolePermissionConfig;

    public AuthFilter(RouteValidator routeValidator, JwtService jwtService,
                      RolePermissionConfig rolePermissionConfig) {
        this.routeValidator = routeValidator;
        this.jwtService = jwtService;
        this.rolePermissionConfig = rolePermissionConfig;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if(routeValidator.isSecured.test(request)) {
            if(!request.getHeaders().containsKey("Authorization")) {
                return this.errors(exchange, "Authorization header is missing", HttpStatus.UNAUTHORIZED);
            }

            String authorization = request.getHeaders().getFirst("Authorization");
            assert authorization != null;

            if(!authorization.startsWith("Bearer ")) {
                return this.errors(exchange, "Invalid authorization format", HttpStatus.UNAUTHORIZED);
            }

            String token = authorization.substring(7);

            try {
                jwtService.validateToken(token);

                String userRole = jwtService.getRoleFromToken(token);
                String username = jwtService.getUsernameFromToken(token);
                String path = request.getPath().value();
                String method = request.getMethod().name();

                // Check permissions using configuration
                if (!rolePermissionConfig.hasPermission(userRole, path, method)) {
                    return this.errors(exchange,
                            String.format("Access denied. Role '%s' cannot %s %s", userRole, method, path),
                            HttpStatus.FORBIDDEN);
                }

                // Add user info to headers for downstream services
                ServerHttpRequest modifiedRequest = request.mutate()
                        .header("X-User-Role", userRole)
                        .header("X-Username", username)
                        .build();

                return chain.filter(exchange.mutate().request(modifiedRequest).build());

            } catch(Exception e) {
                return this.errors(exchange, "Invalid or expired token: " + e.getMessage(), HttpStatus.UNAUTHORIZED);
            }
        }

        return chain.filter(exchange);
    }

    private Mono<Void> errors(ServerWebExchange exchange, String message, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add("Content-Type", "application/json");

        String jsonResponse = String.format(
                "{\"error\":\"%s\",\"message\":\"%s\",\"status\":%d,\"timestamp\":\"%s\"}",
                status.getReasonPhrase(),
                message.replace("\"", "\\\""),
                status.value(),
                java.time.Instant.now().toString()
        );

        DataBuffer buffer = response.bufferFactory().wrap(jsonResponse.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
