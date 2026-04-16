package com.dho.filmotheque.exceptions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Exception personnalisée pour la couche BLL (Business Exception).
 * Elle permet d'accumuler plusieurs codes d'erreurs (BusinessCode)
 * lors des validations avant de les lever d'un coup.
 */
public class BusinessException extends Exception { // Checked exception

	// Pour la sérialisation (conseillé en Java 21)
	private static final long serialVersionUID = 1L;

	// La liste pour stocker les erreurs
	private List<BusinessCode> codes = new ArrayList<>();

	// Constructeur par défaut (initialise la liste vide)
	public BusinessException() {
		super(); // Appelle le constructeur de Exception
		this.codes = new ArrayList<>(); // Initialisation pour éviter les NullPointerException
	}

	// CONSTRUCTEUR SOUHAITÉ ! 
	// C'est cette méthode qui te manque dans FilmServiceImpl !
	// Elle accepte un code d'erreur et l'ajoute à la liste.
	public void add(BusinessCode code) {
		this.codes.add(code);
	}

	// Permet au contrôleur de récupérer la liste des erreurs
		public List<BusinessCode> getCodes() {
	    // On renvoie une vue non modifiable de la liste
	    return Collections.unmodifiableList(codes);
	}

	// Permet de vérifier facilement s'il y a des erreurs accumulées
	public boolean hasErrors() {
		return !codes.isEmpty();
	}

	public List<String> getClefsExternalisations() {
	    if (this.codes != null) {
	       
         return this.codes.stream()
                          .map(code -> code.getMessageKey())
                          .toList();
	    }
	    return Collections.emptyList();
	}
	
	@Override
	public String getMessage() {
	    // On transforme la liste de codes en une chaîne lisible pour les logs
	    return "BusinessException contenant " + codes.size() + " erreur(s) : " + 
	           codes.stream()
	                .map(c -> c.toString())
	                .reduce((a, b) -> a + ", " + b)
	                .orElse("aucune précision");
	}
}