package com.api_gateway_jwt.demo.apiGateway_jwt.filter;

import com.api_gateway_jwt.demo.apiGateway_jwt.JwtUtill;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;

public class JwtReactiveAuthenticationManager implements ReactiveAuthenticationManager {
    private final JwtUtill jwtUtill;

    public JwtReactiveAuthenticationManager(JwtUtill jwtUtill) {
        this.jwtUtill = jwtUtill;
    }

    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {
        String token = authentication.getCredentials().toString();
        try {
            jwtUtill.validateToken(token);
            String username = jwtUtill.extractUserName(token);

            String role = jwtUtill.extractRole(token);
            System.out.println("Extracted role: " + role);
            List<GrantedAuthority> authorities = Collections.singletonList(
                    new SimpleGrantedAuthority(role)
            );

            return Mono.just(new UsernamePasswordAuthenticationToken(username, null,authorities));
        } catch (Exception e) {
            return Mono.empty(); // Invalid token
        }
    }
}
