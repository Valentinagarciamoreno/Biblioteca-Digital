package co.edu.sena.bibliotecadigital.controlador;

import co.edu.sena.bibliotecadigital.dao.UsuarioDao;
import co.edu.sena.bibliotecadigital.dao.UsuarioDaoJdbc;
import co.edu.sena.bibliotecadigital.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Controlador de usuarios (CRUD).
 *
 * <p>Registrarse es público ({@code accion=nuevo} y el POST de un usuario nuevo).
 * Listar, editar y eliminar usuarios exige haber iniciado sesión.</p>
 */
@WebServlet("/usuarios")
public class UsuarioServlet extends ServletBase {

    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final int CLAVE_MINIMA = 6;

    private final UsuarioDao usuarioDao = new UsuarioDaoJdbc();

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = limpiar(peticion.getParameter("accion"));
        try {
            if ("nuevo".equals(accion)) {
                peticion.setAttribute("usuario", usuarioPorDefecto());
                mostrar(peticion, respuesta, "usuario-formulario");
            } else if (exigirSesion(peticion, respuesta)) {
                if ("editar".equals(accion)) {
                    editar(peticion, respuesta);
                } else {
                    peticion.setAttribute("usuarios", usuarioDao.listarTodos());
                    publicarMensajes(peticion);
                    mostrar(peticion, respuesta, "usuarios");
                }
            }
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar la base de datos", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = limpiar(peticion.getParameter("accion"));
        try {
            if ("guardar".equals(accion)) {
                boolean esNuevo = aEntero(peticion.getParameter("id"), 0) == 0;
                if (esNuevo || exigirSesion(peticion, respuesta)) {
                    guardar(peticion, respuesta, esNuevo);
                }
            } else if ("eliminar".equals(accion)) {
                if (exigirSesion(peticion, respuesta)) {
                    eliminar(peticion, respuesta);
                }
            } else {
                respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida");
            }
        } catch (SQLException e) {
            throw new ServletException("No se pudo guardar en la base de datos", e);
        }
    }

    private void editar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Optional<Usuario> usuario = usuarioDao.buscarPorId(aEntero(peticion.getParameter("id"), 0));
        if (usuario.isEmpty()) {
            recordarError(peticion, "Ese usuario no existe.");
            respuesta.sendRedirect(peticion.getContextPath() + "/usuarios");
            return;
        }
        peticion.setAttribute("usuario", usuario.get());
        mostrar(peticion, respuesta, "usuario-formulario");
    }

    private void guardar(HttpServletRequest peticion, HttpServletResponse respuesta, boolean esNuevo)
            throws SQLException, ServletException, IOException {
        Usuario usuario = usuarioPorDefecto();
        usuario.setId(aEntero(peticion.getParameter("id"), 0));
        usuario.setNombre(limpiar(peticion.getParameter("nombre")));
        usuario.setEmail(limpiar(peticion.getParameter("email")).toLowerCase());
        usuario.setTipoMembresia(limpiar(peticion.getParameter("tipoMembresia")));
        usuario.setMaxPrestamos(aEntero(peticion.getParameter("maxPrestamos"), -1));
        String clave = peticion.getParameter("clave") == null ? "" : peticion.getParameter("clave");

        List<String> errores = validar(usuario, clave, esNuevo, peticion);
        if (errores.isEmpty()) {
            try {
                if (esNuevo) {
                    usuarioDao.insertar(usuario, clave);
                    iniciarSesion(peticion, usuario);
                    recordarMensaje(peticion, "¡Bienvenido, " + usuario.getNombre() + "! Tu cuenta quedó creada.");
                    respuesta.sendRedirect(peticion.getContextPath() + "/libros");
                    return;
                }
                if (!usuarioDao.actualizar(usuario)) {
                    recordarError(peticion, "Ese usuario ya no existe.");
                } else {
                    if (!clave.isEmpty()) {
                        usuarioDao.cambiarClave(usuario.getId(), clave);
                    }
                    recordarMensaje(peticion, "Usuario «" + usuario.getNombre() + "» actualizado.");
                }
                respuesta.sendRedirect(peticion.getContextPath() + "/usuarios");
                return;
            } catch (SQLException e) {
                if (!LibroServlet.esDuplicado(e)) {
                    throw e;
                }
                errores.add("Ya existe un usuario con ese correo.");
            }
        }
        peticion.setAttribute("errores", errores);
        peticion.setAttribute("usuario", usuario);
        mostrar(peticion, respuesta, "usuario-formulario");
    }

    private void eliminar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, IOException {
        int id = aEntero(peticion.getParameter("id"), 0);
        Object actual = peticion.getSession().getAttribute(ATRIBUTO_USUARIO);
        if (actual instanceof Usuario u && u.getId() == id) {
            recordarError(peticion, "No puedes eliminar la cuenta con la que iniciaste sesión.");
        } else if (usuarioDao.eliminar(id)) {
            recordarMensaje(peticion, "Usuario eliminado.");
        } else {
            recordarError(peticion, "Ese usuario ya no existe.");
        }
        respuesta.sendRedirect(peticion.getContextPath() + "/usuarios");
    }

    private List<String> validar(Usuario usuario, String clave, boolean esNuevo, HttpServletRequest peticion) {
        List<String> errores = new ArrayList<>();
        if (usuario.getNombre().isEmpty() || usuario.getNombre().length() > 100) {
            errores.add("El nombre es obligatorio (máximo 100 caracteres).");
        }
        if (!EMAIL.matcher(usuario.getEmail()).matches() || usuario.getEmail().length() > 120) {
            errores.add("Escribe un correo válido.");
        }
        if (!Usuario.MEMBRESIA_BASICA.equals(usuario.getTipoMembresia())
                && !Usuario.MEMBRESIA_PREMIUM.equals(usuario.getTipoMembresia())) {
            errores.add("La membresía debe ser Básica o Premium.");
        }
        if (usuario.getMaxPrestamos() < 0 || usuario.getMaxPrestamos() > 20) {
            errores.add("El máximo de préstamos debe estar entre 0 y 20.");
        }
        boolean claveEscrita = !clave.isEmpty();
        if ((esNuevo || claveEscrita) && clave.length() < CLAVE_MINIMA) {
            errores.add("La contraseña debe tener al menos " + CLAVE_MINIMA + " caracteres.");
        }
        if (esNuevo && !clave.equals(peticion.getParameter("clave2"))) {
            errores.add("Las dos contraseñas no coinciden.");
        }
        return errores;
    }

    private Usuario usuarioPorDefecto() {
        return new Usuario("", "", Usuario.MEMBRESIA_BASICA, 3);
    }

    /** Se usa también desde el inicio de sesión. */
    private void iniciarSesion(HttpServletRequest peticion, Usuario usuario) {
        peticion.getSession(); // crea la sesión si no existe
        peticion.changeSessionId(); // id nuevo: evita la fijación de sesión
        peticion.getSession().setAttribute(ATRIBUTO_USUARIO, usuario);
    }
}
