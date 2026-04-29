package com.dho.filmotheque.configuration.security;

import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
@EnableWebSecurity
public class TpFilmothequeSecurity {
	
	@Bean
	public PasswordEncoder passwordEncoder() {
	    return new BCryptPasswordEncoder();
	}
	
	@Bean
	UserDetailsManager userDetailsManager(DataSource dataSource) {
		JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(dataSource);
		
		// On s'assure que les colonnes correspondent bien à ta base SQL Server
		jdbcUserDetailsManager.setUsersByUsernameQuery(
		    "SELECT email, password, 1 FROM MEMBRE WHERE email=?");
		
		jdbcUserDetailsManager.setAuthoritiesByUsernameQuery(
		    "SELECT email, role FROM membre m INNER JOIN ROLES r ON r.IS_ADMIN = m.admin WHERE m.email=?");
		
		return jdbcUserDetailsManager;
	}
	
	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.cors(Customizer.withDefaults())
			.authorizeHttpRequests(auth -> {
			    auth
			        // 1. On libère les ressources graphiques
			        .requestMatchers("/css/**", "/images/**", "/js/**").permitAll()
			        
			        // 2. On libère l'accueil et le login
			        .requestMatchers("/", "/login", "/login/error", "/error").permitAll()
			        
			        // 3. LA SOLUTION : On libère tout ce qui commence par /membre/
			        // Le double astérisque ** permet de couvrir /membre/creer, /membre/creer/ etc.
			        .requestMatchers("/membres/detail/**").permitAll()
			        .requestMatchers("/membres/avis/**").permitAll()
			        .requestMatchers(HttpMethod.POST, "/films/modifier/**").hasRole("ADMIN")
			        .requestMatchers(HttpMethod.POST, "/films/supprimer/**").hasRole("ADMIN")
			        
			        // 4. Le reste du mammouth reste sous clé
			        .anyRequest().authenticated();
			});
	    
	    http.formLogin(form -> {
	    	form
	    	    .loginPage("/login")
	    	    .defaultSuccessUrl("/films", true)
	    	    .failureUrl("/login/error")
	    	    .permitAll();
	    });
	    
	    http.logout(logout -> 
	        logout
	            .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
	            .deleteCookies("JSESSIONID")
	            .invalidateHttpSession(true)
	            .clearAuthentication(true)
	            .logoutSuccessUrl("/")
	            .permitAll()
	    );
	    
	    return http.build();
	}
}