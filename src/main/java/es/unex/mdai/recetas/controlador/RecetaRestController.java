package es.unex.mdai.recetas.controlador;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import es.unex.mdai.recetas.modelo.Receta;
import es.unex.mdai.recetas.servicio.RecetaService;

@RestController
@RequestMapping("/api/recetas")
public class RecetaRestController {

	private final RecetaService recetaService;

	public RecetaRestController(RecetaService recetaService) {
		this.recetaService = recetaService;
	}

	@GetMapping
	public List<Receta> listar(
			@RequestParam(required = false) Boolean vegetariana) {
		return recetaService.listar(vegetariana);
	}

	@GetMapping("/rapidas")
	public List<Receta> rapidas() {
		return recetaService.listarRapidas();
	}

	@GetMapping("/buscar")
	public List<Receta> buscar(
			@RequestParam(defaultValue = "") String q) {
		return recetaService.buscar(q);
	}

	@GetMapping("/{id}")
	public Receta porId(@PathVariable Long id) {
		return recetaService.buscarPorId(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Receta no encontrada: " + id));
	}
}
