package com.smartassurance.repository;

import com.smartassurance.entity.DemandeRemboursement;
import com.smartassurance.entity.enums.TypeRemboursement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DemandeRepository extends JpaRepository<DemandeRemboursement, Long> {

    // R2 : Moyenne des montants pour un type donné
    @Query("SELECT AVG(d.montant) FROM DemandeRemboursement d WHERE d.type = :type")
    BigDecimal findAverageMontantByType(@Param("type") TypeRemboursement type);

    // R3 : Recherche de doublons
    @Query("SELECT d FROM DemandeRemboursement d WHERE d.client.id = :clientId AND d.montant = :montant AND d.type = :type AND d.dateDemande >= :dateLimit")
    List<DemandeRemboursement> findDoublons(@Param("clientId") Long clientId,
                                            @Param("montant") BigDecimal montant,
                                            @Param("type") TypeRemboursement type,
                                            @Param("dateLimit") LocalDate dateLimit);
    List<DemandeRemboursement> findByClientId(Long clientId);
    // R4 : Nombre de demandes récentes pour un client
    @Query("SELECT COUNT(d) FROM DemandeRemboursement d WHERE d.client.id = :clientId AND d.dateDemande >= :dateLimit")
    long countDemandesRecentes(@Param("clientId") Long clientId, @Param("dateLimit") LocalDate dateLimit);

    // R6 : Nombre de rejets pour un client
    @Query("SELECT COUNT(d) FROM DemandeRemboursement d WHERE d.client.id = :clientId AND d.statut = 'REJETEE'")
    long countRejetsClient(@Param("clientId") Long clientId);
}