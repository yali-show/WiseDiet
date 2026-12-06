package es.unex.mdai.recetas.controlador;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import es.unex.mdai.recetas.dto.RecetaDto;
import es.unex.mdai.recetas.dto.RecetaResumen;
import es.unex.mdai.recetas.dto.ValoracionDto;
import es.unex.mdai.recetas.excepcion.ReglaNegocioException;
import es.unex.mdai.recetas.servicio.RecetaService;

@RestController
@RequestMapping("/api/recetas")
public class RecetaRestController {

	private final RecetaService recetaService;

	public RecetaRestController(RecetaService recetaService) {
		this.recetaService = recetaService;
	}

	@GetMapping
	public Page<RecetaDto> listar(
			@RequestParam(required = false) Boolean vegetariana,
			@RequestParam(required = false) Long categoriaId,
			@PageableDefault(size = 5, sort = "nombre") Pageable pageable) {
		return recetaService.listar(vegetariana, categoriaId, pageable);
	}

	@GetMapping("/rapidas")
	public List<RecetaDto> rapidas() {
		return recetaService.listarRapidas();
	}

	@GetMapping("/buscar")
	public List<RecetaDto> buscar(@RequestParam(defaultValue = "") String q) {
		return recetaService.buscar(q);
	}

	@GetMapping("/densas")
	public List<RecetaDto> densas(
			@RequestParam(defaultValue = "8.0") double minRatio) {
		return recetaService.listarDensas(minRatio);
	}

	@GetMapping("/resumenes")
	public List<RecetaResumen> resumenes() {
		return recetaService.listarResumenes();
	}

	@GetMapping("/{id}")
	public RecetaDto porId(@PathVariable Long id) {
		return recetaService.buscarPorId(id);
	}

	@PostMapping("/promocion-kcal")
	public Map<String, Object> promocionKcal(
			@RequestParam int delta,
			@RequestParam(defaultValue = "false") boolean soloVegetariana) {
		try {
			int modificados = recetaService.promocionKcal(delta, soloVegetariana);
			return Map.of("modificados", modificados);
		} catch (ReglaNegocioException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage());
		}
	}

	@PostMapping("/{id}/valoraciones")
	public ValoracionDto anadirValoracion(
			@PathVariable Long id,
			@RequestParam int estrellas,
			@RequestParam String comentario) {
		return recetaService.anadirValoracion(id, estrellas, comentario);
	}

	@DeleteMapping("/{id}/valoraciones/{valoracionId}")
	public void eliminarValoracion(
			@PathVariable Long id,
			@PathVariable Long valoracionId) {
		recetaService.eliminarValoracion(id, valoracionId);
	}
}
