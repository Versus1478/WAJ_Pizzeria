package sk.ukf.pizzeria.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CourierOrderDto {

	private Long id;
	private String customerName;
	private String phone;
	private String phoneHref;
	private String street;
	private String cityLine;
	private String mapUrl;
	private boolean cash;
	private BigDecimal totalPrice;
	private String note;
	private String itemsLabel;
	private List<OrderItemDto> items = new ArrayList<>();
	private String waitLabel;
	private String urgency;
	private String statusLabel;
	private String group;
	private String courierLabel;
	private boolean canTake;
	private boolean canDeliver;

	public CourierOrderDto() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getPhoneHref() {
		return phoneHref;
	}

	public void setPhoneHref(String phoneHref) {
		this.phoneHref = phoneHref;
	}

	public String getStreet() {
		return street;
	}

	public void setStreet(String street) {
		this.street = street;
	}

	public String getCityLine() {
		return cityLine;
	}

	public void setCityLine(String cityLine) {
		this.cityLine = cityLine;
	}

	public String getMapUrl() {
		return mapUrl;
	}

	public void setMapUrl(String mapUrl) {
		this.mapUrl = mapUrl;
	}

	public boolean isCash() {
		return cash;
	}

	public void setCash(boolean cash) {
		this.cash = cash;
	}

	public BigDecimal getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(BigDecimal totalPrice) {
		this.totalPrice = totalPrice;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getItemsLabel() {
		return itemsLabel;
	}

	public void setItemsLabel(String itemsLabel) {
		this.itemsLabel = itemsLabel;
	}

	public List<OrderItemDto> getItems() {
		return items;
	}

	public void setItems(List<OrderItemDto> items) {
		this.items = items;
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

	public String getStatusLabel() {
		return statusLabel;
	}

	public void setStatusLabel(String statusLabel) {
		this.statusLabel = statusLabel;
	}

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	public String getCourierLabel() {
		return courierLabel;
	}

	public void setCourierLabel(String courierLabel) {
		this.courierLabel = courierLabel;
	}

	public boolean isCanTake() {
		return canTake;
	}

	public void setCanTake(boolean canTake) {
		this.canTake = canTake;
	}

	public boolean isCanDeliver() {
		return canDeliver;
	}

	public void setCanDeliver(boolean canDeliver) {
		this.canDeliver = canDeliver;
	}

}
