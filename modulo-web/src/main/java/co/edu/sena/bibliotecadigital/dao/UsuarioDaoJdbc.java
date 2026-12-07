package co.edu.sena.bibliotecadigital.dao;

import co.edu.sena.bibliotecadigital.conexion.ConexionBD;
import co.edu.sena.bibliotecadigital.modelo.Usuario;
import co.edu.sena.bibliotecadigital.util.CifradoClave;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación de {@link UsuarioDao} con JDBC y MySQL.
 */
public class UsuarioDaoJdbc implements UsuarioDao {

    private static final String SQL_INSERTAR =
            "INSERT INTO usuario (nombre, email, tipo_membresia, max_prestamos, clave_hash, clave_sal) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_SELECCIONAR =
            "SELECT id_usuario, nombre, email, tipo_membresia, max_prestamos, clave_hash, clave_sal, "
            + "fecha_registro FROM usuario";
    private static final String SQL_BUSCAR_POR_ID = SQL_SELECCIONAR + " WHERE id_usuario = ?";
    private static final String SQL_BUSCAR_POR_EMAIL = SQL_SELECCIONAR + " WHERE email = ?";
    private static final String SQL_LISTAR_TODOS = SQL_SELECCIONAR + " ORDER BY nombre";
    private static final String SQL_ACTUALIZAR =
            "UPDATE usuario SET nombre = ?, email = ?, tipo_membresia = ?, max_prestamos = ? WHERE id_usuario = ?";
    private static final String SQL_CAMBIAR_CLAVE =
            "UPDATE usuario SET clave_hash = ?, clave_sal = ? WHERE id_usuario = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM usuario WHERE id_usuario = ?";

    @Override
    public Usuario insertar(Usuario usuario, String clave) throws SQLException {
        String sal = CifradoClave.generarSal();
        String hash = CifradoClave.calcularHash(clave, sal);
        usuario.setEmail(normalizarEmail(usuario.getEmail()));
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getEmail());
            sentencia.setString(3, usuario.getTipoMembresia());
            sentencia.setInt(4, usuario.getMaxPrestamos());
            sentencia.setString(5, hash);
            sentencia.setString(6, sal);
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    usuario.setId(llaves.getInt(1));
                }
            }
            usuario.setClaveHash(hash);
            usuario.setClaveSal(sal);
            return usuario;
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int idUsuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
            sentencia.setInt(1, idUsuario);
            return buscarUno(sentencia);
        }
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_EMAIL)) {
            sentencia.setString(1, normalizarEmail(email));
            return buscarUno(sentencia);
        }
    }

    @Override
    public List<Usuario> listarTodos() throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet resultado = sentencia.executeQuery()) {
            List<Usuario> usuarios = new ArrayList<>();
            while (resultado.next()) {
                usuarios.add(convertirFila(resultado));
            }
            return usuarios;
        }
    }

    @Override
    public boolean actualizar(Usuario usuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, normalizarEmail(usuario.getEmail()));
            sentencia.setString(3, usuario.getTipoMembresia());
            sentencia.setInt(4, usuario.getMaxPrestamos());
            sentencia.setInt(5, usuario.getId());
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean cambiarClave(int idUsuario, String claveNueva) throws SQLException {
        String sal = CifradoClave.generarSal();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_CAMBIAR_CLAVE)) {
            sentencia.setString(1, CifradoClave.calcularHash(claveNueva, sal));
            sentencia.setString(2, sal);
            sentencia.setInt(3, idUsuario);
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idUsuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, idUsuario);
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Usuario> autenticar(String email, String clave) throws SQLException {
        return buscarPorEmail(email)
                .filter(usuario -> CifradoClave.verificar(clave, usuario.getClaveSal(), usuario.getClaveHash()));
    }

    private Optional<Usuario> buscarUno(PreparedStatement sentencia) throws SQLException {
        try (ResultSet resultado = sentencia.executeQuery()) {
            return resultado.next() ? Optional.of(convertirFila(resultado)) : Optional.empty();
        }
    }

    private Usuario convertirFila(ResultSet resultado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(resultado.getInt("id_usuario"));
        usuario.setNombre(resultado.getString("nombre"));
        usuario.setEmail(resultado.getString("email"));
        usuario.setTipoMembresia(resultado.getString("tipo_membresia"));
        usuario.setMaxPrestamos(resultado.getInt("max_prestamos"));
        usuario.setClaveHash(resultado.getString("clave_hash"));
        usuario.setClaveSal(resultado.getString("clave_sal"));
        Timestamp fecha = resultado.getTimestamp("fecha_registro");
        usuario.setFechaRegistro(fecha == null ? null : fecha.toLocalDateTime());
        return usuario;
    }

    /** Los emails se guardan en minúsculas y sin espacios para que no se repitan. */
    private String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
