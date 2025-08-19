package com.blog.comments.httpinterface;

import com.blog.comments.dto.PostResponse;
import com.blog.comments.dto.UserResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface HttpInterface {

    @GetExchange("/api/internal/user/{username}")
    UserResponse getUser(@PathVariable("username") String username);


}
