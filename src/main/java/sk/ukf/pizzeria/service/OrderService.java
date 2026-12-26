package sk.ukf.pizzeria.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.CheckoutDto;
import sk.ukf.pizzeria.dto.OrderDetailDto;
import sk.ukf.pizzeria.dto.OrderHistoryDto;
import sk.ukf.pizzeria.dto.OrderItemDto;
import sk.ukf.pizzeria.dto.OrderSummaryDto;
import sk.ukf.pizzeria.entity.Cart;
import sk.ukf.pizzeria.entity.CartItem;
import sk.ukf.pizzeria.entity.OrderItem;
import sk.ukf.pizzeria.entity.OrderStatus;
import sk.ukf.pizzeria.entity.Pizza;
import sk.ukf.pizzeria.entity.PizzaOrder;
import sk.ukf.pizzeria.entity.PizzaSize;
import sk.ukf.pizzeria.entity.User;
import sk.ukf.pizzeria.entity.UserProfile;
import sk.ukf.pizzeria.exception.OrderException;
import sk.ukf.pizzeria.exception.ResourceNotFoundException;
import sk.ukf.pizzeria.repository.CartRepository;
import sk.ukf.pizzeria.repository.PizzaOrderRepository;
import sk.ukf.pizzeria.repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@PreAuthorize("hasRole('CUSTOMER')")
public class OrderService {

	private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.10");
	private static final String CODE_PREFIX = "ZLAVA-";
	private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
	private static final int CODE_LENGTH = 6;
	private static final int CODE_ATTEMPTS = 10;
	private static final List<String> STAGE_LABELS = List.of(OrderStatus.NEW.getLabel(), OrderStatus.IN_PREPARATION.getLabel(),
			OrderStatus.READY.getLabel(), OrderStatus.DELIVERING.getLabel(), OrderStatus.DELIVERED.getLabel());

	private final PizzaOrderRepository orderRepository;
	private final CartRepository cartRepository;
	private final UserRepository userRepository;
	private final SecureRandom random = new SecureRandom();

	public OrderService(PizzaOrderRepository orderRepository,
						CartRepository cartRepository,
						UserRepository userRepository) {
		this.orderRepository = orderRepository;
		this.cartRepository = cartRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public CheckoutDto prepareCheckout(Long userId) {
		CheckoutDto form = new CheckoutDto();
		UserProfile profile = loadUser(userId).getProfile();
		if (profile != null) {
			form.setPhone(profile.getPhone());
			form.setStreet(profile.getStreet());
			form.setCity(profile.getCity());
			form.setPostalCode(profile.getPostalCode());
		}
		return form;
	}

	@Transactional
	public Long placeOrder(Long userId, CheckoutDto form) {
		Cart cart = cartRepository.findByUserIdForUpdate(userId).orElse(null);
		if (cart == null || cart.getItems().isEmpty()) {
			throw new OrderException("Košík je prázdny.");
		}
		User user = loadUser(userId);

		PizzaOrder order = new PizzaOrder();
		order.setCustomer(user);
		order.changeStatus(OrderStatus.NEW, user);
		order.setCustomerFirstName(user.getFirstName());
		order.setCustomerLastName(user.getLastName());
		order.setCustomerEmail(user.getEmail());
		order.setCustomerPhone(form.getPhone().trim());
		order.setDeliveryStreet(form.getStreet().trim());
		order.setDeliveryCity(form.getCity().trim());
		order.setDeliveryPostalCode(form.getPostalCode().trim());
		order.setPaymentMethod(form.getPaymentMethod());
		String note = form.getNote() == null ? "" : form.getNote().trim();
		order.setNote(note.isEmpty() ? null : note);

		BigDecimal subtotal = BigDecimal.ZERO;
		for (CartItem cartItem : cart.getItems()) {
			PizzaSize size = cartItem.getPizzaSize();
			Pizza pizza = size.getPizza();
			if (!pizza.isActive()) {
				throw new OrderException("Pizza „" + pizza.getName() + "“ už nie je v ponuke. Odstráňte ju z košíka.");
			}
			OrderItem item = new OrderItem();
			item.setPizzaSize(size);
			item.setPizzaName(pizza.getName());
			item.setSize(size.getSize());
			item.setDiameterCm(size.getDiameterCm());
			item.setUnitPrice(size.getPrice());
			item.setQuantity(cartItem.getQuantity());
			order.addItem(item);
			subtotal = subtotal.add(item.getLineTotal());
		}

		BigDecimal discount = BigDecimal.ZERO;
		String code = normalizeCode(form.getDiscountCode());
		if (code != null) {
			checkDiscountCode(userId, code);
			discount = discountFrom(subtotal);
			order.setUsedDiscountCode(code);
		}

		order.setSubtotal(subtotal);
		order.setDiscountAmount(discount);
		order.setTotalPrice(subtotal.subtract(discount));
		order.setDiscountCode(generateDiscountCode());

		PizzaOrder saved = orderRepository.saveAndFlush(order);
		cart.getItems().clear();
		return saved.getId();
	}

	@Transactional(readOnly = true)
	public List<OrderSummaryDto> findMyOrders(Long userId) {
		return orderRepository.findByCustomerIdOrderByCreatedAtDesc(userId).stream()
				.sorted(Comparator.comparing((PizzaOrder order) -> order.getStatus().isFinished()))
				.map(this::toSummary)
				.toList();
	}

	@Transactional(readOnly = true)
	public OrderDetailDto getMyOrder(Long userId, Long orderId) {
		PizzaOrder order = orderRepository.findByIdAndCustomerId(orderId, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Objednávka neexistuje: " + orderId));
		return toDetail(order);
	}

	@Transactional
	public void cancel(Long userId, Long orderId) {
		PizzaOrder order = orderRepository.findByIdAndCustomerIdForUpdate(orderId, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Objednávka neexistuje: " + orderId));
		if (order.getStatus() != OrderStatus.NEW) {
			throw new OrderException("Objednávku už nemožno zrušiť, pretože sa spracúva alebo je uzavretá.");
		}
		order.changeStatus(OrderStatus.CANCELLED, order.getCustomer());
		order.setUsedDiscountCode(null);
	}

	@Transactional(readOnly = true)
	public String findUnusedDiscountCode(Long userId) {
		return orderRepository.findUnusedDiscountCodes(userId, OrderStatus.DELIVERED).stream()
				.findFirst()
				.orElse(null);
	}

	public BigDecimal priceWithDiscount(BigDecimal price) {
		return price.subtract(discountFrom(price));
	}

	private BigDecimal discountFrom(BigDecimal price) {
		return price.multiply(DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP);
	}

	private void checkDiscountCode(Long userId, String code) {
		PizzaOrder source = orderRepository.findByDiscountCodeAndCustomerId(code, userId)
				.orElseThrow(() -> new OrderException("discountCode", "Zľavový kód nie je platný."));
		if (source.getStatus() != OrderStatus.DELIVERED) {
			throw new OrderException("discountCode", "Zľavový kód je platný až po doručení objednávky, ku ktorej patrí.");
		}
		if (orderRepository.existsByUsedDiscountCode(code)) {
			throw new OrderException("discountCode", "Tento zľavový kód už bol použitý.");
		}
	}

	private String normalizeCode(String raw) {
		if (raw == null) {
			return null;
		}
		String code = raw.trim().toUpperCase(Locale.ROOT);
		return code.isEmpty() ? null : code;
	}

	private String generateDiscountCode() {
		for (int attempt = 0; attempt < CODE_ATTEMPTS; attempt++) {
			StringBuilder code = new StringBuilder(CODE_PREFIX);
			for (int i = 0; i < CODE_LENGTH; i++) {
				code.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
			}
			String candidate = code.toString();
			if (!orderRepository.existsByDiscountCode(candidate)) {
				return candidate;
			}
		}
		throw new IllegalStateException("Nepodarilo sa vygenerovať jedinečný zľavový kód.");
	}

	private User loadUser(Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Používateľ neexistuje: " + userId));
	}

	private String statusClass(OrderStatus status) {
		return switch (status) {
			case NEW -> "badge-new";
			case IN_PREPARATION, READY, DELIVERING -> "badge-progress";
			case DELIVERED -> "badge-ok";
			case CANCELLED -> "badge-off";
		};
	}

	private int progressStep(OrderStatus status) {
		return switch (status) {
			case NEW -> 0;
			case IN_PREPARATION -> 1;
			case READY -> 2;
			case DELIVERING -> 3;
			case DELIVERED -> 4;
			case CANCELLED -> -1;
		};
	}

	private OrderSummaryDto toSummary(PizzaOrder order) {
		OrderSummaryDto dto = new OrderSummaryDto();
		dto.setId(order.getId());
		dto.setCreatedAt(order.getCreatedAt());
		dto.setStatusLabel(order.getStatus().getLabel());
		dto.setStatusClass(statusClass(order.getStatus()));
		dto.setProgressStep(progressStep(order.getStatus()));
		dto.setFinished(order.getStatus().isFinished());
		dto.setStageLabels(STAGE_LABELS);
		dto.setTotal(order.getTotalPrice());
		dto.setItemCount(order.getItemCount());

		List<String> names = order.getItems().stream().map(OrderItem::getPizzaName).distinct().toList();
		String label = String.join(", ", names.subList(0, Math.min(2, names.size())));
		if (names.size() > 2) {
			label += " a ďalšie (" + (names.size() - 2) + ")";
		}
		dto.setItemsLabel(label);
		dto.setInitial(names.isEmpty() ? "?" : names.get(0).substring(0, 1).toUpperCase(Locale.ROOT));
		dto.setThumbUrls(order.getItems().stream()
				.map(OrderItem::getPizzaSize)
				.filter(size -> size != null && size.getPizza().getImageUrl() != null)
				.map(size -> size.getPizza().getImageUrl())
				.distinct()
				.limit(3)
				.toList());
		return dto;
	}

	private OrderDetailDto toDetail(PizzaOrder order) {
		OrderDetailDto dto = new OrderDetailDto();
		dto.setId(order.getId());
		dto.setCreatedAt(order.getCreatedAt());
		dto.setProgressStep(progressStep(order.getStatus()));
		dto.setStageLabels(STAGE_LABELS);
		dto.setCanCancel(order.getStatus() == OrderStatus.NEW);
		dto.setFinished(order.getStatus().isFinished());
		dto.setCancelled(order.getStatus() == OrderStatus.CANCELLED);
		dto.setCustomerName(order.getCustomerFirstName() + " " + order.getCustomerLastName());
		dto.setCustomerEmail(order.getCustomerEmail());
		dto.setCustomerPhone(order.getCustomerPhone());
		dto.setDeliveryStreet(order.getDeliveryStreet());
		dto.setDeliveryCity(order.getDeliveryCity());
		dto.setDeliveryPostalCode(order.getDeliveryPostalCode());
		dto.setPaymentLabel(order.getPaymentMethod().getLabel());
		dto.setNote(order.getNote());
		dto.setSubtotal(order.getSubtotal());
		dto.setDiscountAmount(order.getDiscountAmount());
		dto.setTotalPrice(order.getTotalPrice());
		dto.setUsedDiscountCode(order.getUsedDiscountCode());
		if (order.getStatus() == OrderStatus.DELIVERED && !orderRepository.existsByUsedDiscountCode(order.getDiscountCode())) {
			dto.setDiscountCodeToShow(order.getDiscountCode());
		}

		dto.setItems(order.getItems().stream().map(i -> {
			OrderItemDto item = new OrderItemDto();
			item.setPizzaName(i.getPizzaName());
			item.setSizeLabel(i.getSize().getLabel());
			item.setDiameterCm(i.getDiameterCm());
			item.setUnitPrice(i.getUnitPrice());
			item.setQuantity(i.getQuantity());
			item.setLineTotal(i.getLineTotal());
			return item;
		}).toList());

		dto.setHistory(order.getHistory().stream().map(h -> {
			OrderHistoryDto entry = new OrderHistoryDto();
			entry.setStatusLabel(h.getNewStatus().getLabel());
			entry.setChangedAt(h.getCreatedAt());
			User actor = h.getChangedBy();
			entry.setChangedByName(actor == null ? "Systém" : actor.getFirstName() + " " + actor.getLastName());
			return entry;
		}).toList());
		return dto;
	}

}
