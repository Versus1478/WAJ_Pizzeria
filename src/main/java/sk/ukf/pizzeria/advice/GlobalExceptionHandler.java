package sk.ukf.pizzeria.advice;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import sk.ukf.pizzeria.exception.ResourceNotFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private final CurrentUserAdvice currentUserAdvice;

	public GlobalExceptionHandler(CurrentUserAdvice currentUserAdvice) {
		this.currentUserAdvice = currentUserAdvice;
	}

	@ExceptionHandler(Exception.class)
	public ModelAndView handle(Exception exception, HttpServletRequest request, HttpServletResponse response) {
		if (response.isCommitted()) {
			log.debug("Odpoveď na {} {} už bola odoslaná", request.getMethod(), request.getRequestURI());
			return null;
		}
		HttpStatus status = resolveStatus(exception);
		if (status.is5xxServerError()) {
			log.error("Neočakávaná chyba pri {} {}", request.getMethod(), request.getRequestURI(), exception);
		} else {
			log.debug("Požiadavka {} {} skončila stavom {}", request.getMethod(), request.getRequestURI(), status.value());
		}
		ModelAndView view = new ModelAndView(viewName(status));
		view.setStatus(status);
		view.addObject("currentUser", currentUserAdvice.currentUser());
		view.addObject("currentPath", request.getRequestURI());
		if (!status.is5xxServerError()) {
			view.addObject("cartCount", currentUserAdvice.cartCount());
		}
		return view;
	}

	private HttpStatus resolveStatus(Exception exception) {
		if (exception instanceof ResourceNotFoundException) {
			return HttpStatus.NOT_FOUND;
		}
		if (exception instanceof AccessDeniedException) {
			return HttpStatus.FORBIDDEN;
		}
		if (exception instanceof TypeMismatchException) {
			return HttpStatus.BAD_REQUEST;
		}
		if (exception instanceof ErrorResponse errorResponse) {
			HttpStatus status = HttpStatus.resolve(errorResponse.getStatusCode().value());
			return status != null ? status : HttpStatus.INTERNAL_SERVER_ERROR;
		}
		return HttpStatus.INTERNAL_SERVER_ERROR;
	}

	private String viewName(HttpStatus status) {
		return switch (status) {
			case BAD_REQUEST, FORBIDDEN, NOT_FOUND, INTERNAL_SERVER_ERROR -> "error/" + status.value();
			default -> "error";
		};
	}

}
