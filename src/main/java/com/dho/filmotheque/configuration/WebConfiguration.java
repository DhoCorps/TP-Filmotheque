package com.dho.filmotheque.configuration;

import java.util.Locale;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

@Configuration
public class WebConfiguration implements WebMvcConfigurer {

    @Bean
    public LocaleResolver localeResolver() {
        System.out.println("Initialisation du LocaleResolver (Français par défaut)");
        SessionLocaleResolver slr = new SessionLocaleResolver();
        
        // Sous Java 21, on utilise de préférence Locale.of() ou Locale.FRENCH
        slr.setDefaultLocale(Locale.of("fr")); 
        
        return slr; // Très important : il faut retourner l'objet !
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor lci = new LocaleChangeInterceptor();
        // C'est le nom du paramètre dans l'URL (ex: index?language=en)
        lci.setParamName("language");
        return lci;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // On enregistre l'intercepteur pour qu'il surveille les changements de langue
        registry.addInterceptor(localeChangeInterceptor());
    }
}