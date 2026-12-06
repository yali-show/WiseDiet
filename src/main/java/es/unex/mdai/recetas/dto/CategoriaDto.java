package es.unex.mdai.recetas.dto;

import es.unex.mdai.recetas.modelo.Categoria;

public record CategoriaDto(
		Long id,
		String nombre,
		String descripcion,
		boolean activa) {

	public static CategoriaDto from(Categoria c) {
		return new CategoriaDto(c.getId(), c.getNombre(), c.getDescripcion(), c.isActiva());
	}
}
