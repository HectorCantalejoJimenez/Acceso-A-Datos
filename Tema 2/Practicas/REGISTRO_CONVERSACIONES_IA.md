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

## 2026-11-30 - Diseño de clientes y tarjetas de fidelización

- **Lo que se pidió:** Proponer una tabla de clientes que distinga registrados y no registrados,
  con nombre y apellidos obligatorios y teléfono, correo y residencia opcionales; además, modelar
  tarjetas de fidelización opcionales, no compartibles y limitadas a una por cliente, registrando
  las fechas de emisión y asignación. Se indicó que código de cliente y número de tarjeta son
  referencias, no claves primarias, y que todavía no se crearan ni modificaran archivos `.java`
  ni `.sql`.
- **Propuesta o generación:** Se añadió a `DISEÑO_MODELO.md` el diseño de las tablas `cliente` y
  `tarjeta_fidelizacion`, con sus claves primarias autoincrementales, columnas, restricciones y
  las clases de dominio propuestas `Cliente` y `TarjetaFidelizacion`, sin persistencia ni JDBC.
- **Correcciones, fallos o decisiones de diseño:** Se documentó qué reglas pueden imponerse con
  restricciones SQL y cuáles requieren validación de dominio o una operación transaccional. No
  se crearon ni modificaron archivos `.java` o `.sql`.

## 2026-11-30 - Resumen de los cambios de clientes y tarjetas

- **Lo que se pidió:** Aclarar qué cambios se habían realizado en el documento de diseño.
- **Propuesta o generación:** Se resumieron las dos tablas, las dos clases de dominio y la
  separación entre restricciones SQL y reglas de aplicación/transacción.
- **Correcciones, fallos o decisiones de diseño:** Se aclaró que no se crearon ni modificaron
  archivos `.java` o `.sql`.

## 2026-11-30 - Registro de las conversaciones sobre clientes y tarjetas

- **Lo que se pidió:** Comprobar si las conversaciones recientes estaban anotadas en este
  registro y, al confirmarse que faltaban, registrar todas las conversaciones omitidas.
- **Propuesta o generación:** Se añadieron las entradas anteriores sobre el diseño de clientes y
  tarjetas y la aclaración de los cambios realizados; esta entrada deja constancia de la consulta
  y de la petición de completar el registro.
- **Correcciones, fallos o decisiones de diseño:** Se conservaron las entradas existentes y se
  añadieron las nuevas al final, sin alterar los registros anteriores.

## 2026-12-01 - Diseño del catálogo de productos de tienda

- **Lo que se pidió:** Añadir al documento de diseño una tabla y clases para productos de cada
  gasolinera, con referencia comercial única, precio vigente y estado que permita conservar la
  identidad de productos retirados. Se especificaron modalidades envasada y a granel, sus reglas
  de cantidad, formatos y precisión de pesada, cálculo polimórfico del ticket y tipos decimales
  adecuados; se pidió no crear ni modificar archivos `.java` ni `.sql`.
- **Propuesta o generación:** Se añadió a `DISEÑO_MODELO.md` el diseño de `producto`, `Producto` y
  sus especializaciones de dominio `ProductoEnvasado` y `ProductoAGranel`, incluyendo restricciones,
  redondeo monetario `HALF_UP` y conservación de precio e importe en operaciones históricas.
- **Correcciones, fallos o decisiones de diseño:** Se aclaró expresamente que aunque SQL admita una
  cantidad decimal como `1,5`, Java debe validar que la cantidad envasada sea entera y positiva.
  No se crearon ni modificaron archivos `.java` o `.sql`.

## 2026-12-01 - Diseño de ventas de tienda y cobros

- **Lo que se pidió:** Añadir a `DISEÑO_MODELO.md` las tablas y clases de ventas de tienda y sus
  líneas, con IDs autoincrementales, ticket único en la empresa, estación, empleado, cliente
  opcional, orden de línea por ticket y conservación de precio e importe históricos. También se
  pidió integrar los cobros con `Pagos`, distinguir cobro pendiente de pagado y no crear ni
  modificar archivos `.java` ni `.sql`.
- **Propuesta o generación:** Se documentaron `venta_tienda`, `linea_venta_tienda` y `pago_tienda`,
  las clases de dominio `VentaTienda`, `LineaVentaTienda` y `PagoTienda`, y los enums `MedioPago`
  y `EstadoCobro`. Se describieron la unicidad global del ticket, la obligatoriedad de líneas al
  registrar, la captura del precio cobrado, los pagos parciales y el cálculo del estado a partir
  de los importes.
- **Correcciones, fallos o decisiones de diseño:** El carrito sin líneas se representa como borrador
  en memoria, no como una venta persistida; la venta y sus líneas se registrarían en una
  transacción. La integración con `Pagos` se propone como aditiva, conservando los campos,
  comportamientos y registros de `Repostaje` existentes sin reinterpretarlos ni migrarlos.
  No se crearon ni modificaron archivos `.java` o `.sql`.

## 2026-12-01 - Registro de la conversación de ventas

- **Lo que se pidió:** Confirmar si las interacciones recientes se estaban registrando y, al
  detectarse que el diseño de ventas no constaba en el registro, añadir todas las interacciones
  omitidas de esta conversación.
- **Propuesta o generación:** Se añadió la entrada sobre el diseño de ventas y cobros y esta
  entrada sobre la comprobación y actualización del registro.
- **Correcciones, fallos o decisiones de diseño:** Se conservaron las entradas previas del archivo.

## 2026-12-01 - Diseño de devoluciones de ventas

- **Lo que se pidió:** Añadir al plano una tabla y una clase de dominio para devoluciones
  individuales vinculadas a líneas de ventas pagadas, con cantidad, motivo, fecha-hora, empleado,
  importe reintegrado y aptitud para reventa; admitir devoluciones parciales repetidas sin exceder
  cantidades ni importes originales y sin crear archivos `.java` o `.sql`.
- **Propuesta o generación:** Se documentaron `devolucion_tienda` y `DevolucionTienda`, con PK
  autoincremental propia, precio histórico, redondeo, reglas de cantidad, separación de pagos y
  ausencia de documento agrupador o gestión de existencias.
- **Correcciones, fallos o decisiones de diseño:** Los límites acumulados y las devoluciones
  simultáneas quedan para validaciones/transacciones posteriores; no se altera la línea original ni
  se integra el reintegro como pago. No se crearon ni modificaron archivos `.java` o `.sql`.

## 2026-12-01 - Limpieza del documento de diseño

- **Lo que se pidió:** Ordenar `DISEÑO_MODELO.md` según `CONTEXT.md`, eliminar duplicados y aclarar
  los encabezados de ventas, pagos y devoluciones, conservando el contenido y las decisiones y sin
  crear ni modificar archivos `.java` o `.sql`.
- **Propuesta o generación:** Se ordenaron las secciones SQL y las clases en el mismo flujo: venta,
  línea, pago y devolución. Se hizo explícito el encabezado de devoluciones y se aclaró la separación
  entre restricciones SQL y validaciones/transacciones posteriores.
- **Correcciones, fallos o decisiones de diseño:** Se conservaron las reglas, tablas, restricciones,
  clases y decisiones previas; no se eliminaron definiciones distintas como si fueran duplicados.
  No se crearon ni modificaron archivos `.java` o `.sql`.

## 2026-12-01 - Diseño de incidencias de trabajo

- **Lo que se pidió:** Añadir a `DISEÑO_MODELO.md` una tabla y una clase Java de incidencias por
  estación, con PK autoincremental, referencia única, descripción, apertura, estado y responsable
  actual opcional. Se pidió distinguir al responsable del supervisor y de las funciones del empleado,
  explicar las reglas SQL frente a validaciones/transacciones posteriores y no crear ni modificar
  archivos `.java` o `.sql`.
- **Propuesta o generación:** Se documentaron `incidencia_trabajo`, `IncidenciaTrabajo` y
  `EstadoIncidencia`. La incidencia guarda como máximo un responsable vigente, un empleado puede ser
  responsable de varias y el cambio reemplaza el responsable sin historial en esta fase.
- **Correcciones, fallos o decisiones de diseño:** La referencia se propuso única en toda la empresa.
  La FK del responsable queda nullable y sin unicidad. La pertenencia del empleado a la misma estación,
  las transiciones de estado y la operación de reasignación quedan para validación/transacción.
  No se crearon ni modificaron archivos `.java` o `.sql`.

## 2026-12-01 - Consulta de líneas modificadas

- **Lo que se pidió:** Indicar los rangos de líneas modificados en `DISEÑO_MODELO.md` para el diseño
  de incidencias.
- **Propuesta o generación:** Se señalaron las líneas 12, 197–230, 309–334 y 393–407.
- **Correcciones, fallos o decisiones de diseño:** No se realizaron cambios en archivos por esta
  consulta.

## 2026-12-01 - Registro de conversaciones y publicación

- **Lo que se pidió:** Registrar las conversaciones que faltaban en este archivo y hacer push a
  GitHub con un commit cuyo mensaje sea `Apartados hechos hasta las incidencias de trabajo`.
- **Propuesta o generación:** Se añadió este registro junto con las entradas faltantes sobre el
  diseño de incidencias y la consulta de líneas.
- **Correcciones, fallos o decisiones de diseño:** Se publicarán únicamente los documentos de diseño
  y registro; se dejarán fuera cambios ajenos del entorno de trabajo.

## 2026-12-01 - Diseño de las modalidades de producto

- **Lo que se pidió:** Separar el comportamiento de los productos envasados y los vendidos a granel
  sin repetir las reglas en la preparación de líneas de venta.
- **Propuesta o generación:** Se propuso una clase base `Producto` con especializaciones
  `ProductoEnvasado` y `ProductoAGranel`. Ambas heredan el cálculo común de importes, pero cada
  clase normaliza la cantidad según su modalidad.
- **Correcciones y decisión adoptada:** Se aceptó la herencia y se mantuvo el criterio de que las
  unidades deben ser enteras positivas, mientras que el granel exige una cantidad positiva acorde
  con la precisión de pesada. Se comprobó la implementación en las clases de dominio y en
  `DemostracionDominio`, que prepara líneas de ambas modalidades y rechaza cantidades inválidas.

## 2026-12-01 - Comprobación del historial automático de precios

- **Lo que se pidió:** Verificar que el historial de precios registre únicamente cambios reales
  efectuados desde MySQL y que la cancelación de una transacción revierta también el historial.
- **Propuesta o generación:** Se propuso un trigger `AFTER UPDATE` que compara el precio anterior
  y el nuevo mediante `<=>` e inserta una fila solo cuando difieren.
- **Correcciones y decisión adoptada:** Se aceptó que el trigger no actúe en altas ni cambios de
  descripción y que el control permanezca en MySQL. Se verificó su lógica en
  `Tema 2/Practicas/sql/02_triggers.sql` y sus pruebas asociadas en `04_comprobaciones.sql`,
  incluyendo cambio real, mismo precio, actualización de descripción y `ROLLBACK`.

## 2026-12-01 - Comprobación de cantidades e importes en Java

- **Lo que se pidió:** Comprobar el comportamiento polimórfico de cálculo y validación de cantidades
  para productos envasados y a granel.
- **Propuesta o generación:** Se reutilizó `Producto.calcularImporte()` para ambas modalidades y se
  delegó la validación de cantidades en `normalizarCantidad()` de cada especialización.
- **Correcciones y decisión adoptada:** Se aceptó el redondeo monetario `HALF_UP` y se confirmó que
  `ProductoEnvasado` rechaza `1.5` y `ProductoAGranel` rechaza una precisión superior a la declarada,
  mientras que el precio unitario original se conserva en las líneas de venta. La comprobación se
  realizó con `DemostracionDominio` y las reglas de `ReglasDominio`.

## 2026-12-01 - Preparación de la entrega final

- **Lo que se pidió:** Revisar el repositorio para ordenar la entrega, comprobar compilación y
  conservación de CSV/JSON, documentar requisitos, configuración sin credenciales, ejecución SQL y
  Java, reglas de agentes, modelo relacional y diccionario, decisiones Java/MySQL, garantías y
  pendientes con evidencias, tres futuras operaciones JDBC y una auditoría de IA en ODT.
- **Propuesta o generación:** Se añadió un README raíz, un README para SQL, un diccionario de datos,
  reglas canónicas en `AGENTS.md`, la correspondencia y operaciones JDBC en `DISEÑO_MODELO.md`, y se
  preparó `AUDITORIA_IA.odt`. Se corrigió el directorio relativo de datos de `Main` para que apunte
  a los CSV/JSON locales del proyecto.
- **Correcciones, fallos o decisiones de diseño:** La compilación Java 21 y la demostración de dominio
  se comprobaron correctamente con 46 fuentes. La ejecución real de SQL queda pendiente porque no hay
  cliente MySQL disponible; se distingue esa limitación de las pruebas preparadas en el script 04.
  Los ficheros de datos existentes se conservan; la ejecución interactiva se comprobó sobre una copia
  temporal y los originales mantuvieron su SHA-256.

## 2026-12-01 - Eliminación de AGENT.md y revisión de contextos

- **Lo que se pidió:** Eliminar `AGENT.md` sin afectar a la lógica del proyecto, comprobar que
  los árboles de carpetas de los archivos `CONTEXT.md` reflejan la estructura actual y verificar
  que las conversaciones estén registradas.
- **Propuesta o generación:** Se eliminó el archivo de compatibilidad `AGENT.md`, se actualizó el
  árbol de `CONTEXT.md` raíz y se confirmó que el árbol de `Tema 2/CONTEXT.md` coincide con las
  carpetas y documentos presentes. Se conserva `AGENTS.md` como archivo de instrucciones vigente.
- **Correcciones, fallos o decisiones de diseño:** No se encontraron referencias desde código ni
  dependencias de ejecución hacia `AGENT.md`. Se aclaró en el contexto raíz que JDBC aún no está
  implementado para esta ampliación. Se añadió esta interacción; no había sesiones adicionales
  accesibles en el historial consultable para contrastar otras conversaciones.

## 2026-12-01 - Confirmación del registro de conversaciones

- **Lo que se pidió:** Confirmar si también se habían revisado y actualizado los registros de
  conversaciones.
- **Propuesta o generación:** Se confirmó que las interacciones previas visibles ya estaban
  registradas, que la petición anterior se añadió al final y que no había sesiones adicionales
  accesibles para contrastar. Esta confirmación también queda registrada aquí.
- **Correcciones, fallos o decisiones de diseño:** Se precisó que la comprobación se limita al
  historial accesible y al contenido del archivo de registro.

## 2026-12-01 - Revisión del registro y publicación en GitHub

- **Lo que se pidió:** Confirmar si las conversaciones están registradas y publicar el proyecto
  en GitHub con el mensaje de commit `Trabajo del tema 2 casi terminado`.
- **Propuesta o generación:** Se contrastará el registro del repositorio con el historial
  accesible, se incluirá esta interacción y se preparará un commit con los archivos del proyecto,
  excluyendo artefactos generados y cachés.
- **Correcciones, fallos o decisiones de diseño:** No hay sesiones de repositorio adicionales
  disponibles en el historial consultable; por ello, la comprobación abarca el registro existente
  y las conversaciones visibles, no conversaciones externas a ese historial.

## 2026-12-01 - Evaluación de preparación de la entrega de Gasolinera

- **Lo que se pidió:** Revisar `DISEÑO_MODELO.md` y el caso práctico para evaluar si el proyecto
  está preparado para entregar e indicar qué falta por completar.
- **Propuesta o generación:** Se contrastaron el caso, el diseño, el diccionario, los cuatro scripts
  SQL, las 46 fuentes Java, la demostración, los datos CSV/JSON y la documentación de entrega. Se
  comprobó que la estructura principal, los scripts, el modelo Java y la documentación están
  preparados; las reglas transversales y JDBC quedan claramente especificadas como trabajo futuro.
- **Correcciones, fallos o decisiones de diseño:** La ejecución real de MySQL no pudo verificarse
  porque no hay cliente ni servidor confirmado en el entorno. Tampoco pudo repetirse `javac` desde
  la terminal actual porque `javac` no está en `PATH`, aunque la compilación específica solicitada
  al IDE terminó sin problemas. La compilación global del workspace encontró un error ajeno en
  `Ficheros binarios con Java/02_InterpretarBytes/src/Main.java`, que no pertenece a Gasolinera.

## 2026-12-01 - Registro de la conversación y publicación de cambios

- **Lo que se pidió:** Registrar las conversaciones que faltaran en este archivo y publicar los
  cambios en GitHub con un commit cuyo mensaje sea `cambios leves realizados`.
- **Propuesta o generación:** Se confirmó que la revisión de preparación de la entrega ya estaba
  registrada y se añadió esta petición. Para no incluir modificaciones preexistentes ajenas, se
  publicará únicamente el registro actualizado.
- **Correcciones, fallos o decisiones de diseño:** Se detectaron otros cambios ya preparados en el
  índice, incluidos artefactos de otra práctica. Se conservarán sin modificarlos ni incorporarlos
  en este commit.
