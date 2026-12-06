package es.unex.mdai.recetas.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import es.unex.mdai.recetas.modelo.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

	Optional<Categoria> findByNombreIgnoreCase(String nombre);

	List<Categoria> findByActivaTrueOrderByNombreAsc();

	boolean existsByNombreIgnoreCase(String nombre);
}
