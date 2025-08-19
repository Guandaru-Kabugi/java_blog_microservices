package com.blog.comments.controller;


import com.blog.comments.dto.CommentRequest;
import com.blog.comments.dto.CommentResponse;
import com.blog.comments.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentsController {
    private final CommentService commentService;

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getAllComments(){
        return  ResponseEntity.status(HttpStatus.OK).body(commentService.getAllComments());
    }
    @GetMapping("/{id}")
    public ResponseEntity<CommentResponse> getCommentById(@PathVariable int id){
        return  ResponseEntity.status(HttpStatus.OK).body(commentService.getCommentById(id));
    }
    @PostMapping
    public ResponseEntity<CommentResponse> saveComment(@Valid @RequestBody CommentRequest commentRequest){
        return new ResponseEntity<>(commentService.addComment(commentRequest), HttpStatus.CREATED);
    }
    @PutMapping("/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(@PathVariable int commentId, @Valid @RequestBody CommentRequest commentRequest){
        return ResponseEntity.ok(commentService.updateComment(commentRequest, commentId));
    }
    @DeleteMapping("/{commentId}")
    public ResponseEntity<String> deleteComment(@PathVariable int commentId, @RequestHeader("X-Username") String username){
        boolean  deleted = commentService.deleteComment(commentId, username);
        if(deleted){
            return new ResponseEntity<>("Comment with id: " + commentId + "deleted successfully", HttpStatus.OK);
        }else {
            return new ResponseEntity<>("Comment with id: " + commentId + " not deleted", HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/search-by-posts")
    public ResponseEntity<List<CommentResponse>> getAllCommentsByPosts(@RequestParam int postId){
        return  ResponseEntity.status(HttpStatus.OK).body(commentService.getAllCommentsByPosts(postId));
    }
    @GetMapping("/search-by-users")
    public ResponseEntity<List<CommentResponse>> getAllCommentsByAuthor(@RequestParam String username){
        return ResponseEntity.ok(commentService.getAllCommentsByUser(username));
    }
}
