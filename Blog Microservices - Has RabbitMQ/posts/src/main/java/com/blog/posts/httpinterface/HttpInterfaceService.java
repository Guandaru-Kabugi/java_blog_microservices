package com.blog.posts.httpinterface;

import com.blog.posts.dto.UserResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface HttpInterfaceService {

    @GetExchange("/api/internal/user/{username}")
    UserResponse getUser(@PathVariable("username") String username);
}
