package sk.ukf.pizzeria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import sk.ukf.pizzeria.entity.PaymentMethod;

public class CheckoutDto {

	@NotBlank(message = "Zadajte telefónne číslo.")
	@Pattern(regexp = "^\\s*$|^\\+?(\\d ?){9,15}$", message = "Zadajte telefónne číslo v tvare +421 900 000 000.")
	private String phone;

	@NotBlank(message = "Zadajte ulicu a číslo domu.")
	@Size(max = 255, message = "Ulica môže mať najviac 255 znakov.")
	private String street;

	@NotBlank(message = "Zadajte mesto.")
	@Size(max = 128, message = "Mesto môže mať najviac 128 znakov.")
	@Pattern(regexp = "(?i)^\\s*$|^\\s*nitra(\\s*-.*|\\s.*)?$", message = "Rozvážame iba po Nitre.")
	private String city;

	@NotBlank(message = "Zadajte PSČ.")
	@Pattern(regexp = "^\\s*$|^(949|950) ?\\d{2}$", message = "Zadajte PSČ v Nitre, napríklad 949 01.")
	private String postalCode;

	@NotNull(message = "Vyberte spôsob platby.")
	private PaymentMethod paymentMethod = PaymentMethod.CASH;

	@Size(max = 500, message = "Poznámka môže mať najviac 500 znakov.")
	private String note;

	@Size(max = 16, message = "Zľavový kód môže mať najviac 16 znakov.")
	@Pattern(regexp = "^[A-Za-z0-9-]*$", message = "Zľavový kód môže obsahovať iba písmená, číslice a pomlčku.")
	private String discountCode;

	public CheckoutDto() {
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getStreet() {
		return street;
	}

	public void setStreet(String street) {
		this.street = street;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public PaymentMethod getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(PaymentMethod paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getDiscountCode() {
		return discountCode;
	}

	public void setDiscountCode(String discountCode) {
		this.discountCode = discountCode;
	}

}
