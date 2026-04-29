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
@EqualsAndHashCode(callSuper=false)
public class Participant extends Personne implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	
	private long id;
	private String nom;
	private String prenom;
	private String biographie;
	
	public Participant(String nom, String prenom, String biographie) {
		super(nom, prenom);
		
		this.biographie = biographie;
	}
	
}
