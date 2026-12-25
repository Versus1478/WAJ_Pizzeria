package sk.ukf.pizzeria.dto;

public class TagAdminDto {

	private Long id;
	private String name;
	private String slug;
	private long pizzaCount;
	private String usageLabel;

	public TagAdminDto() {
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
