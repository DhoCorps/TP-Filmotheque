package com.dho.filmotheque.bll.contexte;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.dho.filmotheque.bo.Membre;

@Service
public class ContexteServiceImpl implements ContexteService {

    // L'outil magique de Spring pour dialoguer avec SQL Server
    private final JdbcTemplate jdbcTemplate;

    // Injection par le constructeur
    public ContexteServiceImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Membre charger(String email) {
        // 1. On prépare la requête SQL (le ? évite les failles d'injection SQL)
        // ATTENTION : Adapte les noms des colonnes à ta vraie table MEMBRE !
        String sql = "SELECT id, email, password, admin FROM MEMBRE WHERE email = ?";

        try {
            // 2. On exécute la requête et on transforme le résultat en objet Membre
            return jdbcTemplate.queryForObject(sql, this::mapRowToMembre, email);
            
        } catch (EmptyResultDataAccessException e) {
            // 3. Si l'email n'existe pas en base, Spring lève cette erreur.
            // On l'attrape silencieusement et on renvoie null.
            System.err.println("Le Golem n'a trouvé aucun membre avec l'email : " + email);
            return null;
        }
    }

    // --- LA MÉTHODE DE TRADUCTION (RowMapper) ---
    // Elle explique à Spring comment transformer une ligne SQL en objet Java "Membre"
    private Membre mapRowToMembre(ResultSet rs, int rowNum) throws SQLException {
        Membre membre = new Membre();
        
        // On récupère les valeurs SQL et on "set" l'objet Java
        membre.setId(rs.getLong("id"));
        membre.setEmail(rs.getString("email"));
        
        // Si tu as d'autres attributs dans ton BO Membre, ajoute-les ici :
        // membre.setPseudo(rs.getString("pseudo"));
        // membre.setPassword(rs.getString("password"));
        // membre.setAdmin(rs.getBoolean("admin"));
        
        return membre;
    }
}