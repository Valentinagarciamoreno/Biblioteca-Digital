# Biblioteca Digital

Página web gratuita para leer libros en línea. Leer no cuesta ni pide cuenta; registrarse es opcional.
Es el proyecto de certificación del Tecnólogo en Análisis y Desarrollo de Software del SENA.

**Sitio publicado:** https://script.google.com/macros/s/AKfycbzR5STHtggBOW5lkLPWFOgHzjAAqScZszQdyIP1rvPFPq6WpvSBQUGynfWSovQ956Z4/exec

## Estado

El catálogo tiene 10 libros de ejemplo. El inicio de sesión valida el formato de los datos, pero
todavía no comprueba cuentas reales. Los favoritos, las estadísticas de lectura y las citas se
guardan solo en el navegador.

Funciones de la versión 5:

- Música suave para leer, compuesta en tiempo real por el navegador (Web Audio API), y sonido de lluvia.
- Lectura en voz alta del libro, resaltando el párrafo que se está leyendo (Web Speech API).
- "Mi lectura": minutos, páginas, libros terminados, racha de días, meta diaria, gráfica de la semana y logros.
- Recomendaciones según el estado de ánimo, botón "Sorpréndeme" y "Continúa leyendo".
- Pantalla de autores con biografía y dato curioso, que también se puede escuchar.
- Citas guardadas, modo sepia, modo enfoque, animaciones y celebración al terminar un libro.

## Tecnologías

Google Apps Script (V8), HTML, CSS y JavaScript. El despliegue se hace con
[clasp](https://github.com/google/clasp).

## Estructura

- `src/`: código de la aplicación.
- `modulo-jdbc/`: módulo de administración en Java con JDBC y MySQL (CRUD de libros y usuarios).
  Ver [modulo-jdbc/README.md](modulo-jdbc/README.md).
- `modulo-web/`: módulo web con servlets, JSP y formularios HTML (GA7-220501096-AA2-EV02).
  Ver [modulo-web/README.md](modulo-web/README.md).
- `docs/`: documentación técnica.

## Despliegue

El archivo `.clasp.json` no se publica en este repositorio; cada computador debe tener el suyo, con
`"rootDir": "src"`.

```
clasp push
clasp create-version "descripción"
clasp update-deployment <id-del-despliegue> -V <número> -d "descripción"
```
