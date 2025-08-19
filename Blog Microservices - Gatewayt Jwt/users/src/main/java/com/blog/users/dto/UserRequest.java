package com.blog.users.dto;

import com.blog.users.model.UserRoles;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRequest {

    @NotBlank(message = "Please provide a name: Maximum length 100")
    @Size(min = 5, max = 100)
    private String name;

    @NotBlank(message = "Please provide an email: Maximum length 100")
    @Size(min = 5, max = 100)
    private String email;

    @NotBlank(message = "Please provide a username: Maximum length 10")
    @Size(min = 5, max = 10)
    private String username;

    @NotNull
    private UserRoles role;

    @NotBlank(message = "Please provide a password: Maximum length 15")
    private String password;
}
