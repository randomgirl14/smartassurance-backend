package com.smartassurance.dto;

import com.smartassurance.entity.enums.TypeClient;
import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String nom;
    private String email;
    private String telephone;
    private TypeClient type; // <-- Nouveau champ (PHYSIQUE ou SOCIETE)
}