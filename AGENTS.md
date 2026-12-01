# AGENTS.md

## Alcance del repositorio

- Respeta la estructura existente. En Tema 2, la práctica está en
  `Tema 2/Practicas/Gasolinera 2.0/Gasolinera/`; sus scripts y documentos están
  directamente bajo `Tema 2/Practicas/`.
- El proyecto de Gasolinera es Java sin Maven/Gradle en esta carpeta. Revisa los
  archivos del proyecto antes de suponer herramientas o versiones; la compilación
  comprobada utiliza JDK 21.
- La aplicación heredada mantiene persistencia en `datosCsv/` y `datosJson/`.
  No los borres, reemplaces, regeneres ni migres sin petición explícita y una copia
  de seguridad.
- El modelo Java en `src/dominio/` es de dominio en memoria. No hay repositorios,
  DAOs ni persistencia JDBC implementados para esta ampliación. No presentes las
  operaciones futuras documentadas como funcionalidad existente.

## Cambios y protección de datos

- No sobrescribas cambios ajenos ni archivos sin seguimiento que ya existan.
- No añadas credenciales personales, contraseñas, tokens ni datos de conexión reales
  a código o documentación. Usa configuración externa y marcadores genéricos.
- No ejecutes comandos destructivos, no borres datos de ejemplo y no publiques ni
  hagas *push* sin una petición explícita.
- Confirma rutas y clases antes de citarlas. Mantén sincronizados el código, el SQL,
  `README.md`, el diccionario y la documentación de diseño.
- Utiliza `PreparedStatement`, transacciones y *try-with-resources* si implementas
  persistencia JDBC en el futuro; informa explícitamente de las reglas que aún no
  estén garantizadas.

## Compilación y demostración Java

Desde `Tema 2/Practicas/Gasolinera 2.0/Gasolinera/`, compila todas las fuentes a
un directorio temporal, sin escribir clases generadas en el árbol del proyecto:

```powershell
$out = Join-Path $env:TEMP "gasolinera-classes"
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d $out $sources
java -cp $out dominio.DemostracionDominio
```

La demostración del dominio no debe escribir en CSV/JSON. Si se prueba `Main`, usa
una copia temporal de esos datos y ejecuta desde la carpeta del proyecto.

## Scripts MySQL

- Ejecuta `Tema 2/Practicas/sql/01_esquema.sql`, luego `02_triggers.sql`,
  `03_datos.sql` y finalmente `04_comprobaciones.sql`.
- Usa una base de pruebas vacía y MySQL 8.0.16 o posterior. El esquema crea la base
  `gasolinera`; no lo ejecutes sobre datos que deban conservarse.
- Las sentencias de fallo intencionado del paso 04 están comentadas y no deben
  descomentarse en la ejecución normal. No desactives las claves foráneas.
- Si no hay servidor/cliente MySQL disponible, describe la validación SQL como
  pendiente; no afirmes que se ejecutó.

## Documentación y seguimiento

- Mantén la documentación de entrega enlazada desde el `README.md` raíz.
- Distingue restricciones de base de datos, trigger, validaciones de dominio y
  controles transaccionales pendientes.
- Después de cada interacción de esta práctica, añade al final de
  `Tema 2/Practicas/REGISTRO_CONVERSACIONES_IA.md` un resumen breve de la petición,
  lo generado y las correcciones o decisiones, sin pedir permiso para ese registro.
- Si el usuario indica explícitamente `BORRAR`, conserva ese registro y no reviertas
  ni elimines nada sin confirmar el alcance exacto.
