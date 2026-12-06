package es.unex.mdai.recetas.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import es.unex.mdai.recetas.modelo.Valoracion;

public interface ValoracionRepository extends JpaRepository<Valoracion, Long> {

	Optional<Valoracion> findByIdAndRecetaId(Long id, Long recetaId);

	@Query("select avg(v.estrellas) from Valoracion v where v.receta.id = :recetaId")
	Double mediaEstrellas(@Param("recetaId") Long recetaId);
}
