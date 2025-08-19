package com.blog.comments.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentRequest {

    @NotBlank(message = "Content cannot be empty")
    private String content;

    @NotNull(message = "Post id cannot be empty")
    private int postId;

    @NotBlank(message = "Author username cannot be empty")
    private String authorUsername;
}
