package es.unex.mdai.recetas.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import es.unex.mdai.recetas.dto.RecetaResumen;
import es.unex.mdai.recetas.modelo.Receta;

public interface RecetaRepository extends JpaRepository<Receta, Long> {

	@EntityGraph(attributePaths = "categoria")
	Page<Receta> findByVegetariana(boolean vegetariana, Pageable pageable);

	@EntityGraph(attributePaths = "categoria")
	Page<Receta> findByCategoriaId(Long categoriaId, Pageable pageable);

	@EntityGraph(attributePaths = "categoria")
	Page<Receta> findByCategoriaIdAndVegetariana(Long categoriaId, boolean vegetariana, Pageable pageable);

	@EntityGraph(attributePaths = "categoria")
	Page<Receta> findAll(Pageable pageable);

	@EntityGraph(attributePaths = "categoria")
	List<Receta> findByMinutosPreparacionLessThanEqual(int minutos);

	@EntityGraph(attributePaths = "categoria")
	List<Receta> findByNombreContainingIgnoreCaseOrIngredientesContainingIgnoreCase(String nombre, String ingredientes);

	List<Receta> findByCategoriaNombreIgnoreCase(String nombre);

	List<Receta> findByKcalPorRacionBetween(int min, int max);

	long countByDestacadaTrue();

	boolean existsByNombreIgnoreCase(String nombre);

	@EntityGraph(attributePaths = { "categoria" })
	@Query("select r from Receta r where r.id = :id")
	Optional<Receta> findByIdWithCategoria(@Param("id") Long id);

	@EntityGraph(attributePaths = { "categoria", "valoraciones" })
	@Query("select r from Receta r where r.id = :id")
	Optional<Receta> findByIdWithCategoriaAndValoraciones(@Param("id") Long id);

	@EntityGraph(attributePaths = { "categoria" })
	@Query("select r from Receta r where r.categoria.id = :categoriaId")
	List<Receta> findAllByCategoriaIdWithCategoria(@Param("categoriaId") Long categoriaId);

	@Query("""
			select r from Receta r join fetch r.categoria
			where r.minutosPreparacion > 0
			  and (r.kcalPorRacion * 1.0 / r.minutosPreparacion) >= :minRatio
			""")
	List<Receta> findDensas(@Param("minRatio") double minRatio);

	@Query("""
			select r.nombre as nombre,
			       r.minutosPreparacion as minutosPreparacion,
			       r.categoria.nombre as categoriaNombre
			from Receta r
			order by r.nombre asc
			""")
	List<RecetaResumen> findResumenes();

	@EntityGraph(attributePaths = { "categoria" })
	@Query("select r from Receta r where (:vegetariana is null or r.vegetariana = :vegetariana)")
	List<Receta> findForPromocion(@Param("vegetariana") Boolean vegetariana);
}
