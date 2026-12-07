package com.smartassurance.entity;

import com.smartassurance.entity.enums.TypeClient;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "assureur")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Assureur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeClient type;

    private String contact;
}