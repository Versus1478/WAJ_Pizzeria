package sk.ukf.pizzeria.exception;

public class OrderException extends RuntimeException {

	private final String field;

	public OrderException(String message) {
		this(null, message);
	}

	public OrderException(String field, String message) {
		super(message);
		this.field = field;
	}

	public String getField() {
		return field;
	}

}
