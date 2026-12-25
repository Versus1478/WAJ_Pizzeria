package sk.ukf.pizzeria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ProfileDto {

	@NotBlank(message = "Zadajte meno.")
	@Size(max = 128, message = "Meno môže mať najviac 128 znakov.")
	@Pattern(regexp = "^\\s*$|^\\s*\\p{L}+([ '-]\\p{L}+)*\\s*$", message = "Meno môže obsahovať iba písmená, medzeru, pomlčku a apostrof.")
	private String firstName;

	@NotBlank(message = "Zadajte priezvisko.")
	@Size(max = 128, message = "Priezvisko môže mať najviac 128 znakov.")
	@Pattern(regexp = "^\\s*$|^\\s*\\p{L}+([ '-]\\p{L}+)*\\s*$", message = "Priezvisko môže obsahovať iba písmená, medzeru, pomlčku a apostrof.")
	private String lastName;

	@NotBlank(message = "Zadajte telefónne číslo.")
	@Pattern(regexp = "^\\s*$|^\\+?(\\d ?){9,15}$", message = "Zadajte telefónne číslo v tvare +421 900 000 000.")
	private String phone;

	@Size(max = 255, message = "Ulica môže mať najviac 255 znakov.")
	private String street;

	@Size(max = 128, message = "Mesto môže mať najviac 128 znakov.")
	private String city;

	@Pattern(regexp = "^\\s*$|^\\d{3} ?\\d{2}$", message = "PSČ zadajte v tvare 949 01.")
	private String postalCode;

	public ProfileDto() {
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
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

}
