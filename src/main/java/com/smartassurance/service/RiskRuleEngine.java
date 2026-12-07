package com.smartassurance.service;

import com.smartassurance.entity.DemandeRemboursement;
import com.smartassurance.repository.DemandeRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class RiskRuleEngine {

    private final DemandeRepository demandeRepository;

    public RiskRuleEngine(DemandeRepository demandeRepository) {
        this.demandeRepository = demandeRepository;
    }

    public int calculerScoreRegles(DemandeRemboursement demande) {
        int score = 0;
        StringBuilder justifs = new StringBuilder();

        // R1 : Montant élevé (Seuil baissé à 5 000 DH pour être plus réaliste)
        if (demande.getMontant().compareTo(new BigDecimal("5000")) > 0) {
            score += 15;
            justifs.append("R1: Montant élevé. ");
        }

        // R2 : Montant très élevé (2x la moyenne du type)
        BigDecimal moyenne = demandeRepository.findAverageMontantByType(demande.getType());
        if (moyenne != null && moyenne.compareTo(BigDecimal.ZERO) > 0) {
            if (demande.getMontant().compareTo(moyenne.multiply(new BigDecimal("2"))) > 0) {
                score += 20;
                justifs.append("R2: Montant très élevé (> 2x la moyenne). ");
            }
        }

        // R3 : Doublon (même client, même montant, même type sur 30 jours)
        List<DemandeRemboursement> doublons = demandeRepository.findDoublons(
                demande.getClient().getId(), demande.getMontant(), demande.getType(), LocalDate.now().minusDays(30));
        if (!doublons.isEmpty()) {
            score += 20;
            justifs.append("R3: Doublon détecté. ");
        }

        // R4 : Fréquence anormale (plus de 3 demandes sur 30 jours)
        long count = demandeRepository.countDemandesRecentes(demande.getClient().getId(), LocalDate.now().minusDays(30));
        if (count > 3) {
            score += 20;
            justifs.append("R4: Fréquence anormale (>3 demandes/mois). ");
        }

        // R5 : Données incomplètes (Date de soin manquante ou description vide)
        if (demande.getDateSoin() == null || demande.getDescription() == null || demande.getDescription().trim().isEmpty()) {
            score += 10;
            justifs.append("R5: Données incomplètes. ");
        }

        // R6 : Historique de rejet (2 rejets ou plus)
        long rejets = demandeRepository.countRejetsClient(demande.getClient().getId());
        if (rejets >= 2) {
            score += 15;
            justifs.append("R6: Historique de rejet. ");
        }

        // Affichage dans la console pour le debug
        System.out.println("🔍 Analyse des règles : " + justifs.toString() + " => Score : " + Math.min(score, 100));

        return Math.min(score, 100);
    }
}