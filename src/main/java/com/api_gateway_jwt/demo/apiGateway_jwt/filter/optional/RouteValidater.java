package com.api_gateway_jwt.demo.apiGateway_jwt.filter.optional;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouteValidater {
    public static final List<String> publicEndPoints = List.of(
            "/auth/", "/eureka"
    );

    public Predicate<ServerHttpRequest> isSecured = request ->
            publicEndPoints.stream()
                    .noneMatch(uri -> request.getURI().getPath().startsWith(uri));

//    public Predicate<ServerHttpRequest> isSecured = request ->
//            !request.getURI().getPath().startsWith("/auth/");

}
