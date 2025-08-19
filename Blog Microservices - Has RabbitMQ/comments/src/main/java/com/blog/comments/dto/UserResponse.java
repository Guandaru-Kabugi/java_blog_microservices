package com.blog.comments.dto;



import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {

    private long userId;
    private String fullName;
    private String email;
    private String username;
    private UserRoles userRole;
    private LocalDateTime createdDate;
}
