package com.blog.posts.controller;

import com.blog.posts.dto.PostResponse;
import com.blog.posts.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/posts")
@RequiredArgsConstructor
public class PostInternalGetController {

    private final PostService postService;

    @GetMapping("/{postId}")
    public ResponseEntity<PostResponse> getPost (@PathVariable int postId){
        return ResponseEntity.ok(postService.getPost(postId));
    }
}
