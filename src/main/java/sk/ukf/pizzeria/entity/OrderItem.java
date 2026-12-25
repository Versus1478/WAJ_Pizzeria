package sk.ukf.pizzeria.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_item")
public class OrderItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id", nullable = false)
	private PizzaOrder order;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "pizza_size_id")
	private PizzaSize pizzaSize;

	@Column(name = "pizza_name", length = 128, nullable = false)
	private String pizzaName;

	@Enumerated(EnumType.STRING)
	@Column(name = "size", nullable = false)
	private PizzaSizeType size;

	@Column(name = "diameter_cm", columnDefinition = "SMALLINT", nullable = false)
	private Integer diameterCm;

	@Column(name = "unit_price", precision = 10, scale = 2, nullable = false)
	private BigDecimal unitPrice;

	@Column(name = "quantity", nullable = false)
	private Integer quantity;

	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	public OrderItem() {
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

	public PizzaSize getPizzaSize() {
		return pizzaSize;
	}

	public void setPizzaSize(PizzaSize pizzaSize) {
		this.pizzaSize = pizzaSize;
	}

	public String getPizzaName() {
		return pizzaName;
	}

	public void setPizzaName(String pizzaName) {
		this.pizzaName = pizzaName;
	}

	public PizzaSizeType getSize() {
		return size;
	}

	public void setSize(PizzaSizeType size) {
		this.size = size;
	}

	public Integer getDiameterCm() {
		return diameterCm;
	}

	public void setDiameterCm(Integer diameterCm) {
		this.diameterCm = diameterCm;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public BigDecimal getLineTotal() {
		return unitPrice.multiply(BigDecimal.valueOf(quantity));
	}

}
