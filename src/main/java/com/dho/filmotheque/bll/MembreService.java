package com.dho.filmotheque.bll;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dho.filmotheque.bo.Membre;
import com.dho.filmotheque.exceptions.BusinessException;

@Service
public interface MembreService {
	
	void creerMembre(Membre membre) throws BusinessException;
	
	Membre consulterMembreId(long id);

    Membre consulterMembreEmail(String email);
    
    List<Membre> consulterMembres();

	void majMembre(long id, String nom, String prenom) throws BusinessException;
	
	void majMembreEmail(long id, String email) throws BusinessException;
	
	void majMembrePassword(long id, String password) throws BusinessException;
	
	void supprimerMembre(long id) throws BusinessException;
}
