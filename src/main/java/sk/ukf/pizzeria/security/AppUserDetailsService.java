package sk.ukf.pizzeria.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.entity.User;
import sk.ukf.pizzeria.repository.UserRepository;

import java.util.List;
import java.util.Locale;

@Service
public class AppUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	public AppUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		String normalized = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
		User user = userRepository.findByEmail(normalized)
				.orElseThrow(() -> new UsernameNotFoundException("Používateľ sa nenašiel"));

		List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
				.map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
				.toList();

		return new AppUserDetails(
				user.getId(),
				user.getEmail(),
				user.getPassword(),
				user.getFirstName() + " " + user.getLastName(),
				authorities);
	}

}
