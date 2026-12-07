# Módulo JDBC — Biblioteca Digital

Evidencia **GA7-220501096-AA2-EV01. Codificación de módulos del software.**

Módulo de administración de la Biblioteca Digital, escrito en Java 17, que se conecta a MySQL por
medio de JDBC. Permite **insertar, consultar, actualizar y eliminar** (CRUD) los dos datos
principales del sistema:

| Módulo   | Insertar          | Consultar                                    | Actualizar                       | Eliminar          |
|----------|-------------------|----------------------------------------------|----------------------------------|-------------------|
| Libros   | Registrar libro   | Listar todos, por id, por título, autor o ISBN | ISBN, título, autor, portada, valoración y estado | Por id, con confirmación |
| Usuarios | Registrar usuario | Listar todos, por id, por email, inicio de sesión | Nombre, email, membresía, máx. préstamos y contraseña | Por id, con confirmación |

Las contraseñas no se guardan en texto plano: se guarda su resumen SHA-256 con una sal aleatoria.

## Relación con el diagrama de clases

El módulo implementa las clases **Persona**, **Usuario** y **Libro** del diagrama de clases
(evidencia GA4-220501095-AA2-EV04):

| Diagrama de clases | Código Java | Tabla MySQL |
|---|---|---|
| `Persona` (abstracta): id, nombre, email | `modelo/Persona.java` (clase abstracta) | — (sus datos van en `usuario`) |
| `Usuario` hereda de `Persona`: tipoMembresia, maxPrestamos | `modelo/Usuario.java` (`extends Persona`) | `usuario` |
| `Libro`: isbn, titulo, autor, estado | `modelo/Libro.java` | `libro` |
| `Libro.actualizarEstado()` | `Libro.actualizarEstado(String)` (solo acepta Disponible, Prestado, No disponible) | restricción `ck_libro_estado` |
| `Libro.validarDisponibilidad()` | `Libro.validarDisponibilidad()` (devuelve `true` si está Disponible) | — |

Además se agregan los datos que ya usa el sitio web (colores de portada y valoración) y la
contraseña que pide la pantalla de Registro. Las clases `Prestamo`, `Catalogo` y `Bibliotecario`
del diagrama corresponden a módulos posteriores.

## Estructura

```
modulo-jdbc/
├── pom.xml                         Proyecto Maven (dependencia mysql-connector-j)
├── sql/biblioteca_digital.sql      Crea la base de datos, las tablas y los 10 libros de ejemplo
└── src/main/
    ├── resources/db.properties     URL, usuario y clave de MySQL
    └── java/co/edu/sena/bibliotecadigital/
        ├── Aplicacion.java         Punto de entrada (menú principal)
        ├── conexion/ConexionBD     Abre las conexiones JDBC (DriverManager)
        ├── modelo/                 Persona (abstracta), Usuario, Libro
        ├── dao/                    LibroDao, UsuarioDao (interfaces) y sus
        │                           implementaciones LibroDaoJdbc, UsuarioDaoJdbc
        ├── util/CifradoClave       Resumen SHA-256 de contraseñas
        └── vista/                  Menús de consola y lectura validada del teclado
```

Se usa el patrón **DAO** (Data Access Object): la vista nunca escribe SQL; solo llama métodos como
`libroDao.insertar(libro)`. Todas las sentencias usan `PreparedStatement` (evita inyección SQL) y
`try-with-resources` (cierra siempre la conexión).

## Estándares de codificación

- **Paquetes:** minúsculas, dominio invertido: `co.edu.sena.bibliotecadigital.dao`.
- **Clases e interfaces:** sustantivos en PascalCase: `Persona`, `Libro`, `LibroDao`, `LibroDaoJdbc`.
- **Métodos:** verbos en camelCase: `insertar`, `buscarPorId`, `actualizarEstado`, `validarDisponibilidad`.
- **Variables y atributos:** camelCase descriptivo: `idLibro`, `tipoMembresia`, `maxPrestamos`.
- **Constantes:** MAYÚSCULAS con guion bajo: `SQL_INSERTAR`, `ESTADO_DISPONIBLE`.
- **Base de datos:** tablas en singular y columnas en snake_case: `libro.id_libro`, `usuario.tipo_membresia`.

## Cómo ejecutarlo

1. Instalar **JDK 17** o superior y **MySQL 8** (MySQL Installer incluye MySQL Workbench).
2. Ejecutar `sql/biblioteca_digital.sql` en MySQL Workbench o con `mysql -u root -p < sql/biblioteca_digital.sql`.
3. Escribir el usuario y la clave de MySQL en `src/main/resources/db.properties`.
4. Abrir la carpeta `modulo-jdbc` en NetBeans, IntelliJ IDEA o VS Code (reconocen el `pom.xml` y
   descargan el conector solos) y ejecutar la clase `Aplicacion`.
   Con Maven en consola: `mvn compile exec:java`.
