package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.dto.PasswordChangeDto;
import sk.ukf.pizzeria.dto.ProfileDto;
import sk.ukf.pizzeria.exception.InvalidCurrentPasswordException;
import sk.ukf.pizzeria.security.AppUserDetails;
import sk.ukf.pizzeria.service.UserService;

@Controller
@RequestMapping("/profil")
public class ProfileController {

	private static final String VIEW = "profile/profile";
	private static final String PROFILE_REDIRECT = "redirect:/profil";
	private static final String CUSTOMER_ROLE = "CUSTOMER";

	private final UserService userService;

	public ProfileController(UserService userService) {
		this.userService = userService;
	}

	@ModelAttribute("showAddress")
	public boolean showAddress(@AuthenticationPrincipal AppUserDetails user) {
		return user.hasRole(CUSTOMER_ROLE);
	}

	@GetMapping
	public String show(@AuthenticationPrincipal AppUserDetails user, Model model) {
		model.addAttribute("profile", userService.getProfile(user.getId()));
		model.addAttribute("passwordChange", new PasswordChangeDto());
		return VIEW;
	}

	@PostMapping
	public String updateProfile(@AuthenticationPrincipal AppUserDetails user,
								@Valid @ModelAttribute("profile") ProfileDto profile,
								BindingResult bindingResult,
								Model model,
								RedirectAttributes redirectAttributes) {
		boolean customer = user.hasRole(CUSTOMER_ROLE);
		if (customer) {
			requireFilled(bindingResult, profile.getStreet(), "street", "Zadajte ulicu a číslo domu.");
			requireFilled(bindingResult, profile.getCity(), "city", "Zadajte mesto.");
			requireFilled(bindingResult, profile.getPostalCode(), "postalCode", "Zadajte PSČ.");
		}
		if (bindingResult.hasErrors()) {
			model.addAttribute("passwordChange", new PasswordChangeDto());
			return VIEW;
		}

		userService.updateProfile(user.getId(), profile, customer);
		user.setDisplayName(profile.getFirstName().trim() + " " + profile.getLastName().trim());
		redirectAttributes.addFlashAttribute("flashSuccess", "Údaje boli uložené.");
		return PROFILE_REDIRECT;
	}

	@PostMapping("/heslo")
	public String changePassword(@AuthenticationPrincipal AppUserDetails user,
								 @Valid @ModelAttribute("passwordChange") PasswordChangeDto passwordChange,
								 BindingResult bindingResult,
								 Model model,
								 RedirectAttributes redirectAttributes) {
		String current = passwordChange.getCurrentPassword();
		String next = passwordChange.getNewPassword();
		String confirm = passwordChange.getNewPasswordConfirm();

		if (next != null && confirm != null && !next.equals(confirm)) {
			bindingResult.rejectValue("newPasswordConfirm", "mismatch", "Nové heslá sa nezhodujú.");
		}
		if (current != null && next != null && current.equals(next)) {
			bindingResult.rejectValue("newPassword", "same", "Nové heslo musí byť iné ako aktuálne.");
		}

		if (!bindingResult.hasErrors()) {
			try {
				userService.changePassword(user.getId(), passwordChange);
				redirectAttributes.addFlashAttribute("flashSuccess", "Heslo bolo zmenené.");
				return PROFILE_REDIRECT;
			} catch (InvalidCurrentPasswordException e) {
				bindingResult.rejectValue("currentPassword", "wrong", "Aktuálne heslo nie je správne.");
			}
		}

		passwordChange.setCurrentPassword(null);
		passwordChange.setNewPassword(null);
		passwordChange.setNewPasswordConfirm(null);
		model.addAttribute("profile", userService.getProfile(user.getId()));
		return VIEW;
	}

	private void requireFilled(BindingResult bindingResult, String value, String field, String message) {
		if ((value == null || value.isBlank()) && !bindingResult.hasFieldErrors(field)) {
			bindingResult.rejectValue(field, "required", message);
		}
	}

}
