package sk.ukf.pizzeria.dto;

import java.math.BigDecimal;

public class PizzaSizeDto {

	private Long id;
	private String label;
	private Integer diameterCm;
	private BigDecimal price;

	public PizzaSizeDto() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public Integer getDiameterCm() {
		return diameterCm;
	}

	public void setDiameterCm(Integer diameterCm) {
		this.diameterCm = diameterCm;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

}
