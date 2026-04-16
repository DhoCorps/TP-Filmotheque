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
public class Membre extends Personne implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private long id;
	private String email;
	private String password;
	private boolean admin;
	
	public Membre(String nom, String prenom, String email, String password) {
		super(nom, prenom);
		this.email = email;
		this.password = password;
		
	}

		
	
	
	
}
