package com.dho.filmotheque.dal;

import java.util.List;

import com.dho.filmotheque.bo.Avis;

public interface AvisDAO {

	void create(Avis avis, long idFilm);
	
	List<Avis> findAvisByFilm(long idFilm);

	int countAvis(long idFilm, long idMembre);
}
