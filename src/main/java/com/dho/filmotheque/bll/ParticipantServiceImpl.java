package com.dho.filmotheque.bll;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dho.filmotheque.bo.Participant;
import com.dho.filmotheque.dal.ParticipantDAO;
import com.dho.filmotheque.exceptions.BusinessCode;
import com.dho.filmotheque.exceptions.BusinessException;

@Service
public class ParticipantServiceImpl implements ParticipantService {

	ParticipantDAO participantDAO;
	
	
	public ParticipantServiceImpl(ParticipantDAO participantDAO) {
		super();
		this.participantDAO = participantDAO;
	}

	@Override
	public void creerParticipant(Participant participant) throws BusinessException {
		
		BusinessException be = new BusinessException();
        boolean isValid = true;

        // On accumule les validations (&= ne court-circuite pas, donc on voit tout)
        isValid &= validerParticipant(participant, be);
        if (participant != null) {
            isValid &= validerParticipantNom(participant.getNom(), be);
            isValid &= validerParticipantPrenom(participant.getPrenom(), be);
            isValid &=validerParticipantUnique(participant.getNom(), participant.getPrenom() , be);
        }   
        if (isValid) {
        	participantDAO.createParticipant(participant);
        } else {
            throw be;
        }
	}

	@Override
	public Participant consulterParticipantId(long id) {
		
		return participantDAO.readParticipant(id);
	}

	@Override
	public List<Participant> consulterParticipants() {
		
		return participantDAO.findAllParticipants();
	}

	@Override
	public void majParticipant(Participant participant) throws BusinessException {

		BusinessException be = new BusinessException();
        boolean isValid = true;

        // On accumule les validations (&= ne court-circuite pas, donc on voit tout)
        isValid &= validerParticipant(participant, be);
        if (participant != null) {
            isValid &= validerParticipantNom(participant.getNom(), be);
            isValid &= validerParticipantPrenom(participant.getPrenom(), be);
            isValid &=validerParticipantUnique(participant.getNom(), participant.getPrenom() , be);
        }
        if(isValid) {
        	participantDAO.updateParticipant(participant);
        } else {
            throw be;
        }
	}

	@Override
	public void supprimerParticipant(long id) throws BusinessException {
		
		participantDAO.deleteParticipant(id);

	}
	
    private boolean validerParticipant(Participant participant, BusinessException be) {
        if (participant == null) {
            be.add(BusinessCode.VALIDATION_PARTICIPANT_NULL);
            return false;
        }
        return true;
    }

    private boolean validerParticipantNom(String nom, BusinessException be) {
        if (nom == null || nom.trim().length() < 2) {
            be.add(BusinessCode.VALIDATION_PARTICIPANT_NOM_INVALIDE);
            return false;
        }
        return true;
    }

    private boolean validerParticipantPrenom(String prenom, BusinessException be) {
        if (prenom == null || prenom.trim().length() < 2) {
            be.add(BusinessCode.VALIDATION_PARTICIPANT_PRENOM_INVALIDE);
            return false;
        }
        return true;
    }


    private boolean validerParticipantUnique(String nom, String prenom, BusinessException be) {
        // On vérifie si un membre avec cet email existe déjà en base
        if (nom != null && prenom == null &&  participantDAO.readParticipantNomPrenom(nom, prenom) != null) {
            be.add(BusinessCode.VALIDATION_PARTICIPANT_EXIST);
            return false;
        }
        return true;
    }


}
