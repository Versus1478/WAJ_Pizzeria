package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import sk.ukf.pizzeria.entity.Pizza;

import java.util.List;
import java.util.Optional;

public interface PizzaRepository extends JpaRepository<Pizza, Long> {

	Optional<Pizza> findBySlug(String slug);

	Optional<Pizza> findBySlugAndDeletedAtIsNull(String slug);

	boolean existsBySlug(String slug);

	boolean existsByNameIgnoreCase(String name);

	boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

	List<Pizza> findAllByOrderByNameAsc();

	List<Pizza> findByDeletedAtIsNullOrderByNameAsc();

	List<Pizza> findByDeletedAtIsNullAndNameContainingIgnoreCaseOrderByNameAsc(String name);

	List<Pizza> findByDeletedAtIsNullAndTags_SlugOrderByNameAsc(String slug);

	List<Pizza> findByDeletedAtIsNullAndNameContainingIgnoreCaseAndTags_SlugOrderByNameAsc(String name, String slug);

	long countByIngredients_Id(Long ingredientId);

	long countByTags_Id(Long tagId);

	@Query("select i.id, count(p) from Pizza p join p.ingredients i group by i.id")
	List<Object[]> countPizzasPerIngredient();

	@Query("select t.id, count(p) from Pizza p join p.tags t group by t.id")
	List<Object[]> countPizzasPerTag();

}
