package com.api_gateway_jwt.demo.apiGateway_jwt.filter.optional;

import com.api_gateway_jwt.demo.apiGateway_jwt.JwtUtill;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collections;

@Component
public class Filter extends AbstractGatewayFilterFactory<Filter.Config> {

    @Autowired
    JwtUtill jwtUtill;

    public Filter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getPath().toString();
            if (path.startsWith("/auth")) {
                return chain.filter(exchange);
            }

            if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                return Mono.error(new RuntimeException("Token is missing"));
            }

            String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            String token;

            if (header != null && header.startsWith("Bearer ")) {
                token = header.substring(7);
            } else {
                return Mono.error(new RuntimeException("Invalid Authorization header format"));
            }

            return Mono.fromCallable(() -> {
                        jwtUtill.validateToken(token);
                        String username = jwtUtill.extractUserName(token);
                        UsernamePasswordAuthenticationToken auth =
                                new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
                        return auth;
                    }).subscribeOn(Schedulers.boundedElastic())
                    .flatMap(auth -> chain.filter(exchange)
                            .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth)));
        };
    }

    public static class Config {}
}