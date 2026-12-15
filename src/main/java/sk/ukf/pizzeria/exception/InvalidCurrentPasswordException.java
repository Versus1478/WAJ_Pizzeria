package sk.ukf.pizzeria.exception;

public class InvalidCurrentPasswordException extends RuntimeException {

	public InvalidCurrentPasswordException() {
		super("Aktuálne heslo nie je správne");
	}

}
