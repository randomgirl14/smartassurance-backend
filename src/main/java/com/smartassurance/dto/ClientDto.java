package com.smartassurance.dto;

import com.smartassurance.entity.enums.TypeClient;
import lombok.Data;

@Data
public class ClientDto {
    private String nom;
    private TypeClient type;
    private String email;
    private String telephone;
}