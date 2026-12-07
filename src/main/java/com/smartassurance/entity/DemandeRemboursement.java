package com.smartassurance.entity;

import com.smartassurance.entity.enums.NiveauRisque;
import com.smartassurance.entity.enums.StatutDemande;
import com.smartassurance.entity.enums.TypeRemboursement;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "demande_remboursement")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DemandeRemboursement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne
    @JoinColumn(name = "assureur_id")
    private Assureur assureur;

    @Column(nullable = false)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeRemboursement type;

    @Column(nullable = false)
    private LocalDate dateDemande;

    private LocalDate dateSoin;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutDemande statut = StatutDemande.EN_ATTENTE;

    private int scoreRegles = 0;
    private int scoreIA = 0;
    private int scoreFinal = 0;

    @Enumerated(EnumType.STRING)
    private NiveauRisque niveauRisque;

    @Column(columnDefinition = "TEXT")
    private String avisIA;

    @Column(columnDefinition = "TEXT")
    private String reglesDeclenchees;

    @ManyToOne
    @JoinColumn(name = "cree_par")
    private Utilisateur creePar;

    private LocalDateTime dateTraitement;
}