package co.edu.sena.bibliotecadigital.vista;

import co.edu.sena.bibliotecadigital.dao.LibroDao;
import co.edu.sena.bibliotecadigital.modelo.Libro;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

/**
 * Menú de consola para administrar el catálogo de libros.
 */
public class MenuLibros {

    private final LibroDao libroDao;
    private final LectorConsola lector;

    public MenuLibros(LibroDao libroDao, LectorConsola lector) {
        this.libroDao = libroDao;
        this.lector = lector;
    }

    public void mostrar() {
        int opcion;
        do {
            System.out.println();
            System.out.println("===== LIBROS =====");
            System.out.println("1. Registrar libro");
            System.out.println("2. Listar todos los libros");
            System.out.println("3. Consultar libro por id");
            System.out.println("4. Buscar por título, autor o ISBN");
            System.out.println("5. Actualizar libro");
            System.out.println("6. Cambiar estado del libro");
            System.out.println("7. Eliminar libro");
            System.out.println("0. Volver");
            opcion = lector.leerEntero("Opción: ");
            try {
                ejecutarOpcion(opcion);
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Ya existe un libro registrado con ese ISBN.");
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void ejecutarOpcion(int opcion) throws SQLException {
        switch (opcion) {
            case 1 -> registrarLibro();
            case 2 -> imprimirLibros(libroDao.listarTodos());
            case 3 -> consultarLibro();
            case 4 -> imprimirLibros(libroDao.buscarPorTexto(lector.leerTexto("Texto a buscar: ")));
            case 5 -> actualizarLibro();
            case 6 -> cambiarEstado();
            case 7 -> eliminarLibro();
            case 0 -> { }
            default -> System.out.println("Opción no válida.");
        }
    }

    private void registrarLibro() throws SQLException {
        String isbn = lector.leerIsbn("ISBN (opcional, Enter para omitir)", null);
        String titulo = lector.leerTextoObligatorio("Título", null, 150);
        String autor = lector.leerTextoObligatorio("Autor", null, 100);
        String colorPortadaA = lector.leerColor("Color de portada A (#RRGGBB)", null);
        String colorPortadaB = lector.leerColor("Color de portada B (#RRGGBB)", null);
        int valoracion = lector.leerEnteroEnRango("Valoración (1-5)", 1, 5, null);

        Libro libro = libroDao.insertar(new Libro(isbn, titulo, autor, colorPortadaA, colorPortadaB, valoracion));
        System.out.println("Libro registrado con id " + libro.getIdLibro() + " y estado " + libro.getEstado() + ".");
    }

    private void consultarLibro() throws SQLException {
        Optional<Libro> libro = buscarLibro("Id del libro: ");
        if (libro.isPresent()) {
            imprimirLibros(List.of(libro.get()));
            System.out.println(libro.get().validarDisponibilidad()
                    ? "El libro está disponible para leer."
                    : "El libro no está disponible en este momento.");
        }
    }

    private void actualizarLibro() throws SQLException {
        Optional<Libro> encontrado = buscarLibro("Id del libro a actualizar: ");
        if (encontrado.isEmpty()) {
            return;
        }
        Libro libro = encontrado.get();
        System.out.println("Deja el campo vacío para conservar el valor entre corchetes.");
        libro.setIsbn(lector.leerIsbn("ISBN", libro.getIsbn()));
        libro.setTitulo(lector.leerTextoObligatorio("Título", libro.getTitulo(), 150));
        libro.setAutor(lector.leerTextoObligatorio("Autor", libro.getAutor(), 100));
        libro.setColorPortadaA(lector.leerColor("Color de portada A", libro.getColorPortadaA()));
        libro.setColorPortadaB(lector.leerColor("Color de portada B", libro.getColorPortadaB()));
        libro.setValoracion(lector.leerEnteroEnRango("Valoración (1-5)", 1, 5, libro.getValoracion()));

        System.out.println(libroDao.actualizar(libro) ? "Libro actualizado." : "El libro ya no existe; no se actualizó.");
    }

    private void cambiarEstado() throws SQLException {
        Optional<Libro> encontrado = buscarLibro("Id del libro: ");
        if (encontrado.isEmpty()) {
            return;
        }
        Libro libro = encontrado.get();
        libro.actualizarEstado(lector.leerOpcion("Nuevo estado", Libro.ESTADOS_VALIDOS, libro.getEstado()));
        System.out.println(libroDao.actualizar(libro)
                ? "Estado actualizado a " + libro.getEstado() + "." : "No se pudo actualizar el estado.");
    }

    private void eliminarLibro() throws SQLException {
        Optional<Libro> libro = buscarLibro("Id del libro a eliminar: ");
        if (libro.isEmpty()) {
            return;
        }
        if (!lector.confirmar("¿Eliminar \"" + libro.get().getTitulo() + "\"?")) {
            System.out.println("Operación cancelada.");
            return;
        }
        System.out.println(libroDao.eliminar(libro.get().getIdLibro()) ? "Libro eliminado." : "No se pudo eliminar.");
    }

    /** Pide un id y avisa si no existe. */
    private Optional<Libro> buscarLibro(String mensaje) throws SQLException {
        int idLibro = lector.leerEntero(mensaje);
        Optional<Libro> libro = libroDao.buscarPorId(idLibro);
        if (libro.isEmpty()) {
            System.out.println("No existe un libro con id " + idLibro + ".");
        }
        return libro;
    }

    private void imprimirLibros(List<Libro> libros) {
        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros.");
            return;
        }
        System.out.printf("%-4s %-28s %-24s %-14s %-17s %s%n", "ID", "TÍTULO", "AUTOR", "ESTADO", "ISBN", "VALORACIÓN");
        libros.forEach(System.out::println);
        System.out.println("Total: " + libros.size());
    }
}
