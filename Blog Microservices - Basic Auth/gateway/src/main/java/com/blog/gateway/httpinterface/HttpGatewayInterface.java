package com.blog.gateway.httpinterface;

import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange
public interface HttpGatewayInterface {

    @PostExchange("/internal/validate")
    void validate(@RequestHeader("Authorization")  String authorization);
}
