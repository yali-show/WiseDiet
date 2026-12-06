package es.unex.mdai.recetas.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "recetas")
public class Receta {

	private static int umbralRapida = 30;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String nombre;

	@Column(nullable = false, length = 500)
	private String descripcion;

	@Column(nullable = false, length = 500)
	private String ingredientes;

	@Column(nullable = false)
	private int minutosPreparacion;

	@Column(nullable = false)
	private int kcalPorRacion;

	@Column(nullable = false)
	private boolean vegetariana;

	@Column(nullable = false)
	private boolean destacada;

	@Column(nullable = false)
	private LocalDate fechaAlta;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Dificultad dificultad;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "categoria_id", nullable = false)
	private Categoria categoria;

	@OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Valoracion> valoraciones = new ArrayList<>();

	public Receta() {
	}

	public Receta(String nombre, String descripcion, String ingredientes,
			int minutosPreparacion, int kcalPorRacion, boolean vegetariana,
			boolean destacada, LocalDate fechaAlta, Dificultad dificultad, Categoria categoria) {
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.ingredientes = ingredientes;
		this.minutosPreparacion = minutosPreparacion;
		this.kcalPorRacion = kcalPorRacion;
		this.vegetariana = vegetariana;
		this.destacada = destacada;
		this.fechaAlta = fechaAlta;
		this.dificultad = dificultad;
		this.categoria = categoria;
	}

	public static void setUmbralRapida(int umbral) {
		umbralRapida = umbral;
	}

	public static int getUmbralRapida() {
		return umbralRapida;
	}

	@Transient
	public boolean isRapida() {
		return minutosPreparacion <= umbralRapida;
	}

	public void addValoracion(Valoracion valoracion) {
		valoraciones.add(valoracion);
		valoracion.setReceta(this);
	}

	public void removeValoracion(Valoracion valoracion) {
		valoraciones.remove(valoracion);
		valoracion.setReceta(null);
	}

	public Long getId() {
		return id;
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

	public Dificultad getDificultad() {
		return dificultad;
	}

	public void setDificultad(Dificultad dificultad) {
		this.dificultad = dificultad;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public List<Valoracion> getValoraciones() {
		return valoraciones;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Receta other)) {
			return false;
		}
		return id != null && id.equals(other.id);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
