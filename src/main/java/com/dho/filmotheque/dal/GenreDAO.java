package com.dho.filmotheque.dal;

import java.util.List;

import com.dho.filmotheque.bo.Genre;

public interface GenreDAO {
	
	void create(Genre genre);
	
	Genre read(long id);
	
	Genre read(String titre);
	
	void update(Genre genre);
	
	void delete(long id);
	
	List<Genre> findAll();
}
