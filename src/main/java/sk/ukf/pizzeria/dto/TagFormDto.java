package sk.ukf.pizzeria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TagFormDto {

	@NotBlank(message = "Zadajte názov štítka.")
	@Size(max = 64, message = "Názov môže mať najviac 64 znakov.")
	private String name;

	public TagFormDto() {
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
