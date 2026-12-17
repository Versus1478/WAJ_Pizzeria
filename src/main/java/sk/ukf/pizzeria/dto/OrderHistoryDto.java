package sk.ukf.pizzeria.dto;

import java.time.LocalDateTime;

public class OrderHistoryDto {

	private String statusLabel;
	private LocalDateTime changedAt;

	public OrderHistoryDto() {
	}

	public String getStatusLabel() {
		return statusLabel;
	}

	public void setStatusLabel(String statusLabel) {
		this.statusLabel = statusLabel;
	}

	public LocalDateTime getChangedAt() {
		return changedAt;
	}

	public void setChangedAt(LocalDateTime changedAt) {
		this.changedAt = changedAt;
	}

}
