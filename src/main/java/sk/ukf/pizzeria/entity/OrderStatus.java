package sk.ukf.pizzeria.entity;

public enum OrderStatus {

	NEW("Nová"),
	IN_PREPARATION("V príprave"),
	READY("Pripravená"),
	DELIVERING("Na rozvoze"),
	DELIVERED("Doručená"),
	CANCELLED("Zrušená");

	private final String label;

	OrderStatus(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

	public boolean isFinished() {
		return this == DELIVERED || this == CANCELLED;
	}

}
