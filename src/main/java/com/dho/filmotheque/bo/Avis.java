package com.dho.filmotheque.bo;

import lombok.Data;

import java.io.Serializable;


import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
public class Avis implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private long id;
	private int note;
	private String commentaire;
	
	private Membre membre;


	public Avis(int note, String commentaire, Membre membre) {
		super();
		this.note = note;
		this.commentaire = commentaire;
		this.membre = membre;
	}	
}
