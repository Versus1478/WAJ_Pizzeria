package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.dto.CartDto;
import sk.ukf.pizzeria.dto.CheckoutDto;
import sk.ukf.pizzeria.dto.OrderSummaryDto;
import sk.ukf.pizzeria.dto.ReorderResultDto;
import sk.ukf.pizzeria.entity.PaymentMethod;
import sk.ukf.pizzeria.exception.OrderException;
import sk.ukf.pizzeria.security.AppUserDetails;
import sk.ukf.pizzeria.service.CartService;
import sk.ukf.pizzeria.service.OrderService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
public class OrderController {

	private static final String CART_REDIRECT = "redirect:/kosik";
	private static final int LAST_STEP = 4;

	private final OrderService orderService;
	private final CartService cartService;

	public OrderController(OrderService orderService, CartService cartService) {
		this.orderService = orderService;
		this.cartService = cartService;
	}

	@GetMapping("/objednavka")
	public String checkoutForm(@AuthenticationPrincipal AppUserDetails user,
							   Model model,
							   RedirectAttributes redirectAttributes) {
		CartDto cart = cartService.getCart(user.getId());
		String problem = cartProblem(cart);
		if (problem != null) {
			redirectAttributes.addFlashAttribute("flashError", problem);
			return CART_REDIRECT;
		}
		model.addAttribute("form", orderService.prepareCheckout(user.getId()));
		prepareCheckout(model, cart);
		return "order/checkout";
	}

	@PostMapping("/objednavka")
	public String placeOrder(@AuthenticationPrincipal AppUserDetails user,
							 @Valid @ModelAttribute("form") CheckoutDto form,
							 BindingResult bindingResult,
							 Model model,
							 RedirectAttributes redirectAttributes) {
		CartDto cart = cartService.getCart(user.getId());
		String problem = cartProblem(cart);
		if (problem != null) {
			redirectAttributes.addFlashAttribute("flashError", problem);
			return CART_REDIRECT;
		}

		if (!bindingResult.hasErrors()) {
			try {
				Long orderId = orderService.placeOrder(user.getId(), form);
				redirectAttributes.addFlashAttribute("flashSuccess", "Objednávka č. " + orderId + " bola prijatá.");
				return "redirect:/objednavky/" + orderId;
			} catch (OrderException e) {
				if (e.getField() == null) {
					redirectAttributes.addFlashAttribute("flashError", e.getMessage());
					return CART_REDIRECT;
				}
				bindingResult.rejectValue(e.getField(), "order", e.getMessage());
			} catch (DataIntegrityViolationException e) {
				bindingResult.reject("order.save", "Objednávku sa nepodarilo uložiť. Skúste to prosím znova.");
			}
		}
		prepareCheckout(model, cart);
		return "order/checkout";
	}

	@GetMapping("/objednavky")
	public String myOrders(@AuthenticationPrincipal AppUserDetails user, Model model) {
		List<OrderSummaryDto> orders = orderService.findMyOrders(user.getId()).stream()
				.sorted(Comparator.comparing(o -> !isActive(o)))
				.toList();
		model.addAttribute("orders", orders);
		return "order/order-list";
	}

	@GetMapping("/objednavky/{id}")
	public String orderDetail(@AuthenticationPrincipal AppUserDetails user,
							  @PathVariable("id") Long id,
							  Model model) {
		model.addAttribute("order", orderService.getMyOrder(user.getId(), id));
		return "order/order-detail";
	}

	@PostMapping("/objednavky/{id}/zrusit")
	public String cancel(@AuthenticationPrincipal AppUserDetails user,
						 @PathVariable("id") Long id,
						 RedirectAttributes redirectAttributes) {
		try {
			orderService.cancel(user.getId(), id);
			redirectAttributes.addFlashAttribute("flashSuccess", "Objednávka bola zrušená.");
		} catch (OrderException e) {
			redirectAttributes.addFlashAttribute("flashError", e.getMessage());
		}
		return "redirect:/objednavky/" + id;
	}

	@PostMapping("/objednavky/{id}/znova")
	public String reorder(@AuthenticationPrincipal AppUserDetails user,
						  @PathVariable("id") Long id,
						  RedirectAttributes redirectAttributes) {
		ReorderResultDto result = cartService.reorder(user.getId(), id);

		List<String> problems = new ArrayList<>();
		if (!result.getUnavailable().isEmpty()) {
			problems.add("Tieto pizze už nie sú v ponuke: " + String.join(", ", result.getUnavailable()) + ".");
		}
		if (result.isLimited()) {
			problems.add("Niektoré množstvá sme znížili, jedna položka môže mať v košíku najviac "
					+ CartService.MAX_QUANTITY + " ks.");
		}
		if (!problems.isEmpty()) {
			redirectAttributes.addFlashAttribute("flashError", String.join(" ", problems));
		}

		if (result.getAddedQuantity() == 0) {
			if (problems.isEmpty()) {
				redirectAttributes.addFlashAttribute("flashError", "Z tejto objednávky sa nedá nič pridať do košíka.");
			}
			return "redirect:/objednavky/" + id;
		}

		redirectAttributes.addFlashAttribute("flashSuccess", "Pizze z objednávky č. " + id
				+ " sú v košíku. Ceny zodpovedajú aktuálnej ponuke.");
		return CART_REDIRECT;
	}

	private boolean isActive(OrderSummaryDto order) {
		return order.getProgressStep() >= 0 && order.getProgressStep() < LAST_STEP;
	}

	private String cartProblem(CartDto cart) {
		if (cart.getItems().isEmpty()) {
			return "Váš košík je prázdny.";
		}
		if (cart.isHasUnavailable()) {
			return "Niektoré pizze v košíku už nie sú v ponuke. Odstráňte ich a skúste to znova.";
		}
		return null;
	}

	private void prepareCheckout(Model model, CartDto cart) {
		model.addAttribute("cart", cart);
		model.addAttribute("paymentMethods", PaymentMethod.values());
	}

}
