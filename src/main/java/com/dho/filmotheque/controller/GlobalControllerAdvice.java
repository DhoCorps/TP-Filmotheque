package com.dho.filmotheque.controller;

import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import com.dho.filmotheque.bll.MembreService;
import com.dho.filmotheque.bo.Membre;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final MembreService membreService;

    public GlobalControllerAdvice(MembreService membreService) {
        this.membreService = membreService;
    }

    // Cette méthode s'exécute avant CHAQUE appel de n'importe quel contrôleur
    @ModelAttribute("membreEnSession")
    public Membre injecterMembre(Principal principal) {
        if (principal != null) {
            // Si quelqu'un est connecté, on récupère son profil complet (avec son rôle admin)
            return membreService.ConsulterMembreEmail(principal.getName());
        }
        return null;
    }
}