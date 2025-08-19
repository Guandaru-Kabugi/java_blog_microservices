package com.blog.comments.httpinterface;

import com.blog.comments.dto.PostResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface HttpInterfacePost {

    @GetExchange("/internal/posts/{postId}")
    PostResponse getPost(@PathVariable int postId);
}
