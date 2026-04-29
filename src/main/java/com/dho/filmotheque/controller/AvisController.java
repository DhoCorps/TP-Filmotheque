package com.dho.filmotheque.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.dho.filmotheque.bll.AvisService;
import com.dho.filmotheque.bll.FilmService;
import com.dho.filmotheque.bll.contexte.ContexteService;
import com.dho.filmotheque.bo.Avis;
import com.dho.filmotheque.bo.Film;
import com.dho.filmotheque.bo.Membre;
import com.dho.filmotheque.exceptions.BusinessException;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/avis")
@SessionAttributes({ "membreEnSession" })
public class AvisController {

	private final FilmService filmService;
	private final ContexteService contexteService;
	private final AvisService avisService; 

	// 🛠️ SABOTAGE SYNTAXIQUE RÉPARÉ : Retrait de 'private final' et ';' dans les paramètres
	public AvisController(AvisService avisService, FilmService filmService, ContexteService contexteService) {
		this.avisService = avisService;
		this.filmService =  filmService;
		this.contexteService = contexteService;
	}

	@GetMapping("/creer")
	public String creerAvis(@RequestParam("idFilm") long idFilm, Model model,
			@AuthenticationPrincipal UserDetails userDetails) {
		
		// 1. On vérifie que l'utilisateur est connecté, sinon on l'envoie se connecter
		if (userDetails == null) {
			return "redirect:/login"; 
		}
		
		// 2. On récupère le film
		Film film = filmService.consulterFilmParId(idFilm);
		
		// 3. 🛠️ CORRECTION : On vérifie que le FILM existe (pas son titre)
		if (film != null) {
			Avis avis = new Avis();
			model.addAttribute("film", film);
			model.addAttribute("avis", avis);
			return "view-avis-form";
		}
		
		// 4. Si le film n'existe pas (ID bidon dans l'URL), on le renvoie à l'accueil
		return "redirect:/films";
	}

	@PostMapping("/creer")
	public String creerAvis(@Valid @ModelAttribute("avis") Avis avis, BindingResult bindingResult,
	        @RequestParam(name = "idFilm", required = true) long idFilm,
	        @AuthenticationPrincipal UserDetails userDetails, Model model) { 
		
	    	System.out.println("🚨 DÉTECTEUR DE DÉMON - ID Film reçu : " + idFilm);
	    	
	    if (userDetails != null) {
	        Membre membreConnecte = contexteService.charger(userDetails.getUsername());
	        avis.setMembre(membreConnecte);
	        
	        if (bindingResult.hasErrors()) {
	            // 🛠️ LA CORRECTION EST ICI : Il faut recharger le film avant d'afficher la page
	            chargerAttributsEnRequest(model, idFilm);
	            return "view-avis-form";
	        }

	        try {
	            filmService.publierAvis(avis, idFilm);
	            return "redirect:/films/detail?id=" + idFilm;
	            
	        } catch (BusinessException e) {
	            e.getClefsExternalisations().forEach(cle -> {
	                bindingResult.reject(cle);
	            });
	            
	            // 🛠️ LA CORRECTION EST AUSSI ICI
	            chargerAttributsEnRequest(model, idFilm);
	            return "view-avis-form";
	        }
	    }
	    
	    return "redirect:/login";
	}
	
	@GetMapping("/modifier")
    public String afficherFormulaireModification(@RequestParam("id") long id, Model model) {
        // On demande au service de trouver le film correspondant à l'ID
        Avis avisToEdit = avisService.consulterAvisParId(id);

        if (avisToEdit != null) {
            // On injecte le film dans le modèle pour que Thymeleaf pré-remplisse les cases
            model.addAttribute("avis", avisToEdit);
            
            // Si ton fragment a besoin de la variable "action" (comme pour les participants)
            model.addAttribute("action", "/avis/modifier"); 
            
            return "view-avis-form"; // On affiche le HTML
        } else {
            // Sécurité : si on bidouille l'URL avec un faux ID, on le renvoie à l'accueil
            return "redirect:/films"; 
        }
    }
	
	@PostMapping("/modifier")
	public String modifierAvis(@Valid @ModelAttribute("avis") Avis avis, BindingResult bindingResult,
			@RequestParam("idFilm") long idFilm, 
			@AuthenticationPrincipal UserDetails userDetails, Model model) { 

		if (userDetails != null) {
			Membre membreConnecte = contexteService.charger(userDetails.getUsername());
			
			// 🛡️ SÉCURITÉ : Avant tout, on vérifie que l'avis existe et appartient au membre
			Avis avisExistant = avisService.consulterAvisParId(avis.getId());
			if (avisExistant == null || avisExistant.getMembre().getId() != membreConnecte.getId()) {
				// Sabotage de sécurité ? On le redirige vers le détail du film.
				if (avisExistant != null) return "redirect:/films/detail?id=" + idFilm;
				return "redirect:/films";
			}
			
			// On re-hydrate le membre sur l'objet de formulaire pour la validation ou re-display
			avis.setMembre(membreConnecte);
			
			if (bindingResult.hasErrors()) {
				// 🛠️ SABOTAGE TYPE : Ton helper attend idFilm, tu passais idAvis
				chargerAttributsEnRequest(model, idFilm); 
				return "view-avis-form";
			}

			try {
				// 🛠️ SABOTAGE COMPLÉTÉ : Implémentation de la modification
				avisService.modifierAvis(avis);
				return "redirect:/films/detail?id=" + idFilm;
				
			} catch (BusinessException e) {
				// Injection des erreurs métier trouvées grâce à ta méthode
				e.getClefsExternalisations().forEach(cle -> {
					ObjectError error = new ObjectError("globalError", cle);
					bindingResult.addError(error);
				});
				
				chargerAttributsEnRequest(model, idFilm);
				return "view-avis-form";
			}
		}
		
		return "redirect:/login";
	}
	
	// 🛠️ SABOTAGE ROUTAGE : Distinction par paramètre 'idFilm' pour éviter l'ambiguïté
	@GetMapping(value = "/detail", params = "idFilm")
    public String afficherDetailParFilm(@RequestParam("idFilm") long id, // Nom de méthode plus clair
                                 Model model) {
        
        // 🛠️ FUSIBLE THYMELEAF : On gère une liste d'avis (AvisExistant -> listeAvis)
        // 🛠️ FUSIBLE LOGIQUE : Ton code utilisait 'idFilm' qui n'était pas défini. Le paramètre est 'id'.
        List<Avis> listeAvis = avisService.consulterAvisParFilm(id);
        model.addAttribute("listeAvis", listeAvis);

        // Pas besoin de logique d'édition complexe ici si c'est une agrégation de tous les avis.
        // La vue se chargera d'afficher des boutons de modification individuels pour CHAQUE avis si l'auteur est connecté.
        model.addAttribute("titreForm", "Détail des Avis par Film");

        // 🛠️ FUSIBLE VUE : Je présume qu'il y a une vue dédiée 'view-avis-list-by-film' ?
        return "view-avis-list-by-film"; 
    }
	
	// 🛠️ SABOTAGE ROUTAGE : Distinction par paramètre 'idMembre' pour éviter l'ambiguïté
	@GetMapping(value = "/detail", params = "idMembre")
    public String afficherDetailParMembre(@RequestParam("idMembre") long id, 
                                 Model model) {
        
        // 🛠️ FUSIBLE LOGIQUE : Ton code appelait 'ParFilm' au lieu de 'ParMembre'.
        // 🛠️ FUSIBLE THYMELEAF : On gère une liste d'avis (List<Avis>)
        List<Avis> listeAvis = avisService.consulterAvisParMembre(id);
        model.addAttribute("listeAvis", listeAvis);

        model.addAttribute("titreForm", "Avis postés par le Membre");

        return "view-avis-list-by-membre"; // Vue agrégée par membre
    }
	
	@GetMapping("/supprimer")
	public String supprimerAvis(@RequestParam("idAvis") long idAvis,
			@RequestParam("idFilm") long idFilm, 
            @SessionAttribute(name = "membreEnSession", required = false) Membre membreEnSession, // 🛠️ CORRECTION 1 : Nom unifié
            Model model) throws BusinessException {
		
		Avis avis = avisService.consulterAvisParId(idAvis);
		if (avis == null) return "redirect:/films"; // Avis inexistant ? Fuite vers l'accueil.
		
		
		// 🛠️ CORRECTION 2 : On vérifie d'abord que le membreEnSession N'EST PAS NULL !
		// 🛡️ SÉCURITÉ : Vérification de la connexion ET (ownership OU admin)
        if (membreEnSession != null && (membreEnSession.isAdmin() || membreEnSession.getId() == avis.getMembre().getId())){
        	avisService.supprimerAvis(idAvis);
        } 
        
        // Après suppression (ou si un petit malin non connecté a essayé de tricher), on revient au film
        return "redirect:/films/detail?id=" + idFilm;
	}
	
	private void chargerAttributsEnRequest(Model model, long idFilm) {
	    Film filmCible = filmService.consulterFilmParId(idFilm);
	    model.addAttribute("film", filmCible);
	}
}