package es.unex.mdai.recetas.config;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import es.unex.mdai.recetas.modelo.Categoria;
import es.unex.mdai.recetas.modelo.Dificultad;
import es.unex.mdai.recetas.modelo.Receta;
import es.unex.mdai.recetas.modelo.Valoracion;
import es.unex.mdai.recetas.repositorio.CategoriaRepository;
import es.unex.mdai.recetas.repositorio.RecetaRepository;

@Component
public class DatosIniciales implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

	private final RecetaRepository recetaRepository;
	private final CategoriaRepository categoriaRepository;

	public DatosIniciales(RecetaRepository recetaRepository, CategoriaRepository categoriaRepository) {
		this.recetaRepository = recetaRepository;
		this.categoriaRepository = categoriaRepository;
	}

	@Override
	@Transactional
	public void run(String... args) {
		if (recetaRepository.count() > 0) {
			log.info("Carga inicial omitida: ya hay {} recetas en la base de datos", recetaRepository.count());
			return;
		}

		log.info("Carga inicial: insertando categorias y recetas de ejemplo");

		Categoria entrantes = categoriaRepository.save(
				new Categoria("Entrantes", "Platos ligeros para empezar", true));
		Categoria principales = categoriaRepository.save(
				new Categoria("Principales", "Platos principales del menu", true));
		Categoria postres = categoriaRepository.save(
				new Categoria("Postres", "Dulces y finales", true));
		Categoria bebidas = categoriaRepository.save(
				new Categoria("Bebidas", "Refrescos y sopas liquidas", true));

		Receta tortilla = alta("Tortilla de patatas", "Clasica tortilla espanola jugosa.",
				"huevos, patatas, cebolla, aceite, sal", 40, 320, true, true,
				LocalDate.of(2026, 1, 10), Dificultad.MEDIA, principales);
		alta("Gazpacho andaluz", "Sopa fria de tomate para el verano.",
				"tomate, pepino, pimiento, ajo, aceite, vinagre", 20, 110, true, true,
				LocalDate.of(2026, 2, 5), Dificultad.FACIL, bebidas);
		alta("Paella de marisco", "Arroz con mariscos al estilo valenciano.",
				"arroz, gambas, mejillones, calamar, azafran", 55, 480, false, true,
				LocalDate.of(2026, 3, 1), Dificultad.DIFICIL, principales);
		alta("Ensalada de quinoa", "Ensalada completa lista en poco tiempo.",
				"quinoa, aguacate, tomate cherry, limon, rucula", 25, 290, true, false,
				LocalDate.of(2026, 3, 12), Dificultad.FACIL, entrantes);
		alta("Pollo al ajillo", "Pollo salteado con ajo y vino blanco.",
				"pollo, ajo, vino blanco, perejil, aceite", 35, 410, false, false,
				LocalDate.of(2026, 4, 2), Dificultad.MEDIA, principales);
		alta("Crema de calabaza", "Crema suave con un toque de jengibre.",
				"calabaza, cebolla, jengibre, nata, sal", 45, 180, true, false,
				LocalDate.of(2026, 4, 18), Dificultad.FACIL, entrantes);
		alta("Bocadillo de jamon", "Bocadillo rapido de jamon iberico.",
				"pan, jamon iberico, tomate, aceite", 10, 350, false, false,
				LocalDate.of(2026, 5, 8), Dificultad.FACIL, principales);
		Receta lentejas = alta("Lentejas estofadas", "Guiso tradicional de lentejas con verduras.",
				"lentejas, zanahoria, cebolla, pimenton, laurel", 60, 260, true, true,
				LocalDate.of(2026, 5, 20), Dificultad.MEDIA, principales);

		// Al menos una valoracion de ejemplo (composicion)
		tortilla.addValoracion(new Valoracion(5, "Muy buena en casa", LocalDate.of(2026, 6, 1)));
		tortilla.addValoracion(new Valoracion(4, "Un poco aceitosa", LocalDate.of(2026, 6, 2)));
		lentejas.addValoracion(new Valoracion(5, "Como la de la abuela", LocalDate.of(2026, 6, 3)));
		recetaRepository.save(tortilla);
		recetaRepository.save(lentejas);

		log.info("Carga inicial completada: {} categorias, {} recetas",
				categoriaRepository.count(), recetaRepository.count());
	}

	private Receta alta(String nombre, String descripcion, String ingredientes,
			int minutos, int kcal, boolean vegetariana, boolean destacada,
			LocalDate fecha, Dificultad dificultad, Categoria categoria) {
		return recetaRepository.save(new Receta(nombre, descripcion, ingredientes,
				minutos, kcal, vegetariana, destacada, fecha, dificultad, categoria));
	}
}
