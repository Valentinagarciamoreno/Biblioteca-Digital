package co.edu.sena.bibliotecadigital.modelo;

import java.time.LocalDateTime;

/**
 * Lector registrado en la Biblioteca Digital (tabla {@code usuario}).
 * Hereda de {@link Persona} el id, el nombre y el email.
 *
 * <p>Nunca guarda la contraseña en texto plano: solo su resumen
 * ({@code claveHash}) y la sal con la que se calculó.</p>
 */
public class Usuario extends Persona {

    public static final String MEMBRESIA_BASICA = "Básica";
    public static final String MEMBRESIA_PREMIUM = "Premium";

    private String tipoMembresia;
    private int maxPrestamos;
    private String claveHash;
    private String claveSal;
    private LocalDateTime fechaRegistro;

    public Usuario() {
    }

    public Usuario(String nombre, String email, String tipoMembresia, int maxPrestamos) {
        super(nombre, email);
        this.tipoMembresia = tipoMembresia;
        this.maxPrestamos = maxPrestamos;
    }

    public String getTipoMembresia() {
        return tipoMembresia;
    }

    public void setTipoMembresia(String tipoMembresia) {
        this.tipoMembresia = tipoMembresia;
    }

    public int getMaxPrestamos() {
        return maxPrestamos;
    }

    public void setMaxPrestamos(int maxPrestamos) {
        this.maxPrestamos = maxPrestamos;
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
        return String.format("%-4d %-22s %-28s %-10s %d",
                getId(), getNombre(), getEmail(), tipoMembresia, maxPrestamos);
    }
}
