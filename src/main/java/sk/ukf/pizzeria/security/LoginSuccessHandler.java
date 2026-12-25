package sk.ukf.pizzeria.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

	@Override
	protected String determineTargetUrl(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		AppUserDetails user = (AppUserDetails) authentication.getPrincipal();
		if (user.hasRole("COOK")) {
			return "/kuchar/objednavky";
		}
		if (user.hasRole("COURIER")) {
			return "/kurier/objednavky";
		}
		return "/";
	}

}
