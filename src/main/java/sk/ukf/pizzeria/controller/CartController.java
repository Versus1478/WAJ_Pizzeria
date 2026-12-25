package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.dto.AddToCartDto;
import sk.ukf.pizzeria.dto.CartItemDto;
import sk.ukf.pizzeria.dto.QuantityDto;
import sk.ukf.pizzeria.exception.CartException;
import sk.ukf.pizzeria.security.AppUserDetails;
import sk.ukf.pizzeria.service.CartService;

@Controller
@RequestMapping("/kosik")
public class CartController {

	private static final String CART_REDIRECT = "redirect:/kosik";

	private final CartService cartService;

	public CartController(CartService cartService) {
		this.cartService = cartService;
	}

	@GetMapping
	public String cart(@AuthenticationPrincipal AppUserDetails user, Model model) {
		model.addAttribute("cart", cartService.getCart(user.getId()));
		return "cart/cart";
	}

	@PostMapping("/pridat")
	public String add(@AuthenticationPrincipal AppUserDetails user,
					  @Valid @ModelAttribute("form") AddToCartDto form,
					  BindingResult bindingResult,
					  RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			redirectAttributes.addFlashAttribute("flashError", firstError(bindingResult));
			return CART_REDIRECT;
		}
		try {
			CartItemDto item = cartService.addItem(user.getId(), form.getPizzaSizeId(), form.getQuantity());
			redirectAttributes.addFlashAttribute("addedItem", item);
			return "redirect:/ponuka/" + item.getPizzaSlug();
		} catch (CartException e) {
			redirectAttributes.addFlashAttribute("flashError", e.getMessage());
		}
		return CART_REDIRECT;
	}

	@PostMapping("/polozky/{itemId}/mnozstvo")
	public String changeQuantity(@AuthenticationPrincipal AppUserDetails user,
								 @PathVariable("itemId") Long itemId,
								 @Valid @ModelAttribute("form") QuantityDto form,
								 BindingResult bindingResult,
								 RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			redirectAttributes.addFlashAttribute("flashError", firstError(bindingResult));
			return CART_REDIRECT;
		}
		try {
			cartService.updateQuantity(user.getId(), itemId, form.getQuantity());
		} catch (CartException e) {
			redirectAttributes.addFlashAttribute("flashError", e.getMessage());
		}
		return CART_REDIRECT;
	}

	@PostMapping("/polozky/{itemId}/odstranit")
	public String remove(@AuthenticationPrincipal AppUserDetails user,
						 @PathVariable("itemId") Long itemId,
						 RedirectAttributes redirectAttributes) {
		redirectAttributes.addFlashAttribute("removedItem", cartService.removeItem(user.getId(), itemId));
		return CART_REDIRECT;
	}

	private String firstError(BindingResult bindingResult) {
		return bindingResult.getFieldErrors().stream()
				.map(e -> e.getCode() != null && e.getCode().startsWith("typeMismatch")
						? "Zadajte platné číslo."
						: e.getDefaultMessage())
				.findFirst()
				.orElse("Neplatné údaje.");
	}

}
