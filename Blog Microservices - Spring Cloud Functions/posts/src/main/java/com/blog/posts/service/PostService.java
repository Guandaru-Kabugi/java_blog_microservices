package com.blog.posts.service;

import com.blog.posts.dto.PostRequest;
import com.blog.posts.dto.PostResponse;
import com.blog.posts.dto.UserResponse;
import com.blog.posts.httpinterface.HttpInterfaceService;
import com.blog.posts.model.Post;
import com.blog.posts.repository.PostRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final HttpInterfaceService  httpInterfaceService;

    //get all posts

    public List<PostResponse> posts (){
        try{
            return postRepository.findAll().stream().map(this::mapResponse).collect(Collectors.toList());
        }catch (Exception ex){
            log.error(ex.getMessage(),ex);
            throw ex;
        }
    }
    //get one post by id
    public PostResponse getPost (int postId){
        try{
            return  postRepository.findById(postId).map(this::mapResponse).orElseThrow(EntityNotFoundException::new);
        }catch (EntityNotFoundException e){
            throw new EntityNotFoundException("Post not found with id: "+postId);
        }catch (Exception ex){
            log.error(ex.getMessage(),ex);
            throw ex;
        }
    }
    //create a new post
    public PostResponse post (PostRequest postRequest){
        try{
            Post  post = new Post();
            mapRequest(postRequest, post);
            postRepository.save(post);
            return mapResponse(post);
        }catch (Exception ex){
            log.error(ex.getMessage(),ex);
            throw ex;
        }
    }
    //update a post
    public PostResponse updatePost (PostRequest postRequest, int postId){
        try{
            Post post =  postRepository.findById(postId).orElseThrow(EntityNotFoundException::new);
            mapRequest(postRequest, post);
            postRepository.save(post);
            return mapResponse(post);
        }catch (EntityNotFoundException ex){
            log.error(ex.getMessage());
            throw new EntityNotFoundException("Post not found with id: "+postId);
        }catch (Exception ex){
            log.error(ex.getMessage(),ex);
            throw ex;
        }
    }
    //delete a post
    public void deletePost (int postId){
        try{
            Post post = postRepository.findById(postId).orElseThrow(EntityNotFoundException::new);
            postRepository.delete(post);
        }catch (EntityNotFoundException ex){
            throw new EntityNotFoundException("Post not found with id: "+postId);
        }catch (Exception ex){
            log.error(ex.getMessage(),ex);
            throw ex;
        }
    }
    //search posts by an author
    public List<PostResponse> searchPosts(String username){
        try{
            Optional<UserResponse> user = Optional.ofNullable(httpInterfaceService.getUser(username));
            if(user.isPresent()){
                List<Post> postsByUser = postRepository.findAll().stream().filter(p -> p.getAuthorUsername().equals(user.get().getUsername())).toList();
                return postsByUser.stream().map(this::mapResponse).collect(Collectors.toList());
            }
        }catch (EntityNotFoundException ex){
            log.error(ex.getMessage());
            throw new EntityNotFoundException("User not found with username: "+username);
        }
        return List.of();
    }

    //map the request

    private void mapRequest(PostRequest postRequest, Post post){
        //validate that author exists
        try{
            Optional<UserResponse> user = Optional.ofNullable(httpInterfaceService.getUser(postRequest.getAuthorUsername()));
            user.ifPresent(u -> post.setAuthorUsername(u.getUsername()));
            post.setTitle(postRequest.getTitle());
            post.setContent(postRequest.getContent());
        }catch (HttpClientErrorException ex){
            throw new EntityNotFoundException("Username: " + postRequest.getAuthorUsername() + " not found");
        }

    }
    //map the response
    public PostResponse mapResponse(Post post){
        PostResponse postResponse = new PostResponse();
        postResponse.setPostId(post.getId());
        postResponse.setAuthorUsername(post.getAuthorUsername());
        postResponse.setTitle(post.getTitle());
        postResponse.setContent(post.getContent());
        postResponse.setPostedDate(post.getCreatedDate());
        return postResponse;
    }
}
