package sk.ukf.pizzeria.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.RegistrationDto;
import sk.ukf.pizzeria.entity.Role;
import sk.ukf.pizzeria.entity.User;
import sk.ukf.pizzeria.entity.UserProfile;
import sk.ukf.pizzeria.exception.EmailAlreadyUsedException;
import sk.ukf.pizzeria.repository.RoleRepository;
import sk.ukf.pizzeria.repository.UserRepository;

@Service
public class UserService {

	private static final String CUSTOMER_ROLE = "CUSTOMER";

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional(readOnly = true)
	public boolean emailExists(String email) {
		return userRepository.existsByEmail(normalizeEmail(email));
	}

	@Transactional
	public void registerCustomer(RegistrationDto dto) {
		String email = normalizeEmail(dto.getEmail());
		if (userRepository.existsByEmail(email)) {
			throw new EmailAlreadyUsedException(email);
		}

		Role customerRole = roleRepository.findByName(CUSTOMER_ROLE)
				.orElseThrow(() -> new IllegalStateException("Rola " + CUSTOMER_ROLE + " chýba v databáze"));

		User user = new User();
		user.setFirstName(dto.getFirstName().trim());
		user.setLastName(dto.getLastName().trim());
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(dto.getPassword()));
		user.getRoles().add(customerRole);

		UserProfile profile = new UserProfile();
		profile.setPhone(dto.getPhone().trim());
		profile.setStreet(dto.getStreet().trim());
		profile.setCity(dto.getCity().trim());
		profile.setPostalCode(dto.getPostalCode().trim());
		profile.setUser(user);
		user.setProfile(profile);

		try {
			userRepository.saveAndFlush(user);
		} catch (DataIntegrityViolationException e) {
			throw new EmailAlreadyUsedException(email);
		}
	}

	private String normalizeEmail(String email) {
		return email == null ? "" : email.trim().toLowerCase();
	}

}
