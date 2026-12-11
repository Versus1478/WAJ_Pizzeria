package sk.ukf.pizzeria.entity;

public enum PaymentMethod {

	CASH("Hotovosť"),
	CARD("Karta pri doručení");

	private final String label;

	PaymentMethod(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
