package com.blog.posts.controller;

import com.blog.posts.dto.PostRequest;
import com.blog.posts.dto.PostResponse;
import com.blog.posts.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    @GetMapping("/{postId}")
    public ResponseEntity<PostResponse> getPost (@PathVariable int postId){
        return ResponseEntity.ok(postService.getPost(postId));
    }
    @GetMapping
    public ResponseEntity<List<PostResponse>> getAllPosts(){
        return ResponseEntity.ok(postService.posts());
    }
    @PostMapping
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody PostRequest postRequest){
        return new ResponseEntity<>(postService.post(postRequest), HttpStatus.CREATED);
    }
    @PutMapping("/{postId}")
    public ResponseEntity<PostResponse> updatePost(@PathVariable int postId, @Valid @RequestBody PostRequest postRequest){
        return ResponseEntity.ok(postService.updatePost(postRequest, postId));
    }
    @DeleteMapping("/{postId}")
    public ResponseEntity<String> deletePost(@PathVariable int postId){
        postService.deletePost(postId);
        return ResponseEntity.ok("Post with ID: " + postId + " deleted successfully");
    }
    @GetMapping("/search-by-username/")
    public ResponseEntity<List<PostResponse>> searchPosts(@RequestParam String username){
        return ResponseEntity.ok(postService.searchPosts(username));
    }
}
