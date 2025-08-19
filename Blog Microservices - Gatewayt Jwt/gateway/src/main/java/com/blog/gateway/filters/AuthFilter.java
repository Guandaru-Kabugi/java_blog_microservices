package com.blog.gateway.filters;

import com.blog.gateway.config.RouteValidator;
import com.blog.gateway.service.JwtService;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuthFilter implements GatewayFilter {

    private final RouteValidator routeValidator;
    private final JwtService jwtService;

    public AuthFilter(RouteValidator routeValidator, JwtService jwtService) {
        this.routeValidator = routeValidator;
        this.jwtService = jwtService;
    }


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        if(routeValidator.isSecured.test(request)) {
            if(!request.getHeaders().containsKey("Authorization")) {
                return this.errors(exchange, HttpStatus.UNAUTHORIZED);
            }
            String authorization = request.getHeaders().getFirst("Authorization");
            assert authorization != null;
            if(!authorization.startsWith("Bearer ")) {
                return this.errors(exchange, HttpStatus.UNAUTHORIZED);
            }
            authorization = authorization.substring(7);
            try{
                jwtService.validateToken(authorization);
            }catch(Exception e){
                return this.errors(exchange, HttpStatus.UNAUTHORIZED);
            }

        }

        return chain.filter(exchange);
    }
    private Mono<Void> errors(ServerWebExchange exchange, HttpStatus status) {
        ServerHttpResponse  response = exchange.getResponse();
        response.setStatusCode(status);
        return  response.setComplete();
    }
}
