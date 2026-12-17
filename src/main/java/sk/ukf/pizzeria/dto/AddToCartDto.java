package sk.ukf.pizzeria.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AddToCartDto {

	@NotNull(message = "Vyberte veľkosť pizze.")
	private Long pizzaSizeId;

	@NotNull(message = "Zadajte množstvo.")
	@Min(value = 1, message = "Množstvo musí byť aspoň 1.")
	@Max(value = 20, message = "Množstvo môže byť najviac 20.")
	private Integer quantity;

	public AddToCartDto() {
	}

	public Long getPizzaSizeId() {
		return pizzaSizeId;
	}

	public void setPizzaSizeId(Long pizzaSizeId) {
		this.pizzaSizeId = pizzaSizeId;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

}
