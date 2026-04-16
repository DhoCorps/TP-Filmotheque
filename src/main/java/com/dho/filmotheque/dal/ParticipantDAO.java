package com.dho.filmotheque.dal;

import java.util.List;

import com.dho.filmotheque.bo.Participant;

public interface ParticipantDAO {

	Participant read(long id);
	
	List<Participant> findAll();
	
	List<Participant> findActeurs(long id);
	
	void createActeur(long idParticipant, long id_film);
	
	void deleteActeursByFilm(long idFilm);
	
}
