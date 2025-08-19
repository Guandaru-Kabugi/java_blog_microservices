package com.blog.users.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration}")
    private Long expiration;

    //get the secret key
    private Key secretKey(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    //generate the token
    public String generateToken(Authentication authentication){
        String username = authentication.getName();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        String role =  authentication.getAuthorities().iterator().next().getAuthority();
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(expiryDate)
                .signWith(secretKey())
                .compact();
    }
    //validate the token
    public boolean validateToken(String token){
        Jwts.parser()
                .verifyWith((SecretKey) secretKey())
                .build()
                .parseSignedClaims(token);
        return true;
    }
    //get username from token
    public String getUsernameFromToken(String token){
        return Jwts.parser()
                .verifyWith((SecretKey) secretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload().getSubject();
    }
    //get role from token
    public String getRoleFromToken(String token){
        return Jwts.parser()
                .verifyWith((SecretKey) secretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload().get("role").toString();
    }
}
