package com.dho.filmotheque.controller;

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

import com.dho.filmotheque.bll.FilmService;
import com.dho.filmotheque.bll.contexte.ContexteService;
import com.dho.filmotheque.bo.Avis;
import com.dho.filmotheque.bo.Membre;
import com.dho.filmotheque.exceptions.BusinessException;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/avis")
public class AvisController {

	private FilmService filmService;
	private ContexteService contexteService; 

	public AvisController(FilmService filmService, ContexteService contexteService) {
		this.filmService = filmService;
		this.contexteService = contexteService;
	}

	@GetMapping("/creer")
	public String creerAvis(@RequestParam("idFilm") long idFilm, Model model,
			@AuthenticationPrincipal UserDetails userDetails) {
		
		// L'identification est gérée ici : si userDetails n'est pas null, le Golem a validé la session
		if (userDetails != null) {
			String titre = chargerAttributsEnRequest(model, idFilm);
			if (titre != null) {
				Avis avis = new Avis();
				model.addAttribute("avis", avis);
				return "view-avis-form";
			}
		}
		return "redirect:/films";
	}

	@PostMapping("/creer")
	public String creerAvis(@Valid @ModelAttribute("avis") Avis avis, BindingResult bindingResult,
			@RequestParam(name = "idFilm", required = true) long idFilm,
			@AuthenticationPrincipal UserDetails userDetails, Model model) { 

		if (userDetails != null) {
			// 🛠️ IDENTIFICATION ET HYDRATATION DU MEMBRE
			Membre membreConnecte = contexteService.charger(userDetails.getUsername());
			avis.setMembre(membreConnecte);
			
			if (bindingResult.hasErrors()) {
				chargerAttributsEnRequest(model, idFilm);
				return "view-avis-form";
			}

			// LE FILET DE SÉCURITÉ METIER
			try {
				System.out.println("Tentative de publication : Note=" + avis.getNote() + 
				                   ", Commentaire=" + avis.getCommentaire() + 
				                   ", MembreID=" + avis.getMembre().getId());
				
				filmService.publierAvis(avis, idFilm);
				return "redirect:/films";
				
			} catch (BusinessException e) {
				System.out.println("❌ Règle métier brisée !");
				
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

	private String chargerAttributsEnRequest(Model model, long idFilm) {
		String titre = filmService.consulterTitreFilm(idFilm);
		if (titre != null) {
			model.addAttribute("titreFilm", titre);
			model.addAttribute("idFilm", idFilm);
		}
		return titre;
	}
}