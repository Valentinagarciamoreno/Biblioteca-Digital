package co.edu.sena.bibliotecadigital.controlador;

import co.edu.sena.bibliotecadigital.dao.UsuarioDao;
import co.edu.sena.bibliotecadigital.dao.UsuarioDaoJdbc;
import co.edu.sena.bibliotecadigital.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Inicio y cierre de sesión.
 *
 * <ul>
 *   <li><b>GET</b> {@code /sesion}: muestra el formulario; con {@code ?accion=salir} cierra la sesión.</li>
 *   <li><b>POST</b> {@code /sesion}: comprueba correo y contraseña con {@link UsuarioDao#autenticar}.</li>
 * </ul>
 */
@WebServlet("/sesion")
public class SesionServlet extends ServletBase {

    private final UsuarioDao usuarioDao = new UsuarioDaoJdbc();

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if ("salir".equals(limpiar(peticion.getParameter("accion")))) {
            HttpSession sesion = peticion.getSession(false);
            if (sesion != null) {
                sesion.invalidate();
            }
            respuesta.sendRedirect(peticion.getContextPath() + "/");
            return;
        }
        publicarMensajes(peticion);
        mostrar(peticion, respuesta, "iniciar-sesion");
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String email = limpiar(peticion.getParameter("email"));
        String clave = peticion.getParameter("clave") == null ? "" : peticion.getParameter("clave");
        try {
            Optional<Usuario> usuario = (email.isEmpty() || clave.isEmpty())
                    ? Optional.empty() : usuarioDao.autenticar(email, clave);
            if (usuario.isPresent()) {
                peticion.getSession(); // crea la sesión si no existe
                peticion.changeSessionId(); // id nuevo: evita la fijación de sesión
                peticion.getSession().setAttribute(ATRIBUTO_USUARIO, usuario.get());
                respuesta.sendRedirect(peticion.getContextPath() + "/libros");
                return;
            }
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar la base de datos", e);
        }
        peticion.setAttribute("error", "Correo o contraseña incorrectos.");
        peticion.setAttribute("email", email);
        mostrar(peticion, respuesta, "iniciar-sesion");
    }
}
