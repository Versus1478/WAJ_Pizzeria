package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.pizzeria.entity.Pizza;

import java.util.List;
import java.util.Optional;

public interface PizzaRepository extends JpaRepository<Pizza, Long> {

	Optional<Pizza> findBySlug(String slug);

	Optional<Pizza> findBySlugAndDeletedAtIsNull(String slug);

	boolean existsBySlug(String slug);

	List<Pizza> findByDeletedAtIsNullOrderByNameAsc();

	List<Pizza> findByDeletedAtIsNullAndNameContainingIgnoreCaseOrderByNameAsc(String name);

	List<Pizza> findByDeletedAtIsNullAndTags_SlugOrderByNameAsc(String slug);

	List<Pizza> findByDeletedAtIsNullAndNameContainingIgnoreCaseAndTags_SlugOrderByNameAsc(String name, String slug);

}
