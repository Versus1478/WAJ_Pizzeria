package sk.ukf.pizzeria.exception;

public class EmailAlreadyUsedException extends RuntimeException {

	public EmailAlreadyUsedException(String email) {
		super("E-mail je už použitý: " + email);
	}

}
