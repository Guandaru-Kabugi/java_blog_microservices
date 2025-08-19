package com.blog.gateway.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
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
