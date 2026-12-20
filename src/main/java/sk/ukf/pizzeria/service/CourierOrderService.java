package sk.ukf.pizzeria.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.CourierBoardDto;
import sk.ukf.pizzeria.dto.CourierOrderDto;
import sk.ukf.pizzeria.dto.OrderItemDto;
import sk.ukf.pizzeria.entity.OrderItem;
import sk.ukf.pizzeria.entity.OrderStatus;
import sk.ukf.pizzeria.entity.OrderStatusHistory;
import sk.ukf.pizzeria.entity.PaymentMethod;
import sk.ukf.pizzeria.entity.PizzaOrder;
import sk.ukf.pizzeria.entity.User;
import sk.ukf.pizzeria.exception.OrderException;
import sk.ukf.pizzeria.exception.ResourceNotFoundException;
import sk.ukf.pizzeria.repository.PizzaOrderRepository;
import sk.ukf.pizzeria.repository.UserRepository;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@PreAuthorize("hasRole('COURIER')")
public class CourierOrderService {

	private static final List<OrderStatus> BOARD_STATUSES = List.of(OrderStatus.READY, OrderStatus.DELIVERING);
	private static final String MAP_URL = "https://www.google.com/maps/search/?api=1&query=";

	private final PizzaOrderRepository orderRepository;
	private final UserRepository userRepository;

	public CourierOrderService(PizzaOrderRepository orderRepository, UserRepository userRepository) {
		this.orderRepository = orderRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public CourierBoardDto getBoard(Long courierId) {
		CourierBoardDto board = new CourierBoardDto();
		for (PizzaOrder order : orderRepository.findByStatusInOrderByCreatedAtAsc(BOARD_STATUSES)) {
			CourierOrderDto dto = toDto(order, courierId);
			if (order.getStatus() == OrderStatus.READY) {
				dto.setGroup("new");
				board.getReady().add(dto);
			} else if (dto.isCanDeliver()) {
				board.getMine().add(dto);
			} else {
				board.getOthers().add(dto);
			}
		}
		return board;
	}

	@Transactional
	public void take(Long courierId, Long orderId) {
		User courier = loadUser(courierId);
		PizzaOrder order = loadForUpdate(orderId);
		if (order.getStatus() == OrderStatus.DELIVERING) {
			throw new OrderException(null, "Objednávku už vezie iný kuriér.");
		}
		if (order.getStatus() != OrderStatus.READY) {
			throw new OrderException(null, "Objednávka nie je pripravená na rozvoz.");
		}
		order.setCourier(courier);
		order.changeStatus(OrderStatus.DELIVERING, courier);
	}

	@Transactional
	public void markDelivered(Long courierId, Long orderId) {
		User courier = loadUser(courierId);
		PizzaOrder order = loadForUpdate(orderId);
		if (order.getStatus() != OrderStatus.DELIVERING) {
			throw new OrderException(null, "Objednávka nie je na rozvoze.");
		}
		if (order.getCourier() == null || !order.getCourier().getId().equals(courierId)) {
			throw new AccessDeniedException("Objednávku vezie iný kuriér.");
		}
		order.changeStatus(OrderStatus.DELIVERED, courier);
	}

	private CourierOrderDto toDto(PizzaOrder order, Long courierId) {
		CourierOrderDto dto = new CourierOrderDto();
		dto.setId(order.getId());
		dto.setCustomerName(order.getCustomerFirstName() + " " + order.getCustomerLastName());
		dto.setPhone(order.getCustomerPhone());
		dto.setPhoneHref("tel:" + order.getCustomerPhone().replaceAll("[^+0-9]", ""));
		dto.setStreet(order.getDeliveryStreet());
		dto.setCityLine(order.getDeliveryPostalCode() + " " + order.getDeliveryCity());
		String address = order.getDeliveryStreet() + ", " + order.getDeliveryPostalCode() + " " + order.getDeliveryCity();
		dto.setMapUrl(MAP_URL + URLEncoder.encode(address, StandardCharsets.UTF_8));
		dto.setCash(order.getPaymentMethod() == PaymentMethod.CASH);
		dto.setTotalPrice(order.getTotalPrice());
		dto.setNote(order.getNote());
		int itemCount = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
		dto.setItemsLabel(itemCount + " " + (itemCount == 1 ? "kus" : itemCount < 5 ? "kusy" : "kusov"));
		dto.setItems(order.getItems().stream().map(this::toItem).toList());

		User courier = order.getCourier();
		boolean mine = courier != null && courier.getId().equals(courierId);
		if (courier != null) {
			dto.setCourierLabel(mine ? "vy" : courier.getFirstName() + " " + courier.getLastName());
		}

		long minutes = minutesSince(order, order.getStatus());
		dto.setWaitLabel(formatMinutes(minutes));
		if (order.getStatus() == OrderStatus.READY) {
			dto.setStatusLabel("Čaká na vyzdvihnutie");
			dto.setUrgency(minutes >= 20 ? "wait-late" : minutes >= 10 ? "wait-warn" : "wait-ok");
		} else {
			dto.setStatusLabel(mine ? "Na ceste" : "Vezie " + dto.getCourierLabel());
			dto.setUrgency(minutes >= 45 ? "wait-late" : minutes >= 30 ? "wait-warn" : "wait-ok");
		}
		dto.setCanTake(order.getStatus() == OrderStatus.READY);
		dto.setCanDeliver(order.getStatus() == OrderStatus.DELIVERING && mine);
		return dto;
	}

	private long minutesSince(PizzaOrder order, OrderStatus status) {
		LocalDateTime since = order.getHistory().stream()
				.filter(h -> h.getNewStatus() == status)
				.map(OrderStatusHistory::getCreatedAt)
				.reduce((first, second) -> second)
				.orElse(order.getUpdatedAt());
		return Math.max(0, Duration.between(since, LocalDateTime.now()).toMinutes());
	}

	private String formatMinutes(long minutes) {
		if (minutes < 1) {
			return "teraz";
		}
		if (minutes < 60) {
			return minutes + " min";
		}
		if (minutes < 24 * 60) {
			return minutes / 60 + " h";
		}
		return minutes / (24 * 60) + " d";
	}

	private OrderItemDto toItem(OrderItem item) {
		OrderItemDto dto = new OrderItemDto();
		dto.setPizzaName(item.getPizzaName());
		dto.setSizeLabel(item.getSize().getLabel());
		dto.setDiameterCm(item.getDiameterCm());
		dto.setQuantity(item.getQuantity());
		return dto;
	}

	private PizzaOrder loadForUpdate(Long orderId) {
		return orderRepository.findByIdForUpdate(orderId)
				.orElseThrow(() -> new ResourceNotFoundException("Objednávka neexistuje: " + orderId));
	}

	private User loadUser(Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Používateľ neexistuje: " + userId));
	}

}
