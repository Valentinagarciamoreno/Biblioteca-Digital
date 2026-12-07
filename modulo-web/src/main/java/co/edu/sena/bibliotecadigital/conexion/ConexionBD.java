package co.edu.sena.bibliotecadigital.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Entrega conexiones JDBC a la base de datos MySQL "biblioteca_digital".
 *
 * <p>Los datos de conexión (URL, usuario y clave) se leen del archivo
 * {@code db.properties} para no escribirlos dentro del código.</p>
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "/db.properties";

    private static final Properties CONFIGURACION = cargarConfiguracion();

    private ConexionBD() {
        // Clase de utilidad: no se crean objetos de ella.
    }

    /**
     * Abre una conexión nueva. Quien la pide debe cerrarla, idealmente con
     * try-with-resources.
     *
     * @return conexión abierta a la base de datos
     * @throws SQLException si MySQL no está encendido o los datos son incorrectos
     */
    public static Connection obtenerConexion() throws SQLException {
        cargarControlador();
        return DriverManager.getConnection(
                CONFIGURACION.getProperty("url"),
                CONFIGURACION.getProperty("usuario"),
                CONFIGURACION.getProperty("clave", ""));
    }

    /**
     * En un servidor web (Tomcat) el controlador viaja dentro del WAR y
     * DriverManager no lo descubre solo, así que se carga de forma explícita.
     */
    private static void cargarControlador() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el controlador JDBC de MySQL", e);
        }
    }

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró el archivo " + ARCHIVO_CONFIGURACION);
            }
            propiedades.load(entrada);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO_CONFIGURACION, e);
        }
        return propiedades;
    }
}
