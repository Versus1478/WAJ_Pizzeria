package sk.ukf.pizzeria.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_status_history")
public class OrderStatusHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id", nullable = false)
	private PizzaOrder order;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "changed_by_id")
	private User changedBy;

	@Enumerated(EnumType.STRING)
	@Column(name = "old_status")
	private OrderStatus oldStatus;

	@Enumerated(EnumType.STRING)
	@Column(name = "new_status", nullable = false)
	private OrderStatus newStatus;

	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	public OrderStatusHistory() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public PizzaOrder getOrder() {
		return order;
	}

	public void setOrder(PizzaOrder order) {
		this.order = order;
	}

	public User getChangedBy() {
		return changedBy;
	}

	public void setChangedBy(User changedBy) {
		this.changedBy = changedBy;
	}

	public OrderStatus getOldStatus() {
		return oldStatus;
	}

	public void setOldStatus(OrderStatus oldStatus) {
		this.oldStatus = oldStatus;
	}

	public OrderStatus getNewStatus() {
		return newStatus;
	}

	public void setNewStatus(OrderStatus newStatus) {
		this.newStatus = newStatus;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

}
