package com.dho.filmotheque.controller.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import com.dho.filmotheque.bll.MembreService;
import com.dho.filmotheque.bo.Membre;


@Component
public class StringToMembreConverter implements Converter<String, Membre> {
	// Injection des services
	private MembreService service;

	public StringToMembreConverter(MembreService service) {
		this.service = service;
	}

	@Override
	public Membre convert(String id) {
		Long theId = Long.parseLong(id);
		return service.consulterMembreId(theId);
	}
}