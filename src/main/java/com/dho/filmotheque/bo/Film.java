package com.dho.filmotheque.bo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
public class Film implements Serializable{
	


	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private long id;
	private String titre;
	private int annee;
	private int duree;
	private String synopsis;
	
	private Genre genre;
	
	private Participant realisateur;
	private List<Participant> acteurs = new ArrayList<Participant>();
	
	private List <Avis> avis = new ArrayList<Avis>();

	public Film(String titre, int annee, int duree, String synopsis, Genre genre, Participant realisateur,
			List<Participant> acteurs, List<Avis> avis) {
		super();
		this.titre = titre;
		this.annee = annee;
		this.duree = duree;
		this.synopsis = synopsis;
		this.genre = genre;
		this.realisateur = realisateur;
		this.acteurs = acteurs;
		this.avis = avis;
	}

}
