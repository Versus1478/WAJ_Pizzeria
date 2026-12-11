package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.pizzeria.entity.PizzaSize;

public interface PizzaSizeRepository extends JpaRepository<PizzaSize, Long> {
}
