package sk.ukf.pizzeria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class IngredientFormDto {

	@NotBlank(message = "Zadajte názov ingrediencie.")
	@Size(max = 100, message = "Názov môže mať najviac 100 znakov.")
	private String name;

	private boolean vegetarian;

	private boolean vegan;

	private boolean pizzaBase;

	public IngredientFormDto() {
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

}
