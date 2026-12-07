package com.smartassurance.api.controller;

import com.smartassurance.dto.LoginRequest;
import com.smartassurance.dto.RegisterRequest;
import com.smartassurance.dto.UserUpdateDto;
import com.smartassurance.entity.Client;
import com.smartassurance.entity.DemandeRemboursement;
import com.smartassurance.entity.Utilisateur;
import com.smartassurance.entity.enums.Role;
import com.smartassurance.entity.enums.StatutDemande;
import com.smartassurance.entity.enums.TypeClient;
import com.smartassurance.repository.ClientRepository;
import com.smartassurance.repository.DemandeRepository;
import com.smartassurance.repository.UtilisateurRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final DemandeRepository demandeRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthApiController(UtilisateurRepository utilisateurRepository,
                             ClientRepository clientRepository,
                             DemandeRepository demandeRepository,
                             PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.clientRepository = clientRepository;
        this.demandeRepository = demandeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<Utilisateur> userOpt = utilisateurRepository.findByUsername(request.getUsername());

        // ⬇️ MODIFICATION ICI : Comparaison directe sans hachage
        if (userOpt.isPresent() && request.getPassword().equals(userOpt.get().getPassword())) {
            Utilisateur user = userOpt.get();

            // Vérification si le compte est actif
            if (!user.isActif()) {
                return ResponseEntity.status(403).body("Votre compte a été désactivé. Veuillez contacter l'administrateur.");
            }

            Map<String, String> response = new HashMap<>();
            response.put("message", "Connexion réussie");
            response.put("username", user.getUsername());
            response.put("role", user.getRole().name());
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(401).body("Identifiants invalides");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (utilisateurRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Ce nom d'utilisateur existe déjà.");
        }

        // 1. Créer le profil Client
        Client client = new Client();
        client.setNom(request.getNom());
        client.setEmail(request.getEmail());
        client.setTelephone(request.getTelephone());

        // On utilise le type envoyé, sinon PHYSIQUE par défaut
        client.setType(request.getType() != null ? request.getType() : TypeClient.PHYSIQUE);

        client.setDateCreation(LocalDate.now());
        clientRepository.save(client);

        // 2. Créer l'Utilisateur lié au Client
        Utilisateur user = new Utilisateur();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // Garde le hachage pour l'inscription
        user.setEmail(request.getEmail());
        user.setRole(Role.CLIENT);
        user.setClient(client);
        user.setActif(true);
        utilisateurRepository.save(user);

        return ResponseEntity.ok("Compte client créé avec succès");
    }

    @GetMapping("/utilisateurs")
    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    @PutMapping("/utilisateurs/{id}")
    public ResponseEntity<?> updateUtilisateur(@PathVariable Long id, @RequestBody UserUpdateDto updateReq) {
        Optional<Utilisateur> opt = utilisateurRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        Utilisateur user = opt.get();

        if (updateReq.getUsername() != null && !updateReq.getUsername().equals(user.getUsername())) {
            Optional<Utilisateur> existing = utilisateurRepository.findByUsername(updateReq.getUsername());
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                return ResponseEntity.badRequest().body("Ce nom d'utilisateur est déjà utilisé.");
            }
            user.setUsername(updateReq.getUsername());
        }

        if (updateReq.getEmail() != null) user.setEmail(updateReq.getEmail());
        if (updateReq.getRole() != null) user.setRole(updateReq.getRole());

        if (updateReq.getPassword() != null && !updateReq.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(updateReq.getPassword()));
        }

        try {
            utilisateurRepository.save(user);
            return ResponseEntity.ok("Utilisateur mis à jour avec succès");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur : " + e.getMessage());
        }
    }

    // MODIFICATION ICI : Désactivation au lieu de suppression
    @DeleteMapping("/utilisateurs/{id}")
    @org.springframework.transaction.annotation.Transactional
    public ResponseEntity<?> deleteUtilisateur(@PathVariable Long id) {
        Optional<Utilisateur> opt = utilisateurRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        Utilisateur user = opt.get();

        // 1. Désactiver le compte
        user.setActif(false);
        utilisateurRepository.save(user);

        // 2. Rejeter automatiquement les demandes en attente
        if (user.getClient() != null) {
            List<DemandeRemboursement> demandes = demandeRepository.findByClientId(user.getClient().getId());
            for (DemandeRemboursement d : demandes) {
                if (d.getStatut() == StatutDemande.EN_ATTENTE) {
                    d.setStatut(StatutDemande.REJETEE);
                    d.setDateTraitement(LocalDateTime.now());
                    d.setAvisIA("Demande rejetée automatiquement car le compte du client a été désactivé par l'administrateur.");
                    demandeRepository.save(d);
                }
            }
        }

        return ResponseEntity.ok("Utilisateur désactivé et demandes rejetées.");
    }
}