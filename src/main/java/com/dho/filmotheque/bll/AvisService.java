package com.dho.filmotheque.bll;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dho.filmotheque.bo.Avis;
import com.dho.filmotheque.exceptions.BusinessException;

@Service
public interface AvisService {
	
	List<Avis> consulterAvisParFilm(long idFilm);
	
	List<Avis> consulterAvisParMembre(long idMembre);
	
	Avis consulterAvisParId(long idAvis);
	
	void creerAvis(Avis avis, long idFilm) throws BusinessException;
	
	void modifierAvis(Avis avis) throws BusinessException;
	
	void supprimerAvis(long idAvis) throws BusinessException;

}
