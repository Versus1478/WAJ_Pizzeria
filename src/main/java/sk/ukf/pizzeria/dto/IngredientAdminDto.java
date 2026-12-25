package sk.ukf.pizzeria.dto;

public class IngredientAdminDto {

	private Long id;
	private String name;
	private boolean vegetarian;
	private boolean vegan;
	private boolean pizzaBase;
	private long pizzaCount;
	private String usageLabel;

	public IngredientAdminDto() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public boolean isVegetarian() {
		return vegetarian;
	}

	public void setVegetarian(boolean vegetarian) {
		this.vegetarian = vegetarian;
	}

	public boolean isVegan() {
		return vegan;
	}

	public void setVegan(boolean vegan) {
		this.vegan = vegan;
	}

	public boolean isPizzaBase() {
		return pizzaBase;
	}

	public void setPizzaBase(boolean pizzaBase) {
		this.pizzaBase = pizzaBase;
	}

	public long getPizzaCount() {
		return pizzaCount;
	}

	public void setPizzaCount(long pizzaCount) {
		this.pizzaCount = pizzaCount;
	}

	public String getUsageLabel() {
		return usageLabel;
	}

	public void setUsageLabel(String usageLabel) {
		this.usageLabel = usageLabel;
	}

}
