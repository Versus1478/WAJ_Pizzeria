package sk.ukf.pizzeria.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderSummaryDto {

	private Long id;
	private LocalDateTime createdAt;
	private String statusLabel;
	private String statusClass;
	private BigDecimal total;
	private int itemCount;

	private int progressStep;
	private boolean finished;
	private List<String> stageLabels = new ArrayList<>();
	private String itemsLabel;
	private String initial;
	private List<String> thumbUrls = new ArrayList<>();

	public OrderSummaryDto() {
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

	public BigDecimal getTotal() {
		return total;
	}

	public void setTotal(BigDecimal total) {
		this.total = total;
	}

	public int getItemCount() {
		return itemCount;
	}

	public void setItemCount(int itemCount) {
		this.itemCount = itemCount;
	}

	public int getProgressStep() {
		return progressStep;
	}

	public void setProgressStep(int progressStep) {
		this.progressStep = progressStep;
	}

	public boolean isFinished() {
		return finished;
	}

	public void setFinished(boolean finished) {
		this.finished = finished;
	}

	public List<String> getStageLabels() {
		return stageLabels;
	}

	public void setStageLabels(List<String> stageLabels) {
		this.stageLabels = stageLabels;
	}

	public String getItemsLabel() {
		return itemsLabel;
	}

	public void setItemsLabel(String itemsLabel) {
		this.itemsLabel = itemsLabel;
	}

	public String getInitial() {
		return initial;
	}

	public void setInitial(String initial) {
		this.initial = initial;
	}

	public List<String> getThumbUrls() {
		return thumbUrls;
	}

	public void setThumbUrls(List<String> thumbUrls) {
		this.thumbUrls = thumbUrls;
	}

}
