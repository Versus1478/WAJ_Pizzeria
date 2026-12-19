package sk.ukf.pizzeria.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CookOrderDto {

	private Long id;
	private LocalDateTime createdAt;
	private String note;
	private int itemCount;
	private String itemsLabel;
	private String waitLabel;
	private String urgency;
	private String customerLabel;
	private String group;
	private String statusLabel;
	private String statusClass;
	private List<OrderItemDto> items = new ArrayList<>();
	private String cookLabel;
	private boolean canTake;
	private boolean canFinish;

	public CookOrderDto() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public int getItemCount() {
		return itemCount;
	}

	public void setItemCount(int itemCount) {
		this.itemCount = itemCount;
	}

	public String getItemsLabel() {
		return itemsLabel;
	}

	public void setItemsLabel(String itemsLabel) {
		this.itemsLabel = itemsLabel;
	}

	public String getWaitLabel() {
		return waitLabel;
	}

	public void setWaitLabel(String waitLabel) {
		this.waitLabel = waitLabel;
	}

	public String getUrgency() {
		return urgency;
	}

	public void setUrgency(String urgency) {
		this.urgency = urgency;
	}

	public String getCustomerLabel() {
		return customerLabel;
	}

	public void setCustomerLabel(String customerLabel) {
		this.customerLabel = customerLabel;
	}

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	public String getStatusLabel() {
		return statusLabel;
	}

	public void setStatusLabel(String statusLabel) {
		this.statusLabel = statusLabel;
	}

	public String getStatusClass() {
		return statusClass;
	}

	public void setStatusClass(String statusClass) {
		this.statusClass = statusClass;
	}

	public List<OrderItemDto> getItems() {
		return items;
	}

	public void setItems(List<OrderItemDto> items) {
		this.items = items;
	}

	public String getCookLabel() {
		return cookLabel;
	}

	public void setCookLabel(String cookLabel) {
		this.cookLabel = cookLabel;
	}

	public boolean isCanTake() {
		return canTake;
	}

	public void setCanTake(boolean canTake) {
		this.canTake = canTake;
	}

	public boolean isCanFinish() {
		return canFinish;
	}

	public void setCanFinish(boolean canFinish) {
		this.canFinish = canFinish;
	}

}
