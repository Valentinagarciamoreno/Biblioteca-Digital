package co.edu.sena.bibliotecadigital.vista;

import co.edu.sena.bibliotecadigital.dao.UsuarioDao;
import co.edu.sena.bibliotecadigital.modelo.Usuario;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

/**
 * Menú de consola para administrar los usuarios (lectores registrados).
 */
public class MenuUsuarios {

    private static final List<String> TIPOS_MEMBRESIA = List.of(Usuario.MEMBRESIA_BASICA, Usuario.MEMBRESIA_PREMIUM);
    private static final int MAXIMO_PRESTAMOS_PERMITIDO = 20;

    private final UsuarioDao usuarioDao;
    private final LectorConsola lector;

    public MenuUsuarios(UsuarioDao usuarioDao, LectorConsola lector) {
        this.usuarioDao = usuarioDao;
        this.lector = lector;
    }

    public void mostrar() {
        int opcion;
        do {
            System.out.println();
            System.out.println("===== USUARIOS =====");
            System.out.println("1. Registrar usuario");
            System.out.println("2. Listar todos los usuarios");
            System.out.println("3. Consultar usuario por id");
            System.out.println("4. Consultar usuario por email");
            System.out.println("5. Actualizar datos del usuario");
            System.out.println("6. Cambiar contraseña");
            System.out.println("7. Eliminar usuario");
            System.out.println("8. Probar inicio de sesión");
            System.out.println("0. Volver");
            opcion = lector.leerEntero("Opción: ");
            try {
                ejecutarOpcion(opcion);
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Ya existe un usuario registrado con ese email.");
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void ejecutarOpcion(int opcion) throws SQLException {
        switch (opcion) {
            case 1 -> registrarUsuario();
            case 2 -> imprimirUsuarios(usuarioDao.listarTodos());
            case 3 -> imprimirResultado(usuarioDao.buscarPorId(lector.leerEntero("Id del usuario: ")));
            case 4 -> imprimirResultado(usuarioDao.buscarPorEmail(lector.leerEmail("Email", null)));
            case 5 -> actualizarUsuario();
            case 6 -> cambiarClave();
            case 7 -> eliminarUsuario();
            case 8 -> probarInicioSesion();
            case 0 -> { }
            default -> System.out.println("Opción no válida.");
        }
    }

    private void registrarUsuario() throws SQLException {
        String nombre = lector.leerTextoObligatorio("Nombre", null, 100);
        String email = lector.leerEmail("Email", null);
        String tipoMembresia = lector.leerOpcion("Tipo de membresía", TIPOS_MEMBRESIA, null);
        int maxPrestamos = lector.leerEnteroEnRango("Máximo de préstamos (0-" + MAXIMO_PRESTAMOS_PERMITIDO + ")",
                0, MAXIMO_PRESTAMOS_PERMITIDO, null);
        String clave = lector.leerClave("Contraseña (mínimo " + LectorConsola.LONGITUD_MINIMA_CLAVE + "): ");
        String confirmacion = lector.leerTexto("Repite la contraseña: ");
        if (!clave.equals(confirmacion)) {
            System.out.println("Las contraseñas no coinciden. No se registró el usuario.");
            return;
        }
        Usuario usuario = usuarioDao.insertar(new Usuario(nombre, email, tipoMembresia, maxPrestamos), clave);
        System.out.println("Usuario registrado con id " + usuario.getId() + ".");
    }

    private void actualizarUsuario() throws SQLException {
        Optional<Usuario> encontrado = buscarUsuario("Id del usuario a actualizar: ");
        if (encontrado.isEmpty()) {
            return;
        }
        Usuario usuario = encontrado.get();
        System.out.println("Deja el campo vacío para conservar el valor entre corchetes.");
        usuario.setNombre(lector.leerTextoObligatorio("Nombre", usuario.getNombre(), 100));
        usuario.setEmail(lector.leerEmail("Email", usuario.getEmail()));
        usuario.setTipoMembresia(lector.leerOpcion("Tipo de membresía", TIPOS_MEMBRESIA, usuario.getTipoMembresia()));
        usuario.setMaxPrestamos(lector.leerEnteroEnRango("Máximo de préstamos", 0, MAXIMO_PRESTAMOS_PERMITIDO,
                usuario.getMaxPrestamos()));
        System.out.println(usuarioDao.actualizar(usuario) ? "Usuario actualizado." : "No se pudo actualizar.");
    }

    private void cambiarClave() throws SQLException {
        Optional<Usuario> usuario = buscarUsuario("Id del usuario: ");
        if (usuario.isEmpty()) {
            return;
        }
        String claveNueva = lector.leerClave("Contraseña nueva: ");
        System.out.println(usuarioDao.cambiarClave(usuario.get().getId(), claveNueva)
                ? "Contraseña actualizada." : "No se pudo cambiar la contraseña.");
    }

    private void eliminarUsuario() throws SQLException {
        Optional<Usuario> usuario = buscarUsuario("Id del usuario a eliminar: ");
        if (usuario.isEmpty()) {
            return;
        }
        if (!lector.confirmar("¿Eliminar a " + usuario.get().getNombre() + "?")) {
            System.out.println("Operación cancelada.");
            return;
        }
        System.out.println(usuarioDao.eliminar(usuario.get().getId()) ? "Usuario eliminado." : "No se pudo eliminar.");
    }

    private void probarInicioSesion() throws SQLException {
        String email = lector.leerEmail("Email", null);
        String clave = lector.leerTexto("Contraseña: ");
        Optional<Usuario> usuario = usuarioDao.autenticar(email, clave);
        System.out.println(usuario.isPresent()
                ? "Bienvenido(a), " + usuario.get().getNombre() + "."
                : "Email o contraseña incorrectos.");
    }

    /** Pide un id y avisa si no existe. */
    private Optional<Usuario> buscarUsuario(String mensaje) throws SQLException {
        int idUsuario = lector.leerEntero(mensaje);
        Optional<Usuario> usuario = usuarioDao.buscarPorId(idUsuario);
        if (usuario.isEmpty()) {
            System.out.println("No existe un usuario con id " + idUsuario + ".");
        }
        return usuario;
    }

    private void imprimirResultado(Optional<Usuario> usuario) {
        if (usuario.isPresent()) {
            imprimirUsuarios(List.of(usuario.get()));
        } else {
            System.out.println("No se encontró el usuario.");
        }
    }

    private void imprimirUsuarios(List<Usuario> usuarios) {
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios registrados.");
            return;
        }
        System.out.printf("%-4s %-22s %-28s %-10s %s%n", "ID", "NOMBRE", "EMAIL", "MEMBRESÍA", "MÁX. PRÉSTAMOS");
        usuarios.forEach(System.out::println);
        System.out.println("Total: " + usuarios.size());
    }
}
