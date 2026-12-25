package sk.ukf.pizzeria.entity;

public enum PizzaSizeType {

	SMALL("Malá"),
	MEDIUM("Stredná"),
	LARGE("Veľká");

	private final String label;

	PizzaSizeType(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
