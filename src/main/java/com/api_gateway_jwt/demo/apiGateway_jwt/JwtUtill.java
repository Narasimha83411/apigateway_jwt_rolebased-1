package com.api_gateway_jwt.demo.apiGateway_jwt;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.*;
import java.util.function.Function;

@Component
public class JwtUtill {
    @Value("${jwt.secret}")
    private String secret;


    public String generateToken(String username,String role) {
        //we have some librarys to Genarate  a token and verifying the token  we have a lot of lib's but using simple one
        //so when you say generate token now thos token will be having some claims as well .what do you mean by claims? So ypur payload will have some data about the user. like username,expiry date,time of issued all those details.
        //since will be having multiple claims ,lets create a map for those claims.

        Map<String ,Object> claims=new HashMap<>();
        claims.put("role",role);
        //Jwts library to create token

        return Jwts.builder()
                .setClaims(claims)         // we have to set  this claims which is the empty map at this point
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+1000 * 60 * 30))
                .signWith(getKey(), SignatureAlgorithm.HS256).compact();

    }

    private Key getKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secret);//use either this SECRET or secretKey both work

        return Keys.hmacShaKeyFor(keyBytes);

    }

    public String extractUserName(String token) {
        // extract the username from jwt token
        return extractClaim(token, Claims::getSubject);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build().parseClaimsJws(token).getBody();
    }
    public void validateToken(String token) {
//        final String userName = extractUserName(token);
//        return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
         Jwts.parserBuilder().setSigningKey(getKey()).build().parseClaimsJws(token);
    }




    private boolean isTokenExpired(String token) {

        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {

        return extractClaim(token, Claims::getExpiration);
    }

    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role",String.class);
    }
}
