package com.smartassurance.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "regle")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Regle {

    @Id
    private String code;

    private String libelle;

    private int points;

    private BigDecimal seuil;

    private boolean active;
}