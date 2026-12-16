package sk.ukf.pizzeria.dto;

import java.math.BigDecimal;

public class PizzaAdminDto {

	private Long id;
	private String name;
	private String slug;
	private boolean active;
	private BigDecimal minPrice;
	private BigDecimal maxPrice;
	private int ingredientCount;

	public PizzaAdminDto() {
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

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public BigDecimal getMinPrice() {
		return minPrice;
	}

	public void setMinPrice(BigDecimal minPrice) {
		this.minPrice = minPrice;
	}

	public BigDecimal getMaxPrice() {
		return maxPrice;
	}

	public void setMaxPrice(BigDecimal maxPrice) {
		this.maxPrice = maxPrice;
	}

	public int getIngredientCount() {
		return ingredientCount;
	}

	public void setIngredientCount(int ingredientCount) {
		this.ingredientCount = ingredientCount;
	}

}
