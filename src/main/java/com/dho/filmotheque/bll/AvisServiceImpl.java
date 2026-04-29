package com.dho.filmotheque.bll;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dho.filmotheque.bo.Avis;
import com.dho.filmotheque.dal.AvisDAO;
import com.dho.filmotheque.exceptions.BusinessException;

@Service
public class AvisServiceImpl implements AvisService {
	
	private AvisDAO avisDAO;	
	
	public AvisServiceImpl(AvisDAO avisDAO) {
		super();
		this.avisDAO = avisDAO;
	}

	@Override
	public List<Avis> consulterAvisParFilm(long idFilm) {
		
		return avisDAO.findAvisByFilm(idFilm);
	}
	

	@Override
	public List<Avis> consulterAvisParMembre(long idMembre) {

		return avisDAO.findAvisByMembre(idMembre);
	}

	@Override
	public Avis consulterAvisParId(long idAvis) {
		
		return avisDAO.findAvisById(idAvis);
	}
	
	@Override
	public void creerAvis(Avis avis, long idFilm) throws BusinessException{
		avisDAO.createAvis(avis, idFilm);

	}

	@Override
	public void modifierAvis(Avis avis) throws BusinessException {
		avisDAO.updateAvis(avis);

	}

	@Override
	public void supprimerAvis(long idAvis) throws BusinessException{
		avisDAO.deleteAvis(idAvis);

	}

}
