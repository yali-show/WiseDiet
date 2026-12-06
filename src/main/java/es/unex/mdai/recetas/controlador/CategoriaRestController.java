package es.unex.mdai.recetas.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.unex.mdai.recetas.dto.CategoriaDto;
import es.unex.mdai.recetas.dto.RecetaDto;
import es.unex.mdai.recetas.servicio.RecetaService;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaRestController {

	private final RecetaService recetaService;

	public CategoriaRestController(RecetaService recetaService) {
		this.recetaService = recetaService;
	}

	@GetMapping
	public List<CategoriaDto> listar() {
		return recetaService.listarCategorias();
	}

	@GetMapping("/{id}/recetas")
	public List<RecetaDto> recetasDeCategoria(@PathVariable Long id) {
		return recetaService.listarPorCategoria(id);
	}
}
