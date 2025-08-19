package com.blog.comments.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostResponse {

    private int postId;
    private String authorUsername;
    private String title;
    private String content;
    private LocalDateTime postedDate;
}
