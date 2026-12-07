package co.edu.sena.bibliotecadigital.modelo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Libro del catálogo de la Biblioteca Digital (tabla {@code libro}).
 *
 * <p>Del diagrama de clases toma isbn, titulo, autor y estado, con los
 * métodos actualizarEstado() y validarDisponibilidad(). Además guarda los
 * colores de portada y la valoración que ya muestra el sitio web.</p>
 */
public class Libro {

    public static final String ESTADO_DISPONIBLE = "Disponible";
    public static final String ESTADO_PRESTADO = "Prestado";
    public static final String ESTADO_NO_DISPONIBLE = "No disponible";
    public static final List<String> ESTADOS_VALIDOS =
            List.of(ESTADO_DISPONIBLE, ESTADO_PRESTADO, ESTADO_NO_DISPONIBLE);

    private int idLibro;
    private String isbn;
    private String titulo;
    private String autor;
    private String estado = ESTADO_DISPONIBLE;
    private String colorPortadaA;
    private String colorPortadaB;
    private int valoracion;
    private LocalDateTime fechaRegistro;

    public Libro() {
    }

    public Libro(String isbn, String titulo, String autor, String colorPortadaA, String colorPortadaB,
            int valoracion) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.colorPortadaA = colorPortadaA;
        this.colorPortadaB = colorPortadaB;
        this.valoracion = valoracion;
    }

    /**
     * Cambia el estado del libro, solo a uno de los valores permitidos.
     *
     * @throws IllegalArgumentException si el estado no es válido
     */
    public void actualizarEstado(String nuevoEstado) {
        if (!ESTADOS_VALIDOS.contains(nuevoEstado)) {
            throw new IllegalArgumentException("Estado no válido: " + nuevoEstado);
        }
        this.estado = nuevoEstado;
    }

    /** Indica si el libro se puede leer o prestar en este momento. */
    public boolean validarDisponibilidad() {
        return ESTADO_DISPONIBLE.equals(estado);
    }

    public int getIdLibro() {
        return idLibro;
    }

    public void setIdLibro(int idLibro) {
        this.idLibro = idLibro;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getEstado() {
        return estado;
    }

    public String getColorPortadaA() {
        return colorPortadaA;
    }

    public void setColorPortadaA(String colorPortadaA) {
        this.colorPortadaA = colorPortadaA;
    }

    public String getColorPortadaB() {
        return colorPortadaB;
    }

    public void setColorPortadaB(String colorPortadaB) {
        this.colorPortadaB = colorPortadaB;
    }

    public int getValoracion() {
        return valoracion;
    }

    public void setValoracion(int valoracion) {
        this.valoracion = valoracion;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return String.format("%-4d %-28s %-24s %-14s %-17s %s",
                idLibro, titulo, autor, estado, isbn == null ? "-" : isbn, "*".repeat(valoracion));
    }
}
