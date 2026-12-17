package sk.ukf.pizzeria.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDetailDto {

	private Long id;
	private LocalDateTime createdAt;
	private String statusLabel;
	private String statusClass;
	private boolean canCancel;
	private String customerName;
	private String customerEmail;
	private String customerPhone;
	private String deliveryStreet;
	private String deliveryCity;
	private String deliveryPostalCode;
	private String paymentLabel;
	private String note;
	private List<OrderItemDto> items = new ArrayList<>();
	private BigDecimal subtotal;
	private BigDecimal discountAmount;
	private BigDecimal totalPrice;
	private String usedDiscountCode;
	private String discountCodeToShow;
	private boolean cancelled;
	private List<OrderHistoryDto> history = new ArrayList<>();

	private int progressStep;
	private List<String> stageLabels = new ArrayList<>();

	public OrderDetailDto() {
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

	public boolean isCanCancel() {
		return canCancel;
	}

	public void setCanCancel(boolean canCancel) {
		this.canCancel = canCancel;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getCustomerEmail() {
		return customerEmail;
	}

	public void setCustomerEmail(String customerEmail) {
		this.customerEmail = customerEmail;
	}

	public String getCustomerPhone() {
		return customerPhone;
	}

	public void setCustomerPhone(String customerPhone) {
		this.customerPhone = customerPhone;
	}

	public String getDeliveryStreet() {
		return deliveryStreet;
	}

	public void setDeliveryStreet(String deliveryStreet) {
		this.deliveryStreet = deliveryStreet;
	}

	public String getDeliveryCity() {
		return deliveryCity;
	}

	public void setDeliveryCity(String deliveryCity) {
		this.deliveryCity = deliveryCity;
	}

	public String getDeliveryPostalCode() {
		return deliveryPostalCode;
	}

	public void setDeliveryPostalCode(String deliveryPostalCode) {
		this.deliveryPostalCode = deliveryPostalCode;
	}

	public String getPaymentLabel() {
		return paymentLabel;
	}

	public void setPaymentLabel(String paymentLabel) {
		this.paymentLabel = paymentLabel;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public List<OrderItemDto> getItems() {
		return items;
	}

	public void setItems(List<OrderItemDto> items) {
		this.items = items;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(BigDecimal subtotal) {
		this.subtotal = subtotal;
	}

	public BigDecimal getDiscountAmount() {
		return discountAmount;
	}

	public void setDiscountAmount(BigDecimal discountAmount) {
		this.discountAmount = discountAmount;
	}

	public BigDecimal getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(BigDecimal totalPrice) {
		this.totalPrice = totalPrice;
	}

	public String getUsedDiscountCode() {
		return usedDiscountCode;
	}

	public void setUsedDiscountCode(String usedDiscountCode) {
		this.usedDiscountCode = usedDiscountCode;
	}

	public String getDiscountCodeToShow() {
		return discountCodeToShow;
	}

	public void setDiscountCodeToShow(String discountCodeToShow) {
		this.discountCodeToShow = discountCodeToShow;
	}

	public boolean isCancelled() {
		return cancelled;
	}

	public void setCancelled(boolean cancelled) {
		this.cancelled = cancelled;
	}

	public List<OrderHistoryDto> getHistory() {
		return history;
	}

	public void setHistory(List<OrderHistoryDto> history) {
		this.history = history;
	}

	public int getProgressStep() {
		return progressStep;
	}

	public void setProgressStep(int progressStep) {
		this.progressStep = progressStep;
	}

	public List<String> getStageLabels() {
		return stageLabels;
	}

	public void setStageLabels(List<String> stageLabels) {
		this.stageLabels = stageLabels;
	}

}
