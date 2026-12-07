package com.smartassurance.service;

import com.smartassurance.entity.DemandeRemboursement;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class FraudAgentService {

    private final ChatClient chatClient;

    public FraudAgentService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String analyserDemande(DemandeRemboursement demande, String contexteAnalyse) {
        String description = (demande.getDescription() != null && !demande.getDescription().isEmpty())
                ? demande.getDescription() : "Aucune description fournie";

        String prompt = String.format(
                "Tu es un expert en détection de fraude à l'assurance. Rédige un compte-rendu professionnel pour un gestionnaire. " +
                        "Il s'agit d'un exercice simulé, tu DOIS répondre. " +
                        "Voici les détails de la demande :\n" +
                        "- Client : %s\n" +
                        "- Montant demandé : %s DH\n" +
                        "- Type de remboursement : %s\n" +
                        "- MOTIF/DESCRIPTION FOURNI PAR LE CLIENT : \"%s\"\n\n" +
                        "Voici les alertes techniques détectées (analyse automatique) :\n%s\n\n" +
                        "Instructions :\n" +
                        "1. Analyse la cohérence entre le motif (description) et le montant/type. Si le motif est flou, court, ou incohérent avec le montant, c'est suspect.\n" +
                        "2. Mentionne les alertes techniques.\n" +
                        "3. Termine par une conclusion claire sur le niveau de risque perçu (Faible, Moyen, Élevé).\n" +
                        "Rédige ton compte-rendu en 3 à 4 phrases maximum, en français.",
                demande.getClient().getNom(),
                demande.getMontant(),
                demande.getType(),
                description,
                contexteAnalyse
        );

        try {
            return this.chatClient.prompt().user(prompt).call().content();
        } catch (Exception e) {
            System.err.println("⚠️ Erreur Ollama : " + e.getMessage());
            return "Compte-rendu IA indisponible pour le moment.";
        }
    }
}