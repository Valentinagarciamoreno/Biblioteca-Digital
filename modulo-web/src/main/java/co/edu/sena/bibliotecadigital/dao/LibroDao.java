package co.edu.sena.bibliotecadigital.dao;

import co.edu.sena.bibliotecadigital.modelo.Libro;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones CRUD sobre la tabla {@code libro}.
 */
public interface LibroDao {

    /** Guarda un libro nuevo y le asigna el id generado por la base de datos. */
    Libro insertar(Libro libro) throws SQLException;

    Optional<Libro> buscarPorId(int idLibro) throws SQLException;

    List<Libro> listarTodos() throws SQLException;

    /** Busca libros cuyo título, autor o ISBN contengan el texto (sin importar mayúsculas). */
    List<Libro> buscarPorTexto(String texto) throws SQLException;

    /** @return {@code true} si existía un libro con ese id y se modificó */
    boolean actualizar(Libro libro) throws SQLException;

    /** @return {@code true} si existía un libro con ese id y se borró */
    boolean eliminar(int idLibro) throws SQLException;
}
