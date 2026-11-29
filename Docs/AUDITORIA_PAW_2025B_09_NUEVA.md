# Auditoría nueva y lista de cambios — PAW 2025B Grupo 09

Fecha de auditoría: 19 de noviembre de 2026.

Última actualización: 23 de noviembre de 2026, rama `dev`, commit `c7f1b75c` (incluye los pull requests #70 a #74). Ver **“Cambios incorporados después de la auditoría”**.

Repositorio auditado: `paw-2025b-09`, rama `dev`, commit `f49096f1`, incluyendo el estado actual del árbol de trabajo.

Documento base: `Docs/AUDITORIA_PAW_2025B_09.md`.

## Alcance y criterio

Esta auditoría conserva, sin cambiar su redacción, los puntos que permanecen sin completar en la auditoría anterior y agrega hallazgos comprobados contra el repositorio actual. Se excluyen únicamente los puntos que la auditoría anterior marca expresamente como descartados, fuera del alcance elegido, no aplicables o no exigidos.

Las casillas quedan abiertas: este documento registra trabajo por hacer y no presume resuelto ningún punto por el solo hecho de haber sido auditado.


## Estado comprobado en esta auditoría

- `mvn clean test`: `BUILD SUCCESS`, con 526 tests Java aprobados (236 de persistence, 189 de services y 101 de webapp).
- `npm test`: 17 archivos y 63 tests aprobados.
- `npm run lint`: finaliza sin errores; informa que la información de `baseline-browser-mapping` está desactualizada.
- `mvn clean package`: `BUILD SUCCESS` al ejecutarlo fuera del sandbox, porque Turbopack necesita crear un proceso que abre un puerto local.
- WAR generado: `webapp/target/webapp.war`, 37 MB, íntegro según `unzip -tq`, con `index.html`, assets hasheados, resources del API y JARs de services y persistence.
- El árbol de trabajo no estaba limpio al comenzar: `mappings.txt` aparece eliminado en la raíz y `Docs/mappings.txt` aparece sin seguimiento. Esta auditoría no modifica esos cambios preexistentes.

El build verde confirma una baseline ejecutable, pero no cierra los pendientes funcionales, de despliegue o de calidad detallados abajo.

Estado comprobado el 23 de noviembre de 2026 sobre `dev` (`5b212417`):

- `mvn clean install`: `BUILD SUCCESS`, con 543 tests Java aprobados (246 de persistence, 195 de services y 102 de webapp).
- `npm test`: 18 archivos y 72 tests aprobados.
- `npm run lint`: finaliza sin errores ni warnings.
- `npx tsc --noEmit`: informaba 13 errores de tipos, todos en archivos de test. Se corrigieron en el PR #74 y `npm run typecheck` termina sin errores. Ver **“P2 — Corregir errores de tipos en tests del frontend”**.

## Cambios incorporados después de la auditoría

### PR #70 — Unificación de horarios contiguos (`fix/merge-adjacent-schedules`)

- Al crear un horario, `ScheduleServiceImpl` lo une con los bloques contiguos del mismo médico y día, siguiendo la cadena hacia ambos lados. Quitar un turno y volver a agregarlo ya no deja el día partido en varios bloques, y también se unifican fragmentos que ya existían en la base.
- El calendario semanal muestra todas las filas entre el primer y el último turno, aunque alguna quede vacía.
- Tests: 6 de service (con un DAO en memoria, sin `verify`) y 1 de frontend.
- No cierra el ítem de **“Validación final de entrega”** sobre mejorar la interfaz para agregar horarios: la carga sigue siendo la misma.

### PR #71 — N+1 en colecciones paginadas (`fix/n-plus-one-collections`)

- Cierra la parte principal de **“P0 — Corregir N+1 al materializar DTOs de colecciones”**. Ver el detalle y la evidencia en esa sección.

### PR #72 — Filtros en el listado de pacientes (`feat/list-filters`)

- Nuevo parámetro `name` en `GET /api/patients`: coincidencia parcial, sin distinguir mayúsculas, contra “nombre apellido”. Funciona en la colección general y en los pacientes de un médico. Documentado en `REST-API.md`.
- La pantalla de pacientes tiene un panel de filtros (nombre, DNI, afiliado y obra social) que se abre con un botón, guarda el estado en la URL y tiene un estado vacío propio para búsquedas sin resultados.
- El detalle del paciente muestra el DNI en la vista completa, con la misma regla que ya se aplicaba a teléfono, email y afiliado.
- Tests: 5 de persistence, 1 de resource y 6 de frontend.
- La pantalla de médicos conserva solo el filtro por especialidad, por decisión del equipo; la API sigue aceptando `licenseNumber`.
- Deja abierta una decisión de privacidad: ver **“P2 — Revisar filtros parciales de DNI y afiliado en la colección general”**.

### PR #73 — Actualización de esta auditoría (`docs/update-audit`)

- Registra los cambios de los PR #70 a #72 y agrega los pendientes nuevos de esta sección.

### PR #74 — Errores de tipos en tests del frontend (`fix/frontend-test-types`)

- Cierra la parte de corrección de **“P2 — Corregir errores de tipos en tests del frontend”**. Ver el detalle en esa sección.

## Prioridades nuevas detectadas

### P0 — Corregir N+1 al materializar DTOs de colecciones

Es un error conceptual grave resolver relaciones mediante accesos repetidos desde Java en lugar de hacer los joins necesarios en base de datos. El repositorio pagina primero los IDs, pero las consultas de datos de varias colecciones recuperan solamente la entidad raíz. Después, los DTOs acceden a asociaciones `LAZY` mientras `OpenEntityManagerInViewFilter` mantiene abierto el contexto de persistencia para `/*`.

El caso más directo está en turnos: `AppointmentJpaDao.findAll` ejecuta `SELECT a FROM Appointment a WHERE a.id IN :ids`, y `AppointmentDto.fromAppointment` accede luego al nombre del médico y del paciente. Cada acceso puede inicializar `Medic.user` y `Patient.user` por separado. El mismo riesgo aparece en las colecciones de médicos y pacientes, cuyos DTOs resumen leen nombre y apellido desde la asociación `user` lazy.

- [x] Medir la cantidad real de queries de los listados de appointments, medics y patients con más de un elemento por página.
- [x] Agregar tests de regresión que fallen si la cantidad de queries crece linealmente con el tamaño de la página.
- [x] Recuperar en una sola consulta las asociaciones necesarias para cada representación mediante `JOIN FETCH`, entity graphs o proyecciones específicas.
- [x] Mantener paginación y conteo en base de datos; no reemplazar el problema por una paginación en memoria.
- [x] Revisar exams, prescriptions y prescription requests para confirmar que leer IDs de proxies no provoque consultas adicionales en el proveedor JPA usado.
- [x] Verificar que los DTOs de detalle de médicos, turnos y pacientes se puedan construir con la sesión cerrada.

Evidencia del 23 de noviembre de 2026 (PR #71):

- Medición contra PostgreSQL con `log_statement=all`, sin contar las sentencias de sesión y transacción. Antes del cambio, `GET /appointments` ejecutaba 15 queries con 5 elementos y 25 con 10 (dos por elemento: paciente o médico y su usuario); `GET /medics` y `GET /patients`, 8 y 13 (una por elemento). Después del cambio, los seis listados paginados (appointments, medics, patients, exams, prescriptions y prescription requests) ejecutan 3 queries (conteo, IDs y datos) sin importar `pageSize`.
- Se agregó `JOIN FETCH` de `medic.user` y `patient.user` en `AppointmentJpaDao.findAll`, `AppointmentJpaDao.findMedicsByPatient`, `MedicJpaDao.findAll` y `PatientJpaDao.findAll`. `AppointmentJpaDao.findPatientsByMedic` ya lo tenía.
- Exams, prescriptions y prescription requests ya estaban acotados en 3 queries: sus DTOs solo leen IDs de proxies y Hibernate 5.6 no los inicializa.
- Los tests de persistence habilitan las estadísticas de Hibernate (`TestUtils.countStatements`) y comparan una página de 1 elemento contra una de 10; sin el cambio, fallan 4 de los 5.
- Al cierre del PR #71 quedaba revisar detalles y archivos para evaluar la dependencia del filtro.

Criterio de cierre: la cantidad de queries de cada colección paginada permanece acotada al aumentar `pageSize`, y ningún DTO depende de lazy loading accidental desde la capa web.

Estado al 23 de noviembre de 2026: la primera mitad del criterio se cumple para todas las colecciones paginadas. La segunda queda pendiente hasta revisar `OpenEntityManagerInViewFilter`.

El detalle `GET /api/medics/{id}` usa una consulta específica con `JOIN FETCH` del usuario y `LEFT JOIN FETCH` de las obras sociales. La lectura anterior fallaba con `LazyInitializationException` al acceder al usuario después de cerrar la transacción. Los tests de persistencia comprueban que los datos del usuario y la colección, vacía o con valores, siguen disponibles con la sesión cerrada. Una prueba local ejecutó el GET a través de Jersey con el servicio y el DAO reales, Hibernate y HSQLDB, sin una sesión abierta para el recurso.

La revisión del 25 de noviembre de 2026 reprodujo `LazyInitializationException` al construir `AppointmentDto`, `PatientDto` y `PatientSummaryDto` a partir de entidades cargadas mediante `EntityManager.find` y con la sesión cerrada. En las mismas condiciones se pudieron construir los DTOs de exámenes, recetas, solicitudes de recetas, horarios y metadatos de archivos, y leer los bytes de un archivo. Estas comprobaciones de mapeo se hicieron con Hibernate y HSQLDB.

Los detalles de turnos y pacientes ahora usan consultas con `JOIN FETCH` de las asociaciones que leen los DTOs. Los tests de persistencia comprueban que esos datos siguen disponibles después de cerrar la sesión. En cinco pruebas locales con los servicios y DAOs reales, Hibernate y HSQLDB, también se construyeron los DTOs después de la transacción para el detalle y el alta de turnos y para el detalle, el alta y la edición de pacientes. La cancelación de turnos devuelve `204` sin cuerpo.

**Decisión del equipo.** Se conserva `OpenEntityManagerInViewFilter` con su configuración actual. El filtro se incorporó durante la cursada y la configuración fue aprobada en esa instancia. Se conservan las consultas específicas de detalle y las pruebas con la sesión cerrada. La evaluación de un retiro global y la validación por HTTP con PostgreSQL y el filtro deshabilitado quedan diferidas.

### P0 — Reemplazar tests que validan implementación con Mockito

Se indica expresamente que `verify()`, `never()`, `ArgumentCaptor`, `InOrder` y equivalentes encubiertos no deben usarse para demostrar el comportamiento de services o persistence, porque validan colaboración interna en lugar del estado o resultado observable.

La revisión encontró 138 llamadas a `verify`, 50 usos de `never` y referencias a `ArgumentCaptor`/`InOrder` distribuidas en 25 archivos de test. El relevamiento inicial por módulo encontró 11 archivos en `services`, 14 en `webapp` y ninguno en `persistence`. En `webapp` hay coincidencias en resources REST y en tests de seguridad, configuración y providers. Esto contradice el punto previo de la auditoría que daba por cerrada la adecuación de Mockito a las reglas de la cátedra.

- [x] Inventariar los 25 archivos que usan `verify`, `never`, `ArgumentCaptor` o `InOrder` y clasificarlos por capa.
- [x] Reescribir los tests de service para afirmar resultados, excepciones y cambios de estado observables sin verificar llamadas internas.
- [x] Reemplazar capturas de argumentos por fakes o stubs con estado consultable cuando sea necesario comprobar una postcondición.
- [x] Mantener en los tests de persistence las precondiciones por SQL y las postcondiciones contra el estado real de la base.
- [x] Revisar los tests de `webapp` por separado. En resources, comprobar adaptación y contrato HTTP, incluyendo status, body y headers. En seguridad, configuración y providers, evaluar el resultado observable de cada componente.
- [x] Agregar una comprobación reproducible que impida reintroducir los patrones de Mockito prohibidos por la guía de la materia.

Criterio de cierre: los tests prueban contratos y estado observable, no el orden o la cantidad de invocaciones internas de la implementación.

Avance del 24 de noviembre de 2026: los dos tests de cancelación de `AppointmentServiceImplTest` comprueban el estado del turno en un almacenamiento en memoria. Los 20 tests de la suite pasaron.

En la misma suite, los tests de creación exitosa comprueban que se guarda un solo turno con los datos esperados, incluido el motivo normalizado. El caso de un paciente distinto comprueba el rechazo y que el almacenamiento quede vacío. `mvn -pl services -am test` aprobó 441 tests Java (246 de persistence y 195 de services).

Los tests de disponibilidad comprueban las franjas exactas de dos días, la exclusión del turno ocupado en su fecha y el error para un rango de 31 días. `AppointmentServiceImplTest` quedó sin verificaciones de interacciones y volvieron a pasar los 441 tests. El conteo de consultas queda pendiente de una prueba de integración si se define como garantía de rendimiento.

`ScheduleServiceImplTest` comprueba el estado de los horarios tras el borrado, el recorte y la división de bloques. También comprueba que se conserven los horarios si falla la autorización, si la franja es inválida o si hay un solapamiento. La suite quedó sin verificaciones de interacciones y aprobó sus 41 tests. `mvn -pl services -am test` aprobó 443 tests Java en total.

`PatientServiceImplTest` comprueba el alta con los datos de cobertura esperados, el rechazo de un afiliado duplicado sin crear otro paciente y la actualización de nombre y cobertura con conservación de los campos omitidos. También comprueba que una actualización no autorizada deje el estado intacto. La suite quedó sin verificaciones de interacciones y pasaron sus 15 tests y los 443 tests de `mvn -pl services -am test`.

`MedicServiceImplTest` comprueba el alta con los datos profesionales y de consultorio, la duración solicitada o el valor por defecto de 30 minutos, y que un DNI duplicado no cree otro médico. Los tests de edición comprueban los cambios guardados, los campos omitidos que se conservan y el estado intacto ante una edición no autorizada. La suite quedó sin verificaciones de interacciones. Pasaron sus 20 tests y los 443 tests de `mvn -pl services -am test`.

`PrescriptionServiceImplTest` comprueba los datos de la receta guardada, el contenido del adjunto y la eliminación del archivo temporal tras una creación exitosa. También comprueba que los rechazos de autorización no creen recetas ni carpetas y que un fallo al crear la carpeta o el adjunto no deje una receta guardada. La suite quedó sin verificaciones de interacciones. Pasaron sus 7 tests y los 443 tests de `mvn -pl services -am test`.

`RequestPrescriptionServiceImplTest` comprueba la solicitud guardada, la conservación del estado ante duplicados o transiciones inválidas, y los estados de aprobación y rechazo con sus notas. La aprobación comprueba además la receta vinculada, el contenido del adjunto y la eliminación del archivo temporal. El listado de solicitudes completadas comprueba los resultados y la paginación. La suite quedó sin verificaciones de interacciones. Pasaron sus 11 tests y los 443 tests de `mvn -pl services -am test`.

Se completaron las cinco suites restantes de `services`: autenticación comprueba los tokens devueltos y los errores; autorización clínica comprueba los recursos devueltos dentro del alcance del actor y el rechazo de accesos ajenos; estudios comprueba los estados, comentarios y adjuntos guardados; archivos comprueba la paginación, el almacenamiento temporal y qué archivos se borran o conservan; recuperación de contraseña comprueba el enlace enviado, el vencimiento, el cambio de contraseña y el uso único del token. La búsqueda de verificaciones de interacciones y capturas de Mockito en `services/src/test` ya no devuelve coincidencias.

Se revisaron los 14 archivos de `webapp` del inventario inicial: 10 de resources, 2 de providers, 1 de autorización y 1 de configuración de seguridad. Los tests comprueban respuestas, datos serializados, paginación, errores y permisos. Las operaciones de escritura de los casos revisados comprueban el estado resultante cuando corresponde. La búsqueda de `verify*`, `never`, `ArgumentCaptor`, `InOrder` e `inOrder` en los tests Java de `services`, `persistence` y `webapp` ya no devuelve coincidencias. Queda pendiente automatizar esa comprobación.

`mvn clean test` con Java 21 aprobó los 545 tests del reactor (246 de `persistence`, 197 de `services` y 102 de `webapp`).

En `persistence`, se quitaron las lecturas con `EntityManager` que preparaban casos en las suites de pacientes, médicos y horarios. Los tests de horarios verifican directamente por SQL los límites guardados tras crear, editar, recortar o dividir un bloque. Los tests de médicos verifican en la base los datos de consultorio y la duración de consulta. Volvieron a pasar los 545 tests del reactor.

Evidencia del 28 de noviembre de 2026: el `pom.xml` raíz ejecuta Checkstyle en la fase `validate` de cada módulo, sólo sobre `src/test/java`. Las reglas están inline en el pom, sin archivos externos. Rechazan los imports de `ArgumentCaptor`, `Captor`, `InOrder` y `org.mockito.verification`. También rechazan las llamadas a `verify`, `verifyNoInteractions`, `verifyNoMoreInteractions`, `verifyZeroInteractions`, `inOrder`, `never`, `times`, `atLeast`, `atLeastOnce`, `atMost`, `mockingDetails` y `should` de BDDMockito, con o sin prefijo `Mockito.`, aunque se importen con `Mockito.*`. Ignoran los comentarios y no confunden métodos propios como `verifyToken(...)`.

- `mvn validate` sobre el reactor completo terminó en `BUILD SUCCESS` con 0 violaciones en todos los módulos.
- Un test temporal en `services` con cada patrón prohibido hizo fallar `mvn -pl services validate`, con una violación por línea. Se eliminó después de la prueba.

### P1 — Remodelar password reset como recursos REST explícitos

`PasswordResetResource` expone dos operaciones distintas sobre `PATCH /api/users` y las selecciona exclusivamente mediante `Content-Type`: una solicita el email y otra consume el token, cambia la contraseña y emite una sesión. Esto no modifica una representación identificada de un usuario y convierte el media type en selector de casos de uso inconexos.

La checklist vigente indica que `PATCH` debe modificar campos reales del recurso y no inventar operaciones escondidas por MIME type. También exige recursos identificables y acciones fuera del path.

- [ ] Diseñar un recurso explícito para solicitudes de recuperación, por ejemplo una colección de password reset requests, sin exponer si el email existe.
- [ ] Diseñar una representación explícita para confirmar o consumir el token de recuperación.
- [ ] Usar `POST` para crear una solicitud cuando la operación no sea idempotente y conservar `202 Accepted` para evitar enumeración de emails.
- [ ] Definir la semántica de consumo del token como operación sobre un recurso identificable, sin convertir `PATCH /users` en dos comandos elegidos por media type.
- [ ] Actualizar links de email, SPA, documentación y tests de contrato en la misma tanda.
- [ ] Mantener el consumo de un solo uso, el vencimiento, la actualización transaccional y el fallback de autenticación ya implementados.

Criterio de cierre: cada URI identifica un recurso claro, el verbo expresa la semántica de la operación y el contrato no depende de un media type para ocultar dos comandos distintos sobre la colección de usuarios.

**Decisión del equipo.** Se evaluó separar las solicitudes y confirmaciones en dos recursos con `POST`. Se decidió descartar ese rediseño y conservar `PATCH /api/users` con sus media types, por la preferencia de mantener el uso de `PATCH` discutido durante la cursada. El checklist del rediseño queda abierto.

Se conserva la mejora de consumo del token. Una actualización condicional lo marca como usado solo si sigue vigente y sin usar. El cambio de contraseña se ejecuta después de esa actualización y dentro de la misma transacción.

### P1 — Separar autenticación inicial y refresh en el contrato HTTP

`POST /api/token` recibía un DTO que seleccionaba login o refresh según el campo `refreshToken`. La emisión y la renovación ahora tienen contratos explícitos en la colección `POST /api/tokens`.

- [x] Usar `Authorization: Basic` para la emisión inicial, con contraseña y correo codificados en UTF-8 y enviados sobre HTTPS.
- [x] Dar al refresh un media type propio y publicar la colección plural en el descriptor del API.
- [x] Devolver el par en `X-Access-Token` y `X-Refresh-Token` con `Cache-Control: no-store` en el login, el refresh y la confirmación de recuperación que emite una sesión.
- [x] Actualizar la SPA y los tests del contrato. Después del alta, la SPA intenta iniciar sesión con los datos recién ingresados. Si ese intento falla, muestra el login manual con el alta confirmada.

Criterio de cierre: login y refresh tienen contratos inequívocos, descubribles y cubiertos por tests, sin un DTO opcional que cambie silenciosamente la operación.

`mvn clean test` con Java 21 aprobó 565 tests de Java y 88 del frontend. Jersey comprobó ambas entradas de `POST /api/tokens`, los headers de respuesta y que enviar un refresh token con el media type de login no cambia la operación. La SPA probó el ingreso automático de ambos roles, el fallback al login manual y la renovación de descargas. La prueba del alta por navegador contra PostgreSQL queda para la pasada de despliegue.

### P1 — Restaurar el aislamiento de módulos Maven

Según **Modelo de Capas y Separación de Responsabilidades**, `webapp` debe compilar contra `interfaces` y `model`, mientras las implementaciones de `services` y `persistence` deben entrar con scope `runtime`. Antes del cambio, `webapp/pom.xml` declaraba `services` con scope `compile`.

- [x] Cambiar la dependencia `webapp -> services` a scope `runtime`.
- [x] Confirmar que persistence siga llegando en runtime sin quedar disponible para compilar código web contra implementaciones concretas.
- [x] Ejecutar `mvn dependency:tree` y documentar el grafo efectivo entre módulos.
- [x] Agregar una comprobación arquitectónica o de build que falle si `webapp` importa implementaciones de services o persistence.
- [x] Volver a ejecutar tests, package e inspección del WAR después del cambio de scopes.

Criterio de cierre: los errores de dependencia entre capas se convierten en errores de compilación y el WAR conserva todas las implementaciones necesarias en runtime.

Evidencia del 24 de noviembre de 2026:

- `mvn -pl webapp -am org.apache.maven.plugins:maven-dependency-plugin:3.7.0:tree '-Dincludes=ar.edu.itba.paw:*'` confirma que `webapp`, `services` y `persistence` consumen `interfaces` y `model` en `compile`. `interfaces` consume `model` en `compile`. La cadena `webapp -> services -> persistence` queda en `runtime`.
- El compilador de producción deja fuera las implementaciones del classpath. Maven Enforcer protege ese límite durante `validate`. Al cambiar temporalmente `services` a `compile`, `mvn -pl webapp validate` falla por la regla `enforce-module-isolation`.
- `mvn clean test` con Java 21 aprobó 543 tests Java (246 de persistence, 195 de services y 102 de webapp).
- `mvn clean package` con Java 21 terminó correctamente fuera del sandbox porque Turbopack abre un puerto local. `unzip -tq` confirmó la integridad del WAR y el listado del archivo confirmó `index.html` y los JAR de `interfaces`, `model`, `services` y `persistence`.

### P1 — Incorporar concurrencia condicional en actualizaciones REST

Antes del cambio, las lecturas de detalle generaban ETags, pero los `PATCH` podían sobrescribir una edición posterior. Ahora los cinco recursos de este P1 validan la revisión que el cliente leyó.

- [x] Cubrir la edición de médicos y pacientes, la cancelación de turnos, la actualización de estudios y la resolución de solicitudes de recetas.
- [x] Exigir `If-Match` y comparar el ETag del detalle con el de la revisión actual. Se bloquea la fila durante la comparación y la escritura en la misma transacción.
- [x] Responder `412 Precondition Failed` ante un ETag obsoleto y `428 Precondition Required` cuando falta `If-Match`.
- [x] Conservar en la SPA el ETag de la representación que se editó, enviarlo al guardar y mostrar un mensaje para recargar ante un conflicto de versión.
- [x] Probar dos escrituras concurrentes con la misma revisión y comprobar que se persiste una sola.

Criterio de cierre: una actualización basada en una versión obsoleta no pisa silenciosamente una modificación más nueva.

Cada operación REST de escritura usa una única firma de servicio que exige comprobar la revisión. La lectura con bloqueo se usa dentro de esa transacción.

El reactor con Java 21 aprobó 561 tests de Java y 84 del frontend. La prueba concurrente usa dos transacciones independientes con Hibernate y HSQLDB. El servicio comprueba que un perfil desactualizado se rechaza sin cambios, Jersey cubre las respuestas `412` y `428`, y el cliente verifica que envía el ETag que recibió al abrir el perfil. La verificación manual sobre PostgreSQL queda para las pruebas de despliegue.

### P2 — Corregir el contrato de creación masiva de horarios

`POST /api/schedules/batch` introduce una variante especial en el path. La creación devuelve `201 Created` con `Location: /api/schedules`, que identifica la colección y no un recurso creado concreto. El body contiene varios recursos.

- [ ] Decidir si una colección de horarios se crea enviando una representación individual o una lista al mismo `POST /api/schedules` mediante negociación de contenido.
- [ ] Evitar que `batch` funcione como nombre de operación o detalle de implementación en la URI.
- [ ] Definir qué identifica `Location` cuando una solicitud crea varios recursos.
- [ ] Considerar un recurso de operación/lote identificable si la creación masiva necesita identidad y seguimiento propios.
- [ ] Documentar atomicidad y respuesta cuando sólo uno de los horarios solicitados es inválido o entra en conflicto.
- [ ] Cubrir el contrato definitivo con tests de status, `Location`, body y rollback integral.

Criterio de cierre: la URI modela un recurso, `Location` identifica correctamente el resultado y la atomicidad de la creación múltiple queda explícita.

### P2 — Evitar duplicar IDs internos y links relacionados en DTOs

Los DTOs exponen links HATEOAS, pero varias representaciones también publican `medicId`, `patientId`, `appointmentId` y otros identificadores de relaciones. Se recomienda que el cliente navegue por URIs y que no dependa de foreign keys o IDs internos sueltos cuando ya existe un link relacionado.

- [x] Inventariar los IDs duplicados en las respuestas de turnos, estudios, recetas, solicitudes de recetas y horarios.
- [x] Retirar los IDs de relación duplicados y conservar el `id` del propio recurso y sus links.
- [x] Conservar los parámetros de filtro y los IDs que reciben los comandos de alta, como `patientId` para un estudio sin turno u `oldPrescriptionId` para pedir una renovación.
- [x] Actualizar el frontend para seguir los links del listado de solicitudes. En altas desde un turno, enviar `appointmentId` y dejar que el servidor determine el paciente.

Criterio de cierre: el cliente no necesita conocer nombres de foreign keys ni reconstruir URIs que el API ya publica.

Se actualizó el ETag de los detalles afectados para revalidar las representaciones que quedaron en caché. `mvn clean test` con Java 21 aprobó 570 tests de Java y 90 del frontend, incluidas las cinco pruebas de respuestas JSON y las dos de alta desde un turno.

### P2 — Revisar filtros parciales de DNI y afiliado en la colección general

Desde el PR #72, un médico puede filtrar `GET /api/patients` por `idNumber` y `affiliateNumber` con coincidencia parcial también en la vista de todos los pacientes. La representación resumida oculta esos datos, pero con búsquedas parciales sucesivas un médico podría deducir el DNI o el afiliado de pacientes que no atiende. Se habilitó así por decisión del equipo.

- [ ] Confirmar con el equipo si se mantiene el comportamiento actual.
- [ ] Si no se mantiene, limitar esos filtros a los pacientes del médico o exigir coincidencia exacta en la colección general.
- [ ] Agregar tests de API que fijen el comportamiento elegido.

Criterio de cierre: el comportamiento de estos filtros es una decisión explícita, documentada y cubierta por tests.

### P2 — Corregir errores de tipos en tests del frontend

`npx tsc --noEmit` informaba 13 errores en archivos de test. No rompían `npm test` ni `npm run build`, pero indicaban tests que no respetaban los tipos de los componentes y hooks que prueban.

- [x] Corregir los 7 errores de `src/lib/hooks/use-url-list-state.test.ts` (globals de Vitest sin tipar y parámetros con `any` implícito).
- [x] Corregir los 5 errores de `src/components/pagination/page-size-selector.test.tsx`.
- [x] Corregir el error de `src/features/detail-pages-resilience.test.tsx`.
- [x] Ejecutar el chequeo de tipos del frontend automáticamente en el build Maven.

Evidencia del 23 de noviembre de 2026 (PR #74):

- Los dos primeros archivos usaban `describe`, `it`, `expect` y `vi` como globales de Vitest sin importarlos. Ahora los importan desde `vitest`, como el resto de los tests.
- `detail-pages-resilience.test.tsx` llamaba `mockReset` también sobre la función de traducción. Ahora usa `vi.isMockFunction`.
- El PR agregó el script `npm run typecheck`. Desde la integración al reactor, Maven lo ejecuta en `test` y el script genera los tipos de rutas de Next antes de `tsc --noEmit`.

Criterio de cierre: el chequeo de tipos termina sin errores y se ejecuta en el build. Ver **“10. Integrar formalmente el frontend al reactor Maven”**.

### P2 — Actualizar documentación ejecutable y de despliegue -- NOTA DE GIANNA: no se a que se refiere con esto

El `README.md` raíz sólo contiene credenciales de prueba. `medlink-web/README.md` todavía presenta como “próximo paso” implementar login contra `POST /api/token` y reconstruir sesión con `GET /api/me`, aunque el login ya existe y no hay un endpoint `/api/me` en el API actual.

- [ ] Reescribir el README raíz con prerrequisitos, configuración externa, comandos de test/build, ejecución local, generación del WAR y despliegue en Tomcat.
- [ ] Documentar el context path real y cómo configurar `APP_BASE_URL`, base de datos y SMTP sin editar archivos versionados.
- [ ] Documentar usuarios de prueba por rol sin confundirlos con credenciales productivas.
- [ ] Actualizar `medlink-web/README.md` para describir el flujo de autenticación realmente implementado.
- [ ] Eliminar la referencia inexistente a `GET /api/me` o implementar y documentar ese recurso si se decide que forma parte del contrato.
- [ ] Mantener `REST-API.md` sincronizado con paths, media types, errores, auth, paginación, ETags y links actuales.
- [ ] Agregar un procedimiento de smoke test sobre el WAR desplegado en Tomcat.

Criterio de cierre: una persona que parte de un checkout limpio puede probar, empaquetar y desplegar la aplicación siguiendo únicamente la documentación versionada.

## Pendientes heredados sin cambios de redacción

Los siguientes puntos se copian literalmente de `AUDITORIA_PAW_2025B_09.md`. No se incluyen los ítems tachados o marcados allí como descartados, fuera de alcance, no aplicables o no exigidos.


### Etapa 7 - Optimización, robustez del cliente y terminación

2. Completar **“Completar cache y optimización”**.
3. Completar **“Terminar cobertura frontend y limpieza”**.
4. Ejecutar toda la **“Validación final de entrega”** y el smoke test médico-paciente.

Criterio de cierre final: todas las comprobaciones de entrega están marcadas con evidencia obtenida sobre el WAR y el entorno de despliegue reales.

#### Permitir cargar precio de consulta y obras sociales

- [x] Verificar que el médico pueda establecer y editar el precio de la consulta desde su perfil.
- [x] Mostrar el precio donde sea relevante antes de solicitar un turno.
- [x] Modelar las obras sociales aceptadas por el médico.
- [x] Permitir agregar y quitar obras sociales desde la edición del perfil.
- [x] Mostrar las obras sociales en el detalle del médico y antes de solicitar un turno.
- [ ] Evaluar filtro por obra social si se incorpora un catálogo o un criterio común para los nombres.
- [x] Persistir ambos datos y exponerlos mediante DTOs y recursos REST apropiados.
- [x] Guardar las obras sociales como una colección de nombres por médico en una tabla asociada.
- [x] Agregar validaciones y tests de API/frontend.

Ambos campos son opcionales en el alta y la edición. Los campos omitidos en `PATCH` conservan su valor actual. Un importe de `0` representa precio no informado y una lista vacía representa obras sociales no informadas. Se muestran antes de solicitar el turno como información del profesional.

La migración aditiva para PostgreSQL está en `persistence/src/main/resources/db/appointment_price_migration.sql`. Ejecutarla antes de desplegar sobre una base existente. Se probó dos veces sobre una base temporal y se comprobó que conserva tanto un precio de `0` como uno informado y una obra social ya guardada.

`mvn clean package` aprobó 550 tests Java y 74 del frontend. Hay pruebas del esquema y las escrituras con SQL, de las reglas del servicio, del mapeo del `PATCH` y de la visualización en perfil y reserva.

#### Volver a comprobar las correcciones de la primera entrega

- [ ] Mostrar la disponibilidad del profesional sin obligar a iniciar el flujo de reserva o desplazarse. Requiere una decisión de UX/nuevo recorrido y no se implementó en esta tanda; queda documentado para la etapa 5.
- [ ] Las credenciales versionadas siguen pendientes por decisión del equipo y permanecen registradas en **“Retirar y rotar todos los secretos publicados”**.
- [ ] La inconsistencia histórica `null`/`Optional` está resuelta en las lecturas, pero algunos comandos de escritura todavía usan `null` para indicar que no hubo actualización. Es deuda técnica acotada, no una regresión del contrato REST.
- [ ] Todavía se construyen `User` en `UserServiceImpl` y objetos `File` al materializar staging. No sucede en controllers/resources ni crea entidades clínicas parciales, pero se conserva como deuda de diseño para no ampliar este trabajo a otro refactor de dominio.

### 10. Integrar formalmente el frontend al reactor Maven

- [x] Convertir `medlink-web` en un módulo Maven de frontend o implementar una estructura equivalente igual de reproducible.
- [x] Declararlo en el POM padre.
- [x] Hacer que `webapp` dependa explícitamente del módulo frontend para asegurar el orden.
- [x] Usar instalación reproducible basada en `package-lock.json`, idealmente `npm ci`.
- [x] Ejecutar tests y build frontend desde Maven.
- [x] Verificar que `mvn clean` elimine outputs frontend anteriores.
- [x] Inspeccionar el WAR después de un build limpio.

Criterio de cierre: `mvn clean package` debe instalar dependencias, ejecutar tests, construir la SPA y empaquetar exclusivamente los assets del build actual.

Evidencia del 24 de noviembre de 2026:

- `medlink-web` es un módulo Maven con packaging `pom` y una dependencia `runtime` explícita desde `webapp`. Instala Node v22.14.0 y ejecuta `npm ci` en `medlink-web/target/frontend` a partir de una copia del código y de `package-lock.json`.
- `mvn clean test` pasó con 545 tests Java y 72 tests frontend. ESLint y TypeScript también terminaron correctamente. ESLint informó el aviso de datos antiguos de `baseline-browser-mapping`.
- `mvn -pl medlink-web clean` eliminó la exportación y los demás artefactos de `target` después del empaquetado. El `node_modules` y el `out` locales de desarrollo permanecieron intactos.
- `mvn -pl webapp -am clean package` pasó en una copia del código sin `node_modules`, `out` ni artefactos previos. Se verificó la integridad del WAR, la presencia de todos los archivos exportados, la coincidencia de `index.html` y del listado de `_next/static` con la exportación recién generada, y las referencias al context path `/paw2025b-09`.

### 11. Completar cache y optimización

- [x] Mantener ETag/304 para representaciones dinámicas donde corresponda.
- [x] Aplicar caché larga e `immutable` a los assets con huella identificada en el WAR.
- [x] Servir el HTML de la SPA, `index.html` y `404.html` con revalidación.
- [x] Mantener el logo y otros recursos estáticos de URL estable con revalidación. Los archivos del API conservan caché privada.
NOTA GIANNA: NO SE SI ES NECESARIO ESTO
- [ ] Agregar cache por URI/identity map en el cliente.
- [ ] Deduplicar requests en vuelo, no sólo UUIDs dentro de un único batch.
- [ ] Ejecutar Lighthouse o una verificación equivalente.

La política estática se aplica antes de Spring Security a recursos públicos existentes que el WAR sirve por `GET` o `HEAD`. El build empaquetó 41 assets de Next que reúnen la condición para `immutable`. El HTML, los manifiestos excluidos y el logo se revalidan. Las pruebas de Jersey cubren `304` para el detalle médico sin cambios y `200` con un ETag nuevo ante una revisión distinta.

La verificación HTTP del WAR en Jetty local confirmó `no-cache` para `/`, `/login/`, `/index.html`, `/404.html`, el logo de URL estable y el logo generado. Un JS y un CSS con huella devolvieron `public, max-age=31536000, immutable`. El mismo JS conservó esa política en `HEAD`. Un asset inexistente devolvió `404` con `no-store` y el índice del API también devolvió `no-store`.

El ETag del detalle de turno ahora contempla los nombres de los participantes y el estado derivado de la fecha. Las pruebas de Jersey cubren `304` sin cambios, `200` con un ETag nuevo tras cambiar el nombre del paciente y `412` al intentar cancelar con el ETag anterior. La cancelación con el ETag vigente devuelve `204`.

El ETag del detalle completo de paciente ahora incluye la edad calculada. Las pruebas de Jersey cubren `304` si la edad sigue igual, `200` con un ETag nuevo tras un cumpleaños y la validación de ambos valores en `PATCH`.

En una base PostgreSQL temporal, al eliminar el turno se quitó el vínculo en estudios y recetas. Con el esquema base, el `updated_at` de ambos quedó igual. Al cargar además `after_schema.sql`, el `updated_at` cambió. Los ETags de estudios y recetas ahora incluyen el vínculo al turno y el de solicitudes de receta incluye el vínculo a la receta nueva. Las pruebas de Jersey cubren `200` con un ETag nuevo cuando desaparece un vínculo con la misma revisión de la fila y la validación con `If-Match` en estudios y solicitudes.

Con el WAR actualizado en Jetty y una cuenta de prueba en PostgreSQL aislado, `curl` confirmó `200` con ETag y caché privada, seguido de `304` sin cuerpo con `If-None-Match`, en los detalles de médico, paciente, turno, estudio, receta y solicitud de receta. Cambiar el nombre del paciente devolvió `200` con un ETag nuevo para el turno. La cancelación con el ETag vigente devolvió `204`. Los detalles de estudio, receta y solicitud devolvieron `200` con ETags nuevos tras quitar sus vínculos, usando solo el esquema base.

Queda repetir la verificación en Tomcat.

### 12. Mejorar el cliente HTTP y el refresh

- [x] Aplicar el flujo de refresh también a descargas realizadas mediante `apiFetchBlob`.
- [x] Cerrar la sesión cuando el refresh falle definitivamente.
- [x] Revisar almacenamiento de access y refresh tokens frente a XSS.
- [x] Usar los links HATEOAS de recursos relacionados que ya entrega el API en las pantallas revisadas.

`apiFetchBlob` comparte el mecanismo de renovación de las peticiones JSON. Ante un `401`, si la renovación tiene éxito, reintenta la descarga una vez con el access token nuevo. Un `403` se propaga directamente. Cuando el refresh en `POST /api/tokens` devuelve `401`, el cliente descarta ambos tokens y la pantalla protegida vuelve al login. Los errores de red o del servidor durante la renovación conservan los tokens para permitir otro intento. La petición original conserva su `401` si no pudo renovarse.

La revisión de almacenamiento constató que ambos tokens quedan en `localStorage` y que JavaScript del mismo origen puede leerlos si se ejecuta código por XSS. Se conserva por ahora la persistencia de sesión al recargar. Migrar el refresh token a una cookie `HttpOnly` requiere revisar el contrato con el backend y las protecciones frente a CSRF. El riesgo de exposición sigue abierto.

El frontend usa los links del perfil, de las colecciones relacionadas, de los adjuntos y de las operaciones sobre recursos ya cargados. Cuando el API sólo provee un ID, se conserva la ruta canónica correspondiente.

`mvn -pl medlink-web test` aprobó los 83 tests del frontend y el chequeo de tipos. La cobertura incluye la descarga tras renovar, el cierre de sesión y la vuelta al login, el manejo de errores temporales y el uso de un enlace de colección con filtros.

### 14. Terminar cobertura frontend y limpieza

- [x] Agregar tests de formularios de alta y edición.
- [x] Agregar tests de listados, filtros y paginación sincronizados con URL.
- [x] Agregar tests de rutas protegidas y roles.
- [x] Agregar tests de estados loading, empty, 401, 403, 404 y error global.
- [x] Agregar tests del flujo de archivos y refresh.
- [x] Resolver los seis warnings actuales de ESLint.
- [x] Revisar textos y pluralización de i18n.

Nota de esta auditoría: `npm run lint` ya no reporta los seis warnings históricos de ESLint, pero la casilla se conserva literalmente y sin completar como se solicitó. Antes de cerrarla debe registrarse evidencia actualizada en el documento fuente o en la implementación.

Evidencia del 28 de noviembre de 2026:

- Formularios de alta y edición: ya cubrían registro de médico y paciente, login, recuperación de contraseña y edición del perfil. Se agregó el alta de estudio: campos obligatorios con foco en el primero inválido, subida de órdenes antes de crear el estudio, rechazo de archivos de más de 5 MB y bloqueo para pacientes.
- Listados, filtros y paginación sincronizados con URL: además de pacientes, el listado de médicos lee página, tamaño, vista y especialidad desde la URL. Al avanzar de página conserva los filtros y al cambiar el tamaño o la especialidad vuelve a la primera página.
- Rutas protegidas y roles: el shell autenticado redirige al login sin sesión y no muestra la pantalla protegida. Ofrece pacientes y horarios sólo al médico y el buscador de médicos sólo al paciente. Las pantallas exclusivas de un rol muestran su mensaje de acceso denegado y no consultan el API.
- Estados: hay tests de carga del shell y del listado de médicos, vacíos con y sin filtros, 401, 403 y 404 en el detalle de médico, 404 al cargar resultados de un estudio, error global de sesión y las páginas globales de error y 404.
- Archivos y refresh: el cliente HTTP ya cubría la descarga con renovación de sesión. Se agregó la carga de resultados: sube cada archivo, envía los IDs con el ETag de la revisión abierta, informa un `412` como conflicto de versión y rechaza archivos de más de 5 MB.
- ESLint: `npm run lint` termina sin errores ni warnings. Sólo informa que los datos de `baseline-browser-mapping` están desactualizados, que es un aviso de la dependencia y no del código.
- i18n: un test comprueba que español e inglés tengan las mismas keys y los mismos placeholders, que no haya textos vacíos y que toda key literal usada en `src` y `app` exista en ambos idiomas. También exige la forma singular de cada contador de resultados. Con esa regla se corrigieron turnos, estudios, recetas y solicitudes, que mostraban "1 turnos encontrados". La revisión de textos visibles puntuales, como estados sin traducir, sigue en las notas del equipo de **“Validación final de entrega”**.
- `npm test`: 25 archivos y 120 tests aprobados. `npm run typecheck` y `npm run lint` terminan sin errores.

## Validación final de entrega

Prueba local del 24 de noviembre de 2026 en Tomcat 9.0.124 bajo `/paw2025b-09`: la ruta directa `/login/` devolvió `200` con HTML y `/api/` devolvió `200` con JSON. El logo estaba en el WAR, pero el navegador pedía `/logo.png` fuera del context path y recibía `404`. Se cambió a una importación estática en el inicio de sesión, las pantallas de recuperación de contraseña y el menú autenticado. El nuevo WAR contiene el logo generado y la exportación lo referencia bajo `/paw2025b-09/_next/static/media/`. Queda pendiente desplegar el WAR corregido y confirmar en el navegador el flujo autenticado completo.

- [ ] Repositorio limpio y sin secretos.
- [ ] `mvn clean test` en verde.
- [x] Tests frontend en verde desde Maven.
- [ ] `mvn clean package` en verde desde un checkout limpio.
- [ ] WAR único con `index.html`, rutas SPA, assets y backend.
- [ ] Root y deep links funcionan bajo `/paw-2025b-09`.
- [ ] API válida responde JSON.
- [ ] API inexistente responde 404 JSON, no HTML.
- [ ] 401 y 403 tienen semántica y cuerpo correctos.
- [ ] ETag/304 funciona.
- [ ] Assets hasheados tienen cache largo; `index.html` no.
- [ ] Ningún usuario accede a información clínica ajena.
- [ ] Registro, login, logout y recuperación de contraseña funcionan.
- [ ] Todos los enlaces enviados por mail funcionan en producción.
- [ ] README documenta ejecución, despliegue y usuarios de prueba por rol.
- [ ] EL FLUJO DE TODA LA APLICACION FUNCIONA BIEN TANTO CON CURL COMO EN EL FRONT (por ejemplo, se muestra nombre del consultorio vacio aunque nunca lo hacemos llenar por eso siempre esta vacio, hay que sacar eso en el detalle del medico. despues tambien en detalle de medico aparece esto "Este profesional todavía no tiene estudios visibles en este resumen." cuando deberia ser un mensaje mas tipo este profesional todavia no te hizo hacer estudios o algo asi. MIRAR TODOS LOS DETALLES DEL FRONT Y AJUSTARLOS SI NO TIENEN SENTIDO LAS COSAS)
- [ ] el servidor del itba es tomcat, fijarse si nuestro deploy va a funcionar 
- [ ] antes de hacer el deploy tener un dump de la bd como respaldo
- [ ] mejorar la interfaz de como agregar un horario siendo medico, sacar mensajes y hacer que sea mas facil elegir los horarios
- [ ] chequear que todos los botones tipo submit quedaron no permiten hacer doble click en el front
- [ ] chequear que en el front las citas dicen SCHEDULED en vez de agendado osea que hay cosas mal, por favor revisar todo el front porque tiene unas inconsistencias barbaras
- [ ] por ejemplo el boton de guardar cambios deberia estas deshabilitado hasta hacer un cambio en el formulario

## Comprobaciones adicionales antes de cerrar la auditoría

- [ ] Ejecutar el WAR en la versión concreta de Tomcat usada por el ITBA, no sólo inspeccionar el ZIP.
- [ ] Verificar root, deep links y refresh de todas las rutas exportadas de Next bajo el context path real.
- [ ] Comprobar con el contenedor real que el `<error-page>` global de 404 no convierta errores de `/api/*` en `404.html`.
- [ ] Comprobar headers reales de `index.html`, `404.html`, assets hasheados, JSON dinámico y archivos descargables.
- [ ] Verificar que las reglas `rewrites` de desarrollo no formen parte del supuesto de despliegue estático; Next advierte durante el build que rewrites, redirects y headers no se aplican con `output: export`.
- [ ] Ejecutar el smoke test con una base vacía permitida por el alcance y con una copia de la base de despliegue respaldada.
- [ ] Medir Lighthouse o equivalente sobre el WAR desplegado, no sobre `next dev`.
- [ ] Revisar los logs de tests: actualmente la suite imprime advertencias severas de registro duplicado/ignorado de providers Jersey en `ApiEndpointContractTest`, aunque los tests terminen en verde.
- [ ] Configurar el logging de tests para que los fallos esperados no oculten errores reales entre grandes stack traces y mensajes DEBUG.
- [ ] Confirmar manualmente media types, `Location`, `Link`, `X-Total-Count`, `ETag`, `WWW-Authenticate`, 401, 403, 404, 405, 406, 409, 412, 415 y 422 sobre el WAR real.

## Orden recomendado actualizado

1. Retirar y rotar secretos publicados.
2. ~~Medir y corregir N+1 en colecciones y DTOs.~~ Listados corregidos en el PR #71 y detalles de médicos, turnos y pacientes revisados con la sesión cerrada. El filtro se conserva por decisión del equipo.
3. Reescribir los tests acoplados a implementación según las reglas.
4. Remodelar password reset y autenticación/refresh como recursos REST inequívocos.
5. ~~Restaurar scopes Maven entre capas.~~ Ver la evidencia del cambio en **“P1 — Restaurar el aislamiento de módulos Maven”**.
6. Completar precio de consulta y obras sociales.
7. ~~Integrar tests, lint y build frontend al reactor reproducible.~~ Ver **“10. Integrar formalmente el frontend al reactor Maven”**.
8. Completar cache, refresh, HATEOAS y control de concurrencia con ETags.
9. Corregir UX, textos, estados, formularios y cobertura frontend.
10. Ejecutar smoke médico-paciente y contrato HTTP sobre el WAR desplegado en Tomcat.
11. Completar documentación, respaldo de base y checklist final con evidencia.
