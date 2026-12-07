package co.edu.sena.bibliotecadigital.modelo;

import java.time.LocalDateTime;

/**
 * Libro del catálogo de la Biblioteca Digital (tabla {@code libro}).
 */
public class Libro {

    private int idLibro;
    private String titulo;
    private String autor;
    private String colorPortadaA;
    private String colorPortadaB;
    private int valoracion;
    private LocalDateTime fechaRegistro;

    public Libro() {
    }

    public Libro(String titulo, String autor, String colorPortadaA, String colorPortadaB, int valoracion) {
        this.titulo = titulo;
        this.autor = autor;
        this.colorPortadaA = colorPortadaA;
        this.colorPortadaB = colorPortadaB;
        this.valoracion = valoracion;
    }

    public int getIdLibro() {
        return idLibro;
    }

    public void setIdLibro(int idLibro) {
        this.idLibro = idLibro;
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
        return String.format("%-4d %-30s %-25s %s  %s/%s",
                idLibro, titulo, autor, "*".repeat(valoracion), colorPortadaA, colorPortadaB);
    }
}
