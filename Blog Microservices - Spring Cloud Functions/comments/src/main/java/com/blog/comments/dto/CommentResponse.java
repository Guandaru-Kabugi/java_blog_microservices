package com.blog.comments.dto;

import lombok.Data;

@Data
public class CommentResponse {

    private int commentId;
    private String content;
    private String authorUsername;
    private int postId;
    private String createdAt;
}
