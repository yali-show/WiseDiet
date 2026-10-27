package es.unex.mdai.recetas.servicio;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import es.unex.mdai.recetas.modelo.Receta;

@Service
public class RecetaService {

	private final CopyOnWriteArrayList<Receta> recetas = new CopyOnWriteArrayList<>();
	private final AtomicLong secuenciaId = new AtomicLong(0);
	private final int maxResultadosBuscar;
	private final String tituloApp;
	private final int umbralRapida;

	public RecetaService(
			@Value("${recetas.umbral-rapida:30}") int umbralRapida,
			@Value("${recetas.titulo-app:Catálogo de Recetas}") String tituloApp,
			@Value("${recetas.max-resultados-buscar:50}") int maxResultadosBuscar) {
		this.umbralRapida = umbralRapida;
		this.tituloApp = tituloApp;
		this.maxResultadosBuscar = maxResultadosBuscar;
		Receta.setUmbralRapida(umbralRapida);
		cargarDatosEjemplo();
	}

	public String getTituloApp() {
		return tituloApp;
	}

	public int getUmbralRapida() {
		return umbralRapida;
	}

	public List<Receta> listar(Boolean vegetariana) {
		if (vegetariana == null) {
			return List.copyOf(recetas);
		}
		return recetas.stream()
				.filter(r -> r.isVegetariana() == vegetariana)
				.collect(Collectors.toList());
	}

	public Optional<Receta> buscarPorId(Long id) {
		return recetas.stream()
				.filter(r -> r.getId().equals(id))
				.findFirst();
	}

	public List<Receta> listarRapidas() {
		return recetas.stream()
				.filter(Receta::isRapida)
				.collect(Collectors.toList());
	}

	public List<Receta> buscar(String q) {
		String consulta = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
		return recetas.stream()
				.filter(r -> consulta.isEmpty()
						|| contiene(r.getNombre(), consulta)
						|| contiene(r.getIngredientes(), consulta))
				.limit(maxResultadosBuscar)
				.collect(Collectors.toList());
	}

	public Receta guardar(Receta nueva) {
		long id = secuenciaId.incrementAndGet();
		nueva.setId(id);
		if (nueva.getFechaAlta() == null) {
			nueva.setFechaAlta(LocalDate.now());
		}
		recetas.add(nueva);
		return nueva;
	}

	private static boolean contiene(String texto, String consulta) {
		return texto != null && texto.toLowerCase(Locale.ROOT).contains(consulta);
	}

	private void cargarDatosEjemplo() {
		alta("Tortilla de patatas", "Clásica tortilla española jugosa.",
				"huevos, patatas, cebolla, aceite, sal", 40, 320, true, true, LocalDate.of(2026, 1, 10));
		alta("Gazpacho andaluz", "Sopa fría de tomate para el verano.",
				"tomate, pepino, pimiento, ajo, aceite, vinagre", 20, 110, true, true, LocalDate.of(2026, 2, 5));
		alta("Paella de marisco", "Arroz con mariscos al estilo valenciano.",
				"arroz, gambas, mejillones, calamar, azafrán", 55, 480, false, true, LocalDate.of(2026, 3, 1));
		alta("Ensalada de quinoa", "Ensalada completa lista en poco tiempo.",
				"quinoa, aguacate, tomate cherry, limón, rúcula", 25, 290, true, false, LocalDate.of(2026, 3, 12));
		alta("Pollo al ajillo", "Pollo salteado con ajo y vino blanco.",
				"pollo, ajo, vino blanco, perejil, aceite", 35, 410, false, false, LocalDate.of(2026, 4, 2));
		alta("Crema de calabaza", "Crema suave con un toque de jengibre.",
				"calabaza, cebolla, jengibre, nata, sal", 45, 180, true, false, LocalDate.of(2026, 4, 18));
		alta("Bocadillo de jamón", "Bocadillo rápido de jamón ibérico.",
				"pan, jamón ibérico, tomate, aceite", 10, 350, false, false, LocalDate.of(2026, 5, 8));
		alta("Lentejas estofadas", "Guiso tradicional de lentejas con verduras.",
				"lentejas, zanahoria, cebolla, pimentón, laurel", 60, 260, true, true, LocalDate.of(2026, 5, 20));
	}

	private void alta(String nombre, String descripcion, String ingredientes,
			int minutos, int kcal, boolean vegetariana, boolean destacada, LocalDate fecha) {
		long id = secuenciaId.incrementAndGet();
		recetas.add(new Receta(id, nombre, descripcion, ingredientes,
				minutos, kcal, vegetariana, destacada, fecha));
	}
}
