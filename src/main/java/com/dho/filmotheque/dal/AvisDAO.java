package com.dho.filmotheque.dal;

import java.util.List;

import com.dho.filmotheque.bo.Avis;

public interface AvisDAO {

	void createAvis(Avis avis, long idFilm);
	
	void updateAvis(Avis avis);
	
	List<Avis> findAvisByFilm(long idFilm);
	
	List<Avis> findAvisByMembre(long idMembre);
	
	Avis findAvisById(long idAvis);

	void deleteAvis(long idAvis);
	
	int countAvis(long idFilm, long idMembre);
}
