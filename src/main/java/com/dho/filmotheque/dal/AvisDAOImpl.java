package com.dho.filmotheque.dal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.dho.filmotheque.bo.Avis;
import com.dho.filmotheque.bo.Membre;

@Repository
public class AvisDAOImpl implements AvisDAO {
	
	private static final String INSERT_AVIS = "INSERT INTO avis ( note, commentaire, id_membre, id_film) VALUES "
			+ "( :note, :commentaire, :idMembre, :idFilm)";
	private static final String FIND_AVIS_BY_ID_FILM = "SELECT id, note, commentaire, id_membre FROM avis WHERE id_film = :idFilm";
	private static final String FIND_AVIS_BY_ID_MEMBRE = "SELECT id, note, commentaire, id_membre FROM avis WHERE id_membre = :idMembre";
	private static final String UPDATE_AVIS = "UPDATE avis SET note = :note, commentaire = :commentaire WHERE id = :idAvis";
	private static final String DELETE_AVIS = "DELETE FROM avis WHERE id = :idAvis";
	private static final String FIND_AVIS_BY_ID = "SELECT id,note, commentaire, id_membre, id_film FROM avis WHERE id = :idAvis";
	private static final String COUNT_AVIS = "SELECT COUNT(*) FROM avis WHERE id_film = :idFilm AND id_membre = :idMembre";;
	
	@Autowired
	private NamedParameterJdbcTemplate jdbcTemplate;
	
	
	@Override
	public void createAvis(Avis avis, long idFilm) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		
		namedParameters.addValue("note", avis.getNote());
		namedParameters.addValue("commentaire", avis.getCommentaire());
		namedParameters.addValue("idMembre", avis.getMembre().getId());
		namedParameters.addValue("idFilm", idFilm);
		
		jdbcTemplate.update(INSERT_AVIS, namedParameters);
	}

	@Override
	public List<Avis> findAvisByFilm(long idFilm) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		
		namedParameters.addValue("idFilm", idFilm);
		
		
		return jdbcTemplate.query(FIND_AVIS_BY_ID_FILM, namedParameters, new AvisRowMapper());
	}
	
	@Override
	public List<Avis> findAvisByMembre(long idMembre) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		
		namedParameters.addValue("id_membre", idMembre);
	
		
		
		return jdbcTemplate.query(FIND_AVIS_BY_ID_MEMBRE, namedParameters, new AvisRowMapper());
	}
	
	@Override
	public Avis findAvisById(long idAvis) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		
		namedParameters.addValue("idAvis", idAvis);
	
		
		
		return jdbcTemplate.queryForObject(FIND_AVIS_BY_ID, namedParameters, new AvisRowMapper());
	}

	
	@Override
	public void updateAvis(Avis avis) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		
		namedParameters.addValue("note", avis.getNote());
		namedParameters.addValue("commentaire", avis.getCommentaire());

		
		jdbcTemplate.update(UPDATE_AVIS, namedParameters);
	}
	
	@Override
	public void deleteAvis(long idAvis) {
		MapSqlParameterSource 	namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("idAvis", idAvis);
		
		// ✅ Le NamedTemplate reçoit bien son objet SqlParameterSource
	    jdbcTemplate.update(DELETE_AVIS, namedParameters);
	}
	
	@Override
	public int countAvis(long idFilm, long idMembre) {
		// 1. Définir la requête SQL "aux oignons"
		 

		// 2. Préparer les paramètres (comme on l'a fait pour FilmDAOImpl !)
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("idFilm", idFilm);
		namedParameters.addValue("idMembre", idMembre);

		// 3. Exécuter la requête
		// queryForObject lève une exception si aucun film n'est trouvé (EmptyResultDataAccessException)
		// Dans ce cas, count(*) renvoie toujours une ligne (même si c'est 0), donc Integer.class fonctionne
		return jdbcTemplate.queryForObject(COUNT_AVIS, namedParameters, Integer.class);
	}
	
	class AvisRowMapper implements RowMapper<Avis> {
	
		@Override
		public Avis mapRow(ResultSet rs, int rowNum) throws SQLException {
		
			Avis a= new Avis();
			
			a.setId(rs.getLong("id"));
			a.setNote(rs.getInt("note"));
			a.setCommentaire(rs.getString("commentaire"));
			
			Membre membre = new Membre();
			membre.setId(rs.getLong("id_membre"));
			a.setMembre(membre);
			
			return a;
		}
	}
}
