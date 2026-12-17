package sk.ukf.pizzeria.dto;

import java.math.BigDecimal;

public class CartItemDto {

	private Long id;
	private String pizzaName;
	private String pizzaSlug;
	private String imageUrl;
	private String sizeLabel;
	private Integer diameterCm;
	private BigDecimal unitPrice;
	private int quantity;
	private BigDecimal lineTotal;
	private boolean available;

	public CartItemDto() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getPizzaName() {
		return pizzaName;
	}

	public void setPizzaName(String pizzaName) {
		this.pizzaName = pizzaName;
	}

	public String getPizzaSlug() {
		return pizzaSlug;
	}

	public void setPizzaSlug(String pizzaSlug) {
		this.pizzaSlug = pizzaSlug;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public String getSizeLabel() {
		return sizeLabel;
	}

	public void setSizeLabel(String sizeLabel) {
		this.sizeLabel = sizeLabel;
	}

	public Integer getDiameterCm() {
		return diameterCm;
	}

	public void setDiameterCm(Integer diameterCm) {
		this.diameterCm = diameterCm;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getLineTotal() {
		return lineTotal;
	}

	public void setLineTotal(BigDecimal lineTotal) {
		this.lineTotal = lineTotal;
	}

	public boolean isAvailable() {
		return available;
	}

	public void setAvailable(boolean available) {
		this.available = available;
	}

}
