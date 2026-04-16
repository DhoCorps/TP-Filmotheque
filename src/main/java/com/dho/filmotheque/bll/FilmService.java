package com.dho.filmotheque.bll;

import java.util.List;

import com.dho.filmotheque.bo.Avis;
import com.dho.filmotheque.bo.Film;
import com.dho.filmotheque.bo.Genre;
import com.dho.filmotheque.bo.Participant;
import com.dho.filmotheque.exceptions.BusinessException;

public interface FilmService {
	List<Film> consulterFilms();

	Film consulterFilmParId(long id);

	String consulterTitreFilm(long id);
	
	List<Genre> consulterGenres();

	List<Participant> consulterParticipants();

	Genre consulterGenreParId(long id);

	Participant consulterParticipantParId(long id);

	void creerFilm(Film film) throws BusinessException;
	
	void modifierFilm(Film film) throws BusinessException;
	
	void supprimerFilm(long id) throws BusinessException;
	
	void publierAvis(Avis avis, long idFilm) throws BusinessException;
	
	List<Avis> consulterAvis(long idFilm);
}
