package co.edu.sena.bibliotecadigital.modelo;

/**
 * Clase abstracta raíz de los actores del sistema, según el diagrama de
 * clases: guarda la identidad común (id, nombre, email). No se instancia
 * directamente; se usan sus subclases, como {@link Usuario}.
 */
public abstract class Persona {

    private int id;
    private String nombre;
    private String email;

    protected Persona() {
    }

    protected Persona(String nombre, String email) {
        this.nombre = nombre;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
