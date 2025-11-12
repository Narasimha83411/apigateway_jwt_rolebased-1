package com.api_gateway_jwt.demo.apiGateway_jwt.filter.optional;

import com.api_gateway_jwt.demo.apiGateway_jwt.JwtUtill;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collections;

@Component
public class AuthenticateFilter extends AbstractGatewayFilterFactory<AuthenticateFilter.Config> {



    private static final Logger log = LoggerFactory.getLogger(AuthenticateFilter.class);

    @Autowired
    private JwtUtill jwtUtil;

    public AuthenticateFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getPath().toString();
            if (path.startsWith("/auth")) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Missing or invalid Authorization header");
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            log.info("Auth Header: {}", authHeader);
            String token = authHeader.substring(7);

            return Mono.fromCallable(() -> {
                        jwtUtil.validateToken(token); // throws if invalid
                        return jwtUtil.extractUserName(token);
                    })
                    .subscribeOn(Schedulers.boundedElastic())
                    .flatMap(username -> {
                        Authentication authentication =
                                new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
                        // ✅ Mutate request to forward the token downstream
                        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .header("X-Username", username)
                                .build();

                        log.info("Forwarding request with Authorization header to downstream service");

                        return chain.filter(exchange)
                                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
                    })
                    .onErrorResume(e -> {
                        log.error("JWT validation failed: {}", e.getMessage());
                        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                        return exchange.getResponse().setComplete();
                    });
        };
    }

    public static class Config {
        // Add config properties if needed
    }
}