package com.dho.filmotheque.controller.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import com.dho.filmotheque.bll.FilmService;
import com.dho.filmotheque.bo.Genre;

@Component
public class StringToGenreConverter implements Converter<String, Genre> {
	// Injection des services
	private FilmService service;
	
	public StringToGenreConverter(FilmService service) {
		this.service = service;
	}
	@Override
	public Genre convert(String id) {
		Long theId = Long.parseLong(id);
		return service.consulterGenreParId(theId);
	}
}
