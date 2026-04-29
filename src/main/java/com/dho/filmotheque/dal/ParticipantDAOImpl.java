package com.dho.filmotheque.dal;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import com.dho.filmotheque.bo.Participant;

@Repository
public class ParticipantDAOImpl implements ParticipantDAO {

	private static final String FIND_PARTICIPANT_BY_ID = "SELECT id, nom, prenom, biographie FROM participant WHERE id = :id";
	private static final String FIND_ALL_PARTICIPANT = "SELECT id, nom, prenom FROM participant";
	private static final String FIND_PARTICIPANT_BY_NOM_PRENOM="SELECT id, nom, prenom FROM participant WHERE nom= :nom AND prenom = :prenom";

	private static final String INSERT_PARTICIPANT_ACTEUR = "INSERT INTO acteurs (id_film, id_participant) "
			+ " VALUES (:idFilm, :idParticipant)";

	private static final String INSERT_PARTICIPANT = "INSERT INTO participant (nom, prenom, biographie) VALUES (:nom, :prenom, :biographie)";
	
	private static final String UPDATE_PARTICIPANT = "UPDATE participant SET nom = :nom, prenom = :prenom, biographie = :biographie WHERE id = :idParticipant";
	
	private static final String DELETE_ACTEURS_BY_FILM = "DELETE FROM acteurs WHERE id_film = :idFilm";
	private static final String DELETE_PARTICIPANT = "DELETE FROM participant WHERE id = :idParticipant";

	

	
	@Autowired
	private NamedParameterJdbcTemplate jdbcTemplate;
	
	@Override
	public Participant readParticipant(long id) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("id", id);
		
		return jdbcTemplate.queryForObject(FIND_PARTICIPANT_BY_ID, namedParameters, new BeanPropertyRowMapper<>(Participant.class));
	}
	
	@Override
	public Participant readParticipantNomPrenom(String nom, String prenom) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("nom", nom);
		namedParameters.addValue("prenom", prenom);
		return jdbcTemplate.queryForObject(FIND_PARTICIPANT_BY_NOM_PRENOM, namedParameters, new BeanPropertyRowMapper<>(Participant.class));
	}

	@Override
	public List<Participant> findAllParticipants() {
		
		return jdbcTemplate.query(FIND_ALL_PARTICIPANT, new BeanPropertyRowMapper<>(Participant.class));
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Participant> findActeurs(long id) {
	
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(jdbcTemplate.getJdbcTemplate())
				.withProcedureName("FindActeurs")
				.returningResultSet("acteurs", new BeanPropertyRowMapper<>(Participant.class));
		
		MapSqlParameterSource in = new MapSqlParameterSource();
		in.addValue("idFilm", id);
		Map<String, Object> out = jdbcCall.execute(in);
		if (out.get("acteurs") != null) {
			List<Participant> acteurs = (List<Participant>) out.get("acteurs");
			return acteurs;
		}
		return null;
	}
	
	
	
	@Override
	public void createActeur(long idParticipant, long idFilm) {

		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("idParticipant", idParticipant);
		namedParameters.addValue("idFilm", idFilm);
		
		jdbcTemplate.update(INSERT_PARTICIPANT_ACTEUR, namedParameters);
	}
	
	@Override
	public void createParticipant(Participant participant) {

		MapSqlParameterSource namedParameters = new MapSqlParameterSource();

		// Correction : Vérification du BO 'Film' pour utiliser synopsis et les getters de Lombok pour idRealisateur/idGenre
		namedParameters.addValue("nom", participant.getNom());
		namedParameters.addValue("prenom", participant.getPrenom());
		namedParameters.addValue("biographie", participant.getBiographie());
		
		jdbcTemplate.update(INSERT_PARTICIPANT, namedParameters);
	 }
	
	@Override
	public void updateParticipant(Participant participant) {

		MapSqlParameterSource namedParameters = new MapSqlParameterSource();

		// Correction : Vérification du BO 'Film' pour utiliser synopsis et les getters de Lombok pour idRealisateur/idGenre
		namedParameters.addValue("idParticipant", participant.getId());
		namedParameters.addValue("nom", participant.getNom());
		namedParameters.addValue("prenom", participant.getPrenom());
		namedParameters.addValue("biographie", participant.getBiographie());
		
		jdbcTemplate.update(UPDATE_PARTICIPANT, namedParameters);
	 }
	

	@Override
	public void deleteActeursByFilm(long idFilm) {
	    MapSqlParameterSource params = new MapSqlParameterSource("idFilm", idFilm);
	    jdbcTemplate.update(DELETE_ACTEURS_BY_FILM, params);
	}


	@Override
	public void deleteParticipant(long idParticipant) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("idParticipant", idParticipant);
		jdbcTemplate.update(DELETE_PARTICIPANT, namedParameters);
	
	}
	
	
}
