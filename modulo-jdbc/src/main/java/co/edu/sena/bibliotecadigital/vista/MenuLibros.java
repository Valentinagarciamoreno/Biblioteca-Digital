package co.edu.sena.bibliotecadigital.vista;

import co.edu.sena.bibliotecadigital.dao.LibroDao;
import co.edu.sena.bibliotecadigital.modelo.Libro;
import java.sql.SQLException;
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
            System.out.println("4. Buscar por título o autor");
            System.out.println("5. Actualizar libro");
            System.out.println("6. Eliminar libro");
            System.out.println("0. Volver");
            opcion = lector.leerEntero("Opción: ");
            try {
                ejecutarOpcion(opcion);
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
            case 6 -> eliminarLibro();
            case 0 -> { }
            default -> System.out.println("Opción no válida.");
        }
    }

    private void registrarLibro() throws SQLException {
        String titulo = lector.leerTextoObligatorio("Título", null, 150);
        String autor = lector.leerTextoObligatorio("Autor", null, 100);
        String colorPortadaA = lector.leerColor("Color de portada A (#RRGGBB)", null);
        String colorPortadaB = lector.leerColor("Color de portada B (#RRGGBB)", null);
        int valoracion = lector.leerValoracion("Valoración (1-5)", null);

        Libro libro = libroDao.insertar(new Libro(titulo, autor, colorPortadaA, colorPortadaB, valoracion));
        System.out.println("Libro registrado con id " + libro.getIdLibro() + ".");
    }

    private void consultarLibro() throws SQLException {
        int idLibro = lector.leerEntero("Id del libro: ");
        Optional<Libro> libro = libroDao.buscarPorId(idLibro);
        if (libro.isPresent()) {
            imprimirLibros(List.of(libro.get()));
        } else {
            System.out.println("No existe un libro con id " + idLibro + ".");
        }
    }

    private void actualizarLibro() throws SQLException {
        int idLibro = lector.leerEntero("Id del libro a actualizar: ");
        Optional<Libro> encontrado = libroDao.buscarPorId(idLibro);
        if (encontrado.isEmpty()) {
            System.out.println("No existe un libro con id " + idLibro + ".");
            return;
        }
        Libro libro = encontrado.get();
        System.out.println("Deja el campo vacío para conservar el valor entre corchetes.");
        libro.setTitulo(lector.leerTextoObligatorio("Título", libro.getTitulo(), 150));
        libro.setAutor(lector.leerTextoObligatorio("Autor", libro.getAutor(), 100));
        libro.setColorPortadaA(lector.leerColor("Color de portada A", libro.getColorPortadaA()));
        libro.setColorPortadaB(lector.leerColor("Color de portada B", libro.getColorPortadaB()));
        libro.setValoracion(lector.leerValoracion("Valoración (1-5)", libro.getValoracion()));

        if (libroDao.actualizar(libro)) {
            System.out.println("Libro actualizado.");
        } else {
            System.out.println("El libro ya no existe; no se actualizó.");
        }
    }

    private void eliminarLibro() throws SQLException {
        int idLibro = lector.leerEntero("Id del libro a eliminar: ");
        Optional<Libro> libro = libroDao.buscarPorId(idLibro);
        if (libro.isEmpty()) {
            System.out.println("No existe un libro con id " + idLibro + ".");
            return;
        }
        if (!lector.confirmar("¿Eliminar \"" + libro.get().getTitulo() + "\"?")) {
            System.out.println("Operación cancelada.");
            return;
        }
        System.out.println(libroDao.eliminar(idLibro) ? "Libro eliminado." : "No se pudo eliminar.");
    }

    private void imprimirLibros(List<Libro> libros) {
        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros.");
            return;
        }
        System.out.printf("%-4s %-30s %-25s %s%n", "ID", "TÍTULO", "AUTOR", "VALORACIÓN  PORTADA");
        libros.forEach(System.out::println);
        System.out.println("Total: " + libros.size());
    }
}
