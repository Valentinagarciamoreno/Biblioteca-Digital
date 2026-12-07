package co.edu.sena.bibliotecadigital;

import co.edu.sena.bibliotecadigital.conexion.ConexionBD;
import co.edu.sena.bibliotecadigital.dao.LibroDaoJdbc;
import co.edu.sena.bibliotecadigital.dao.UsuarioDaoJdbc;
import co.edu.sena.bibliotecadigital.vista.LectorConsola;
import co.edu.sena.bibliotecadigital.vista.MenuLibros;
import co.edu.sena.bibliotecadigital.vista.MenuUsuarios;
import java.nio.charset.Charset;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Punto de entrada del módulo de administración de la Biblioteca Digital.
 *
 * <p>Evidencia GA7-220501096-AA2-EV01: CRUD de libros y usuarios con JDBC.</p>
 */
public class Aplicacion {

    public static void main(String[] args) {
        if (!probarConexion()) {
            return;
        }
        // Se lee el teclado con la misma codificación de la consola para que
        // las tildes y la ñ se guarden bien en la base de datos.
        Charset codificacion = System.console() != null ? System.console().charset() : Charset.defaultCharset();
        Scanner escaner = new Scanner(System.in, codificacion);
        LectorConsola lector = new LectorConsola(escaner);
        MenuLibros menuLibros = new MenuLibros(new LibroDaoJdbc(), lector);
        MenuUsuarios menuUsuarios = new MenuUsuarios(new UsuarioDaoJdbc(), lector);

        int opcion;
        do {
            System.out.println();
            System.out.println("===== BIBLIOTECA DIGITAL - ADMINISTRACIÓN =====");
            System.out.println("1. Libros");
            System.out.println("2. Usuarios");
            System.out.println("0. Salir");
            opcion = lector.leerEntero("Opción: ");
            switch (opcion) {
                case 1 -> menuLibros.mostrar();
                case 2 -> menuUsuarios.mostrar();
                case 0 -> System.out.println("Hasta pronto.");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    private static boolean probarConexion() {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            System.out.println("Conectado a " + conexion.getMetaData().getURL().split("\\?")[0]);
            return true;
        } catch (SQLException e) {
            System.out.println("No se pudo conectar a MySQL: " + e.getMessage());
            System.out.println("Revisa que MySQL esté encendido, que ejecutaste sql/biblioteca_digital.sql "
                    + "y los datos de src/main/resources/db.properties.");
            return false;
        }
    }
}
