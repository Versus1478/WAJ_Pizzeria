package sk.ukf.pizzeria.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.exception.OrderException;
import sk.ukf.pizzeria.security.AppUserDetails;
import sk.ukf.pizzeria.service.CourierOrderService;

@Controller
@RequestMapping("/kurier/objednavky")
public class CourierOrderController {

	private static final String BOARD_REDIRECT = "redirect:/kurier/objednavky#objednavka-";

	private final CourierOrderService courierOrderService;

	public CourierOrderController(CourierOrderService courierOrderService) {
		this.courierOrderService = courierOrderService;
	}

	@GetMapping
	public String board(@AuthenticationPrincipal AppUserDetails user, Model model) {
		model.addAttribute("board", courierOrderService.getBoard(user.getId()));
		return "courier/order-board";
	}

	@GetMapping("/obsah")
	public String boardContent(@AuthenticationPrincipal AppUserDetails user, Model model) {
		model.addAttribute("board", courierOrderService.getBoard(user.getId()));
		return "courier/order-board-parts :: board";
	}

	@PostMapping("/{id}/prevziat")
	public String take(@AuthenticationPrincipal AppUserDetails user,
					   @PathVariable("id") Long id,
					   RedirectAttributes redirectAttributes) {
		try {
			courierOrderService.take(user.getId(), id);
			redirectAttributes.addFlashAttribute("flashSuccess", "Objednávka č. " + id + " je na rozvoze.");
		} catch (OrderException e) {
			redirectAttributes.addFlashAttribute("flashError", e.getMessage());
		}
		return BOARD_REDIRECT + id;
	}

	@PostMapping("/{id}/dorucena")
	public String markDelivered(@AuthenticationPrincipal AppUserDetails user,
								@PathVariable("id") Long id,
								RedirectAttributes redirectAttributes) {
		try {
			courierOrderService.markDelivered(user.getId(), id);
			redirectAttributes.addFlashAttribute("flashSuccess", "Objednávka č. " + id + " je doručená.");
		} catch (OrderException e) {
			redirectAttributes.addFlashAttribute("flashError", e.getMessage());
		}
		return BOARD_REDIRECT + id;
	}

}
