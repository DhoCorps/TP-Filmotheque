package com.dho.filmotheque.controller;


import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.dho.filmotheque.bll.ParticipantService;
import com.dho.filmotheque.bo.Participant;
import com.dho.filmotheque.exceptions.BusinessException; 

import jakarta.validation.Valid;

@Controller
@RequestMapping("/participants")
@SessionAttributes({ "genresEnSession", "membreEnSession", "participantsEnSession" })
public class ParticipantController {

    private final ParticipantService participantService;

    public ParticipantController(ParticipantService participantService) {
        this.participantService = participantService;
    }

    // ==========================================
    // 0. AFFICHAGE DE LA LISTE (Répare l'Erreur 404)
    // ==========================================
    @GetMapping
    public String listerParticipants(Model model) {
        List<Participant> liste = participantService.consulterParticipants();
        model.addAttribute("participants", liste);
        
        // Si tu n'as pas de vue liste pour le moment, redirige vers l'accueil
        return "view-participants"; 
    }

    // ==========================================
    // 1. LECTURE (READ)
    // ==========================================
    
    @GetMapping("/detail")
    public String afficherDetailParticipant(@RequestParam(name = "id", required = true) long id, Model model) {
        // 🛠️ CORRECTION LOGIQUE : Un participant (Acteur/Réalisateur) est public. 
        // Tout le monde peut voir sa fiche, pas besoin de vérifier que l'ID du membre == l'ID du participant !
        
        if (id > 0) {
            Participant participantToDisplay = participantService.consulterParticipantId(id);
            if (participantToDisplay != null) {
                model.addAttribute("participant", participantToDisplay);
                return "view-participant-detail"; 
            } else {
                model.addAttribute("globalError", "Ce participant n'existe pas ou a été supprimé.");
            }
        } else {
            model.addAttribute("globalError", "L'identifiant du participant est invalide.");
        }
        
        return "redirect:/participants"; 
    }

    // ==========================================
    // 2. CRÉATION (CREATE)
    // ==========================================
    
    @GetMapping("/creer")
    public String creerParticipantGet(Model model) {
        model.addAttribute("participant", new Participant());
        // J'ajoute l'action et le titre pour que ton fragment fonctionne correctement
        model.addAttribute("action", "/participants/creer");
        model.addAttribute("titreForm", "Ajouter un Participant");
        return "view-participant-form";
    }

    @PostMapping("/creer")
    public String creerParticipantPost(@Valid @ModelAttribute("participant") Participant participant, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("action", "/participants/creer");
            model.addAttribute("titreForm", "Ajouter un Participant");
            return "view-participant-form";
        }

        try {
            participantService.creerParticipant(participant);
            // 🛠️ CORRECTION ROUTAGE : Redirection vers la liste (si elle existe) ou l'accueil
            return "redirect:/participants"; 
        } catch (BusinessException e) { 
            model.addAttribute("businessError", e.getMessage());
            model.addAttribute("action", "/participants/creer");
            model.addAttribute("titreForm", "Ajouter un Participant");
            return "view-participant-form";
        }
    }

    // ==========================================
    // 3. MISE À JOUR (UPDATE)
    // ==========================================
    
    @GetMapping("/modifier")
    public String modifierParticipantGet(@RequestParam("id") long id, Model model) {
        Participant participant = participantService.consulterParticipantId(id);
        if (participant != null) {
            model.addAttribute("participant", participant);
            model.addAttribute("action", "/participants/modifier");
            model.addAttribute("titreForm", "Modifier le Participant");
            // 🛠️ CORRECTION VUE : On appelle bien la vue du participant, pas du membre !
            return "view-participant-form"; 
        }
        return "redirect:/participants";
    }

    @PostMapping("/modifier")
    public String modifierParticipantPost(@Valid @ModelAttribute("participant") Participant participant, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("action", "/participants/modifier");
            model.addAttribute("titreForm", "Modifier le Participant");
            return "view-participant-form";
        }

        try {
            participantService.majParticipant(participant);
            // 🛠️ CORRECTION ROUTAGE : Pluriel de rigueur !
            return "redirect:/participants/detail?id=" + participant.getId();
        } catch (BusinessException e) {
            model.addAttribute("businessError", e.getMessage());
            model.addAttribute("action", "/participants/modifier");
            model.addAttribute("titreForm", "Modifier le Participant");
            return "view-participant-form";
        }
    }
 
    // ==========================================
    // 4. SUPPRESSION (DELETE)
    // ==========================================
    
    @GetMapping("/supprimer")
    public String supprimerParticipant(@RequestParam("id") long id) {
        try {
            participantService.supprimerParticipant(id);
        } catch (BusinessException e) {
            System.out.println("Erreur lors de la suppression : " + e.getMessage());
        }
        // 🛠️ CORRECTION ROUTAGE : Redirection vers la racine des participants
        return "redirect:/participants"; 
    }
}