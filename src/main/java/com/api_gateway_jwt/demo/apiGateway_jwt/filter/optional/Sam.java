//package com.api_gateway_jwt.demo.apiGateway_jwt.filter;
//
//@Override
//public GatewayFilter apply(Config config) {
//        return (exchange, chain) -> {
//        if (validater.isSecured.test(exchange.getRequest())) {
//        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
//        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//        return onError(exchange, "Missing or invalid Authorization header", HttpStatus.UNAUTHORIZED);
//        }
//
//        String token = authHeader.substring(7);
//        try {
//        Claims claims = jwtUtill.extractClaims(token);
//        String username = claims.getSubject();
//        List<GrantedAuthority> authorities = jwtUtill.getAuthorities(claims);
//
//        Authentication authentication = new UsernamePasswordAuthenticationToken(username, null, authorities);
//
//        return chain.filter(exchange)
//        .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
//        } catch (Exception e) {
//        return onError(exchange, "Unauthorized access: Invalid token", HttpStatus.UNAUTHORIZED);
//        }
//        }
//        return chain.filter(exchange);
//        };
//        }