package com.dho.filmotheque.dal;

import java.util.List;

import com.dho.filmotheque.bo.Participant;
import com.dho.filmotheque.exceptions.BusinessException;

public interface ParticipantDAO {

	Participant readParticipant(long id);
	
	Participant readParticipantNomPrenom(String nom, String prenom);
	
	List<Participant> findAllParticipants();
	
	List<Participant> findActeurs(long id);
	
	void createActeur(long idParticipant, long id_film) throws BusinessException;
	
	void createParticipant(Participant participant) throws BusinessException;
	
	void updateParticipant(Participant participant) throws BusinessException;
	
	void deleteActeursByFilm(long idFilm) throws BusinessException;
	
	void deleteParticipant(long idParticipant) throws BusinessException;
	
	
}
