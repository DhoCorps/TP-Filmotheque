package com.dho.filmotheque.dal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.dho.filmotheque.bo.Film;
import com.dho.filmotheque.bo.Genre;
import com.dho.filmotheque.bo.Participant;

@Repository
public class FilmDAOImpl implements FilmDAO {

    private static final String INSERT_FILM = "INSERT INTO film (titre, annee, duree, synopsis, id_realisateur, id_genre) "
                                            + " VALUES (:titre, :annee, :duree, :synopsis, :idRealisateur, :idGenre)";
    
    private static final String FIND_FILM_BY_ID = "SELECT id, titre, annee, duree, synopsis, id_realisateur, id_genre FROM film WHERE id = :id";
    private static final String FIND_ALL_FILM = "SELECT id, titre, annee, duree, synopsis, id_realisateur, id_genre FROM film";
    private static final String FIND_FILM_BY_TITRE = "SELECT id, titre, annee, duree, synopsis, id_realisateur, id_genre FROM film WHERE titre = :titre";
    
    private static final String UPDATE_FILM = "UPDATE film SET titre = :titre, annee = :annee, duree = :duree, "
                                            + "synopsis = :synopsis, id_realisateur = :idRealisateur, id_genre = :idGenre "
                                            + "WHERE id = :id";
    
    private static final String DELETE_FILM = "DELETE FROM film WHERE id = :id";

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;
    
    @Override
    public void create(Film film) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        MapSqlParameterSource params = creerMapParametres(film);
        
        // On précise que l'ID est auto-généré
        jdbcTemplate.update(INSERT_FILM, params, keyHolder, new String[] {"id"});
    
        if(keyHolder.getKey() != null) {
            film.setId(keyHolder.getKey().longValue());
        }
    }
    
    @Override
    public void update(Film film) {
        MapSqlParameterSource params = creerMapParametres(film);
        params.addValue("id", film.getId()); // Crucial pour le WHERE id = :id
        
        jdbcTemplate.update(UPDATE_FILM, params);
    }

    /**
     * Méthode utilitaire pour éviter la duplication de code entre create et update
     */
    private MapSqlParameterSource creerMapParametres(Film film) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("titre", film.getTitre());
        params.addValue("annee", film.getAnnee());
        params.addValue("duree", film.getDuree());
        params.addValue("synopsis", film.getSynopsis());
        
        // Gestion sécurisée des IDs pour les relations
        Long idRealisateur = (film.getRealisateur() != null) ? film.getRealisateur().getId() : null;
        Long idGenre = (film.getGenre() != null) ? film.getGenre().getId() : null;
        
        params.addValue("idRealisateur", idRealisateur);
        params.addValue("idGenre", idGenre);
        return params;
    }

    @Override
    public Film read(long id) {
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        try {
            return jdbcTemplate.queryForObject(FIND_FILM_BY_ID, params, new FilmRowMapper());
        } catch (EmptyResultDataAccessException e) {
            return null; // Plus propre pour le Service que de laisser l'exception remonter
        }
    }

    @Override
    public Film read(String titre) {
        MapSqlParameterSource params = new MapSqlParameterSource("titre", titre);
        try {
            // Indispensable pour la validation VALIDATION_FILM_UNIQUE dans le Service
            return jdbcTemplate.queryForObject(FIND_FILM_BY_TITRE, params, new FilmRowMapper());
        } catch (EmptyResultDataAccessException e) {
            return null; // Aucun film avec ce titre : c'est parfait pour une création !
        }
    }

    @Override
    public List<Film> findAll() {
        return jdbcTemplate.query(FIND_ALL_FILM, new FilmRowMapper());
    }

    @Override
    public void delete(long id) {
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        jdbcTemplate.update(DELETE_FILM, params);
    }

    // RowMapper interne
    class FilmRowMapper implements RowMapper<Film> {
        @Override
        public Film mapRow(ResultSet rs, int rowNum) throws SQLException {
            Film film = new Film();
            film.setId(rs.getLong("id"));
            film.setTitre(rs.getString("titre"));
            film.setAnnee(rs.getInt("annee"));
            film.setDuree(rs.getInt("duree"));
            film.setSynopsis(rs.getString("synopsis"));
            
            // On mappe les IDs pour que le Service puisse charger les objets complets si besoin
            Participant realisateur = new Participant();
            realisateur.setId(rs.getLong("id_realisateur"));
            film.setRealisateur(realisateur);
            
            Genre genre = new Genre();
            genre.setId(rs.getLong("id_genre"));
            film.setGenre(genre);
            
            return film;
        }
    }

    // Méthodes dépréciées ou simplifiées par read(String)
    @Override @Deprecated public String findTitre(long id) { return null; }
    @Override @Deprecated public boolean findTitre(String titre) { return read(titre) != null; }
}