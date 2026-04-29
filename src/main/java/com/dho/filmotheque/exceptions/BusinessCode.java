package com.dho.filmotheque.exceptions;

import lombok.Getter;

/**
 * Liste centralisée des codes d'erreurs métier de la Filmothèque.
 * Les codes suivent une convention de nommage pour faciliter l'i18n.
 */
@Getter
public enum BusinessCode {

	// --- VALIDATIONS FILM ---
	VALIDATION_FILM_NULL("validation.film.null"),
	VALIDATION_FILM_TITRE_BLANK("validation.film.titre.blank"),
	VALIDATION_FILM_TITRE_LENGTH("validation.film.titre.length"),
	VALIDATION_FILM_ANNEE("validation.film.annee"),
	VALIDATION_FILM_DUREE("validation.film.duree"),
	VALIDATION_FILM_SYNOPSIS_BLANK("validation.film.synopsis.blank"),
	VALIDATION_FILM_SYNOPSIS_LENGTH("validation.film.synopsis.length"),
	VALIDATION_FILM_UNIQUE("validation.film.unique"),
	VALIDATION_FILM_INCONNU("validation.film.inconnu"),
	VALIDATION_FILM_ID_INCONNU("validation.film.id.inconnu"),
	
	// --- VALIDATIONS GENRE & PARTICIPANTS ---
	VALIDATION_FILM_GENRE_NULL("validation.film.genre.null"),
	VALIDATION_FILM_GENRE_ID_INCONNU("validation.film.genre.id.inconnu"),
	VALIDATION_FILM_REALISATEUR_NULL("validation.film.realisateur.null"),
	VALIDATION_FILM_REALISATEUR_ID_INCONNU("validation.film.realisateur.id.inconnu"),
	VALIDATION_FILM_ACTEUR_ID_INCONNU("validation.film.acteur.id.inconnu"),
	
	// --- VALIDATIONS AVIS ---
	VALIDATION_AVIS_NULL("validation.avis.null"),
	VALIDATION_AVIS_NOTE("validation.avis.note"),
	VALIDATION_AVIS_COMMENTAIRE_BLANK("validation.avis.commentaire.blank"),
	VALIDATION_AVIS_COMMENTAIRE_LENGTH("validation.avis.commentaire.length"),
	VALIDATION_AVIS_UNIQUE("validation.avis.unique"),
	
	// --- VALIDATIONS MEMBRE ---
	VALIDATION_AVIS_MEMBRE_NULL("validation.avis.membre.null"),
	VALIDATION_AVIS_MEMBRE_ID_INCONNU("validation.avis.membre.id.inconnu"),
	VALIDATION_AVIS_MEMBRE_INCONNU("validation.avis.membre.inconnu"),
	
	// --- ERREURS LOGIQUE (BLL) ---
	BLL_AVIS_CREER_ERREUR("bll.avis.creer.erreur"),
	
	// --- ERREURS DONNÉES (DAL) ---
	DAL_GENRE_READ_ERREUR("dal.genre.read.erreur"),

	// --- ERREUR MEMBRE ---
	VALIDATION_MEMBRE_EMAIL_EXISTANT("validation.membre.exist"),
	VALIDATION_MEMBRE_MOT_DE_PASSE_INVALIDE("validation.membre.password.invalid"),
	VALIDATION_MEMBRE("validation.membre"),
	VALIDATION_MEMBRE_NULL("validation.membre.null"),
	VALIDATION_MEMBRE_NOM_INVALIDE("validation.membre.nom.invalide"),
	VALIDATION_MEMBRE_PRENOM_INVALIDE("validation.membre.prenom.nom.invalide"),
	VALIDATION_MEMBRE_EMAIL_INVALIDE("validation.membre.email.invalide"),
	
	// --- ERREUR PARTICIPANT ---
	
	VALIDATION_PARTICIPANT_NULL("validation.participant.null"),
	VALIDATION_PARTICIPANT_EXIST("validation.participant.exist"),
	VALIDATION_PARTICIPANT_NOM_INVALIDE("validation.participant.nom.invalide"),
	VALIDATION_PARTICIPANT_PRENOM_INVALIDE("validation.participant.prenom.invalide");


	private final String messageKey;

	/**
	 * Constructeur de l'énumération liant le code à sa clé i18n.
	 */
	BusinessCode(String messageKey) {
		this.messageKey = messageKey;
	}

	/**
	 * Retourne la clé de message pour l'externalisation (i18n).
	 * Bien que @Getter soit présent, cette méthode explicite permet de répondre 
	 * aux besoins des services et du contrôleur.
	 */
	public String getMessageKey() {
		return this.messageKey;
	}
}