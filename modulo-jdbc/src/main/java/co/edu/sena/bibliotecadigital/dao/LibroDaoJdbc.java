package co.edu.sena.bibliotecadigital.dao;

import co.edu.sena.bibliotecadigital.conexion.ConexionBD;
import co.edu.sena.bibliotecadigital.modelo.Libro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación de {@link LibroDao} con JDBC y MySQL.
 *
 * <p>Todas las consultas usan {@link PreparedStatement} para evitar
 * inyección SQL, y try-with-resources para cerrar siempre la conexión.</p>
 */
public class LibroDaoJdbc implements LibroDao {

    private static final String SQL_INSERTAR =
            "INSERT INTO libro (isbn, titulo, autor, estado, color_portada_a, color_portada_b, valoracion) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_SELECCIONAR =
            "SELECT id_libro, isbn, titulo, autor, estado, color_portada_a, color_portada_b, valoracion, "
            + "fecha_registro FROM libro";
    private static final String SQL_BUSCAR_POR_ID = SQL_SELECCIONAR + " WHERE id_libro = ?";
    private static final String SQL_LISTAR_TODOS = SQL_SELECCIONAR + " ORDER BY titulo";
    private static final String SQL_BUSCAR_POR_TEXTO =
            SQL_SELECCIONAR + " WHERE titulo LIKE ? OR autor LIKE ? OR isbn LIKE ? ORDER BY titulo";
    private static final String SQL_ACTUALIZAR =
            "UPDATE libro SET isbn = ?, titulo = ?, autor = ?, estado = ?, color_portada_a = ?, "
            + "color_portada_b = ?, valoracion = ? WHERE id_libro = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM libro WHERE id_libro = ?";

    @Override
    public Libro insertar(Libro libro) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(sentencia, libro);
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    libro.setIdLibro(llaves.getInt(1));
                }
            }
            return libro;
        }
    }

    @Override
    public Optional<Libro> buscarPorId(int idLibro) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
            sentencia.setInt(1, idLibro);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(convertirFila(resultado)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Libro> listarTodos() throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet resultado = sentencia.executeQuery()) {
            return convertirFilas(resultado);
        }
    }

    @Override
    public List<Libro> buscarPorTexto(String texto) throws SQLException {
        String patron = "%" + texto.trim() + "%";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_TEXTO)) {
            sentencia.setString(1, patron);
            sentencia.setString(2, patron);
            sentencia.setString(3, patron);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return convertirFilas(resultado);
            }
        }
    }

    @Override
    public boolean actualizar(Libro libro) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(sentencia, libro);
            sentencia.setInt(8, libro.getIdLibro());
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idLibro) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, idLibro);
            return sentencia.executeUpdate() > 0;
        }
    }

    /** Llena los 7 primeros parámetros, comunes a INSERT y UPDATE. */
    private void asignarParametros(PreparedStatement sentencia, Libro libro) throws SQLException {
        if (libro.getIsbn() == null || libro.getIsbn().isBlank()) {
            sentencia.setNull(1, Types.VARCHAR);
        } else {
            sentencia.setString(1, libro.getIsbn());
        }
        sentencia.setString(2, libro.getTitulo());
        sentencia.setString(3, libro.getAutor());
        sentencia.setString(4, libro.getEstado());
        sentencia.setString(5, libro.getColorPortadaA());
        sentencia.setString(6, libro.getColorPortadaB());
        sentencia.setInt(7, libro.getValoracion());
    }

    private List<Libro> convertirFilas(ResultSet resultado) throws SQLException {
        List<Libro> libros = new ArrayList<>();
        while (resultado.next()) {
            libros.add(convertirFila(resultado));
        }
        return libros;
    }

    private Libro convertirFila(ResultSet resultado) throws SQLException {
        Libro libro = new Libro();
        libro.setIdLibro(resultado.getInt("id_libro"));
        libro.setIsbn(resultado.getString("isbn"));
        libro.setTitulo(resultado.getString("titulo"));
        libro.setAutor(resultado.getString("autor"));
        libro.actualizarEstado(resultado.getString("estado"));
        libro.setColorPortadaA(resultado.getString("color_portada_a"));
        libro.setColorPortadaB(resultado.getString("color_portada_b"));
        libro.setValoracion(resultado.getInt("valoracion"));
        Timestamp fecha = resultado.getTimestamp("fecha_registro");
        libro.setFechaRegistro(fecha == null ? null : fecha.toLocalDateTime());
        return libro;
    }
}
