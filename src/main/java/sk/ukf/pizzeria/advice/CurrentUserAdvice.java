package sk.ukf.pizzeria.advice;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import sk.ukf.pizzeria.security.AppUserDetails;
import sk.ukf.pizzeria.service.CartService;

@ControllerAdvice
public class CurrentUserAdvice {

	private final CartService cartService;

	public CurrentUserAdvice(CartService cartService) {
		this.cartService = cartService;
	}

	@ModelAttribute("currentUser")
	public AppUserDetails currentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.getPrincipal() instanceof AppUserDetails user) {
			return user;
		}
		return null;
	}

	@ModelAttribute("currentPath")
	public String currentPath(HttpServletRequest request) {
		return request.getRequestURI();
	}

	@ModelAttribute("cartCount")
	public Long cartCount() {
		AppUserDetails user = currentUser();
		if (user != null && user.hasRole("CUSTOMER")) {
			return cartService.countItems(user.getId());
		}
		return null;
	}

}
