package co.edu.sena.bibliotecadigital.vista;

import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Pide datos por teclado y repite la pregunta hasta que la respuesta sea válida.
 *
 * <p>En los métodos que reciben un {@code valorActual} (usados al actualizar),
 * dejar la respuesta vacía conserva ese valor.</p>
 */
public class LectorConsola {

    private static final Pattern PATRON_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PATRON_COLOR = Pattern.compile("^#[0-9A-Fa-f]{6}$");
    private static final Pattern PATRON_ISBN = Pattern.compile("^[0-9][0-9-]{8,15}[0-9Xx]$");
    public static final int LONGITUD_MINIMA_CLAVE = 6;

    private final Scanner escaner;

    public LectorConsola(Scanner escaner) {
        this.escaner = escaner;
    }

    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return escaner.nextLine().trim();
    }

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

    /** ISBN opcional (10 o 13 dígitos, con o sin guiones). Devuelve {@code null} si se deja vacío. */
    public String leerIsbn(String mensaje, String valorActual) {
        while (true) {
            String texto = leerTexto(conValorActual(mensaje, valorActual));
            if (texto.isEmpty()) {
                return valorActual;
            }
            if (PATRON_ISBN.matcher(texto).matches()) {
                return texto.toUpperCase();
            }
            System.out.println("  Usa un ISBN de 10 o 13 dígitos, por ejemplo 978-84-376-0494-7.");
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

    public int leerEnteroEnRango(String mensaje, int minimo, int maximo, Integer valorActual) {
        while (true) {
            String texto = leerTexto(conValorActual(mensaje, valorActual == null ? null : valorActual.toString()));
            if (texto.isEmpty() && valorActual != null) {
                return valorActual;
            }
            try {
                int numero = Integer.parseInt(texto);
                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }
            } catch (NumberFormatException e) {
                // Se muestra el mismo aviso abajo.
            }
            System.out.println("  Escribe un número del " + minimo + " al " + maximo + ".");
        }
    }

    /** Muestra las opciones numeradas y devuelve la elegida. */
    public String leerOpcion(String mensaje, List<String> opciones, String valorActual) {
        System.out.println(mensaje + ":");
        for (int i = 0; i < opciones.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + opciones.get(i));
        }
        int elegida = leerEnteroEnRango("Elige una opción", 1, opciones.size(),
                valorActual == null ? null : opciones.indexOf(valorActual) + 1);
        return opciones.get(elegida - 1);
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

    public String leerEmail(String mensaje, String valorActual) {
        while (true) {
            String texto = leerTexto(conValorActual(mensaje, valorActual));
            if (texto.isEmpty() && valorActual != null) {
                return valorActual;
            }
            if (texto.length() <= 120 && PATRON_EMAIL.matcher(texto).matches()) {
                return texto;
            }
            System.out.println("  Escribe un email válido, por ejemplo tucorreo@ejemplo.com.");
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
