package co.edu.sena.bibliotecadigital.dao;

import co.edu.sena.bibliotecadigital.modelo.Usuario;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones CRUD sobre la tabla {@code usuario}.
 */
public interface UsuarioDao {

    /** Registra un usuario nuevo; la clave llega en texto plano y se guarda cifrada. */
    Usuario insertar(Usuario usuario, String clave) throws SQLException;

    Optional<Usuario> buscarPorId(int idUsuario) throws SQLException;

    Optional<Usuario> buscarPorEmail(String email) throws SQLException;

    List<Usuario> listarTodos() throws SQLException;

    /** Cambia nombre, email, tipo de membresía y máximo de préstamos. @return {@code true} si el usuario existía */
    boolean actualizar(Usuario usuario) throws SQLException;

    /** Cambia la contraseña. @return {@code true} si el usuario existía */
    boolean cambiarClave(int idUsuario, String claveNueva) throws SQLException;

    /** @return {@code true} si existía un usuario con ese id y se borró */
    boolean eliminar(int idUsuario) throws SQLException;

    /** Comprueba email y contraseña, como lo hará la pantalla "Iniciar sesión". */
    Optional<Usuario> autenticar(String email, String clave) throws SQLException;
}
