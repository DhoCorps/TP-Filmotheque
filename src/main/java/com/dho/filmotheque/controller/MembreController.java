package com.dho.filmotheque.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.dho.filmotheque.bll.MembreService;
import com.dho.filmotheque.bo.Membre;
import com.dho.filmotheque.exceptions.BusinessException; // Décommenté : indispensable pour nos catch !

import jakarta.validation.Valid;

@Controller
@RequestMapping("/membre")
// Injection de la liste des attributs en session
@SessionAttributes({ "genresEnSession", "membreEnSession", "participantsEnSession" })
public class MembreController {

    private final MembreService membreService;

    public MembreController(MembreService membreService) {
        this.membreService = membreService;
    }

    // ==========================================
    // 1. LECTURE (READ)
    // ==========================================
    
    @GetMapping("/detail")
    public String afficherUnMembre(@RequestParam(name = "email", required = true) String email, Model model) {
        if (email != null) {
            Membre membre = membreService.ConsulterMembreEmail(email);
            if (membre != null) {
                model.addAttribute("membre", membre);
                return "view-membre-detail"; // Idéalement, une vue dédiée aux détails, pas le formulaire
            } else {
                System.out.println("Membre inconnu !!");
            }
        } else {
            System.out.println("Email inconnu");
        }
        return "redirect:/";
    }

    // ==========================================
    // 2. CRÉATION (CREATE)
    // ==========================================
    
    @GetMapping("/creer")
    public String creerMembre(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("membre", new Membre());
        return "view-membre-form";
    }

    @PostMapping("/creer")
    public String creerMembre(@Valid @ModelAttribute("membre") Membre membre, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            System.out.println("ERREURS VALIDATION : " + bindingResult.getAllErrors());
            return "view-membre-form";
        }

        try {
            membreService.creerMembre(membre);
            return "redirect:/login"; // Après inscription, direction la connexion
        } catch (BusinessException e) { 
            // On attrape spécifiquement notre exception métier pour faire parler le Golem
            System.out.println("LOG CRITIQUE : " + e.getMessage());
            model.addAttribute("businessError", e.getMessage());
            return "view-membre-form";
        }
    }

    // ==========================================
    // 3. MISE À JOUR (UPDATE) - Profil Classique
    // ==========================================
    
    // Afficher le formulaire pré-rempli
    @GetMapping("/modifier")
    public String modifierMembreGet(@RequestParam("id") long id, Model model) {
        Membre membre = membreService.consulterMembreId(id);
        if (membre != null) {
            model.addAttribute("membre", membre);
            return "view-membre-form"; 
        }
        return "redirect:/";
    }

    // Traiter la modification (Nom & Prénom uniquement, grâce à ton approche ciblée)
    @PostMapping("/modifier")
    public String modifierMembrePost(@Valid @ModelAttribute("membre") Membre membre, BindingResult bindingResult, Model model) {
        // On ignore les erreurs sur le mot de passe s'il n'est pas dans ce formulaire
        if (bindingResult.hasFieldErrors("nom") || bindingResult.hasFieldErrors("prenom")) {
            return "view-membre-form";
        }

        try {
            // Le "Sniper Update" en action !
            membreService.majMembre(membre.getId(), membre.getNom(), membre.getPrenom());
            return "redirect:/membre/detail?email=" + membre.getEmail();
        } catch (BusinessException e) {
            model.addAttribute("businessError", e.getMessage());
            return "view-membre-form";
        }
    }
    
 // 3.1 MISE À JOUR EMAIL (Corrigé)
    @PostMapping("/modifier/email")
    public String modifierMembreEmailPost(@Valid @ModelAttribute("membre") Membre membre, BindingResult bindingResult, Model model) {
        if (bindingResult.hasFieldErrors("email")) {
            return "view-membre-form";
        }

        try {
            membreService.majMembreEmail(membre.getId(), membre.getEmail());
            // On redirige avec l'email, pas l'ID, pour la vue détail
            return "redirect:/membre/detail?email=" + membre.getEmail();
        } catch (BusinessException e) {
            model.addAttribute("businessError", e.getMessage());
            return "view-membre-form";
        }
    }

    // 3.2 MISE À JOUR PASSWORD (Sécurisé)
    @PostMapping("/modifier/password") // Chemin corrigé ici !
    public String modifierMembrePasswordPost(@Valid @ModelAttribute("membre") Membre membre, BindingResult bindingResult, Model model) {
        if (bindingResult.hasFieldErrors("password")) {
            return "view-membre-form";
        }

        try {
            membreService.majMembrePassword(membre.getId(), membre.getPassword());
            // SÉCURITÉ : On ne passe JAMAIS le password dans l'URL de redirection
            // On récupère le membre complet pour avoir son email pour la redirection
            Membre m = membreService.consulterMembreId(membre.getId());
            return "redirect:/membre/detail?email=" + m.getEmail();
        } catch (BusinessException e) {
            model.addAttribute("businessError", e.getMessage());
            return "view-membre-form";
        }
    }

    // ==========================================
    // 4. SUPPRESSION (DELETE)
    // ==========================================
    
    @GetMapping("/supprimer")
    public String supprimerMembre(@RequestParam("id") long id) {
        try {
            membreService.supprimerMembre(id);
        } catch (BusinessException e) {
            System.out.println("Erreur lors de la suppression : " + e.getMessage());
        }
        // Si on supprime son propre compte, il faudrait idéalement forcer un logout ici.
        return "redirect:/logout"; 
    }
}