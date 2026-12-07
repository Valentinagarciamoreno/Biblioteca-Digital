# Módulo web — Biblioteca Digital

Evidencia **GA7-220501096-AA2-EV02. Módulos de software codificados y probados.**

Aplicación web en Java (Servlets 6.0 + JSP 3.1 + JSTL) que administra el catálogo de **libros** y los
**usuarios** de la Biblioteca Digital. Reutiliza las clases de la evidencia anterior (modelo, DAO y
conexión JDBC de [`modulo-jdbc`](../modulo-jdbc)) y les agrega la capa web.

## Qué pide la evidencia y dónde está

| Requisito | Dónde se cumple |
|---|---|
| Formularios HTML con servlets | `libro-formulario.jsp`, `usuario-formulario.jsp`, `iniciar-sesion.jsp` envían a `LibroServlet`, `UsuarioServlet` y `SesionServlet` |
| Método **GET** | Listar y buscar libros (`/libros?q=texto`), abrir formularios (`?accion=nuevo`, `?accion=editar&id=N`), cerrar sesión (`/sesion?accion=salir`) |
| Método **POST** | Guardar libro/usuario, eliminar, registrarse e iniciar sesión (todo lo que cambia datos o envía contraseñas) |
| Elementos de **JSP** | Directivas `page`, `taglib` e `include`; EL (`${…}`), JSTL (`c:forEach`, `c:choose`, `c:if`, `c:out`, `c:url`, `c:param`, `fn:length`), declaración `<%! %>`, expresión `<%= %>`, comentarios `<%-- --%>` y fragmentos reutilizables (`.jspf`) |
| Artefactos anteriores | Diagrama de clases (`Persona`, `Usuario`, `Libro`, con `actualizarEstado()` y `validarDisponibilidad()`), historias de usuario de registro, inicio de sesión y catálogo |
| Versionamiento | Git, repositorio en GitHub |

## Arquitectura (MVC)

```
Navegador ──GET/POST──► Servlet (controlador) ──► DAO (JDBC) ──► MySQL
                             │
                             └──forward──► JSP en WEB-INF/vistas (vista) ──► HTML
```

```
modulo-web/
├── pom.xml                                  Proyecto Maven (WAR)
├── sql/biblioteca_digital.sql               Base de datos y 10 libros de ejemplo
└── src/main/
    ├── java/co/edu/sena/bibliotecadigital/
    │   ├── controlador/  ServletBase, LibroServlet, UsuarioServlet, SesionServlet
    │   ├── filtro/       FiltroCodificacion (UTF-8 en todos los formularios)
    │   ├── modelo/ dao/ conexion/ util/     Reutilizados de modulo-jdbc
    └── webapp/
        ├── index.jsp                        Página de inicio
        ├── css/estilo.css
        └── WEB-INF/
            ├── web.xml                      Página de error, codificación y sesión
            └── vistas/                      JSP: libros, usuarios, formularios, error
                └── fragmentos/              encabezado, pie y mensajes reutilizables
```

Las vistas están dentro de `WEB-INF`, así que el navegador no puede abrirlas directo: siempre pasan
por un servlet.

## Rutas

| Ruta | GET | POST |
|---|---|---|
| `/libros` | Lista y busca (público). `?accion=nuevo` / `?accion=editar&id=N`: formulario (requiere sesión) | `accion=guardar` (crea si `id=0`, si no actualiza) y `accion=eliminar` (requieren sesión) |
| `/usuarios` | `?accion=nuevo`: registro (público). Lista y `?accion=editar&id=N` requieren sesión | `guardar` (registro público; editar exige sesión) y `eliminar` |
| `/sesion` | Formulario de inicio de sesión; `?accion=salir` cierra la sesión | Valida correo y contraseña |

## Decisiones de seguridad y calidad

- **Validación en el servidor** de todos los campos (el `required` y `pattern` de HTML son solo ayuda).
- **`<c:out>`** en cada dato que se imprime: evita XSS.
- **`PreparedStatement`** en todas las consultas: evita inyección SQL.
- Contraseñas guardadas como SHA-256 con sal aleatoria; nunca en texto plano.
- **Post/Redirect/Get**: tras guardar se redirige, así recargar la página no repite el envío.
- Se cambia el id de sesión al iniciarla (evita fijación de sesión) y las cookies son el único modo de seguimiento.
- Errores de la base de datos → página `error.jsp` en vez de la traza de Java.

## Pruebas realizadas

Probado sobre Tomcat 10.1 y MariaDB 10.11 (compatible con MySQL 8) con peticiones HTTP reales:

| Prueba | Resultado |
|---|---|
| GET `/libros` lista los 10 libros; `?q=kafka` filtra | Correcto |
| POST de registro crea el usuario, inicia sesión y redirige a `/libros` | Correcto |
| Registro con correo repetido | Muestra «Ya existe un usuario con ese correo» |
| Registro con datos inválidos (nombre vacío, correo mal escrito, clave corta, claves distintas) | Muestra los 5 errores y conserva lo escrito |
| Inicio de sesión con datos incorrectos / correctos | Mensaje de error / redirige a `/libros` |
| Crear, editar y eliminar un libro con sesión iniciada | Correcto (verificado en la base de datos) |
| Libro con datos inválidos (título vacío, estado falso, valoración 9, color y ISBN mal) | Muestra los 5 errores |
| POST de eliminar sin sesión | Redirige al inicio de sesión; no borra nada |
| Editar usuario; eliminar la propia cuenta | Actualiza; lo impide |
| Tildes y «ñ» en formularios y páginas | Correcto (UTF-8 de punta a punta) |

## Capturas de pantalla

En [`docs/evidencias/EV02_modulo-web`](../docs/evidencias/EV02_modulo-web) hay 13 capturas del recorrido completo (GET, POST, validaciones, crear, editar y eliminar).

## Cómo ejecutarlo

Requisitos: **JDK 17**, **Maven 3.9**, **MySQL 8** y **Apache Tomcat 10.1** (Tomcat 9 o anterior no sirve:
usa `javax.*` en vez de `jakarta.*`).

1. Ejecutar `sql/biblioteca_digital.sql` en MySQL Workbench (o `mysql -u root -p < sql/biblioteca_digital.sql`).
2. Escribir usuario y clave de MySQL en `src/main/resources/db.properties`.
3. Compilar: `mvn package` → genera `target/biblioteca-digital.war`.
4. Copiar el WAR a la carpeta `webapps` de Tomcat y encenderlo (`bin/startup.bat`), o en NetBeans/IntelliJ/Eclipse
   agregar la carpeta como proyecto Maven y ejecutarla con un servidor Tomcat 10.1.
5. Abrir <http://localhost:8080/biblioteca-digital/> (si el WAR se llama `ROOT.war`, es <http://localhost:8080/>).
