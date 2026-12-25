package sk.ukf.pizzeria.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PizzaSummaryDto {

	private String name;
	private String slug;
	private String description;
	private String imageUrl;
	private BigDecimal minPrice;
	private List<TagDto> tags = new ArrayList<>();
	private List<PizzaSizeDto> sizes = new ArrayList<>();

	public PizzaSummaryDto() {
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

	public BigDecimal getMinPrice() {
		return minPrice;
	}

	public void setMinPrice(BigDecimal minPrice) {
		this.minPrice = minPrice;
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
