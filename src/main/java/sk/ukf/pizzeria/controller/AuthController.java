package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.dto.RegistrationDto;
import sk.ukf.pizzeria.exception.EmailAlreadyUsedException;
import sk.ukf.pizzeria.service.UserService;

@Controller
public class AuthController {

	private final UserService userService;

	public AuthController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/prihlasenie")
	public String loginForm(Authentication authentication) {
		if (isLoggedIn(authentication)) {
			return "redirect:/";
		}
		return "auth/login";
	}

	@GetMapping("/registracia")
	public String registerForm(Authentication authentication, Model model) {
		if (isLoggedIn(authentication)) {
			return "redirect:/";
		}
		model.addAttribute("registration", new RegistrationDto());
		return "auth/register";
	}

	@PostMapping("/registracia")
	public String register(Authentication authentication,
						   @Valid @ModelAttribute("registration") RegistrationDto registration,
						   BindingResult bindingResult,
						   RedirectAttributes redirectAttributes) {
		if (isLoggedIn(authentication)) {
			return "redirect:/";
		}

		if (registration.getPassword() != null && registration.getPasswordConfirm() != null
				&& !registration.getPassword().equals(registration.getPasswordConfirm())) {
			bindingResult.rejectValue("passwordConfirm", "mismatch", "Heslá sa nezhodujú.");
		}

		if (!bindingResult.hasFieldErrors("email") && userService.emailExists(registration.getEmail())) {
			bindingResult.rejectValue("email", "duplicate", "Účet s týmto e-mailom už existuje.");
		}

		if (!bindingResult.hasErrors()) {
			try {
				userService.registerCustomer(registration);
				redirectAttributes.addFlashAttribute("flashSuccess", "Registrácia prebehla úspešne. Teraz sa môžete prihlásiť.");
				return "redirect:/prihlasenie";
			} catch (EmailAlreadyUsedException e) {
				bindingResult.rejectValue("email", "duplicate", "Účet s týmto e-mailom už existuje.");
			}
		}

		registration.setPassword(null);
		registration.setPasswordConfirm(null);
		return "auth/register";
	}

	private boolean isLoggedIn(Authentication authentication) {
		return authentication != null
				&& authentication.isAuthenticated()
				&& !(authentication instanceof AnonymousAuthenticationToken);
	}

}
