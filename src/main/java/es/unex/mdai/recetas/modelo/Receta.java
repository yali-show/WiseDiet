package es.unex.mdai.recetas.modelo;

import java.time.LocalDate;

public class Receta {

	private static int umbralRapida = 30;

	private Long id;
	private String nombre;
	private String descripcion;
	private String ingredientes;
	private int minutosPreparacion;
	private int kcalPorRacion;
	private boolean vegetariana;
	private boolean destacada;
	private LocalDate fechaAlta;

	public Receta() {
	}

	public Receta(Long id, String nombre, String descripcion, String ingredientes,
			int minutosPreparacion, int kcalPorRacion, boolean vegetariana,
			boolean destacada, LocalDate fechaAlta) {
		this.id = id;
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.ingredientes = ingredientes;
		this.minutosPreparacion = minutosPreparacion;
		this.kcalPorRacion = kcalPorRacion;
		this.vegetariana = vegetariana;
		this.destacada = destacada;
		this.fechaAlta = fechaAlta;
	}

	public static void setUmbralRapida(int umbral) {
		umbralRapida = umbral;
	}

	public static int getUmbralRapida() {
		return umbralRapida;
	}

	public boolean isRapida() {
		return minutosPreparacion <= umbralRapida;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getIngredientes() {
		return ingredientes;
	}

	public void setIngredientes(String ingredientes) {
		this.ingredientes = ingredientes;
	}

	public int getMinutosPreparacion() {
		return minutosPreparacion;
	}

	public void setMinutosPreparacion(int minutosPreparacion) {
		this.minutosPreparacion = minutosPreparacion;
	}

	public int getKcalPorRacion() {
		return kcalPorRacion;
	}

	public void setKcalPorRacion(int kcalPorRacion) {
		this.kcalPorRacion = kcalPorRacion;
	}

	public boolean isVegetariana() {
		return vegetariana;
	}

	public void setVegetariana(boolean vegetariana) {
		this.vegetariana = vegetariana;
	}

	public boolean isDestacada() {
		return destacada;
	}

	public void setDestacada(boolean destacada) {
		this.destacada = destacada;
	}

	public LocalDate getFechaAlta() {
		return fechaAlta;
	}

	public void setFechaAlta(LocalDate fechaAlta) {
		this.fechaAlta = fechaAlta;
	}
}
