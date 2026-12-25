package sk.ukf.pizzeria.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.PasswordChangeDto;
import sk.ukf.pizzeria.dto.ProfileDto;
import sk.ukf.pizzeria.dto.RegistrationDto;
import sk.ukf.pizzeria.entity.Role;
import sk.ukf.pizzeria.entity.User;
import sk.ukf.pizzeria.entity.UserProfile;
import sk.ukf.pizzeria.exception.EmailAlreadyUsedException;
import sk.ukf.pizzeria.exception.InvalidCurrentPasswordException;
import sk.ukf.pizzeria.exception.ResourceNotFoundException;
import sk.ukf.pizzeria.repository.RoleRepository;
import sk.ukf.pizzeria.repository.UserRepository;

import java.util.Locale;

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

	@PreAuthorize("isAuthenticated()")
	@Transactional(readOnly = true)
	public ProfileDto getProfile(Long userId) {
		User user = loadUser(userId);
		ProfileDto dto = new ProfileDto();
		dto.setFirstName(user.getFirstName());
		dto.setLastName(user.getLastName());
		UserProfile profile = user.getProfile();
		if (profile != null) {
			dto.setPhone(profile.getPhone());
			dto.setStreet(profile.getStreet());
			dto.setCity(profile.getCity());
			dto.setPostalCode(profile.getPostalCode());
		}
		return dto;
	}

	@PreAuthorize("isAuthenticated()")
	@Transactional
	public void updateProfile(Long userId, ProfileDto dto, boolean includeAddress) {
		User user = loadUser(userId);
		user.setFirstName(dto.getFirstName().trim());
		user.setLastName(dto.getLastName().trim());

		UserProfile profile = user.getProfile();
		if (profile == null) {
			profile = new UserProfile();
			profile.setUser(user);
			user.setProfile(profile);
		}
		profile.setPhone(dto.getPhone().trim());
		if (includeAddress) {
			profile.setStreet(dto.getStreet().trim());
			profile.setCity(dto.getCity().trim());
			profile.setPostalCode(dto.getPostalCode().trim());
		}
	}

	@PreAuthorize("isAuthenticated()")
	@Transactional
	public void changePassword(Long userId, PasswordChangeDto dto) {
		User user = loadUser(userId);
		if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
			throw new InvalidCurrentPasswordException();
		}
		user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
	}

	private User loadUser(Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Používateľ neexistuje"));
	}

	private String normalizeEmail(String email) {
		return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
	}

}
