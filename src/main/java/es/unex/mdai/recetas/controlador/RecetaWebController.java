package es.unex.mdai.recetas.controlador;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import es.unex.mdai.recetas.dto.RecetaDto;
import es.unex.mdai.recetas.modelo.Dificultad;
import es.unex.mdai.recetas.modelo.Receta;
import es.unex.mdai.recetas.servicio.RecetaService;

@Controller
@RequestMapping("/recetas")
public class RecetaWebController {

	private final RecetaService recetaService;

	public RecetaWebController(RecetaService recetaService) {
		this.recetaService = recetaService;
	}

	@GetMapping
	public String listar(
			@RequestParam(required = false) Long categoriaId,
			@RequestParam(required = false) Boolean vegetariana,
			@RequestParam(defaultValue = "0") int page,
			Model model) {
		Page<RecetaDto> pagina = recetaService.listar(
				vegetariana, categoriaId, PageRequest.of(page, 5, Sort.by("nombre")));
		model.addAttribute("tituloApp", recetaService.getTituloApp());
		model.addAttribute("recetas", pagina.getContent());
		model.addAttribute("pagina", pagina);
		model.addAttribute("categoriaId", categoriaId);
		model.addAttribute("vegetariana", vegetariana);
		model.addAttribute("categorias", recetaService.listarCategorias());
		model.addAttribute("umbralRapida", recetaService.getUmbralRapida());
		return "recetas/lista";
	}

	@GetMapping("/nueva")
	public String formularioAlta(Model model) {
		model.addAttribute("tituloApp", recetaService.getTituloApp());
		model.addAttribute("receta", new Receta());
		model.addAttribute("categorias", recetaService.listarCategorias());
		model.addAttribute("dificultades", Dificultad.values());
		return "recetas/formulario";
	}

	@PostMapping("/nueva")
	public RedirectView crear(
			@ModelAttribute("receta") Receta receta,
			@RequestParam Long categoriaId,
			RedirectAttributes redirectAttributes) {
		RecetaDto guardada = recetaService.guardar(receta, categoriaId);
		redirectAttributes.addFlashAttribute("mensaje",
				"Receta guardada: " + guardada.nombre());
		RedirectView redirect = new RedirectView("/recetas/" + guardada.id(), true);
		redirect.setStatusCode(HttpStatus.SEE_OTHER);
		return redirect;
	}

	@GetMapping("/{id}")
	public String detalle(@PathVariable Long id, Model model) {
		RecetaDto receta = recetaService.buscarPorId(id);
		model.addAttribute("tituloApp", recetaService.getTituloApp());
		model.addAttribute("receta", receta);
		model.addAttribute("umbralRapida", recetaService.getUmbralRapida());
		return "recetas/detalle";
	}

	@PostMapping("/{id}/valoraciones")
	public RedirectView anadirValoracion(
			@PathVariable Long id,
			@RequestParam int estrellas,
			@RequestParam String comentario,
			RedirectAttributes redirectAttributes) {
		recetaService.anadirValoracion(id, estrellas, comentario);
		redirectAttributes.addFlashAttribute("mensaje", "Valoracion anadida");
		RedirectView redirect = new RedirectView("/recetas/" + id, true);
		redirect.setStatusCode(HttpStatus.SEE_OTHER);
		return redirect;
	}
}
