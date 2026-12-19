package sk.ukf.pizzeria.dto;

import java.math.BigDecimal;

public class OrderItemDto {

	private String pizzaName;
	private String sizeLabel;
	private String sizeCode;
	private String imageUrl;
	private Integer diameterCm;
	private BigDecimal unitPrice;
	private int quantity;
	private BigDecimal lineTotal;

	public OrderItemDto() {
	}

	public String getPizzaName() {
		return pizzaName;
	}

	public void setPizzaName(String pizzaName) {
		this.pizzaName = pizzaName;
	}

	public String getSizeLabel() {
		return sizeLabel;
	}

	public void setSizeLabel(String sizeLabel) {
		this.sizeLabel = sizeLabel;
	}

	public String getSizeCode() {
		return sizeCode;
	}

	public void setSizeCode(String sizeCode) {
		this.sizeCode = sizeCode;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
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

}
