package sk.ukf.pizzeria.dto;

import java.util.ArrayList;
import java.util.List;

public class ReorderResultDto {

	private int addedQuantity;
	private boolean limited;
	private List<String> unavailable = new ArrayList<>();

	public int getAddedQuantity() {
		return addedQuantity;
	}

	public void setAddedQuantity(int addedQuantity) {
		this.addedQuantity = addedQuantity;
	}

	public boolean isLimited() {
		return limited;
	}

	public void setLimited(boolean limited) {
		this.limited = limited;
	}

	public List<String> getUnavailable() {
		return unavailable;
	}

	public void setUnavailable(List<String> unavailable) {
		this.unavailable = unavailable;
	}

}
