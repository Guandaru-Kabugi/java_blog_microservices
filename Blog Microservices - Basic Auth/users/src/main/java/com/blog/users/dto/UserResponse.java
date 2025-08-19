package com.blog.users.dto;

import com.blog.users.model.UserRoles;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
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
