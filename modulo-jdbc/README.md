# Módulo JDBC — Biblioteca Digital

Evidencia **GA7-220501096-AA2-EV01. Codificación de módulos del software.**

Módulo de administración de la Biblioteca Digital, escrito en Java 17, que se conecta a MySQL por
medio de JDBC. Permite **insertar, consultar, actualizar y eliminar** (CRUD) los dos datos
principales del sistema:

| Módulo   | Insertar          | Consultar                                    | Actualizar                       | Eliminar          |
|----------|-------------------|----------------------------------------------|----------------------------------|-------------------|
| Libros   | Registrar libro   | Listar todos, por id, por título o autor     | Título, autor, portada, valoración | Por id, con confirmación |
| Usuarios | Registrar usuario | Listar todos, por id, por correo, inicio de sesión | Nombre, correo y contraseña      | Por id, con confirmación |

Las contraseñas no se guardan en texto plano: se guarda su resumen SHA-256 con una sal aleatoria.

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
        ├── modelo/                 Libro, Usuario (clases de entidad)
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
- **Clases e interfaces:** sustantivos en PascalCase: `Libro`, `LibroDao`, `LibroDaoJdbc`.
- **Métodos:** verbos en camelCase: `insertar`, `buscarPorId`, `listarTodos`, `actualizar`, `eliminar`.
- **Variables y atributos:** camelCase descriptivo: `idLibro`, `colorPortadaA`, `fechaRegistro`.
- **Constantes:** MAYÚSCULAS con guion bajo: `SQL_INSERTAR`, `LONGITUD_MINIMA_CLAVE`.
- **Base de datos:** tablas en singular y columnas en snake_case: `libro.id_libro`, `usuario.clave_hash`.

## Cómo ejecutarlo

1. Instalar **JDK 17** o superior y **MySQL 8** (MySQL Installer incluye MySQL Workbench).
2. Ejecutar `sql/biblioteca_digital.sql` en MySQL Workbench o con `mysql -u root -p < sql/biblioteca_digital.sql`.
3. Escribir el usuario y la clave de MySQL en `src/main/resources/db.properties`.
4. Abrir la carpeta `modulo-jdbc` en NetBeans, IntelliJ IDEA o VS Code (reconocen el `pom.xml` y
   descargan el conector solos) y ejecutar la clase `Aplicacion`.
   Con Maven en consola: `mvn compile exec:java`.
