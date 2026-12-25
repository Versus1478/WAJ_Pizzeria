package sk.ukf.pizzeria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistrationDto {

	@NotBlank(message = "Zadajte meno.")
	@Size(max = 128, message = "Meno môže mať najviac 128 znakov.")
	@Pattern(regexp = "^\\s*$|^\\s*\\p{L}+([ '-]\\p{L}+)*\\s*$", message = "Meno môže obsahovať iba písmená, medzeru, pomlčku a apostrof.")
	private String firstName;

	@NotBlank(message = "Zadajte priezvisko.")
	@Size(max = 128, message = "Priezvisko môže mať najviac 128 znakov.")
	@Pattern(regexp = "^\\s*$|^\\s*\\p{L}+([ '-]\\p{L}+)*\\s*$", message = "Priezvisko môže obsahovať iba písmená, medzeru, pomlčku a apostrof.")
	private String lastName;

	@NotBlank(message = "Zadajte e-mail.")
	@Email(regexp = "^\\s*$|^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", message = "Zadajte e-mail v správnom tvare.")
	@Size(max = 255, message = "E-mail môže mať najviac 255 znakov.")
	private String email;

	@NotBlank(message = "Zadajte heslo.")
	@Size(max = 72, message = "Heslo musí mať 8 až 72 znakov.")
	@Pattern(regexp = "^\\s*$|^.{8,}$", message = "Heslo musí mať 8 až 72 znakov.")
	@Pattern(regexp = "^\\s*$|^(?=.*[A-Za-z])(?=.*\\d).*$", message = "Heslo musí obsahovať aspoň jedno písmeno a jedno číslo.")
	@Pattern(regexp = "^\\p{ASCII}*$", message = "Heslo zadajte bez diakritiky.")
	private String password;

	@NotBlank(message = "Zopakujte heslo.")
	private String passwordConfirm;

	@NotBlank(message = "Zadajte telefónne číslo.")
	@Pattern(regexp = "^\\s*$|^\\+?(\\d ?){9,15}$", message = "Zadajte telefónne číslo v tvare +421 900 000 000.")
	private String phone;

	@NotBlank(message = "Zadajte ulicu a číslo domu.")
	@Size(max = 255, message = "Ulica môže mať najviac 255 znakov.")
	private String street;

	@NotBlank(message = "Zadajte mesto.")
	@Size(max = 128, message = "Mesto môže mať najviac 128 znakov.")
	private String city;

	@NotBlank(message = "Zadajte PSČ.")
	@Pattern(regexp = "^\\s*$|^\\d{3} ?\\d{2}$", message = "PSČ zadajte v tvare 949 01.")
	private String postalCode;

	public RegistrationDto() {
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

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPasswordConfirm() {
		return passwordConfirm;
	}

	public void setPasswordConfirm(String passwordConfirm) {
		this.passwordConfirm = passwordConfirm;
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
