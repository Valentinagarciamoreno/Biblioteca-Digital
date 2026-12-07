package co.edu.sena.bibliotecadigital.controlador;

import co.edu.sena.bibliotecadigital.dao.LibroDao;
import co.edu.sena.bibliotecadigital.dao.LibroDaoJdbc;
import co.edu.sena.bibliotecadigital.modelo.Libro;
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
 * Controlador de libros (CRUD).
 *
 * <ul>
 *   <li><b>GET</b> {@code /libros}: lista el catálogo; con {@code ?q=texto} busca (es público).</li>
 *   <li><b>GET</b> {@code /libros?accion=nuevo} y {@code ?accion=editar&id=N}: muestran el formulario.</li>
 *   <li><b>POST</b> {@code accion=guardar}: inserta (id = 0) o actualiza un libro.</li>
 *   <li><b>POST</b> {@code accion=eliminar}: borra un libro.</li>
 * </ul>
 */
@WebServlet("/libros")
public class LibroServlet extends ServletBase {

    private static final Pattern COLOR = Pattern.compile("#[0-9A-Fa-f]{6}");
    private static final Pattern ISBN = Pattern.compile("[0-9Xx-]{10,17}");

    private final LibroDao libroDao = new LibroDaoJdbc();

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = limpiar(peticion.getParameter("accion"));
        try {
            switch (accion) {
                case "nuevo" -> {
                    if (exigirSesion(peticion, respuesta)) {
                        peticion.setAttribute("libro", libroPorDefecto());
                        mostrar(peticion, respuesta, "libro-formulario");
                    }
                }
                case "editar" -> {
                    if (exigirSesion(peticion, respuesta)) {
                        editar(peticion, respuesta);
                    }
                }
                default -> listar(peticion, respuesta);
            }
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar la base de datos", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if (!exigirSesion(peticion, respuesta)) {
            return;
        }
        String accion = limpiar(peticion.getParameter("accion"));
        try {
            switch (accion) {
                case "guardar" -> guardar(peticion, respuesta);
                case "eliminar" -> eliminar(peticion, respuesta);
                default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida");
            }
        } catch (SQLException e) {
            throw new ServletException("No se pudo guardar en la base de datos", e);
        }
    }

    private void listar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        String texto = limpiar(peticion.getParameter("q"));
        List<Libro> libros = texto.isEmpty() ? libroDao.listarTodos() : libroDao.buscarPorTexto(texto);
        peticion.setAttribute("libros", libros);
        peticion.setAttribute("q", texto);
        publicarMensajes(peticion);
        mostrar(peticion, respuesta, "libros");
    }

    private void editar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Optional<Libro> libro = libroDao.buscarPorId(aEntero(peticion.getParameter("id"), 0));
        if (libro.isEmpty()) {
            recordarError(peticion, "Ese libro no existe.");
            respuesta.sendRedirect(peticion.getContextPath() + "/libros");
            return;
        }
        peticion.setAttribute("libro", libro.get());
        mostrar(peticion, respuesta, "libro-formulario");
    }

    private void guardar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Libro libro = leerFormulario(peticion);
        List<String> errores = validar(libro, peticion);
        if (!errores.isEmpty()) {
            // Se vuelve a mostrar el formulario con lo que escribió la persona.
            peticion.setAttribute("errores", errores);
            peticion.setAttribute("libro", libro);
            mostrar(peticion, respuesta, "libro-formulario");
            return;
        }
        try {
            if (libro.getIdLibro() == 0) {
                libroDao.insertar(libro);
                recordarMensaje(peticion, "Libro «" + libro.getTitulo() + "» registrado.");
            } else if (libroDao.actualizar(libro)) {
                recordarMensaje(peticion, "Libro «" + libro.getTitulo() + "» actualizado.");
            } else {
                recordarError(peticion, "Ese libro ya no existe.");
            }
        } catch (SQLException e) {
            if (esDuplicado(e)) {
                errores.add("Ya hay un libro con ese ISBN.");
                peticion.setAttribute("errores", errores);
                peticion.setAttribute("libro", libro);
                mostrar(peticion, respuesta, "libro-formulario");
                return;
            }
            throw e;
        }
        respuesta.sendRedirect(peticion.getContextPath() + "/libros");
    }

    private void eliminar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, IOException {
        boolean borrado = libroDao.eliminar(aEntero(peticion.getParameter("id"), 0));
        if (borrado) {
            recordarMensaje(peticion, "Libro eliminado.");
        } else {
            recordarError(peticion, "Ese libro ya no existe.");
        }
        respuesta.sendRedirect(peticion.getContextPath() + "/libros");
    }

    private Libro leerFormulario(HttpServletRequest peticion) {
        Libro libro = libroPorDefecto();
        libro.setIdLibro(aEntero(peticion.getParameter("id"), 0));
        libro.setIsbn(limpiar(peticion.getParameter("isbn")));
        libro.setTitulo(limpiar(peticion.getParameter("titulo")));
        libro.setAutor(limpiar(peticion.getParameter("autor")));
        libro.setColorPortadaA(limpiar(peticion.getParameter("colorPortadaA")));
        libro.setColorPortadaB(limpiar(peticion.getParameter("colorPortadaB")));
        libro.setValoracion(aEntero(peticion.getParameter("valoracion"), 0));
        return libro;
    }

    /** Revisa los datos en el servidor (el navegador también valida, pero no se puede confiar en él). */
    private List<String> validar(Libro libro, HttpServletRequest peticion) {
        List<String> errores = new ArrayList<>();
        if (libro.getTitulo().isEmpty() || libro.getTitulo().length() > 150) {
            errores.add("El título es obligatorio (máximo 150 caracteres).");
        }
        if (libro.getAutor().isEmpty() || libro.getAutor().length() > 100) {
            errores.add("El autor es obligatorio (máximo 100 caracteres).");
        }
        if (!libro.getIsbn().isEmpty() && !ISBN.matcher(libro.getIsbn()).matches()) {
            errores.add("El ISBN solo puede tener números, guiones y X (10 a 17 caracteres).");
        }
        if (!COLOR.matcher(libro.getColorPortadaA()).matches()
                || !COLOR.matcher(libro.getColorPortadaB()).matches()) {
            errores.add("Los colores de portada deben tener el formato #RRGGBB.");
        }
        if (libro.getValoracion() < 1 || libro.getValoracion() > 5) {
            errores.add("La valoración debe estar entre 1 y 5.");
        }
        try {
            libro.actualizarEstado(limpiar(peticion.getParameter("estado")));
        } catch (IllegalArgumentException e) {
            errores.add("El estado no es válido.");
        }
        return errores;
    }

    private Libro libroPorDefecto() {
        Libro libro = new Libro("", "", "", "#555555", "#777777", 3);
        libro.setIsbn("");
        return libro;
    }

    /** El código 1062 de MySQL significa "valor duplicado en una columna UNIQUE". */
    static boolean esDuplicado(SQLException e) {
        return e.getErrorCode() == 1062;
    }
}
