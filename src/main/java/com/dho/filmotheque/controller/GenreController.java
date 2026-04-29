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

import com.dho.filmotheque.bll.GenreService;
import com.dho.filmotheque.bo.Genre;
import com.dho.filmotheque.bo.Membre; // CORRECTION : Import ajouté
import com.dho.filmotheque.exceptions.BusinessException;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/genres")
@SessionAttributes({ "genresEnSession" }) // CORRECTION : Retrait de participantsEnSession qui est inutile ici
public class GenreController {

    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    @GetMapping
    public String afficherGenres(Model model) { // CORRECTION : Retrait de la virgule tueuse et du paramètre inutile
        List<Genre> genres = genreService.consulterGenres(); // CORRECTION : films -> genres
        model.addAttribute("genres", genres); // CORRECTION : on passe la vraie liste, pas genresEnSession
        return "view-genres";
    }

    // CORRECTION : On précise à Spring que cette méthode s'active SI l'URL contient ?id=
    @GetMapping(value = "/detail", params = "id")
    public String afficherDetailParId(@RequestParam("id") long id, 
                                 @SessionAttribute(name = "membreEnSession", required = false) Membre membre, // CORRECTION : membreEnSession
                                 Model model) {
        
        Genre genre = genreService.consulterGenreParId(id);
        model.addAttribute("genre", genre);

        // CORRECTION : On vérifie bien que le membre n'est pas null AVANT de faire .isAdmin()
        if (membre != null && membre.isAdmin()) {
            model.addAttribute("action", "/genres/modifier");
            model.addAttribute("titreForm", "Mode Édition (Admin)");
        } else {
            model.addAttribute("action", ""); 
            model.addAttribute("titreForm", "Détail du genre");
        }

        return "view-genre-detail";
    }
    
    // CORRECTION : On précise à Spring que cette méthode s'active SI l'URL contient ?titre=
    @GetMapping(value = "/detail", params = "titre")
    public String afficherDetailParTitre(@RequestParam("titre") String titre, 
                                 @SessionAttribute(name = "membreEnSession", required = false) Membre membre, 
                                 Model model) {
        
        Genre genre = genreService.consulterGenreParTitre(titre);
        model.addAttribute("genre", genre);

        if (membre != null && membre.isAdmin()) {
            model.addAttribute("action", "/genres/modifier");
            model.addAttribute("titreForm", "Mode Édition (Admin)");
        } else {
            model.addAttribute("action", ""); 
            model.addAttribute("titreForm", "Détail du genre");
        }

        return "view-genre-detail";
    }

    @GetMapping("/creer")
    public String creerGenre(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return "redirect:/login";
        
        model.addAttribute("genre", new Genre());
        return "view-genre-form";
    }

    @PostMapping("/creer")
    public String creerGenrePost(@Valid @ModelAttribute("genre") Genre genre, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "view-genre-form";
        }

        try {
            genreService.creerGenre(genre);
            return "redirect:/genres";
        } catch (BusinessException e) {
            model.addAttribute("businessError", e.getMessage());
            return "view-genre-form";
        }
    }

    
    @GetMapping("/modifier")
    public String afficherFormulaireModification(@RequestParam("id") long id, Model model) {
        // On demande au service de trouver le genre correspondant à l'ID
        Genre genreToEdit = genreService.consulterGenreParId(id);

        if (genreToEdit != null) {
            // On injecte le genre dans le modèle pour que Thymeleaf pré-remplisse les cases
            model.addAttribute("genre", genreToEdit);
            
            return "view-genre-form"; // On affiche le HTML
        } else {
            // Sécurité : si on bidouille l'URL avec un faux ID, on le renvoie à l'accueil
            return "redirect:/genres"; 
        }
    }
    
    @PostMapping("/modifier")
    public String modifierGenre(@Valid @ModelAttribute("genre") Genre genre, BindingResult bindingResult, Model model) {
        
        if (bindingResult.hasErrors()) {
            return "view-genre-form";
        }

        try {
            genreService.modifierGenre(genre); // Ton service reprend l'objet entier
            return "redirect:/genres";
        } catch (BusinessException e) {
            e.getClefsExternalisations().forEach(cle -> {
                bindingResult.reject(cle);
            });
            return "view-genre-form";
        }
    }

    @GetMapping("/supprimer")
    public String supprimerGenre(@RequestParam("id") long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";

        try {
            genreService.supprimerGenre(id);
            return "redirect:/genres";
        } catch (BusinessException e) {
            model.addAttribute("businessError", e.getMessage());
            model.addAttribute("genres", genreService.consulterGenres()); 
            return "view-genres";
        }
    }

    // --- Injections automatiques pour les formulaires ---
    
    @ModelAttribute("genresEnSession")
    public List<Genre> chargerGenres() {
        return genreService.consulterGenres(); // Attention, vérifie que la méthode s'appelle bien "consulterGenres()" au pluriel dans ton service !
    }
}