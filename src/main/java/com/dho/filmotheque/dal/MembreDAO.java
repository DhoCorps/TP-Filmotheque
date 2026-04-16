package com.dho.filmotheque.dal;

import java.util.List;

import com.dho.filmotheque.bo.Membre;

public interface MembreDAO {

	void create(Membre membre);
	
	Membre read(long id);
	
	Membre read(String email);
	
	void update(long id, String nom, String prenom);
	
	void updateEmail(long id, String email);
	
	void updatePassword(long id, String password);
	
	void delete(long id);

	List<Membre> findall();
	
}
