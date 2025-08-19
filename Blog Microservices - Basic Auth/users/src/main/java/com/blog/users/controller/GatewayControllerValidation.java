package com.blog.users.controller;

import com.blog.users.model.BlogUsers;
import com.blog.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class GatewayControllerValidation {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @PostMapping("/validate")
    public ResponseEntity<?> validate(@RequestHeader("Authorization") String authorization) {
        try {
            String[] credentials = decodeAuthorization(authorization);
            String username = credentials[0];
            String password = credentials[1];

            BlogUsers blogUsers = userRepository.findByUsername(username);
            if (blogUsers == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            if (bCryptPasswordEncoder.matches(password, blogUsers.getPassword())) {

                return ResponseEntity.ok().build();
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    private String[] decodeAuthorization(String authorization) {
        if (!authorization.startsWith("Basic ")) {
            throw new IllegalArgumentException("Invalid Authorization String");
        }
        byte[] decodedAuth = Base64.getDecoder().decode(authorization.substring(6));
        return new String(decodedAuth).split(":", 2);}
    }

