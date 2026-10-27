package es.unex.mdai.recetas.controlador;

import java.util.List;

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
			@RequestParam(required = false) Boolean vegetariana,
			Model model) {
		List<Receta> lista = recetaService.listar(vegetariana);
		model.addAttribute("tituloApp", recetaService.getTituloApp());
		model.addAttribute("recetas", lista);
		model.addAttribute("filtroVegetariana", vegetariana);
		model.addAttribute("umbralRapida", recetaService.getUmbralRapida());
		model.addAttribute("filtros", List.of(
				new FiltroOpcion(null, "Todas"),
				new FiltroOpcion(true, "Vegetarianas"),
				new FiltroOpcion(false, "No vegetarianas")));
		return "recetas/lista";
	}

	@GetMapping("/nueva")
	public String formularioAlta(Model model) {
		model.addAttribute("tituloApp", recetaService.getTituloApp());
		model.addAttribute("receta", new Receta());
		return "recetas/formulario";
	}

	@PostMapping("/nueva")
	public RedirectView crear(
			@ModelAttribute("receta") Receta receta,
			RedirectAttributes redirectAttributes) {
		if (receta.getMinutosPreparacion() <= 0) {
			receta.setMinutosPreparacion(1);
		}
		Receta guardada = recetaService.guardar(receta);
		redirectAttributes.addFlashAttribute("mensaje",
				"Receta guardada: " + guardada.getNombre());
		RedirectView redirect = new RedirectView("/recetas/" + guardada.getId(), true);
		redirect.setStatusCode(HttpStatus.SEE_OTHER);
		return redirect;
	}

	@GetMapping("/{id}")
	public String detalle(@PathVariable Long id, Model model) {
		Receta receta = recetaService.buscarPorId(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Receta no encontrada: " + id));
		model.addAttribute("tituloApp", recetaService.getTituloApp());
		model.addAttribute("receta", receta);
		model.addAttribute("umbralRapida", recetaService.getUmbralRapida());
		return "recetas/detalle";
	}

	public static class FiltroOpcion {
		private final Boolean valor;
		private final String etiqueta;

		public FiltroOpcion(Boolean valor, String etiqueta) {
			this.valor = valor;
			this.etiqueta = etiqueta;
		}

		public Boolean getValor() {
			return valor;
		}

		public String getEtiqueta() {
			return etiqueta;
		}
	}
}
