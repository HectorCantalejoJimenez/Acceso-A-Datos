# Acceso a Datos — entrega de Gasolinera 2.0

Este repositorio reúne prácticas de persistencia con Java. La entrega de Gasolinera
2.0 de Tema 2 está en `Tema 2/Practicas/`; el modelo relacional, el dominio Java y
los scripts SQL están preparados, pero las operaciones JDBC de esta ampliación
siguen siendo trabajo futuro. CSV y JSON continúan disponibles para la aplicación
heredada.

## Requisitos

- JDK 21 para compilar el modelo Java de Gasolinera 2.0.
- MySQL 8.0.16 o posterior para que se apliquen los `CHECK` del esquema.
- Un cliente MySQL, Workbench u otra herramienta capaz de ejecutar scripts con
  delimitadores para crear el trigger.
- No se necesita un controlador JDBC para compilar o ejecutar la demostración:
  este proyecto aún no abre conexiones JDBC.

## Compilar y ejecutar la demostración Java

Desde PowerShell, en la raíz del repositorio:

```powershell
Set-Location "Tema 2\Practicas\Gasolinera 2.0\Gasolinera"
$out = Join-Path $env:TEMP "gasolinera-classes"
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d $out $sources
java -cp $out dominio.DemostracionDominio
```

La salida muestra productos envasados y a granel, importes redondeados con `HALF_UP`,
un cobro completo y el rechazo de cantidades inválidas. No escribe en `datosCsv/`
ni `datosJson/`. Para iniciar la consola heredada se puede ejecutar `java -cp $out Main`
desde esa misma carpeta; normalmente lee y guarda en `datosJson/`. Si aún no hay
ficheros JSON, ofrece importar desde `datosCsv/`. Prueba la consola sobre una copia
de esas carpetas para evitar modificar los datos entregados.

## Configuración MySQL sin credenciales personales

1. Instala y arranca un servidor MySQL local o prepara un esquema de pruebas aislado.
   El script inicial crea la base `gasolinera` y requiere permiso `CREATE DATABASE`.
2. Configura en tu cliente la dirección y puerto de tu propio servidor. No guardes
   usuario, contraseña ni URL con credenciales en este repositorio.
3. Si una fase futura conecta Java por JDBC, lee los valores desde variables de
   entorno o un gestor de secretos; por ejemplo, `DB_URL`, `DB_USER` y `DB_PASSWORD`.
   Usa marcadores como `jdbc:mysql://localhost:3306/gasolinera`, nunca datos
   personales. No existe aún configuración JDBC activa en este proyecto.

## Orden de los scripts SQL

Abre `Tema 2/Practicas/sql/README.md` para los detalles de preparación y ejecución.
En un entorno vacío ejecuta, en este orden:

1. `01_esquema.sql`
2. `02_triggers.sql`
3. `03_datos.sql`
4. `04_comprobaciones.sql`

Los pasos 1–3 preparan la base y cargan los datos de ejemplo. El paso 4 contiene
consultas y pruebas transaccionales; las sentencias de error esperado están
comentadas. No ejecutes el esquema sobre una base cuyos datos quieras conservar.

## Documentación de entrega

- [Modelo relacional, decisiones Java/MySQL, reglas y tres operaciones JDBC futuras](Tema%202/Practicas/DISEÑO_MODELO.md)
- [Diccionario de datos](Tema%202/Practicas/DICCIONARIO_DATOS.md)
- [Scripts SQL y evidencias previstas](Tema%202/Practicas/sql/README.md)
- [Auditoría del uso de IA](Tema%202/Practicas/AUDITORIA_IA.odt)
- [Reglas para agentes](AGENTS.md)
- [Caso práctico y alcance](Tema%202/Practicas/Caso_practico_Gasolinera_MySQL_Fase_1.md)

No se incluye diagrama entidad-relación. Las reglas que exigen revisar varias filas,
coordinar una transacción o evitar condiciones de carrera se señalan como pendientes
en el documento de diseño; no se consideran garantizadas solo porque los datos de
ejemplo las respeten.
