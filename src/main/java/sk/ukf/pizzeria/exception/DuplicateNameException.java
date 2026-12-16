package sk.ukf.pizzeria.exception;

public class DuplicateNameException extends RuntimeException {

	public DuplicateNameException(String name) {
		super("Položka s týmto názvom už existuje: " + name);
	}

}
