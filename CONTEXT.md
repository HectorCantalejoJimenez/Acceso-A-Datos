# CONTEXT.md

## Resumen general

Este repositorio reúne las prácticas y el material de estudio de la asignatura
**Acceso a Datos**. Está organizado principalmente por temas y tecnologías:

- **Tema 1:** acceso a datos mediante ficheros. Incluye la práctica de gestión de una
  gasolinera, ejercicios de ficheros binarios y ejemplos o modelos de examen basados
  en Java, CSV, JSON y estructuras de datos.
- **Tema 2:** acceso a bases de datos relacionales mediante **JDBC**. Contiene
  esquemas y datos SQL para SQLite y MySQL, además de ejemplos de conexión y
  operaciones con sentencias SQL.
- **Ficheros binarios con Java:** proyecto Gradle dividido en ocho módulos
  independientes para practicar lectura y escritura de bytes, texto, estructuras
  de datos y modificación de imágenes BMP.

El repositorio combina proyectos con **Java 17** y **Java 21**, junto a proyectos
gestionados con **Maven** y **Gradle**. Como línea de aprendizaje, conserva los
mismos conceptos fundamentales de persistencia al pasar de ficheros CSV/JSON y
binarios a bases de datos SQLite/MySQL.

## Herramientas y entorno

- Windows 11
- JDK 21
- Java 17 y Java 21
- Maven
- Gradle
- IntelliJ

## Objetivos de aprendizaje por bloque

### Tema 1: persistencia en ficheros

- Comprender cómo una aplicación Java lee y escribe datos permanentes.
- Trabajar con ficheros **CSV** y **JSON**, estructuras de datos y ficheros binarios.
- Distinguir el acceso secuencial o estructurado según el formato utilizado.
- Practicar el modelado de una aplicación real con la práctica de la **Gasolinera**.
- Resolver y analizar ejercicios de examen con archivos binarios y estructuras Java.

### Tema 2: persistencia con bases de datos relacionales

- Entender cómo se diseñan e interpretan esquemas relacionales y sentencias SQL.
- Aprender a conectar aplicaciones Java con **SQLite** y **MySQL** mediante JDBC.
- Practicar consultas, inserciones y otras operaciones sobre registros.
- Cerrar el flujo de persistencia: abrir una fuente de datos, ejecutar operaciones
  y gestionar los resultados dentro del programa.

### Relación entre ambos bloques

Tema 1 introduce el almacenamiento y la organización de datos; Tema 2 aplica esos
mismos principios a sistemas relacionales, donde las tablas sustituyen a los
ficheros simples y JDBC actúa como puente entre Java y la base de datos. La base
común es separar la lógica de acceso a datos, controlar errores y conservar
información entre ejecuciones.

## Resumen de tareas y prácticas

- **`Tema 1/Practica 1 Gasolinera/`:** repasa una aplicación completa basada en
  ficheros, su modelo de datos y las operaciones habituales de gestión.
- **`Tema 1/Examen_RA1_Solucion_Profesor/`:** sirve como referencia de solución
  para revisar razonamientos, estructuras y código utilizados en el examen RA1.
- **`Tema 1/Modelo de examen/`:** permite practicar antes del examen y comprobar
  qué apartados dominar, especialmente CSV, JSON y ficheros binarios.
- **`Tema 1/ficheros-binarios-java.zip`:** contiene recursos comprimidos asociados
  a ejercicios de ficheros binarios con Java.
- **`Tema 2/Teoria/`:** reúne ejemplos teóricos y ejercicios introductorios de JDBC,
  consultas SQL y acceso a SQLite/MySQL.
- **`Tema 2/Practicas/Gasolinera 2.0/`:** modelo de dominio Java y aplicación heredada
  con persistencia CSV/JSON; el esquema SQL está en `Tema 2/Practicas/sql/`. La
  persistencia JDBC de esta ampliación todavía no está implementada.
- **`Ficheros binarios con Java/`:** proyecto Gradle modular para repasar por partes
  lectura de bytes, escritura binaria, texto, estructuras y archivos BMP.

## Estructura actual de carpetas

```text
Acceso-A-Datos/
├── CONTEXT.md
├── AGENTS.md
├── README.md
├── Ficheros binarios con Java/
│   ├── .gradle/
│   ├── .idea/
│   ├── build/
│   ├── ficherosBinarios/
│   ├── gradle/
│   ├── build.gradle.kts
│   ├── gradlew
│   ├── gradlew.bat
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   ├── course-info.yaml
│   └── LICENSE-template
├── Tema 1/
│   ├── .idea/
│   ├── Practica 1 Gasolinera/
│   ├── Examen_RA1_Solucion_Profesor/
│   ├── Modelo de examen/
│   ├── CAMBIOS.md
│   ├── README.md
│   └── ficheros-binarios-java.zip
└── Tema 2/
    ├── CONTEXT.md
    ├── Practicas/
    │   ├── AUDITORIA_IA.odt
    │   ├── Caso_practico_Gasolinera_MySQL_Fase_1.md
    │   ├── DICCIONARIO_DATOS.md
    │   ├── DISEÑO_MODELO.md
    │   ├── REGISTRO_CONVERSACIONES_IA.md
    │   ├── Gasolinera 2.0/
    │   │   └── Gasolinera/
    │   └── sql/
    │       ├── README.md
    │       ├── 01_esquema.sql
    │       ├── 02_triggers.sql
    │       ├── 03_datos.sql
    │       └── 04_comprobaciones.sql
    └── Teoria/
```
