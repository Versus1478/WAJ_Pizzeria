package sk.ukf.pizzeria.exception;

public class DuplicatePizzaNameException extends RuntimeException {

	public DuplicatePizzaNameException(String name) {
		super("Pizza s týmto názvom už existuje: " + name);
	}

}
