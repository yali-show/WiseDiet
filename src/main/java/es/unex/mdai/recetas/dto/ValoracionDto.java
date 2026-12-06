package es.unex.mdai.recetas.dto;

import java.time.LocalDate;

import es.unex.mdai.recetas.modelo.Valoracion;

public record ValoracionDto(
		Long id,
		int estrellas,
		String comentario,
		LocalDate fecha) {

	public static ValoracionDto from(Valoracion v) {
		return new ValoracionDto(v.getId(), v.getEstrellas(), v.getComentario(), v.getFecha());
	}
}
