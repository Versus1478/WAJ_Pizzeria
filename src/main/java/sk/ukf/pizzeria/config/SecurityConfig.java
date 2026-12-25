package sk.ukf.pizzeria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import sk.ukf.pizzeria.security.LoginSuccessHandler;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, LoginSuccessHandler loginSuccessHandler) throws Exception {
		http
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/", "/ponuka", "/ponuka/**", "/css/**", "/js/**", "/images/**", "/error", "/error/**").permitAll()
						.requestMatchers("/prihlasenie", "/registracia").permitAll()
						.requestMatchers("/kuchar/**").hasRole("COOK")
						.requestMatchers("/kosik", "/kosik/**", "/objednavka", "/objednavky", "/objednavky/**").hasRole("CUSTOMER")
						.requestMatchers("/kurier/**").hasRole("COURIER")
						.anyRequest().authenticated())
				.formLogin(form -> form
						.loginPage("/prihlasenie")
						.loginProcessingUrl("/prihlasenie")
						.usernameParameter("email")
						.passwordParameter("password")
						.successHandler(loginSuccessHandler)
						.failureUrl("/prihlasenie?chyba")
						.permitAll())
				.logout(logout -> logout
						.logoutUrl("/odhlasenie")
						.logoutSuccessUrl("/prihlasenie?odhlaseny")
						.invalidateHttpSession(true)
						.deleteCookies("JSESSIONID")
						.permitAll());
		return http.build();
	}

}
