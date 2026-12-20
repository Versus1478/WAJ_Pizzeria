package sk.ukf.pizzeria.dto;

import java.util.ArrayList;
import java.util.List;

public class CourierBoardDto {

	private List<CourierOrderDto> ready = new ArrayList<>();
	private List<CourierOrderDto> mine = new ArrayList<>();
	private List<CourierOrderDto> others = new ArrayList<>();

	public CourierBoardDto() {
	}

	public List<CourierOrderDto> getReady() {
		return ready;
	}

	public void setReady(List<CourierOrderDto> ready) {
		this.ready = ready;
	}

	public List<CourierOrderDto> getMine() {
		return mine;
	}

	public void setMine(List<CourierOrderDto> mine) {
		this.mine = mine;
	}

	public List<CourierOrderDto> getOthers() {
		return others;
	}

	public void setOthers(List<CourierOrderDto> others) {
		this.others = others;
	}

}
