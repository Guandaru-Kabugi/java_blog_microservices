package com.blog.gateway.config;

import com.blog.gateway.httpinterface.HttpGatewayInterface;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder getRestClientBuilder() {

        return RestClient.builder();
    }

    @Bean
    public HttpGatewayInterface  httpGatewayInterface(RestClient.Builder clientBuilder) {
        RestClient restClient = clientBuilder.baseUrl("http://USERS").build();
        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        return factory.createClient(HttpGatewayInterface.class);
    }

}
