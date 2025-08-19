package com.blog.comments.service;

import com.blog.comments.dto.CommentRequest;
import com.blog.comments.dto.CommentResponse;
import com.blog.comments.dto.PostResponse;
import com.blog.comments.dto.UserResponse;
import com.blog.comments.httpinterface.HttpInterface;
import com.blog.comments.httpinterface.HttpInterfacePost;
import com.blog.comments.model.Comment;
import com.blog.comments.repository.CommentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@RequiredArgsConstructor
@Slf4j
@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final HttpInterface  httpInterface;
    private final HttpInterfacePost httpInterfacePost;
    private final RabbitMqAsyncService rabbitMqAsyncService;





    //get a single comment
    public CommentResponse getCommentById(int commentId){
        try{
            return mapResponse(commentRepository.findById(commentId).orElseThrow(EntityNotFoundException::new));
        }catch(EntityNotFoundException e){
            throw new EntityNotFoundException("Comment not found with id: "+commentId);
        }catch (Exception e){
            log.error("Error getting comment by id: {}", e.getMessage());
            throw e;
        }
    }
    //get all comments
    public List<CommentResponse> getAllComments(){
        try{
            return commentRepository.findAll().stream()
                    .map(this::mapResponse)
                    .toList();
        }catch (Exception e){
            log.error("Error getting comments: {}", e.getMessage());
            throw e;
        }
    }
    //create a comment
    public CommentResponse addComment(CommentRequest commentRequest){
        try{
            Comment comment = new Comment();
            mapRequest(commentRequest, comment);
            commentRepository.save(comment);
            CommentResponse commentResponse = mapResponse(comment);
            rabbitMqAsyncService.sendComment(commentResponse);
            return commentResponse;
        }catch (Exception e){
            log.error("Error adding comments: {}", e.getMessage());
            throw e;
        }
    }
    //update a comment
    //pending: implement a restriction that only owner can update comment
    public CommentResponse updateComment(CommentRequest commentRequest, int commentId){
        try {
            Comment comment = commentRepository.findById(commentId).orElseThrow(EntityNotFoundException::new);
            mapRequest(commentRequest, comment);
            commentRepository.save(comment);
            return mapResponse(comment);
        }catch (EntityNotFoundException e){
            throw new EntityNotFoundException("Comment not found with id: "+commentId);
        }
    }
    //delete a comment
    public boolean deleteComment(int commentId, String username){
        try{
            Comment comment = commentRepository.findById(commentId).orElseThrow(EntityNotFoundException::new);
            if(!comment.getAuthorUsername().equals(username)){
                throw new AccessDeniedException("You are not allowed to delete this comment");
            }
            commentRepository.delete(comment);
            return true;
        }catch (EntityNotFoundException e){
            throw new EntityNotFoundException("Comment not found with id: "+commentId);
        } catch (AccessDeniedException e) {
            throw new RuntimeException(e);
        }
    }
    //search comment by posts
    public List<CommentResponse> getAllCommentsByPosts(int postId){
        try{
            return commentRepository.findAll().stream().filter(p -> p.getPostId() == postId).map(this::mapResponse).toList();
        }catch (Exception e){
            log.error("Error getting comments by posts: {}", e.getMessage());
            throw e;
        }
    }

    //search comments by author username
    public List<CommentResponse> getAllCommentsByUser(String username){
        try{
            return commentRepository.findAll().stream().filter(p -> p.getAuthorUsername().equals(username)).map(this::mapResponse).toList();
        }catch (Exception e){
            log.error("Error getting comments by users: {}", e.getMessage());
            throw e;
        }
    }
    //map request
    private void mapRequest(CommentRequest commentRequest, Comment comment){
        Optional<UserResponse> user = Optional.ofNullable(httpInterface.getUser(commentRequest.getAuthorUsername()));
        Optional<PostResponse> post = Optional.ofNullable(httpInterfacePost.getPost(commentRequest.getPostId()));
        comment.setAuthorUsername(commentRequest.getAuthorUsername());
        if(user.isPresent()){
            if(post.isPresent()){
                comment.setContent(commentRequest.getContent());
                comment.setPostId(post.get().getPostId());
                comment.setAuthorUsername(user.get().getUsername());
            }
        }
    }
    //map response
    public CommentResponse mapResponse(Comment comment){
        CommentResponse commentResponse = new CommentResponse();
        commentResponse.setCommentId(comment.getId());
        commentResponse.setContent(comment.getContent());
        commentResponse.setAuthorUsername(comment.getAuthorUsername());
        commentResponse.setPostId(comment.getPostId());
        commentResponse.setCreatedAt(comment.getCreatedAt().toString());
        return commentResponse;
    }

}
