package com.dho.filmotheque.bll;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dho.filmotheque.exceptions.BusinessCode;
import com.dho.filmotheque.exceptions.BusinessException;
import com.dho.filmotheque.bo.Membre;
import com.dho.filmotheque.dal.MembreDAO;

@Service
public class MembreServiceImpl implements MembreService {

    private final MembreDAO membreDAO;
    private final PasswordEncoder passwordEncoder;

    // Injection par constructeur (recommandé pour l'efficacité et les tests)
    public MembreServiceImpl(MembreDAO membreDAO, PasswordEncoder passwordEncoder) {
        this.membreDAO = membreDAO;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional // Garantit l'intégrité de l'opération en base
    public void creerMembre(Membre membre) throws BusinessException {
        BusinessException be = new BusinessException();
        boolean isValid = true;

        // On accumule les validations (&= ne court-circuite pas, donc on voit tout)
        isValid &= validerMembre(membre, be);
        if (membre != null) {
            isValid &= validerMembreNom(membre.getNom(), be);
            isValid &= validerMembrePrenom(membre.getPrenom(), be);
            isValid &= validerMembreEmail(membre.getEmail(), be);
            isValid &= validerMembreUnique(membre.getEmail(), be);
            isValid &= validerMembrePassword(membre.getPassword(), be);
        }

        if (isValid) {
            // Hachage sécurisé avant l'envoi au DAO
            String mdpHache = passwordEncoder.encode(membre.getPassword());
            membre.setPassword(mdpHache);
            membreDAO.create(membre);
        } else {
            throw be;
        }
    }


    // --- Méthodes de lecture ---

    @Override
    public Membre consulterMembreId(long id) {
        return membreDAO.read(id);
    }

    public Membre consulterMembreEmail(String email) {
        return membreDAO.read(email);
    }
    
	@Override
	public List<Membre> consulterMembres() {
		// TODO Auto-generated method stub
		return membreDAO.findall();
	}
    

    @Override
    @Transactional
    public void majMembre(long id, String nom, String prenom) throws BusinessException {
        BusinessException be = new BusinessException();
        // Pour la mise à jour, on valide les champs essentiels
        boolean isValid = true;
        if (isValid) {
            isValid &= validerMembreNom(nom, be);
            isValid &= validerMembrePrenom(prenom, be);
            // Note: l'email ne change généralement pas ou nécessite une logique d'unicité différente
            membreDAO.update(id, nom, prenom); // À adapter selon ta méthode update du DAO
        } else {
            throw be;
        }
    }
    
    @Override
    @Transactional
    public void majMembreEmail(long id, String email) throws BusinessException {
    	
        BusinessException be = new BusinessException();
        // Pour la mise à jour, on valide les champs essentiels
        boolean isValid = true;
        if (isValid) {
            isValid &= validerMembreEmail(email, be);
            // Note: l'email ne change généralement pas ou nécessite une logique d'unicité différente
            membreDAO.updateEmail(id, email); // À adapter selon ta méthode update du DAO
        } else {
            throw be;
        }
        
            membreDAO.updateEmail(id, email);
        
    }
    
    @Override
    @Transactional
    public void majMembrePassword(long id, String password) throws BusinessException {
    	
        BusinessException be = new BusinessException();
        // Pour la mise à jour, on valide les champs essentiels
        boolean isValid = true;
            isValid &= validerMembrePassword(password, be);
        if (isValid) {
            // Hachage sécurisé avant l'envoi au DAO
            String mdpHache = passwordEncoder.encode(password);
            membreDAO.updatePassword(id, mdpHache);
        } else {
            throw be;
        }
    }
    
    
    @Override
    @Transactional
    public void supprimerMembre(long id) throws BusinessException {
   
            membreDAO.delete(id);
    }

    // --- Logique de Validation (Les Gardiens) ---

    private boolean validerMembre(Membre membre, BusinessException be) {
        if (membre == null) {
            be.add(BusinessCode.VALIDATION_MEMBRE_NULL);
            return false;
        }
        return true;
    }

    private boolean validerMembreNom(String nom, BusinessException be) {
        if (nom == null || nom.trim().length() < 2) {
            be.add(BusinessCode.VALIDATION_MEMBRE_NOM_INVALIDE);
            return false;
        }
        return true;
    }

    private boolean validerMembrePrenom(String prenom, BusinessException be) {
        if (prenom == null || prenom.trim().length() < 2) {
            be.add(BusinessCode.VALIDATION_MEMBRE_PRENOM_INVALIDE);
            return false;
        }
        return true;
    }

    private boolean validerMembreEmail(String email, BusinessException be) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        if (email == null || !email.matches(emailRegex)) {
            be.add(BusinessCode.VALIDATION_MEMBRE_EMAIL_INVALIDE);
            return false;
        }
        return true;
    }

    private boolean validerMembreUnique(String email, BusinessException be) {
        // On vérifie si un membre avec cet email existe déjà en base
        if (email != null && membreDAO.read(email) != null) {
            be.add(BusinessCode.VALIDATION_MEMBRE_EMAIL_EXISTANT);
            return false;
        }
        return true;
    }

    private boolean validerMembrePassword(String password, BusinessException be) {
        String regEx = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";
        if (password == null || !password.matches(regEx)) {
            be.add(BusinessCode.VALIDATION_MEMBRE_MOT_DE_PASSE_INVALIDE);
            return false;
        }
        return true;
    }



}