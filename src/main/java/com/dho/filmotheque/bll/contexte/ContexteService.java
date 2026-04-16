package com.dho.filmotheque.bll.contexte;

import com.dho.filmotheque.bo.Membre;

	public interface ContexteService {
		Membre charger(String email);
}
