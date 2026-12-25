package sk.ukf.pizzeria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PasswordChangeDto {

	@NotBlank(message = "Zadajte aktuálne heslo.")
	private String currentPassword;

	@NotBlank(message = "Zadajte nové heslo.")
	@Size(max = 72, message = "Heslo musí mať 8 až 72 znakov.")
	@Pattern(regexp = "^\\s*$|^.{8,}$", message = "Heslo musí mať 8 až 72 znakov.")
	@Pattern(regexp = "^\\s*$|^(?=.*[A-Za-z])(?=.*\\d).*$", message = "Heslo musí obsahovať aspoň jedno písmeno a jedno číslo.")
	@Pattern(regexp = "^\\p{ASCII}*$", message = "Heslo zadajte bez diakritiky.")
	private String newPassword;

	@NotBlank(message = "Zopakujte nové heslo.")
	private String newPasswordConfirm;

	public PasswordChangeDto() {
	}

	public String getCurrentPassword() {
		return currentPassword;
	}

	public void setCurrentPassword(String currentPassword) {
		this.currentPassword = currentPassword;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public String getNewPasswordConfirm() {
		return newPasswordConfirm;
	}

	public void setNewPasswordConfirm(String newPasswordConfirm) {
		this.newPasswordConfirm = newPasswordConfirm;
	}

}
