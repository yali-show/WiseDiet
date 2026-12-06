package es.unex.mdai.recetas.servicio;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import es.unex.mdai.recetas.dto.CategoriaDto;
import es.unex.mdai.recetas.dto.RecetaDto;
import es.unex.mdai.recetas.dto.RecetaResumen;
import es.unex.mdai.recetas.dto.ValoracionDto;
import es.unex.mdai.recetas.excepcion.ReglaNegocioException;
import es.unex.mdai.recetas.modelo.Categoria;
import es.unex.mdai.recetas.modelo.Dificultad;
import es.unex.mdai.recetas.modelo.Receta;
import es.unex.mdai.recetas.modelo.Valoracion;
import es.unex.mdai.recetas.repositorio.CategoriaRepository;
import es.unex.mdai.recetas.repositorio.RecetaRepository;
import es.unex.mdai.recetas.repositorio.ValoracionRepository;

@Service
@Transactional(readOnly = true)
public class RecetaService {

	private static final Set<String> SORT_PERMITIDOS = Set.of(
			"nombre", "minutosPreparacion", "kcalPorRacion", "fechaAlta");

	private final RecetaRepository recetaRepository;
	private final CategoriaRepository categoriaRepository;
	private final ValoracionRepository valoracionRepository;
	private final int maxResultadosBuscar;
	private final String tituloApp;
	private final int umbralRapida;

	public RecetaService(
			RecetaRepository recetaRepository,
			CategoriaRepository categoriaRepository,
			ValoracionRepository valoracionRepository,
			@Value("${recetas.umbral-rapida:30}") int umbralRapida,
			@Value("${recetas.titulo-app:Catálogo de Recetas}") String tituloApp,
			@Value("${recetas.max-resultados-buscar:50}") int maxResultadosBuscar) {
		this.recetaRepository = recetaRepository;
		this.categoriaRepository = categoriaRepository;
		this.valoracionRepository = valoracionRepository;
		this.umbralRapida = umbralRapida;
		this.tituloApp = tituloApp;
		this.maxResultadosBuscar = maxResultadosBuscar;
		Receta.setUmbralRapida(umbralRapida);
	}

	public String getTituloApp() {
		return tituloApp;
	}

	public int getUmbralRapida() {
		return umbralRapida;
	}

	public Pageable validarPageable(Pageable pageable) {
		for (Sort.Order order : pageable.getSort()) {
			if (!SORT_PERMITIDOS.contains(order.getProperty())) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"Campo de orden no permitido: " + order.getProperty());
			}
		}
		return pageable;
	}

	public Page<RecetaDto> listar(Boolean vegetariana, Long categoriaId, Pageable pageable) {
		Pageable seguro = validarPageable(pageable);
		Page<Receta> pagina;
		if (categoriaId != null && vegetariana != null) {
			pagina = recetaRepository.findByCategoriaIdAndVegetariana(categoriaId, vegetariana, seguro);
		} else if (categoriaId != null) {
			pagina = recetaRepository.findByCategoriaId(categoriaId, seguro);
		} else if (vegetariana != null) {
			pagina = recetaRepository.findByVegetariana(vegetariana, seguro);
		} else {
			pagina = recetaRepository.findAll(seguro);
		}
		return pagina.map(r -> {
			r.getCategoria().getNombre();
			return RecetaDto.from(r);
		});
	}

	public RecetaDto buscarPorId(Long id) {
		Receta receta = recetaRepository.findByIdWithCategoriaAndValoraciones(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Receta no encontrada: " + id));
		Double media = valoracionRepository.mediaEstrellas(id);
		List<ValoracionDto> vals = receta.getValoraciones().stream()
				.map(ValoracionDto::from)
				.toList();
		return RecetaDto.from(receta, media, vals);
	}

	public List<RecetaDto> listarRapidas() {
		return recetaRepository.findByMinutosPreparacionLessThanEqual(umbralRapida).stream()
				.map(r -> {
					r.getCategoria().getNombre();
					return RecetaDto.from(r);
				})
				.toList();
	}

	public List<RecetaDto> buscar(String q) {
		String consulta = q == null ? "" : q.trim();
		List<Receta> encontradas;
		if (consulta.isEmpty()) {
			encontradas = recetaRepository.findAll(PageRequest.of(0, maxResultadosBuscar)).getContent();
		} else {
			encontradas = recetaRepository
					.findByNombreContainingIgnoreCaseOrIngredientesContainingIgnoreCase(consulta, consulta)
					.stream()
					.limit(maxResultadosBuscar)
					.toList();
		}
		return encontradas.stream()
				.map(r -> {
					r.getCategoria().getNombre();
					return RecetaDto.from(r);
				})
				.toList();
	}

	public List<RecetaDto> listarDensas(double minRatio) {
		return recetaRepository.findDensas(minRatio).stream()
				.map(r -> {
					r.getCategoria().getNombre();
					return RecetaDto.from(r);
				})
				.toList();
	}

	public List<RecetaResumen> listarResumenes() {
		return recetaRepository.findResumenes();
	}

	public List<CategoriaDto> listarCategorias() {
		return categoriaRepository.findByActivaTrueOrderByNombreAsc().stream()
				.map(CategoriaDto::from)
				.toList();
	}

	public List<RecetaDto> listarPorCategoria(Long categoriaId) {
		if (!categoriaRepository.existsById(categoriaId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Categoria no encontrada: " + categoriaId);
		}
		return recetaRepository.findAllByCategoriaIdWithCategoria(categoriaId).stream()
				.map(RecetaDto::from)
				.toList();
	}

	@Transactional
	public RecetaDto guardar(Receta nueva, Long categoriaId) {
		Categoria categoria = categoriaRepository.findById(categoriaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"Categoria no valida: " + categoriaId));
		if (nueva.getMinutosPreparacion() <= 0) {
			nueva.setMinutosPreparacion(1);
		}
		if (nueva.getFechaAlta() == null) {
			nueva.setFechaAlta(LocalDate.now());
		}
		if (nueva.getDificultad() == null) {
			nueva.setDificultad(Dificultad.MEDIA);
		}
		nueva.setCategoria(categoria);
		Receta guardada = recetaRepository.save(nueva);
		return RecetaDto.from(guardada);
	}

	@Transactional
	public int promocionKcal(int delta, boolean soloVegetariana) {
		if (delta <= 0) {
			throw new ReglaNegocioException("El delta debe ser positivo");
		}
		Boolean filtro = soloVegetariana ? Boolean.TRUE : null;
		List<Receta> afectadas = recetaRepository.findForPromocion(filtro);
		for (Receta r : afectadas) {
			if (r.getKcalPorRacion() - delta < 0) {
				throw new ReglaNegocioException(
						"La promocion dejaria kcal negativas en: " + r.getNombre());
			}
		}
		for (Receta r : afectadas) {
			r.setKcalPorRacion(r.getKcalPorRacion() - delta);
		}
		return afectadas.size();
	}

	@Transactional
	public ValoracionDto anadirValoracion(Long recetaId, int estrellas, String comentario) {
		if (estrellas < 1 || estrellas > 5) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estrellas entre 1 y 5");
		}
		Receta receta = recetaRepository.findByIdWithCategoriaAndValoraciones(recetaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Receta no encontrada: " + recetaId));
		Valoracion v = new Valoracion(estrellas, comentario, LocalDate.now());
		receta.addValoracion(v);
		recetaRepository.save(receta);
		return ValoracionDto.from(v);
	}

	@Transactional
	public void eliminarValoracion(Long recetaId, Long valoracionId) {
		Receta receta = recetaRepository.findByIdWithCategoriaAndValoraciones(recetaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Receta no encontrada: " + recetaId));
		Valoracion v = valoracionRepository.findByIdAndRecetaId(valoracionId, recetaId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Valoracion no encontrada: " + valoracionId));
		receta.removeValoracion(v);
		recetaRepository.save(receta);
	}
}
