package co.edu.sena.bibliotecadigital.modelo;

import java.time.LocalDateTime;

/**
 * Lector registrado en la Biblioteca Digital (tabla {@code usuario}).
 *
 * <p>Nunca guarda la contraseña en texto plano: solo su resumen
 * ({@code claveHash}) y la sal con la que se calculó.</p>
 */
public class Usuario {

    private int idUsuario;
    private String nombre;
    private String correo;
    private String claveHash;
    private String claveSal;
    private LocalDateTime fechaRegistro;

    public Usuario() {
    }

    public Usuario(String nombre, String correo) {
        this.nombre = nombre;
        this.correo = correo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getClaveHash() {
        return claveHash;
    }

    public void setClaveHash(String claveHash) {
        this.claveHash = claveHash;
    }

    public String getClaveSal() {
        return claveSal;
    }

    public void setClaveSal(String claveSal) {
        this.claveSal = claveSal;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return String.format("%-4d %-25s %-30s %s", idUsuario, nombre, correo, fechaRegistro);
    }
}
