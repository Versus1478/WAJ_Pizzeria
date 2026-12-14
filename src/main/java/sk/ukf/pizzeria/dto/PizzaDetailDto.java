package sk.ukf.pizzeria.dto;

import java.util.ArrayList;
import java.util.List;

public class PizzaDetailDto {

	private Long id;
	private String name;
	private String slug;
	private String description;
	private String imageUrl;
	private boolean vegetarian;
	private boolean vegan;
	private List<String> ingredients = new ArrayList<>();
	private List<TagDto> tags = new ArrayList<>();
	private List<PizzaSizeDto> sizes = new ArrayList<>();

	public PizzaDetailDto() {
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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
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

	public List<String> getIngredients() {
		return ingredients;
	}

	public void setIngredients(List<String> ingredients) {
		this.ingredients = ingredients;
	}

	public List<TagDto> getTags() {
		return tags;
	}

	public void setTags(List<TagDto> tags) {
		this.tags = tags;
	}

	public List<PizzaSizeDto> getSizes() {
		return sizes;
	}

	public void setSizes(List<PizzaSizeDto> sizes) {
		this.sizes = sizes;
	}

}
