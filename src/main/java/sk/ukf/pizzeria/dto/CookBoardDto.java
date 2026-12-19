package sk.ukf.pizzeria.dto;

import java.util.ArrayList;
import java.util.List;

public class CookBoardDto {

	private List<CookOrderDto> orders = new ArrayList<>();
	private int newCount;
	private int mineCount;
	private int otherCount;

	public CookBoardDto() {
	}

	public List<CookOrderDto> getOrders() {
		return orders;
	}

	public void setOrders(List<CookOrderDto> orders) {
		this.orders = orders;
	}

	public int getNewCount() {
		return newCount;
	}

	public void setNewCount(int newCount) {
		this.newCount = newCount;
	}

	public int getMineCount() {
		return mineCount;
	}

	public void setMineCount(int mineCount) {
		this.mineCount = mineCount;
	}

	public int getOtherCount() {
		return otherCount;
	}

	public void setOtherCount(int otherCount) {
		this.otherCount = otherCount;
	}

}
