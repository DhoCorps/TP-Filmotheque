package com.dho.filmotheque.bll;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dho.filmotheque.bo.Participant;
import com.dho.filmotheque.exceptions.BusinessException;

@Service
public interface ParticipantService {
	
	void creerParticipant(Participant participant) throws BusinessException;
	
	Participant consulterParticipantId(long id);
    
    List<Participant> consulterParticipants();

	void majParticipant(Participant participant) throws BusinessException;
		
	void supprimerParticipant(long id) throws BusinessException;
}
