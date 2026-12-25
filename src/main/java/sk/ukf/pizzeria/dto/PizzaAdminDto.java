package sk.ukf.pizzeria.dto;

import java.math.BigDecimal;

public class PizzaAdminDto {

	private Long id;
	private String name;
	private String slug;
	private String imageUrl;
	private boolean active;
	private BigDecimal minPrice;
	private BigDecimal maxPrice;
	private String ingredientsLabel;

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

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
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

	public String getIngredientsLabel() {
		return ingredientsLabel;
	}

	public void setIngredientsLabel(String ingredientsLabel) {
		this.ingredientsLabel = ingredientsLabel;
	}

}
