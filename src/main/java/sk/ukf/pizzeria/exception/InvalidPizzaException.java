package sk.ukf.pizzeria.exception;

public class InvalidPizzaException extends RuntimeException {

	private final String field;

	public InvalidPizzaException(String field, String message) {
		super(message);
		this.field = field;
	}

	public String getField() {
		return field;
	}

}
