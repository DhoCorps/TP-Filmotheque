package com.dho.filmotheque.bll;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dho.filmotheque.bo.Genre;
import com.dho.filmotheque.dal.GenreDAO;
import com.dho.filmotheque.exceptions.BusinessException;

@Service
public class GenreServiceImpl implements GenreService {

	private final GenreDAO genreDAO;
	
	public GenreServiceImpl(GenreDAO genreDAO) {
		super();
		this.genreDAO = genreDAO;
	}
	
	@Override
	public void creerGenre(Genre genre) throws BusinessException {
		genreDAO.create(genre);
	}

	@Override
	public Genre consulterGenreParId(long id) {
		return genreDAO.read(id);
	}
	
	@Override
	public Genre consulterGenreParTitre(String titre) {
		return genreDAO.read(titre);
	}
	
	@Override
	public void modifierGenre(Genre genre) throws BusinessException{
		genreDAO.update(genre.getId(), genre.getTitre());
	}
	
	@Override
	public void supprimerGenre(long id) throws BusinessException{
		genreDAO.delete(id);
	}

	@Override
	public List<Genre> consulterGenres() {
		return genreDAO.findAll();
	}
}
