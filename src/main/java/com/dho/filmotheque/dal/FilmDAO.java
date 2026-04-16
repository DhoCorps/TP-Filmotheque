package com.dho.filmotheque.dal;

import java.util.List;

import com.dho.filmotheque.bo.Film;

public interface FilmDAO {
	
	Film read(String string);
	
	Film read(long id);
	
	List<Film> findAll();
	
	String findTitre(long id);

	boolean findTitre(String titre);
	
	void create(Film film);
	
	void update(Film film);
	
	void delete(long id);

	
	
	
	
	
	
}
