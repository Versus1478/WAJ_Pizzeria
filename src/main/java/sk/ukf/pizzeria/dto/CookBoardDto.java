package sk.ukf.pizzeria.dto;

import java.util.ArrayList;
import java.util.List;

public class CookBoardDto {

	private List<CookOrderDto> newOrders = new ArrayList<>();
	private List<CookOrderDto> mine = new ArrayList<>();
	private List<CookOrderDto> others = new ArrayList<>();

	public CookBoardDto() {
	}

	public List<CookOrderDto> getNewOrders() {
		return newOrders;
	}

	public void setNewOrders(List<CookOrderDto> newOrders) {
		this.newOrders = newOrders;
	}

	public List<CookOrderDto> getMine() {
		return mine;
	}

	public void setMine(List<CookOrderDto> mine) {
		this.mine = mine;
	}

	public List<CookOrderDto> getOthers() {
		return others;
	}

	public void setOthers(List<CookOrderDto> others) {
		this.others = others;
	}

}
