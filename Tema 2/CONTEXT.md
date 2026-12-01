# Resumen general

Esta carpeta contiene el material del **Tema 2 / RA2: acceso a datos con JDBC**.
JDBC es la API que permite a una aplicación Java comunicarse con bases de datos
relacionales: Java abre una conexión, envía sentencias SQL y recibe los datos o
el número de filas afectadas.

El proyecto principal está en `Teoria/` y está preparado como proyecto Gradle Java.
La base de datos práctica es la del **Jardín Botánico** y permite comparar el mismo
acceso JDBC con dos motores:

- **SQLite:** base de datos embebida almacenada en un fichero.
- **MySQL:** servidor de bases de datos al que se conecta el programa mediante
  MySQL Connector/J.

También existe `Practicas/`, donde se encuentra la documentación y el proyecto
evolucionado de la práctica de la gasolinera dentro del contexto de persistencia
con bases de datos.

El material incluye:

- Esquemas y datos SQL para SQLite y MySQL.
- Ejemplos Java de conexión, metadatos, errores y ejecución de sentencias.
- Pruebas JUnit para comprobar el comportamiento de SQLite.
- Scripts Python para generar, preparar y validar las bases de datos.
- Dependencias Gradle para SQLite, MySQL Connector/J y JUnit.
- Configuración para IntelliJ IDEA y Gradle Wrapper.

# Objetivos del Tema 2 (JDBC)

Al finalizar este tema debo ser capaz de:

1. Comprender el flujo básico de acceso:
   cargar el controlador adecuado, obtener una conexión con
   `DriverManager.getConnection(...)`, crear objetos para enviar SQL, procesar los
   resultados y cerrar los recursos.
2. Diferenciar SQLite de MySQL:
   SQLite usa normalmente una URL que apunta a un fichero, mientras que MySQL utiliza
   una URL con servidor, puerto y nombre de la base de datos. También debo conocer
   que las claves foráneas pueden requerir una configuración concreta en cada conexión,
   como `PRAGMA foreign_keys = ON` en SQLite.
3. Ejecutar sentencias con `Statement`:
   utilizar `executeUpdate()` para operaciones que modifican o crean datos y
   `executeQuery()` para consultas que devuelven filas. Debo interpretar el entero
   obtenido con `executeUpdate()` como el número aproximado de filas afectadas.
4. Ejecutar sentencias parametrizadas con `PreparedStatement`:
   preparar una plantilla SQL, asignar los valores con métodos `set...` y enviar la
   consulta. Esto mejora la legibilidad y evita la interpolación insegura de datos
   introducidos por el usuario.
5. Recorrer y leer un `ResultSet`:
   avanzar con `next()`, obtener cada columna mediante el nombre o el índice y
   seleccionar el método Java adecuado, como `getInt()`, `getString()` o `getDouble()`.
6. Consultar metadatos:
   usar `DatabaseMetaData` para obtener información del motor y
   `ResultSetMetaData` para conocer las columnas devueltas por una consulta.
7. Gestionar errores con `SQLException`:
   capturar las excepciones de conexión y ejecución, consultar el mensaje real,
   el código de error y el estado SQL, y cerrar los recursos aunque se produzca
   una excepción.
8. Escribir código seguro y mantenible:
   utilizar *try-with-resources*, respetar las transacciones y el `autoCommit`, separar
   el código SQL del modelo de la aplicación y comprobar siempre el resultado de cada
   operación.

# Herramientas

- **Java 21:** versión del JDK utilizada por el proyecto Gradle y por los ejemplos
  JDBC del Jardín Botánico.
- **IntelliJ IDEA:** entorno de desarrollo empleado para abrir el proyecto,
  navegar por las clases Java, ejecutar ejemplos y depurar el acceso a datos.
- **JDBC:** API estándar de Java para conectarse a motores relacionales, ejecutar
  SQL y procesar resultados mediante `Connection`, `Statement`, `PreparedStatement`
  y `ResultSet`.
- **SQLite:** motor ligero y embebido, almacenado en un fichero como
  `data/jardin-botanico.db`; permite practicar sin instalar un servidor separado.
- **MySQL / MyMySQL Connector/J:** MySQL proporciona el servidor de base de datos
  y Connector/J es el controlador JDBC que permite comunicarse con él desde Java.
- **SQL:** lenguaje empleado para crear esquemas, insertar datos y realizar consultas
  o modificaciones sobre tablas.
- **MySQL Workbench:** herramienta gráfica para administrar MySQL, ejecutar scripts,
  inspeccionar tablas y visualizar o editar el modelo.

# Guía de tareas y componentes del directorio

## `Teoria`: proyecto Gradle del Jardín Botánico

Es el proyecto principal para aprender JDBC paso a paso. Debo abrirlo como proyecto
Gradle en IntelliJ con JDK 21.

- `build.gradle.kts` declara Java 21, el controlador SQLite, MySQL Connector/J y JUnit.
- `sql/sqlite/` contiene el esquema y los datos para crear la base SQLite.
- `sql/mysql/` contiene el esquema y los datos para crear la base MySQL.
- `sql/botanico.sql` reúne el SQL general del Jardín Botánico.
- `sql/prepararMySQL.sql` contiene las instrucciones de preparación para MySQL.
- `sql/ra2_botanico.mwb` es el modelo visual del Jardín Botánico para MySQL Workbench.
- `src/main/java/.../bloque02/` reúne las conexiones iniciales:
  `PrimeraConexionSqlite`, `PrimeraConexionMysql`, `MetadatosSqlite` y
  `ErrorDeConexion`.
- `src/main/java/.../bloque03/` reúne ejemplos de sentencias: creación de tablas,
  gestión de errores SQL y ejecución de varias sentencias.
- `src/test/java/.../bloque02/` contiene las pruebas JUnit relacionadas con SQLite.
- `tools/` contiene los scripts Python de preparación y validación descritos más abajo.
- `gradlew` y `gradlew.bat` permiten ejecutar Gradle sin depender de una instalación
  local del sistema.
- `data/jardin-botanico.db` es la ubicación habitual de la base SQLite creada para
  los ejemplos.

## `Practicas/`

Esta carpeta contiene los enunciados y proyectos prácticos del Tema 2.

`Caso_practico_Gasolinera_MySQL_Fase_1.md` define la ampliación de la gasolinera.
`Practicas/Gasolinera 2.0/Gasolinera/` contiene el proyecto Java del dominio, la
aplicación heredada de consola, la persistencia en CSV/JSON y los datos de ejemplo.
El modelo de dominio no accede todavía a JDBC; esa persistencia corresponde a una
fase futura.

- `sql/` contiene, en orden numérico, esquema, trigger, datos de ejemplo y
  comprobaciones de MySQL. Su README explica requisitos, orden y precauciones.
- `DISEÑO_MODELO.md` documenta el modelo relacional, las decisiones Java/MySQL,
  las reglas cubiertas y pendientes, las evidencias disponibles y tres operaciones
  JDBC futuras. No incluye diagrama entidad-relación.
- `DICCIONARIO_DATOS.md` describe las columnas, tipos, nulabilidad, claves y reglas
  de las 23 tablas.
- `AUDITORIA_IA.odt` recoge ejemplos concretos de aciertos y errores del trabajo
  asistido por IA; `REGISTRO_CONVERSACIONES_IA.md` conserva el registro breve.

Las carpetas principales son:

- `src/` para las clases Java de la aplicación.
- `datosCsv/` para los datos de clientes y repostajes en formato CSV.
- `datosJson/` para los mismos datos representados en JSON.
- `out/` contiene las clases compiladas generadas anteriormente y no es el código fuente.

## Pruebas JUnit

Las pruebas de `src/test/java/` sirven para automatizar comprobaciones sobre la conexión
y el acceso a SQLite. Debo ejecutarlas desde IntelliJ o con el Gradle Wrapper y usarlas
como apoyo para verificar que la base existe, que se puede abrir una conexión y que el
comportamiento esperado se mantiene.

## Scripts Python

Los scripts de `tools/` ayudan a preparar y comprobar los datos sin escribir Java:

- `preparar_sqlite.py` crea o prepara la base SQLite del Jardín Botánico.
- `generar_datos.py` genera datos de apoyo para las prácticas.
- `validar_sqlite.py` comprueba que la base SQLite y sus datos cumplen las condiciones
  básicas esperadas.

# Flujo de trabajo recomendado

1. Abrir `Teoria/` en IntelliJ IDEA con JDK 21.
2. Preparar SQLite ejecutando `python tools/preparar_sqlite.py`.
3. Ejecutar las clases del bloque 02 para observar conexiones correctas, errores y
   metadatos.
4. Ejecutar las clases del bloque 03 para practicar la creación de tablas y las
   operaciones SQL.
5. Ejecutar las pruebas JUnit y comprobar que pasan.
6. Preparar MySQL desde los scripts de `sql/mysql/` o el modelo Workbench.
7. Repetir el mismo acceso desde Java con MySQL Connector/J, comprobando las diferencias
   de URL, servidor y configuración.
8. Aplicar el patrón aprendido al proyecto de `Practicas/Gasolinera 2.0/` con SQL parametrizado y gestión
   correcta de excepciones.

# Estructura de la carpeta

```text
Tema 2/
├── CONTEXT.md
├── Practicas/
│   ├── Caso_practico_Gasolinera_MySQL_Fase_1.md
│   ├── DISEÑO_MODELO.md
│   ├── DICCIONARIO_DATOS.md
│   ├── AUDITORIA_IA.odt
│   ├── REGISTRO_CONVERSACIONES_IA.md
│   ├── sql/
│   │   ├── README.md
│   │   ├── 01_esquema.sql
│   │   ├── 02_triggers.sql
│   │   ├── 03_datos.sql
│   │   └── 04_comprobaciones.sql
│   └── Gasolinera 2.0/
│       ├── Gasolinera/
│       │   ├── datosCsv/
│       │   ├── datosJson/
│       │   ├── src/
│       │   ├── out/
│       │   └── .idea/
│       └── Tema 1.iml
└── Teoria/
    ├── README.md
    ├── build.gradle.kts
    ├── settings.gradle.kts
    ├── gradlew
    ├── gradlew.bat
    ├── sql/
    │   ├── botanico.sql
    │   ├── prepararMySQL.sql
    │   ├── ra2_botanico.mwb
    │   ├── mysql/
    │   └── sqlite/
    ├── src/
    │   ├── main/
    │   └── test/
    └── tools/
        ├── generar_datos.py
        ├── preparar_sqlite.py
        └── validar_sqlite.py
```

La estructura anterior muestra los archivos y carpetas principales, omitiendo los directorios
generados por Gradle e IntelliJ (`.gradle/`, `build/` y `.idea/`).
