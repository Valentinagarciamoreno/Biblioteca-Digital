package co.edu.sena.bibliotecadigital.vista;

import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Pide datos por teclado y repite la pregunta hasta que la respuesta sea válida.
 */
public class LectorConsola {

    private static final Pattern PATRON_CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PATRON_COLOR = Pattern.compile("^#[0-9A-Fa-f]{6}$");
    public static final int LONGITUD_MINIMA_CLAVE = 6;

    private final Scanner escaner;

    public LectorConsola(Scanner escaner) {
        this.escaner = escaner;
    }

    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return escaner.nextLine().trim();
    }

    /** Texto obligatorio. Si hay valor actual y se deja vacío, se conserva. */
    public String leerTextoObligatorio(String mensaje, String valorActual, int longitudMaxima) {
        while (true) {
            String texto = leerTexto(conValorActual(mensaje, valorActual));
            if (texto.isEmpty() && valorActual != null) {
                return valorActual;
            }
            if (texto.isEmpty()) {
                System.out.println("  Este dato es obligatorio.");
            } else if (texto.length() > longitudMaxima) {
                System.out.println("  Máximo " + longitudMaxima + " caracteres.");
            } else {
                return texto;
            }
        }
    }

    public int leerEntero(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("  Escribe un número entero.");
            }
        }
    }

    public int leerValoracion(String mensaje, Integer valorActual) {
        while (true) {
            String texto = leerTexto(conValorActual(mensaje, valorActual == null ? null : valorActual.toString()));
            if (texto.isEmpty() && valorActual != null) {
                return valorActual;
            }
            try {
                int valoracion = Integer.parseInt(texto);
                if (valoracion >= 1 && valoracion <= 5) {
                    return valoracion;
                }
            } catch (NumberFormatException e) {
                // Se muestra el mismo aviso abajo.
            }
            System.out.println("  La valoración debe ser un número del 1 al 5.");
        }
    }

    public String leerColor(String mensaje, String valorActual) {
        while (true) {
            String texto = leerTexto(conValorActual(mensaje, valorActual));
            if (texto.isEmpty() && valorActual != null) {
                return valorActual;
            }
            if (PATRON_COLOR.matcher(texto).matches()) {
                return texto.toUpperCase();
            }
            System.out.println("  Usa el formato #RRGGBB, por ejemplo #7A4A22.");
        }
    }

    public String leerCorreo(String mensaje, String valorActual) {
        while (true) {
            String texto = leerTexto(conValorActual(mensaje, valorActual));
            if (texto.isEmpty() && valorActual != null) {
                return valorActual;
            }
            if (texto.length() <= 120 && PATRON_CORREO.matcher(texto).matches()) {
                return texto;
            }
            System.out.println("  Escribe un correo válido, por ejemplo tucorreo@ejemplo.com.");
        }
    }

    public String leerClave(String mensaje) {
        while (true) {
            String clave = leerTexto(mensaje);
            if (clave.length() >= LONGITUD_MINIMA_CLAVE) {
                return clave;
            }
            System.out.println("  La contraseña debe tener mínimo " + LONGITUD_MINIMA_CLAVE + " caracteres.");
        }
    }

    public boolean confirmar(String mensaje) {
        return leerTexto(mensaje + " (s/n): ").equalsIgnoreCase("s");
    }

    private String conValorActual(String mensaje, String valorActual) {
        return valorActual == null ? mensaje + ": " : mensaje + " [" + valorActual + "]: ";
    }
}
