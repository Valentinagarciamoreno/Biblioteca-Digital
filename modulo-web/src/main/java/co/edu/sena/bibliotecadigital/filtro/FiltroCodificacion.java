package co.edu.sena.bibliotecadigital.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * Hace que todos los formularios se lean en UTF-8, para que las tildes y la
 * "ñ" lleguen bien a los servlets (sobre todo en las peticiones POST).
 */
@WebFilter("/*")
public class FiltroCodificacion implements Filter {

    @Override
    public void doFilter(ServletRequest peticion, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        peticion.setCharacterEncoding("UTF-8");
        respuesta.setCharacterEncoding("UTF-8");
        cadena.doFilter(peticion, respuesta);
    }
}
