package com.dho.filmotheque.controller.security;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttributes;
import com.dho.filmotheque.bll.MembreService;
import com.dho.filmotheque.bo.Membre;

@Controller
@SessionAttributes("membreEnSession") // Garde l'objet en session pour CE contrôleur
public class LoginController {
    
    // 1. Déclaration de l'instance du service
    private final MembreService membreService;

    // 2. Assignation dans le constructeur (le 'this.' est crucial)
    public LoginController(MembreService membreService) {
        this.membreService = membreService;
    }
    
    @GetMapping("/login")
    public String login() {
        return "login";
    }
    
    @GetMapping("/login-success")
    public String loginSuccess(Principal principal, Model model) {
        if (principal != null) {
            String email = principal.getName();
            
            // 3. UTILISER LA MINUSCULE ICI
            // On appelle l'instance 'membreService', pas l'interface 'MembreService'
            Membre membre = membreService.ConsulterMembreEmail(email);
            
            model.addAttribute("membreEnSession", membre);
            System.out.println("Connexion réussie pour : " + email);
        }
        return "redirect:/films";
    }

    @GetMapping("/login/error")
    public String loginError(Model model) {
        model.addAttribute("loginError", true); 
        return "login"; 
    }
}