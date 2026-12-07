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
            "INSERT INTO usuario (nombre, correo, clave_hash, clave_sal) VALUES (?, ?, ?, ?)";
    private static final String SQL_SELECCIONAR =
            "SELECT id_usuario, nombre, correo, clave_hash, clave_sal, fecha_registro FROM usuario";
    private static final String SQL_BUSCAR_POR_ID = SQL_SELECCIONAR + " WHERE id_usuario = ?";
    private static final String SQL_BUSCAR_POR_CORREO = SQL_SELECCIONAR + " WHERE correo = ?";
    private static final String SQL_LISTAR_TODOS = SQL_SELECCIONAR + " ORDER BY nombre";
    private static final String SQL_ACTUALIZAR =
            "UPDATE usuario SET nombre = ?, correo = ? WHERE id_usuario = ?";
    private static final String SQL_CAMBIAR_CLAVE =
            "UPDATE usuario SET clave_hash = ?, clave_sal = ? WHERE id_usuario = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM usuario WHERE id_usuario = ?";

    @Override
    public Usuario insertar(Usuario usuario, String clave) throws SQLException {
        String sal = CifradoClave.generarSal();
        String hash = CifradoClave.calcularHash(clave, sal);
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, normalizarCorreo(usuario.getCorreo()));
            sentencia.setString(3, hash);
            sentencia.setString(4, sal);
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    usuario.setIdUsuario(llaves.getInt(1));
                }
            }
            usuario.setCorreo(normalizarCorreo(usuario.getCorreo()));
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
    public Optional<Usuario> buscarPorCorreo(String correo) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_CORREO)) {
            sentencia.setString(1, normalizarCorreo(correo));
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
            sentencia.setString(2, normalizarCorreo(usuario.getCorreo()));
            sentencia.setInt(3, usuario.getIdUsuario());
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
    public Optional<Usuario> autenticar(String correo, String clave) throws SQLException {
        return buscarPorCorreo(correo)
                .filter(usuario -> CifradoClave.verificar(clave, usuario.getClaveSal(), usuario.getClaveHash()));
    }

    private Optional<Usuario> buscarUno(PreparedStatement sentencia) throws SQLException {
        try (ResultSet resultado = sentencia.executeQuery()) {
            return resultado.next() ? Optional.of(convertirFila(resultado)) : Optional.empty();
        }
    }

    private Usuario convertirFila(ResultSet resultado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(resultado.getInt("id_usuario"));
        usuario.setNombre(resultado.getString("nombre"));
        usuario.setCorreo(resultado.getString("correo"));
        usuario.setClaveHash(resultado.getString("clave_hash"));
        usuario.setClaveSal(resultado.getString("clave_sal"));
        Timestamp fecha = resultado.getTimestamp("fecha_registro");
        usuario.setFechaRegistro(fecha == null ? null : fecha.toLocalDateTime());
        return usuario;
    }

    /** Los correos se guardan en minúsculas y sin espacios para que no se repitan. */
    private String normalizarCorreo(String correo) {
        return correo == null ? null : correo.trim().toLowerCase();
    }
}
