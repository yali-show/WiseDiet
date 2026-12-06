package es.unex.mdai.recetas.dto;

import java.time.LocalDate;
import java.util.List;

import es.unex.mdai.recetas.modelo.Dificultad;
import es.unex.mdai.recetas.modelo.Receta;

public record RecetaDto(
		Long id,
		String nombre,
		String descripcion,
		String ingredientes,
		int minutosPreparacion,
		int kcalPorRacion,
		boolean vegetariana,
		boolean destacada,
		LocalDate fechaAlta,
		Dificultad dificultad,
		boolean rapida,
		Long categoriaId,
		String categoriaNombre,
		Double mediaValoraciones,
		List<ValoracionDto> valoraciones) {

	public static RecetaDto from(Receta r) {
		return from(r, null, List.of());
	}

	public static RecetaDto from(Receta r, Double media, List<ValoracionDto> valoraciones) {
		return new RecetaDto(
				r.getId(),
				r.getNombre(),
				r.getDescripcion(),
				r.getIngredientes(),
				r.getMinutosPreparacion(),
				r.getKcalPorRacion(),
				r.isVegetariana(),
				r.isDestacada(),
				r.getFechaAlta(),
				r.getDificultad(),
				r.isRapida(),
				r.getCategoria().getId(),
				r.getCategoria().getNombre(),
				media,
				valoraciones);
	}
}
