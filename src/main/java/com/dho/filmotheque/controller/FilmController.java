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

import com.dho.filmotheque.bll.FilmService;
import com.dho.filmotheque.bo.Film;
import com.dho.filmotheque.bo.Genre;
import com.dho.filmotheque.bo.Membre;
import com.dho.filmotheque.bo.Participant;
import com.dho.filmotheque.exceptions.BusinessException;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/films")
@SessionAttributes({ "genresEnSession", "participantsEnSession" }) // On garde les listes pour les formulaires
public class FilmController {

    private final FilmService filmService;

    public FilmController(FilmService filmService) {
        this.filmService = filmService;
    }

    @GetMapping
    public String afficherFilms(Model model) {
        List<Film> films = filmService.consulterFilms();
        model.addAttribute("films", films);
        return "view-films";
    }

    @GetMapping("/detail")
    public String afficherDetail(@RequestParam("id") long id, 
                                 @SessionAttribute(name = "membreEnSession", required = false) Membre membre, 
                                 Model model) {
        
        // Utilisation de consulterFilmId (vérifie le nom exact dans ton Service)
        Film film = filmService.consulterFilmParId(id);
        model.addAttribute("film", film);

        // Logique de basculement mode lecture / édition
        if (membre != null && membre.isAdmin()) {
            model.addAttribute("action", "/films/modifier");
            model.addAttribute("titreForm", "Mode Édition (Admin)");
        } else {
            model.addAttribute("action", ""); 
            model.addAttribute("titreForm", "Détail du film");
        }

        return "view-film-detail";
    }

    @GetMapping("/creer")
    public String creerFilm(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return "redirect:/login";
        
        model.addAttribute("film", new Film());
        return "view-film-form";
    }

    @PostMapping("/creer")
    public String creerFilmPost(@Valid @ModelAttribute("film") Film film, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "view-film-form";
        }

        try {
            filmService.creerFilm(film);
            return "redirect:/films";
        } catch (BusinessException e) {
            model.addAttribute("businessError", e.getMessage());
            return "view-film-form";
        }
    }
    
    @GetMapping("/modifier")
    public String afficherFormulaireModification(@RequestParam("id") long id, Model model) {
        Film filmToEdit = filmService.consulterFilmParId(id);

        if (filmToEdit != null) {
            model.addAttribute("film", filmToEdit);
            model.addAttribute("action", "/films/modifier"); 
            // 🛠️ CORRECTION : Il manquait le titre pour ton fragment Thymeleaf !
            model.addAttribute("titreForm", "Modifier le film"); 
            
            return "view-film-form"; 
        } else {
            return "redirect:/films"; 
        }
    }

    @PostMapping("/modifier")
    public String modifierFilm(@Valid @ModelAttribute("film") Film film, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            // 🛠️ CORRECTION : On réinjecte le contexte en cas d'erreur de saisie
            model.addAttribute("action", "/films/modifier");
            model.addAttribute("titreForm", "Modifier le film");
            return "view-film-form";
        }

        try {
            filmService.modifierFilm(film);
            return "redirect:/films/detail?id=" + film.getId();
        } catch (BusinessException e) {
            model.addAttribute("businessError", e.getMessage());
            // 🛠️ CORRECTION : On réinjecte le contexte en cas d'erreur métier (ex: doublon)
            model.addAttribute("action", "/films/modifier");
            model.addAttribute("titreForm", "Modifier le film");
            return "view-film-form";
        }
    }
    
    @GetMapping("/supprimer")
    public String supprimerFilm(@RequestParam("id") long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";

        try {
            filmService.supprimerFilm(id);
            return "redirect:/films";
        } catch (BusinessException e) {
            model.addAttribute("businessError", e.getMessage());
            model.addAttribute("films", filmService.consulterFilms()); 
            return "view-films";
        }
    }

    // --- Injections automatiques pour les formulaires ---
    
    @ModelAttribute("participantsEnSession")
    public List<Participant> chargerParticipants() {
        return filmService.consulterParticipants();
    }
    
    @ModelAttribute("genresEnSession")
    public List<Genre> chargerGenres() {
        return filmService.consulterGenres();
    }
}