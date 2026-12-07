package com.smartassurance.dto;

import com.smartassurance.entity.enums.Role;
import lombok.Data;

@Data
public class UserUpdateDto {
    private String username;
    private String email;
    private String password;
    private Role role;
}