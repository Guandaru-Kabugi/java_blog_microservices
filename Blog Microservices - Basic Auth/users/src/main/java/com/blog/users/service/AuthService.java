package com.blog.users.service;

import com.blog.users.dto.*;
import com.blog.users.model.BlogUsers;
import com.blog.users.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Base64;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthService{
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final AuthenticationManager authenticationManager;


    //register a user

    public void registerNewUser(UserRequest userRequest) {

        try{
            BlogUsers user = new BlogUsers();
            mapRequestToRepository(userRequest, user);
            userRepository.save(user);
        }catch (DataIntegrityViolationException e){
            throw new CompletionException(new RuntimeException("User already exists"));
        }

    }
    //login a user
    public LoginResponse login(LoginRequest loginRequest) {
        try{
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String credentials = loginRequest.getUsername() + ":" + loginRequest.getPassword();
            String token = Base64.getEncoder().encodeToString(credentials.getBytes());
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setUsername(loginRequest.getUsername());
            loginResponse.setToken("Basic " + token);
            return loginResponse;
        }catch(BadCredentialsException e){
            throw new RuntimeException("Invalid username or password");
        }catch(UsernameNotFoundException e){
            throw new RuntimeException("Username: " + loginRequest.getUsername() + " not found");
        }
    }
    //update user
    public UserResponse updateUser(UpdateUserRequest updateUserRequest, String username) {

        try{
            BlogUsers user = userRepository.findByUsername(username);
            if(user == null){
                throw new RuntimeException("Username: " + username + " not found");
            }
            mapUpdateRequestToRepository(updateUserRequest,user);
            userRepository.save(user);
            return mapRepositoryToResponse(user);
        }catch(DataIntegrityViolationException e){
            throw new RuntimeException(e.getMessage());
        }


    }
    //get a user with a specific username
    public UserResponse getUser(String username){
        try{
            BlogUsers user = userRepository.findByUsername(username);
            if(user == null){
                throw new RuntimeException("Username: " + username + " not found");
            }
            return mapRepositoryToResponse(user);

        }catch (HttpClientErrorException.Unauthorized e){
            throw new RuntimeException("Unauthorized");
        }
    }
    //get all users
    public List<UserResponse> getAllUsers(){
        try{
            return userRepository.findAll().stream().map(this::mapRepositoryToResponse).collect(Collectors.toList());
        }catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }
    //delete a user with a specific username
    public boolean deleteUser(String username){
        BlogUsers user = userRepository.findByUsername(username);
        if(user == null){
            throw new RuntimeException("Username: " + username + " not found");
        }
        userRepository.delete(user);
        return true;
    }



    //map user request to database
    private void mapRequestToRepository(UserRequest userRequest, BlogUsers  blogUsers) {
        blogUsers.setUsername(userRequest.getUsername());
        blogUsers.setRole(userRequest.getRole());
        blogUsers.setName(userRequest.getName());
        blogUsers.setEmail(userRequest.getEmail());
        blogUsers.setPassword(bCryptPasswordEncoder.encode(userRequest.getPassword()));
    }
    //map user request to database
    private void mapUpdateRequestToRepository(UpdateUserRequest userRequest, BlogUsers  blogUsers) {
        blogUsers.setUsername(userRequest.getUsername());
        blogUsers.setRole(blogUsers.getRole());
        blogUsers.setName(userRequest.getName());
        blogUsers.setEmail(userRequest.getEmail());
        blogUsers.setPassword(blogUsers.getPassword());
    }
    //map repository to user response
    public UserResponse mapRepositoryToResponse(BlogUsers blogUsers) {
        UserResponse userResponse = new UserResponse();
        userResponse.setUserId(blogUsers.getId());
        userResponse.setUsername(blogUsers.getUsername());
        userResponse.setFullName(blogUsers.getName());
        userResponse.setUserRole(blogUsers.getRole());
        userResponse.setEmail(blogUsers.getEmail());
        userResponse.setCreatedDate(blogUsers.getCreatedDate());
        return userResponse;
    }
}
