package sk.ukf.pizzeria.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PizzaSizeFormDto {

	@NotNull(message = "Zadajte priemer.")
	@Min(value = 15, message = "Priemer musí byť aspoň 15 cm.")
	@Max(value = 60, message = "Priemer môže byť najviac 60 cm.")
	private Integer diameterCm;

	@NotNull(message = "Zadajte cenu.")
	@DecimalMin(value = "0.01", message = "Cena musí byť vyššia ako 0.")
	@DecimalMax(value = "999.99", message = "Cena môže byť najviac 999,99 €.")
	@Digits(integer = 3, fraction = 2, message = "Cena môže mať najviac dve desatinné miesta.")
	private BigDecimal price;

	public PizzaSizeFormDto() {
	}

	public PizzaSizeFormDto(Integer diameterCm, BigDecimal price) {
		this.diameterCm = diameterCm;
		this.price = price;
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
