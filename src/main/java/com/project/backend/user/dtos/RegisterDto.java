package com.project.backend.user.dtos;

import lombok.Data;

@Data
public class RegisterDto {

    private String username;
    private String email;
    private String password;
}
