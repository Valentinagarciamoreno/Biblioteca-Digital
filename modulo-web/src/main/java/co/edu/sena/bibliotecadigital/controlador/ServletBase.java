package co.edu.sena.bibliotecadigital.controlador;

import co.edu.sena.bibliotecadigital.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Utilidades comunes de los servlets: reenviar a una vista JSP, recordar un
 * mensaje entre redirecciones y saber si hay una sesión iniciada.
 */
public abstract class ServletBase extends HttpServlet {

    protected static final String ATRIBUTO_USUARIO = "usuarioSesion";
    private static final String ATRIBUTO_MENSAJE = "mensajeFlash";
    private static final String ATRIBUTO_ERROR = "errorFlash";

    /** Reenvía la petición a una vista JSP (las vistas viven en WEB-INF y no se abren directo). */
    protected void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta, String vista)
            throws ServletException, IOException {
        peticion.getRequestDispatcher("/WEB-INF/vistas/" + vista + ".jsp").forward(peticion, respuesta);
    }

    /** Guarda un mensaje que se mostrará una sola vez, tras redirigir (patrón Post/Redirect/Get). */
    protected void recordarMensaje(HttpServletRequest peticion, String mensaje) {
        peticion.getSession().setAttribute(ATRIBUTO_MENSAJE, mensaje);
    }

    protected void recordarError(HttpServletRequest peticion, String error) {
        peticion.getSession().setAttribute(ATRIBUTO_ERROR, error);
    }

    /** Pasa los mensajes guardados a la petición actual y los borra de la sesión. */
    protected void publicarMensajes(HttpServletRequest peticion) {
        HttpSession sesion = peticion.getSession(false);
        if (sesion == null) {
            return;
        }
        for (String nombre : new String[] {ATRIBUTO_MENSAJE, ATRIBUTO_ERROR}) {
            Object valor = sesion.getAttribute(nombre);
            if (valor != null) {
                peticion.setAttribute(nombre, valor);
                sesion.removeAttribute(nombre);
            }
        }
    }

    protected boolean haySesion(HttpServletRequest peticion) {
        HttpSession sesion = peticion.getSession(false);
        return sesion != null && sesion.getAttribute(ATRIBUTO_USUARIO) instanceof Usuario;
    }

    /**
     * Si no hay sesión, manda al inicio de sesión y devuelve {@code false}.
     * Los servlets lo usan antes de mostrar o modificar datos protegidos.
     */
    protected boolean exigirSesion(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws IOException {
        if (haySesion(peticion)) {
            return true;
        }
        recordarError(peticion, "Inicia sesión para continuar.");
        respuesta.sendRedirect(peticion.getContextPath() + "/sesion");
        return false;
    }

    /** Convierte un parámetro de texto a entero; devuelve {@code porDefecto} si no es un número. */
    protected static int aEntero(String texto, int porDefecto) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }

    protected static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
