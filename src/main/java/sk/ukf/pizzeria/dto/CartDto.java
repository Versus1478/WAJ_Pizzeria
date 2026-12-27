package sk.ukf.pizzeria.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartDto {

	private List<CartItemDto> items = new ArrayList<>();
	private BigDecimal total = BigDecimal.ZERO;
	private boolean hasUnavailable;

	public CartDto() {
	}

	public List<CartItemDto> getItems() {
		return items;
	}

	public void setItems(List<CartItemDto> items) {
		this.items = items;
	}

	public BigDecimal getTotal() {
		return total;
	}

	public void setTotal(BigDecimal total) {
		this.total = total;
	}

	public boolean isHasUnavailable() {
		return hasUnavailable;
	}

	public void setHasUnavailable(boolean hasUnavailable) {
		this.hasUnavailable = hasUnavailable;
	}

}
