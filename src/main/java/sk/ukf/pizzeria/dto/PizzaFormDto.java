package sk.ukf.pizzeria.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PizzaFormDto {

	@NotBlank(message = "Zadajte názov pizze.")
	@Size(max = 128, message = "Názov môže mať najviac 128 znakov.")
	private String name;

	@NotBlank(message = "Zadajte popis pizze.")
	@Size(max = 2000, message = "Popis môže mať najviac 2000 znakov.")
	private String description;

	@Size(max = 512, message = "Adresa obrázka môže mať najviac 512 znakov.")
	@Pattern(regexp = "^$|^(?!.*\\.\\.)(https?://|/images/)\\S+$",
			message = "Zadajte adresu začínajúcu na http://, https:// alebo /images/.")
	private String imageUrl;

	@Valid
	private List<PizzaSizeFormDto> sizes = new ArrayList<>();

	@NotEmpty(message = "Vyberte aspoň jednu ingredienciu.")
	private Set<Long> ingredientIds = new HashSet<>();

	private Set<Long> tagIds = new HashSet<>();

	public PizzaFormDto() {
		sizes.add(new PizzaSizeFormDto(25, null));
		sizes.add(new PizzaSizeFormDto(32, null));
		sizes.add(new PizzaSizeFormDto(40, null));
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public List<PizzaSizeFormDto> getSizes() {
		return sizes;
	}

	public void setSizes(List<PizzaSizeFormDto> sizes) {
		this.sizes = sizes;
	}

	public Set<Long> getIngredientIds() {
		return ingredientIds;
	}

	public void setIngredientIds(Set<Long> ingredientIds) {
		this.ingredientIds = ingredientIds;
	}

	public Set<Long> getTagIds() {
		return tagIds;
	}

	public void setTagIds(Set<Long> tagIds) {
		this.tagIds = tagIds;
	}

}
