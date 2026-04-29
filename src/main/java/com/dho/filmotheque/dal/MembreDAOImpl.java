package com.dho.filmotheque.dal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.dho.filmotheque.bo.Membre;

@Repository
public class MembreDAOImpl implements MembreDAO {

	// 1. On retire l'ID du INSERT et on harmonise le nom de la colonne password
	private static final String INSERT_MEMBRE = 
	    "INSERT INTO MEMBRE(nom, prenom, email, password) VALUES (:nom, :prenom, :email, :password)";

	// 2. On n'oublie pas de récupérer le mot de passe pour que la sécurité fonctionne !
	private static final String FIND_MEMBRE_BY_ID = "SELECT id, email, nom, prenom, admin, password FROM membre WHERE id = :id";
	private static final String FIND_MEMBRE_BY_EMAIL ="SELECT id, email, nom, prenom, admin, password FROM membre WHERE email = :email";
	private static final String FIND_ALL_MEMBRE = "SELECT id, nom, prenom, email, admin FROM membre";
	private static final String UPDATE_MEMBRE = "UPDATE MEMBRE SET nom = :nom, prenom = :prenom where id= :id";
	private static final String UPDATE_MEMBRE_EMAIL = "UPDATE MEMBRE SET email = :email where id= :id";
	private static final String UPDATE_MEMBRE_PASSWORD = "UPDATE MEMBRE SET password = :password where id= :id";
	private static final String DELETE_MEMBRE = "DELETE FROM MEMBRE where id= :id";
	@Autowired
	private NamedParameterJdbcTemplate jdbcTemplate;
	
	@Override
	public void create(Membre membre) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();

		// Correction : Vérification du BO 'Film' pour utiliser synopsis et les getters de Lombok pour idRealisateur/idGenre
		namedParameters.addValue("nom", membre.getNom());
		namedParameters.addValue("prenom", membre.getPrenom());
		namedParameters.addValue("email", membre.getEmail());
		namedParameters.addValue("password", membre.getPassword());
		
		
		jdbcTemplate.update(INSERT_MEMBRE, namedParameters);

	}
	
	@Override
	public Membre read(String email) {
	    MapSqlParameterSource namedParameters = new MapSqlParameterSource();
	    namedParameters.addValue("email", email);
	    
	    // On utilise query (qui renvoie une liste) au lieu de queryForObject
	    return jdbcTemplate.query(FIND_MEMBRE_BY_EMAIL, namedParameters, new MembreRowMapper())
	            .stream()
	            .findFirst() // On prend le premier s'il existe
	            .orElse(null); // On renvoie null si la liste est vide (0 résultat)
	}

	@Override
	public Membre read(long id) {
	    MapSqlParameterSource namedParameters = new MapSqlParameterSource();
	    namedParameters.addValue("id", id);
	    
	    // On utilise query (qui renvoie une liste) au lieu de queryForObject
	    return jdbcTemplate.query(FIND_MEMBRE_BY_ID, namedParameters, new MembreRowMapper())
	            .stream()
	            .findFirst() // On prend le premier s'il existe
	            .orElse(null); // On renvoie null si la liste est vide (0 résultat)
	}
	
	@Override
	public List<Membre> findall(){
		return jdbcTemplate.query(FIND_ALL_MEMBRE, new MembreRowMapperLight());
	}
	
	@Override
	public void update(long id, String nom, String prenom) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
	    namedParameters.addValue("id", id);
	    namedParameters.addValue("nom", nom);
	    namedParameters.addValue("prenom",prenom);
	
	    jdbcTemplate.update(UPDATE_MEMBRE, namedParameters);
	}
	
	@Override
	public void updateEmail(long id, String email) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
	    namedParameters.addValue("id", id);
	    namedParameters.addValue("email", email);
	    	
	    jdbcTemplate.update(UPDATE_MEMBRE_EMAIL, namedParameters);
	}
	
	@Override
	public void updatePassword(long id, String password) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
	    namedParameters.addValue("id", id);
	    namedParameters.addValue("password", password);
	
	    jdbcTemplate.update(UPDATE_MEMBRE_PASSWORD, namedParameters);
	}

	@Override
	public void delete(long id) {
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
	    namedParameters.addValue("id", id);

	    jdbcTemplate.update(DELETE_MEMBRE, namedParameters);
	}



	
	class MembreRowMapper implements RowMapper<Membre> {
		
		@Override
		public Membre mapRow(ResultSet rs, int rowNum) throws SQLException {
		    Membre m = new Membre();
		    m.setId(rs.getLong("id"));
		    m.setEmail(rs.getString("email"));
		    m.setNom(rs.getString("nom"));
		    m.setPrenom(rs.getString("prenom"));
		    m.setAdmin(rs.getBoolean("admin"));
		    // CRUCIAL :
		    m.setPassword(rs.getString("password")); 
		    return m;
		}
	}
	
	class MembreRowMapperLight implements RowMapper<Membre> {
		
		@Override
		public Membre mapRow(ResultSet rs, int rowNum) throws SQLException {
		    Membre m = new Membre();
		    m.setId(rs.getLong("id"));
		    m.setEmail(rs.getString("email"));
		    m.setNom(rs.getString("nom"));
		    m.setPrenom(rs.getString("prenom"));
		    m.setAdmin(rs.getBoolean("admin"));
		    // CRUCIAL :
		    return m;
		}
	}

}
