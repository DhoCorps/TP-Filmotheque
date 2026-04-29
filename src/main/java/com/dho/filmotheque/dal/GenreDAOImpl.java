package com.dho.filmotheque.dal;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.dho.filmotheque.bo.Genre;

@Repository
public class GenreDAOImpl implements GenreDAO {

	private static final String FIND_GENRE_BY_ID = "SELECT id, titre FROM genre WHERE id = :id";
	private static final String FIND_GENRE_BY_TITRE = "SELECT id, titre FROM genre WHERE titre = : titre";
	private static final String FIND_ALL_GENRE = "SELECT id, titre FROM genre ORDER BY titre ASC";
	private static final String CREATE_GENRE = "INSERT INTO  genre (titre) VALUES (:titre)";
	private static final String UPDATE_GENRE = "UPDATE GENRE SET titre = :titre WHERE id = :id";
	private static final String DELETE_GENRE = "DELETE FROM genre WHERE id = :id";
	
	
	
	@Autowired
	private NamedParameterJdbcTemplate jdbcTemplate;
	
	@Override
	public void create(Genre genre) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("titre", genre.getTitre());
		
		jdbcTemplate.update(CREATE_GENRE, namedParameters);
	}
	
	@Override
	public void update(Genre genre) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("id", genre.getId());		
		namedParameters.addValue("titre", genre.getTitre());
		
		jdbcTemplate.update(UPDATE_GENRE, namedParameters);
	}
	
	
	@Override
	public Genre read(long id) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("id", id);
		return jdbcTemplate.queryForObject(FIND_GENRE_BY_ID, namedParameters, new BeanPropertyRowMapper<>(Genre.class));
	
	}
	
	@Override
	public Genre read(String titre) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("titre", titre);
		return jdbcTemplate.queryForObject(FIND_GENRE_BY_TITRE, namedParameters, new BeanPropertyRowMapper<>(Genre.class));
	
	}

	@Override
	public List<Genre> findAll() {
		
		return jdbcTemplate.query(FIND_ALL_GENRE, new BeanPropertyRowMapper<>(Genre.class));
		
	}
	
	@Override
	public void delete(long id) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("id", id);
		jdbcTemplate.update(DELETE_GENRE, namedParameters);
	
	}

}
