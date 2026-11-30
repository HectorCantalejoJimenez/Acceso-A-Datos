# Registro de conversaciones con IA

## 2026-11-30 - Reglas obligatorias y registro de conversaciones

- **Lo que se pidió:** Modificar `AGENT.md` para añadir una regla obligatoria de registro
  después de cada interacción y una regla especial para la palabra `BORRAR`. También se pidió
  mantener el registro de esta conversación y mostrar el resultado.
- **Propuesta o generación:** Se añadieron a `AGENT.md` las dos reglas obligatorias, sin sustituir
  las instrucciones generales existentes. Se creó este archivo de registro en
  `Tema 2/practicas/REGISTRO_CONVERSACIONES_IA.md` y se añadió la entrada de esta conversación.
- **Correcciones, fallos o decisiones de diseño:** No hubo correcciones ni fallos. Se decidió
  conservar todas las entradas anteriores y añadir cada nuevo registro al final del archivo.

## 2026-11-30 - Aclaración sobre la palabra BORRAR

- **Lo que se pidió:** Preguntar si la palabra `BORRAR` eliminaría todos los cambios realizados
  por la IA en una conversación, sin ejecutar ninguna eliminación.
- **Propuesta o generación:** Se explicó que no se realizó ninguna acción destructiva ni se borró
  nada. La regla indica que, si se escribe explícitamente `BORRAR`, se conserva el contenido de
  este registro y se revierten o eliminan los demás cambios de esa conversación.
- **Correcciones, fallos o decisiones de diseño:** No hubo correcciones ni fallos. Se confirmó que
  la pregunta actual era solo una consulta y no una orden de borrado.

## 2026-11-30 - Alcance inicial del modelo de gasolinera

- **Lo que se pidió:** Limitar el diseño inicial a las tablas y clases de gasolineras, surtidores
  y configuración de facturación, dejando tickets y líneas para una fase posterior.
- **Propuesta o generación:** Se mantiene el código de gasolinera, la configuración de facturación
  separada y el código, número, tipo de combustible y estado del surtidor. Se excluyen `Ticket`,
  `LineaTicket` y sus tablas.
- **Correcciones, fallos o decisiones de diseño:** La configuración de facturación se conserva
  como tercera tabla/clase porque debe ser independiente del establecimiento, aunque cada
  gasolinera tenga exactamente una configuración. No se modificó el código ni el esquema del
  proyecto.

## 2026-11-30 - Documento de diseño del modelo inicial

- **Lo que se pidió:** Guardar el esquema de tres tablas y el diseño de `Gasolinera`, `Surtidor`,
  `ConfiguracionFacturacion` y `EstadoSurtidor` en `Tema 2/Practicas/DISEÑO_MODELO.md`, sin crear
  archivos Java ni SQL.
- **Propuesta o generación:** Se creó el documento de referencia con el SQL propuesto, atributos,
  relaciones, restricciones, reglas pendientes de validación transaccional y separación de
  traductores CSV/JSON respecto del modelo.
- **Correcciones, fallos o decisiones de diseño:** Se excluyeron `Ticket` y `LineaTicket`.
  `EstadoSurtidor` se define como enum, no como tabla. No se crearon archivos `.java` ni `.sql`;
  el documento explicita que la participación de cada estación en el alta requiere validaciones
  de operación que las restricciones SQL declaradas no garantizan por sí solas.

## 2026-11-30 - Actualización de estructura en CONTEXT.md

- **Lo que se pidió:** Actualizar la estructura de `Tema 2` en su `CONTEXT.md` para reflejar la
  organización actual de carpetas y archivos.
- **Propuesta o generación:** Se añadió `DISEÑO_MODELO.md` y el registro de conversaciones al árbol
  de `Practicas`, y se reorganizó la representación de `Teoria` según sus directorios actuales.
- **Correcciones, fallos o decisiones de diseño:** El árbol resume las carpetas y archivos
  principales y omite artefactos generados por Gradle e IntelliJ.

## 2026-11-30 - Ubicación de los scripts SQL de la práctica

- **Lo que se pidió:** Actualizar `Tema 2/CONTEXT.md` para reflejar la nueva carpeta
  `Practicas/sql/` y dejar claro que allí irán los scripts SQL de la práctica.
- **Propuesta o generación:** Se documentó `Practicas/sql/` como destino para el esquema,
  triggers, datos de ejemplo y comprobaciones SQL de la gasolinera, diferenciándola de
  `Teoria/sql/`, que pertenece al Jardín Botánico.
- **Correcciones, fallos o decisiones de diseño:** La carpeta está creada, pero aún no contiene
  scripts; el árbol la muestra como reservada para ellos.

## 2026-11-30 - Publicación de cambios en GitHub

- **Lo que se pidió:** Subir todos los cambios pendientes del repositorio con el mensaje
  `Carpeta sql para scripts y diseño para el modelo de clases y tablas creados`.
- **Propuesta o generación:** Se prepararán los cambios existentes en el árbol de trabajo,
  incluidos el plano del modelo y la carpeta de scripts SQL, en un commit y se publicará en
  GitHub. Como Git no conserva carpetas vacías, se añadirá un `.gitkeep` a `Practicas/sql/`.
- **Correcciones, fallos o decisiones de diseño:** Se conservará el asunto de commit solicitado
  literalmente; el commit llevará además el tráiler de coautoría habitual.
