//package com.api_gateway_jwt.demo.apiGateway_jwt.config;
//
//import com.api_gateway_jwt.demo.apiGateway_jwt.JwtUtill;
//import com.api_gateway_jwt.demo.apiGateway_jwt.filter.JwtAuthenticationConverter;
//import com.api_gateway_jwt.demo.apiGateway_jwt.filter.JwtReactiveAuthenticationManager;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
//import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
//import org.springframework.security.config.web.server.ServerHttpSecurity;
//import org.springframework.security.web.server.SecurityWebFilterChain;
//import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
//
//@Configuration
//@EnableWebFluxSecurity
//public class SecurityConfig {
//
//    private final JwtUtill jwtUtill;
//    private SecurityProperties securityProperties;
//
//    public SecurityConfig(JwtUtill jwtUtill,SecurityProperties securityProperties) {
//        this.jwtUtill = jwtUtill;
//        this.securityProperties=securityProperties;
//    }
//
//    @Bean
//    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
//        AuthenticationWebFilter jwtAuthFilter =
//                new AuthenticationWebFilter(new JwtReactiveAuthenticationManager(jwtUtill));
//
//        jwtAuthFilter.setServerAuthenticationConverter(new JwtAuthenticationConverter());
//
//
//        return http
//                .csrf(ServerHttpSecurity.CsrfSpec::disable)
//                .authorizeExchange(exchanges -> {
//                    securityProperties.getRules().forEach(rule ->
//                            exchanges.pathMatchers(rule.getPath()).hasAuthority(rule.getAuthority())
//                    );
//                    exchanges.pathMatchers("/auth/**").permitAll();
//                    exchanges.anyExchange().authenticated();
//                })
//                .addFilterAt(jwtAuthFilter, SecurityWebFiltersOrder.AUTHENTICATION)
//                .build();
//    }
//}
//
//
//
//// Why "ROLE_" Prefix?
////
////         Spring Security internally uses hasRole("ADMIN") or hasRole("USER") for role checks.
////         When you call hasRole("ADMIN"), Spring actually looks for an authority named ROLE_ADMIN.
////         So if you store "ADMIN" in JWT, you must prepend "ROLE_" when creating GrantedAuthority.

package com.api_gateway_jwt.demo.apiGateway_jwt.config;

import com.api_gateway_jwt.demo.apiGateway_jwt.JwtUtill;
import com.api_gateway_jwt.demo.apiGateway_jwt.filter.JwtAuthenticationConverter;
import com.api_gateway_jwt.demo.apiGateway_jwt.filter.JwtReactiveAuthenticationManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.util.matcher.NegatedServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private final JwtUtill jwtUtill;
    private final SecurityProperties securityProperties;

    public SecurityConfig(JwtUtill jwtUtill, SecurityProperties securityProperties) {
        this.jwtUtill = jwtUtill;
        this.securityProperties = securityProperties;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        AuthenticationWebFilter jwtAuthFilter =
                new AuthenticationWebFilter(new JwtReactiveAuthenticationManager(jwtUtill));

        jwtAuthFilter.setServerAuthenticationConverter(new JwtAuthenticationConverter());

        // ✅ Skip JWT filter for /auth/** endpoints
        jwtAuthFilter.setRequiresAuthenticationMatcher(
                new NegatedServerWebExchangeMatcher(ServerWebExchangeMatchers.pathMatchers("/auth/**"))
        );

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> {
                    // ✅ Permit all for auth endpoints FIRST
                    exchanges.pathMatchers("/auth/**").permitAll();

                    // ✅ Apply dynamic rules from YAML AFTER
//                    securityProperties.getRules().forEach(rule ->
//                            exchanges.pathMatchers(rule.getPath()).hasAuthority(rule.getAuthority())
//                    );
                    securityProperties.getRules().forEach(rule ->
                            exchanges.pathMatchers(rule.getPath())
                                    .hasAnyAuthority(rule.getAuthorities().toArray(new String[0]))
                    );

                    // ✅ Everything else requires authentication
                    exchanges.anyExchange().authenticated();
                })
                .addFilterAt(jwtAuthFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }
}