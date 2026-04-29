package com.dho.filmotheque.controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.dho.filmotheque.bll.MembreService;
import com.dho.filmotheque.bo.Membre;
import com.dho.filmotheque.exceptions.BusinessException; 

import jakarta.validation.Valid;

@Controller
@RequestMapping("/membres")
@SessionAttributes({ "genresEnSession", "membreEnSession", "participantsEnSession" })
public class MembreController {

    private final MembreService membreService;

    public MembreController(MembreService membreService) {
        this.membreService = membreService;
    }

    // ==========================================
    // 1. LECTURE (READ)
    // ==========================================
    
    @GetMapping // (Ou @GetMapping("/") selon la configuration de ton contrôleur)
    public String afficherListeMembres(Model model, 
                                       @SessionAttribute(name = "membreEnSession", required = false) Membre membreEnSession) {
        
        // 🛡️ SÉCURITÉ 1 : Vérification de l'authentification
        if (membreEnSession == null) {
            System.out.println("[WARN] Tentative d'accès non authentifié à la liste des membres.");
            return "redirect:/login"; // Redirection vers la connexion
        }

        // 🛡️ SÉCURITÉ 2 : Contrôle d'accès (Seul un ADMIN peut voir tous les membres)
        // (Enlève cette condition si tous les membres connectés ont le droit de voir la liste)
        if (!membreEnSession.isAdmin()) {
            System.out.println("[ERROR] 🚫 ALERTE SÉCURITÉ : Le membre ID=" + membreEnSession.getId() + " a tenté d'accéder à la liste globale des membres.");
            
            // On le redirige vers SA page de détail avec un message d'erreur
            model.addAttribute("globalError", "Accès refusé : Seuls les administrateurs peuvent voir cette liste.");
            return "redirect:/membres/detail?id=" + membreEnSession.getId();
        }

        // Si on arrive ici, l'utilisateur est connecté ET c'est un administrateur.
        System.out.println("[INFO] Affichage de la liste des membres pour l'Admin ID=" + membreEnSession.getId());
        
        // On récupère la liste complète depuis la couche BLL
        List<Membre> listeMembres = membreService.consulterMembres(); // Assure-toi que cette méthode existe dans ton MembreService
        
        // On injecte la liste dans le modèle pour Thymeleaf
        model.addAttribute("membres", listeMembres);
        
        // On renvoie la vue correspondante (assure-toi d'avoir un fichier view-membres.html)
        return "view-membres"; 
    }
    
    
    @GetMapping("/detail")
    public String afficherUnMembre(@RequestParam(name = "id", required = true) long id, 
                                 Model model,
                                 // Injection du membre connecté via la session
                                 @SessionAttribute(name = "membreEnSession", required = false) Membre membreEnSession) {
        
        // 🛡️ SÉCURITÉ : Vérification de l'authentification
        if (membreEnSession == null) {
            // Remplacement du logger par println pour débogage
            System.out.println("[WARN] Tentative d'accès non authentifié au détail membre ID=" + id);
            return "redirect:/login"; // Obliger à se connecter
        }

        // 🛡️ SÉCURITÉ : Contrôle d'accès (Ownership)
        // On vérifie que le membre connecté essaie de voir SON PROPRE profil
        // Sauf si ADMIN (logique optionnelle non incluse ici)
        if (membreEnSession.getId() != id) {
            System.out.println("[ERROR] 🚫 ALERTE SÉCURITÉ : Le membre ID=" + membreEnSession.getId() + " tente de visualiser le profil ID=" + id);
            // On le redirige vers SA page de détail avec un message d'erreur
            model.addAttribute("globalError", "Vous n'êtes pas autorisé à consulter ce profil.");
            return "redirect:/membres/detail?id=" + membreEnSession.getId();
        }

        // Si on arrive ici, l'utilisateur est authentifié ET autorisé à voir CET ID.
        if (id > 0) {
            Membre membreToDisplay = membreService.consulterMembreId(id);
            if (membreToDisplay != null) {
                // Tout est en règle : authentifié, autorisé, membre trouvé.
                model.addAttribute("membre", membreToDisplay);
                System.out.println("[INFO] Affichage du détail pour le membre ID=" + id);
                return "view-membre-detail"; 
            } else {
                // Membre introuvable en base (erreur potentielle de l'appli)
                System.out.println("[ERROR] Membre ID=" + id + " introuvable en base de données.");
                // Note: Ce message ne sera pas visible car on redirige vers l'accueil.
                model.addAttribute("globalError", "Ce membre n'existe pas ou a été supprimé.");
            }
        } else {
            // ID invalide (<1)
            System.out.println("[WARN] Requête pour un ID de membre invalide : " + id);
            model.addAttribute("globalError", "L'identifiant du membre est invalide.");
        }
        
        // Si erreur logistique (ID invalide ou membre null) après les checks de sécurité réussis
        // On peut rediriger vers l'accueil ou la liste.
        return "redirect:/"; // Idéalement une page 404 dédiée.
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
            return "redirect:/membres/detail?email=" + membre.getEmail();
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