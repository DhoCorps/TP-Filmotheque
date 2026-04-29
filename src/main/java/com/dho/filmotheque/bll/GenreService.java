package com.dho.filmotheque.bll;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dho.filmotheque.bo.Genre;
import com.dho.filmotheque.exceptions.BusinessException;


@Service
public interface GenreService {

	List<Genre> consulterGenres();
	
	Genre consulterGenreParId(long id);

	Genre consulterGenreParTitre(String titre);
	
	void creerGenre(Genre genre) throws BusinessException;
	
	void modifierGenre(Genre genre) throws BusinessException;
	
	void supprimerGenre(long id) throws BusinessException;

}
