# Auditoría y lista de cambios — PAW 2025B Grupo 09
# DEPRECATED: todo lo que quedaba por hacer se paso a paw-2025b-09/Docs/AUDITORIA_PAW_2025B_09_NUEVA.md
Fecha de auditoría: 12 de septiembre de 2026.

Repositorio auditado: `paw-2025b-09`, rama `dev`, commit `3718bc6`.

## Estado general

El proyecto está avanzado y contiene una base correcta de API REST + SPA, pero todavía no está listo para entregar. La etapa 0 dejó el build y los tests en verde; la etapa 1 quedó parcialmente cerrada con autorización clínica, XSS, exposición de datos y uploads seguros resueltos. La etapa 2 está en curso y ya cerró la paginación de colecciones crecientes y el ciclo de vida transaccional del staging de archivos. La etapa 3 quedó cerrada con el contrato HTTP cubierto, los helpers de estado de base unificados y una medición reproducible de cobertura. La etapa 4 restauró el flujo REST/SPA de recuperación de contraseña, el login posterior y los enlaces de email. Los secretos continúan postergados por decisión del equipo y siguen pendientes las regresiones funcionales introducidas al retirar MVC/JSP.

## Por dónde seguir después del refactor de resources

Esta sección es una **hoja de ruta**, no una segunda lista de requisitos. Las casillas detalladas que aparecen más abajo siguen siendo la fuente de verdad y no se elimina ni se considera resuelto ningún punto por aparecer resumido acá.

### Seguimiento de etapas

Actualizar el estado y la fecha al cerrar cada etapa; conservar la evidencia y las casillas de detalle en sus secciones correspondientes. `Pendiente` significa que todavía no se verificó el criterio de cierre, aunque haya tareas individuales terminadas.

| Etapa                       | Estado                | Última actualización | Próximo paso                                               |
| --------------------------- | --------------------- | -------------------- | ---------------------------------------------------------- |
| 0. Estabilizar el refactor  | Completa              | 2026-09-21           | Continuar con etapa 1                                      |
| 1. Seguridad                | Parcialmente completa | 2026-09-23           | Secretos postergados por decisión del equipo               |
| 2. Datos y concurrencia     | Parcialmente completa | 2026-09-24           | `ScheduleResource` postergado junto con el borrado parcial |
| 3. Contrato HTTP y pruebas  | Completa              | 2026-10-02           | Continuar con etapa 4                                      |
| 4. Password reset y emails  | Completa              | 2026-10-13           | Continuar con etapa 5                                      |
| 5. Flujos funcionales       | Pendiente             | —                    | Completar recorridos médico-paciente                       |
| 6. Build, base y despliegue | Pendiente             | 2026-11-19           | Build frontend y prueba en Tomcat                          |
| 7. Optimización y cierre    | Pendiente             | —                    | Cliente, cache y validación final                          |

Los refactors específicos de `AppointmentResource`, `FileResource`, `ExamResource`, `PrescriptionResource`, `RequestPrescriptionResource`, `MedicResource`, `PatientResource`, `ScheduleResource`, `AuthApiResource` y `ApiRootResource` ya figuran mayormente terminados. La revisión transversal quedó cerrada en la etapa 0; corresponde continuar con la etapa 1.

### Etapa 0 - Cerrar y estabilizar el refactor realizado

Objetivo: comprobar que lo marcado como hecho funciona en conjunto antes de sumar más cambios.

1. [x] Ejecutar primero los ítems de **“Recuperar el build Maven en verde”**.
2. [x] Correr la suite de services, persistence y resources agregada durante los refactors. Verificado el 2026-09-21 con `mvn clean test` desde la raíz (`BUILD SUCCESS`).
3. [x] Revisar las casillas generales de **“P1 - Alta prioridad: mover casos de uso fuera de `webapp`”** y **“Resultado arquitectónico esperado”**. Esas casillas son criterios globales: se marcan al verificar el resultado, no exigen repetir cada refactor.
4. [x] Revisar la **“Regla de validación integral de formularios”** en los formularios tocados.
5. [x] Dejar para más adelante el bloque **“P2 - Prioridad media: eliminar plumbing HTTP repetido”**, salvo que una duplicación impida corregir seguridad o errores de contrato.

Criterio para avanzar: build verde, tests del refactor verdes y ningún resource/handler restante coordinando escrituras de negocio fuera de una única transacción de servicio.

Etapa 0 cerrada el 2026-09-21: `mvn clean test`, `mvn clean package` y las pruebas de la SPA terminaron en verde; la revisión arquitectónica confirmó una operación transaccional de servicio por escritura. El punto 5 no requiere cambios ahora: el bloque P2 conserva sus casillas pendientes y se retomará en la etapa 3. En esta revisión no se identificó una duplicación que impida corregir seguridad o errores de contrato.

### Etapa 1 - Resolver los riesgos críticos de seguridad

Hacer esta etapa inmediatamente después de obtener una baseline ejecutable; la rotación externa de credenciales no necesita esperar al build.

1. Completar **“Retirar y rotar todos los secretos publicados”**.
2. [x] Completar **“Corregir la autorización de datos clínicos”** junto con sus pruebas negativas entre usuarios.
3. [x] Completar **“Corregir XSS en cobertura y plan”** y extender la revisión a los demás campos libres indicados.
4. [x] Revisar **“Reducir la exposición de datos personales”**.
5. [x] Completar las protecciones de **“Limitar uploads”** que afecten seguridad, especialmente tamaño, tipo real, nombre y autorización.

Criterio para avanzar: no hay secretos utilizables en Git/WAR, no se puede acceder a información clínica ajena alterando UUIDs o filtros y ningún dato ingresado por usuarios se ejecuta como HTML/script.

Etapa 1 cerrada parcialmente el 2026-09-23: los puntos 2 a 5 están implementados y verificados. El punto 1, retiro y rotación de secretos, permanece pendiente por decisión del equipo; por ese motivo todavía no se cumple el criterio integral de cierre de la etapa. La limpieza periódica de staging huérfano se conserva en la etapa 2 como problema de ciclo de vida y atomicidad.

### Etapa 2 - Cerrar problemas graves de datos y concurrencia

1. [x] Completar **“Corregir todos los `findAll` sin paginación”**.
2. [x] **Alcance reducido por decisión del equipo:** en **“Evitar pedidos de estudio duplicados por doble click”** se conserva únicamente la protección de usabilidad en frontend. La garantía adicional de backend queda descartada.
3. [x] Verificar staging huérfano y atomicidad de archivos dentro de **“Limitar uploads”**.
4. [x] Terminar el punto pendiente de `ScheduleResource` junto con **“Permitir borrar intervalos parciales del calendario”**.

Criterio para avanzar: no se pagina en memoria una colección creciente, las operaciones repetidas no crean duplicados y las escrituras compuestas no dejan estado parcial.

El punto 3 se cerró el 2026-09-24: los archivos temporales se consumen dentro de la misma transacción que crea o actualiza su estudio/receta y un proceso periódico elimina staging no asociado con más de 24 horas. No fue necesario modificar el esquema. El punto 4 se cerró el 2026-10-13 con la eliminación transaccional de subintervalos de disponibilidad y la división atómica de franjas intermedias. El punto 2 conserva el alcance de frontend aceptado por el equipo.

### Etapa 3 - Fijar el contrato HTTP y automatizar su verificación

1. [x] Completar **“Uniformar todos los errores del API”**.
2. [x] Completar **“Agregar tests del API y de seguridad”**.
3. [x] Terminar los puntos aplicables de **“P2 - Prioridad media: eliminar plumbing HTTP repetido”**: paginación, parámetros tipados, principal, validación declarativa, mappers y respuestas de colección.
4. [x] Completar **“Mantener y extender la cobertura de tests”**, **“Unificar helpers de validación de estado de base de datos”** y **“Volver a comprobar las correcciones de la primera entrega”**.

Criterio para avanzar: seguridad, errores, media types, paginación, ETag, 401/403/404 y archivos quedan cubiertos por pruebas repetibles y usan contratos consistentes.

Etapa 3 cerrada el 2026-10-02: `mvn clean verify` ejecuta la suite Java y genera reportes JaCoCo por módulo; `npm run test:coverage` ejecuta Vitest y genera reportes V8. La cobertura global todavía no se usa como gate porque la SPA parte de un baseline bajo; el trabajo para ampliar sus flujos sigue explícitamente pendiente en **“Terminar cobertura frontend y limpieza”** y no se oculta detrás del cierre de esta etapa.

### Etapa 4 - Restaurar password reset y corregir emails

El orden interno importa porque los enlaces y el login automático dependen de que exista primero el flujo REST/SPA de recuperación.

1. [x] Completar **“Restaurar el flujo de recuperación de contraseña”**.
2. [x] Completar **“Dejar al usuario autenticado después de recuperar la contraseña”**.
3. [x] Completar **“Corregir todos los enlaces enviados por email”**.
4. [x] Cerrar el punto pendiente de **“Completar los headers de los emails”** verificando todos los CTA contra las rutas reales.

Criterio para avanzar: el usuario solicita el reset, consume una sola vez un token válido, establece la contraseña, queda autenticado según la decisión tomada y todos los CTA abren la SPA desplegada bajo el context path real.

### Etapa 5 - Completar los flujos funcionales que faltan

1. [x] Completar **“Conservar la recomendación de duración de turnos”**.
2. [x] Completar **“Permitir borrar intervalos parciales del calendario”**.
3. Completar **“Permitir cargar precio de consulta y obras sociales”**.
4. Ejecutar **“Preservar el flujo médico-paciente completo”** después de implementar los puntos anteriores.
5. Corregir los textos, datos vacíos y decisiones de interfaz anotados en **“Validación final de entrega”**, incluida la carga de horarios.

Criterio para avanzar: los recorridos principales funcionan de punta a punta para médico y paciente, tanto desde la SPA como desde el API, sin mensajes o campos que no tengan sentido funcional.

### Etapa 6 - Hacer reproducible el build, la base y el despliegue

1. [x] **“Implementar migraciones productivas reproducibles”**: requisito descartado por no corresponder al alcance del cuatrimestre 2025B.
2. Completar **“Integrar formalmente el frontend al reactor Maven”**.
3. Preparar y probar el deploy en el Tomcat del ITBA.
4. Probar el despliegue con la configuración de base exigida en 2025B; conservar un dump antes del despliegue real.
5. Verificar el WAR resultante y documentar ejecución, despliegue y usuarios de prueba en el README.

Criterio para avanzar: desde un checkout limpio se construye un único WAR reproducible y el artefacto funciona en el Tomcat objetivo con la configuración de base exigida en 2025B.

### Etapa 7 - Optimización, robustez del cliente y terminación

1. Completar **“Mejorar el cliente HTTP y el refresh”**. La revocación server-side sólo se implementa si se toma explícitamente esa decisión de producto; no bloquea por sí sola un esquema JWT stateless correctamente justificado.
2. Completar **“Completar cache y optimización”**.
3. Completar **“Terminar cobertura frontend y limpieza”**.
4. Ejecutar toda la **“Validación final de entrega”** y el smoke test médico-paciente.

Criterio de cierre final: todas las comprobaciones de entrega están marcadas con evidencia obtenida sobre el WAR y el entorno de despliegue reales.

## Cosas que me parece a mí que hay que ajustar

### 4. Permitir elegir la cantidad de elementos por página

- [x] Agregar en todos los listados paginados un selector visible de cantidad de elementos por página.
- [x] Ofrecer un conjunto acotado de opciones, por ejemplo 10, 20 y 50 elementos.
- [x] Enviar la opción elegida mediante el query param `pageSize` que ya entiende el API.
- [x] Mantener `pageSize` sincronizado con la URL para que sobreviva a refresh, bookmarks y navegación atrás/adelante.
- [x] Volver a la página 1 cuando cambie el tamaño para evitar quedar en una página inexistente.
- [x] Conservar la selección al cambiar filtros u ordenamiento.
- [x] Validar en backend mínimos y máximos razonables, sin aceptar cantidades ilimitadas.
- [x] Probar el selector en appointments, exams, prescriptions, prescription requests, patients, medics y cualquier otro listado paginado.

Criterio de cierre: el usuario puede elegir una cantidad permitida y el listado, la URL, los links de paginación y `X-Total-Count` permanecen consistentes.

### 5. Arreglar el detalle del médico

- [x] Reproducir el fallo entrando desde el listado de médicos y también mediante un deep link directo.
- [x] Confirmar si falla la ruta SPA `/medics/detail?id=...`, el fetch del médico o alguna consulta relacionada.
- [x] Verificar que el UUID enviado desde el listado sea el del recurso médico y no el del usuario.
- [x] Revisar la transformación de `links.self` mediante `toApiPath` bajo el context path `/paw-2025b-09`.
- [x] Verificar la autorización de `GET /api/medics/{id}` para pacientes y médicos.
- [x] Distinguir correctamente 401, 403, 404 y errores de red en la pantalla.
- [x] Evitar que falle toda la página si una colección relacionada -turnos, estudios o recetas- devuelve vacío o error.
- [x] Probar refresh y acceso directo a la URL del detalle en el WAR desplegado, no sólo desde Next en desarrollo.
- [x] Agregar un test frontend del flujo listado -> detalle y un test API del recurso individual.

Criterio de cierre: el detalle abre desde el listado y por URL directa para cada rol autorizado, muestra los datos correctos y maneja los estados de error sin romper la pantalla.

## Ítems derivados de la devolución del TP2

Fuente revisada: `Devolucin_TP2.pdf`. Cada observación de la devolución se convierte a continuación en una tarea concreta; no alcanza con volver a leer el documento.

### Interfaz y flujos funcionales

#### Agregar identificación clara a la página de login

- [x] Incorporar un header o título de página que deje claro que el usuario está en Medlink y en la pantalla de inicio de sesión.
- [x] Mantener ese encabezado internacionalizado y accesible mediante una jerarquía correcta de headings.

#### Completar los headers de los emails

- [x] Revisar individualmente todas las plantillas de email.
- [x] Agregar a las plantillas que no lo tengan un header consistente con logo o nombre de Medlink e información suficiente para reconocer la aplicación.
- [x] Mantener los CTA existentes, que fueron evaluados positivamente, y verificar que sus destinos sean válidos en la SPA actual.

## Antes de resolver estos de abajo solucionaria primero los pasos de abajo que dicen critico y demas porque siento que estan atados

#### Dejar al usuario autenticado después de recuperar la contraseña

- [x] Una vez restaurado el flujo de password reset, definir un mecanismo seguro para iniciar sesión automáticamente al confirmar la contraseña nueva.
- [x] Emitir tokens nuevos solamente después de consumir y validar el token de reset.
- [x] Invalidar el token de reset utilizado y evitar que pueda reutilizarse.
- [x] Redirigir al dashboard correspondiente al rol del usuario.
- [x] Agregar pruebas para reset exitoso, token vencido, token reutilizado y fallo al emitir la sesión.

Verificado el 2026-10-13: `PasswordResetService.confirmReset` valida el token, actualiza el hash y lo marca como usado dentro de su transacción antes de devolver la identidad autenticable. Recién entonces `PasswordResetResource` solicita un par nuevo de access/refresh tokens y responde `200` con `Cache-Control: no-store`. La SPA persiste ambos tokens y navega a `/dashboard`, donde el shell resuelve la vista correspondiente al rol incluido en el JWT. Si la emisión de sesión falla después de confirmar el reset, el API responde `204` y la SPA vuelve al login con el mensaje de contraseña actualizada; no intenta reutilizar el token consumido. Las pruebas cubren el camino exitoso, token inválido/vencido, reutilización, orden de consumo, persistencia de la sesión y fallback de emisión.

#### Conservar la recomendación de duración de turnos

- [x] Verificar que el alta o edición de la agenda siga recomendando o preseleccionando una duración razonable de turno.
- [x] Evitar que los cambios de SPA, calendario o agenda eliminen este comportamiento que fue evaluado positivamente.

Verificado el 2026-10-13: la SPA preselecciona 30 minutos durante el alta de un médico y conserva la duración configurada al editar su perfil. Ambos formularios comparten un selector con las duraciones recomendadas del flujo anterior (15, 30, 45, 60, 90 y 120 minutos), sin impedir que se ingrese un valor personalizado. El servicio mantiene además 30 minutos como valor de respaldo cuando el alta no especifica una duración. Las pruebas cubren la preselección, el cambio mediante una recomendación, la persistencia desde el perfil y el valor por defecto del backend.

#### Permitir borrar intervalos parciales del calendario

- [x] Permitir que el médico elimine un único turno de la duración configurada sin borrar el bloque completo.
- [x] Definir el comportamiento cuando se elimina un turno al comienzo, al final o en el medio de un bloque.
- [x] Cuando se quite un turno intermedio, dividir correctamente la disponibilidad original en dos bloques.
- [x] Validar que la hora pertenezca a la grilla de turnos del médico y que el resultado no se solape.
- [x] Agregar tests de servicio, persistencia y frontend para los tres casos.

Verificado el 2026-10-13: `DELETE /api/schedules/{id}` conserva el borrado completo y admite opcionalmente `slotStartTime` para quitar exactamente un turno de la duración configurada por el médico. La hora debe pertenecer a la grilla derivada del bloque; el servidor calcula el final y no acepta franjas arbitrarias. Quitar el primer o último turno recorta la disponibilidad, mientras que quitar uno intermedio actualiza la franja original y crea la segunda mitad dentro de la misma transacción. La SPA presenta esos turnos en un calendario semanal accesible y adaptable, y al seleccionar una celda abre la confirmación con el turno preseleccionado, sin campos libres. No fue necesario cambiar el esquema ni persistir todos los turnos: `schedules` sigue guardando bloques de disponibilidad. Las pruebas cubren recorte inicial/final, división intermedia, alineación de grilla, adaptación HTTP, calendario frontend y autorización médica.

#### Corregir XSS en cobertura y plan - marcado como error grave en TP2

- [x] Reproducir el caso ingresando HTML y scripts en `coverageName` y `coveragePlan`.
- [x] Revisar todos los lugares donde esos campos se renderizan en React y en plantillas de email.
- [x] No usar `dangerouslySetInnerHTML` ni concatenación de HTML con valores ingresados por usuarios.
- [x] Escapar siempre contenido dinámico según el contexto de salida.
- [x] Agregar validaciones de longitud y formato sin confundir validación con prevención de XSS.
- [x] Revisar otros campos libres, especialmente nombre de consultorio, dirección, motivo, descripción, notas y nombres de archivo.
- [x] Incorporar tests de regresión con payloads XSS almacenados.

Criterio de cierre: los payloads se muestran como texto inerte en SPA y emails y nunca se ejecutan ni alteran el HTML.

Verificado el 2026-09-22: la SPA muestra los valores mediante expresiones JSX, por lo que React los escapa como texto. No existen usos de `dangerouslySetInnerHTML`, `innerHTML`, `outerHTML`, `insertAdjacentHTML`, `document.write`, `eval`, `Function`, `srcDoc` ni `DOMParser` en `medlink-web/src` o `medlink-web/app`. Las plantillas de correo usan `th:text` y no `th:utext`; una prueba procesa payloads maliciosos y comprueba su escape. La regresión de React cubre cobertura, plan, motivo de turno y descripciones de estudios y recetas. También se revisaron datos personales, consultorio, dirección, notas y nombres de archivo. Se agregaron límites de 2000 caracteres en API y SPA para descripción de estudio, comentario de resultado, motivo de renovación y notas médicas; los demás campos revisados ya tenían límites y formatos acordes. La validación de entrada limita datos, mientras que la prevención de XSS depende del escape en el contexto de salida.

#### Permitir cargar precio de consulta y obras sociales

- [ ] Verificar que el médico pueda establecer y editar el precio de la consulta desde su perfil.
- [ ] Mostrar el precio donde sea relevante antes de solicitar un turno.
- [ ] Modelar las obras sociales aceptadas por el médico.
- [ ] Permitir agregar y quitar obras sociales desde la edición del perfil.
- [ ] Mostrar y, si corresponde, filtrar médicos por obra social.
- [ ] Persistir ambos datos y exponerlos mediante DTOs y recursos REST apropiados.
- [ ] No resolver las obras sociales como un string ambiguo si el dominio necesita una colección o entidad propia.
- [ ] Agregar validaciones y tests de API/frontend.

#### Evitar pedidos de estudio duplicados por doble click

- [x] Deshabilitar el botón de pedir estudio mientras la operación está en curso.
- [x] Evitar múltiples submits desde teclado o doble click en la SPA.
- [ ] ~~Implementar una garantía de idempotencia o una validación de negocio en backend; la protección de UI sola no alcanza.~~ Descartado por decisión del equipo.
- [ ] ~~Definir qué constituye un estudio duplicado para el mismo paciente, médico, turno y tipo.~~ Fuera del alcance elegido.
- [ ] ~~Responder con un status deliberado, por ejemplo 409, cuando corresponda.~~ Fuera del alcance elegido.
- [ ] ~~Agregar un test que dispare dos requests concurrentes y verifique que se cree un único estudio.~~ Fuera del alcance elegido.

Decisión registrada el 2026-09-23. Este punto se trata como un detalle de usabilidad: la SPA deshabilita el submit durante la operación y usa un bloqueo sincrónico para impedir que dos eventos entren antes del siguiente render. No se agrega idempotencia, validación de duplicados, respuesta `409`, migración ni restricción de base para este caso.

#### Regla transversal para acciones mutantes repetidas

- [x] Deshabilitar botones y formularios de escritura mientras su request está en curso y mostrar el estado ocupado cuando corresponda.
- [x] Revisar los formularios mutantes de la SPA para que un segundo click no emita otra solicitud mientras la primera siga pendiente.
- [x] Usar un bloqueo sincrónico en creaciones críticas donde dos eventos puedan entrar antes de que React aplique el estado deshabilitado.

La revisión del 2026-09-23 confirmó estados `isSubmitting`/`busy` y controles deshabilitados en los formularios y acciones mutantes de la SPA. El pedido de estudio agrega además el bloqueo sincrónico. Esta regla tiene alcance de frontend y usabilidad. Los controles de búsqueda, navegación y paginación quedan fuera porque no crean ni modifican recursos.

#### Preservar el flujo médico-paciente completo

- [ ] Ejecutar un smoke test completo desde la solicitud del turno hasta la emisión de la receta.
- [ ] Incluir agenda, reserva, atención, pedido y carga de estudio, comentario y prescripción.
- [ ] Probar el recorrido con ambos roles y verificar emails, permisos y navegación.
- [ ] Mantener esta funcionalidad, destacada positivamente en TP2, al corregir seguridad y REST.

### Código y tests - verificados el 2026-10-02

#### Unificar helpers de validación de estado de base de datos

- [x] Localizar los usos de `queryForMap` y `countRowsInTableWhere` en los tests.
- [x] Elegir un único enfoque consistente para verificar el estado persistido.
- [x] Reemplazar usos duplicados o equivalentes sin reducir la claridad de las aserciones.
- [x] Mantener los helpers dentro de utilidades de test, sin filtrarlos a código productivo.

Verificado el 2026-10-02: no quedan usos de `queryForMap`, `countRowsInTableWhere` ni `JdbcTestUtils` en persistence. `TestUtils.rowCount` y `TestUtils.assertRowCount` concentran las comprobaciones, usan parámetros SQL para los valores y validan el identificador de tabla. También se eliminaron conteos duplicados que verificaban dos veces la misma postcondición. Los 233 tests de persistence terminaron en verde.

#### Mantener y extender la cobertura de tests

- [x] Preservar la cobertura que fue considerada muy completa en TP2.
- [x] Actualizar tests cuando cambie deliberadamente un contrato, evitando dejarlos rojos como ocurre actualmente con `testRejectFail`.
- [x] Extender la cobertura hacia API, seguridad y frontend, que son los riesgos nuevos del TP final.
- [x] Medir cobertura para detectar pérdidas durante la migración MVC/JSP -> REST/SPA.

Verificado el 2026-10-02: el caso antes llamado `testRejectFail` continúa alineado con `ConflictException`/HTTP 409. El reactor ejecuta 506 tests Java: 233 de persistence, 183 de services y 90 de webapp/API/seguridad. JaCoCo queda integrado al lifecycle `verify`; el baseline medido fue 87,13% de líneas en persistence, 51,34% en services y 46,58% en webapp. La SPA ejecuta 48 tests y Vitest genera reportes de texto, JSON y HTML mediante `npm run test:coverage`; el baseline es 16,44% de statements, 13,28% de branches, 14,45% de funciones y 17,00% de líneas. Este número confirma una pérdida de cobertura durante la migración a SPA: queda como baseline visible para no retroceder, pero no permite considerar terminada la cobertura funcional del frontend. Ese incremento conserva sus casillas pendientes en **“Terminar cobertura frontend y limpieza”**.

#### Volver a comprobar las correcciones de la primera entrega

- [x] Identificar la lista completa de observaciones del TP1.
- [x] Convertir cada observación previa en un test o comprobación reproducible cuando sea posible.
- [x] Confirmar que la migración a REST/SPA no reintrodujo problemas ya corregidos.
- [x] Conservar el cumplimiento que la devolución del TP2 calificó como satisfactorio.

Fuente revisada: únicamente la sección que comienza en **“Grupo 9”** de `Devolucin_TP1.pdf`. Las observaciones anteriores a ese encabezado pertenecen a otro grupo y fueron excluidas deliberadamente.

Resultado de la revisión del 2026-10-02:

- [x] El código postal inválido se asocia al campo y ahora explica que deben ingresarse cuatro dígitos; existe regresión frontend para la traducción del error.
- [x] Guardar el perfil ya no redirige a una ruta incorrecta: la SPA conserva la pantalla y muestra el resultado de la operación.
- [x] El listado de médicos distingue **“Mis médicos”** de **“Todos los médicos”**, explica el estado vacío y ofrece la acción para abrir el listado completo.
- [x] El filtro por especialidad usa coincidencia parcial y escapa `%`, `_` y `\`; `SqlLikeUtilsTest` conserva la regresión.
- [ ] Mostrar la disponibilidad del profesional sin obligar a iniciar el flujo de reserva o desplazarse. Requiere una decisión de UX/nuevo recorrido y no se implementó en esta tanda; queda documentado para la etapa 5.
- [x] Reservar un horario pasado ya produce un error de negocio controlado; `AppointmentServiceImplTest` cubre la regresión y el API normaliza el error sin stacktrace.
- [x] Los links de detalle y el cambio de tamaño de página ya no duplican el context path. `toApiPath`, el estado de URL y los links de paginación tienen pruebas específicas.
- [x] El estado vacío de estudios ofrece una acción para agendar una cita cuando corresponde.
- [x] El listado de médicos usa singular para **“1 médico encontrado”** y conserva una prueba de render.
- [x] Los estados de estudios distinguen **“Esperando resultados”** de **“Revisión pendiente”**, evitando sugerir una acción incorrecta al médico.
- [x] `validation-api` aparece una sola vez en el árbol efectivo de dependencias (`mvn dependency:tree`).
- [x] La configuración productiva registra la aplicación desde `WARN`; `ProductionLoggingConfigTest` evita reintroducir `INFO`/`DEBUG` en `logback.xml`.
- [ ] Las credenciales versionadas siguen pendientes por decisión del equipo y permanecen registradas en **“Retirar y rotar todos los secretos publicados”**.
- [x] Las validaciones sintácticas viven en DTOs/constraints y las reglas de negocio en services; los resources no reconstruyen entidades para actualizarlas.
- [x] Los chequeos de identidad y permisos se concentran en Spring Security/`AccessChecks` y vuelven a validarse en services para los casos clínicos; las pruebas negativas entre usuarios permanecen verdes.
- [x] Las actualizaciones de perfil entran por una única operación transaccional de servicio y los resources sólo adaptan DTOs/comandos.
- [ ] La inconsistencia histórica `null`/`Optional` está resuelta en las lecturas, pero algunos comandos de escritura todavía usan `null` para indicar que no hubo actualización. Es deuda técnica acotada, no una regresión del contrato REST.
- [x] Los handlers comodín de `PageNotFound` desaparecieron; el fallback estático de la SPA y el 404 JSON de `/api/*` se verifican por separado.
- [x] Los límites de paginación están centralizados en `PaginationConstants`.
- [x] `PasswordsMatchValidator` recibe los nombres de campos por anotación y no usa `instanceof` de formularios concretos.
- [x] Los estudios pendientes ya se filtran y paginan en base de datos; no se cargan 1000 filas para recortarlas en memoria.
- [ ] Todavía se construyen `User` en `UserServiceImpl` y objetos `File` al materializar staging. No sucede en controllers/resources ni crea entidades clínicas parciales, pero se conserva como deuda de diseño para no ampliar este trabajo a otro refactor de dominio.
- [x] Persistence usa JPA y consultas específicas; no quedan row mappers que reconstruyan todo el grafo por composición.
- [x] Los patrones `LIKE` escapan caracteres especiales y tienen cobertura unitaria.
- [x] Los tests de persistence comprueban estado real de DB; `assertThrows` se usa para errores y Mockito queda reservado a tests unitarios/de adaptación donde la colaboración delegada forma parte del contrato, no para demostrar persistencia.

No se creó ningún flujo nuevo para cerrar esta revisión. Los puntos aún abiertos se conservaron como pendientes explícitos: disponibilidad inmediata en UX, rotación de secretos y la limpieza de retornos/objetos parciales de dominio.

#### Corregir todos los `findAll` sin paginación - marcado como error grave en TP2

- [x] Inventariar todos los métodos `findAll` de DAO, service y resources.
- [x] Evitar materializar colecciones completas antes de paginar en memoria.
- [x] Aplicar `LIMIT`/`OFFSET` o su equivalente JPA en la consulta a base de datos.
- [x] Ejecutar una consulta de conteo coherente para calcular `X-Total-Count` y links.
- [x] Aplicar límites seguros a `page` y `pageSize`.
- [x] Verificar que filtros y ordenamiento se apliquen antes de la paginación.
- [x] Revisar especialmente cualquier paginación manual de archivos o relaciones lazy.
- [x] Agregar tests con suficientes registros para detectar falsos positivos que no aparecen con datasets pequeños.

Criterio de cierre: ninguna colección potencialmente creciente se obtiene completa de la base para recién después recortarla en Java.

Verificación del 2026-09-23: los commits `f293dfe3` y `87775d7a` ya habían migrado los listados principales de turnos, estudios, médicos, pacientes, recetas y solicitudes a `PaginatedResult`, con conteo, filtros, orden estable y `LIMIT`/`OFFSET` en base de datos. La revisión final retiró `FileDao.findByFolderId`, que todavía cargaba sin límite todos los archivos y sus contenidos al consultar el detalle de un estudio o receta; esos DTO ahora enlazan a `/files`, cuya colección pagina en base de datos. También se eliminó el listado legado y sin consumidores `ExamDao.findByAppointmentId`. Los listados de horarios y los rangos usados para calcular disponibilidad conservan límites naturales documentados. Las pruebas de persistencia recorren páginas sucesivas y combinaciones con filtros para las colecciones crecientes.

# Seguir resolvienndo desde aca antes de volver a "Completar los headers de los emails" y los que siguen

## Auditoría arquitectónica de resources y handlers

es un error conceptual grave que controllers/resources acumulen lógica de negocio. Para el TP final se aplica la misma separación: el resource recibe y valida el contrato HTTP, delega un caso de uso, convierte el resultado a DTO y construye la respuesta. Las reglas de negocio, ownership, coordinación entre repositorios/servicios y transacciones pertenecen a `services`.

El largo no es por sí solo un error, pero actualmente es un síntoma claro:

| Componente                                  | Líneas aproximadas |
| ------------------------------------------- | ------------------ |
| `AppointmentResource`                       | 399                |
| `FileResource`                              | 360                |
| `PatientResource`                           | 299                |
| `MedicResource`                             | 293                |
| `RequestPrescriptionResource`               | 283                |
| `ExamResource`                              | 274                |
| `PrescriptionResource`                      | 231                |
| `ScheduleResource`                          | 215                |
| Controllers principales del ejemplo nota 10 | 49-128             |
| `UsersController` de TP0                    | 64                 |

No se fija un máximo artificial de líneas. El objetivo es que cada endpoint tenga una lectura corta y evidente: validar entrada HTTP, delegar una sola operación, mapear a DTO y devolver status/headers.

### Regla de tests para cada refactor arquitectónico

- Todo método nuevo o modificado en `services` debe tener, como mínimo, un test de éxito y uno de error o caso borde.
- Todo método nuevo o modificado en un `JpaDao` debe tener, como mínimo, un test de éxito y uno de error o caso borde contra la base de tests.
- Cada test debe respetar preparación, **una única invocación al método bajo prueba** y luego las verificaciones necesarias. No agrupar varias acciones del mismo DAO o servicio dentro de un único test.
- Los tests de servicio deben aislar el caso de uso y sus colaboradores; los tests de persistence deben comprobar además el efecto real de queries, paginación, ownership y escritura cuando corresponda.
- Esta cobertura forma parte del criterio de cierre de cada resource/handler refactorizado y debe agregarse en la misma tanda que el código productivo.

### Regla de validación integral de formularios

- [x] Revisar cada formulario afectado por un refactor para que una única presentación informe simultáneamente todos los errores detectables, en lugar de revelar uno por intento.
- [x] Ejecutar juntas las validaciones declarativas de formato, obligatoriedad y reglas cruzadas; las comprobaciones autoritativas de negocio y unicidad deben devolver también todos los conflictos encontrados en una única respuesta estructurada.
- [x] Asociar cada error con el nombre estable de su campo para mostrarlo junto al control correspondiente; reservar el mensaje general del formulario para errores que no pertenecen a un campo concreto.
- [x] Traducir los códigos de error en la SPA según el idioma activo y no exponer mensajes internos del backend ni claves de internacionalización sin resolver.
- [x] Agregar un test que envíe varios campos inválidos o en conflicto a la vez y compruebe que todos sus errores se devuelven y se presentan en el mismo intento.

Implementado el 2026-09-21 para altas de paciente y médico, edición de perfil, horarios, turnos, estudios, recetas y solicitudes de receta:

- Los formularios acumulan los errores locales detectables antes de enviar y muestran juntos los errores estructurados devueltos por la API.
- Las reglas cruzadas de estudios, recetas y decisiones sobre solicitudes usan validadores de clase que asignan las violaciones a `patientId`, `description`, `frequency` o `doctorNotes`. El mapper conserva todas las violaciones, incluso cuando dos corresponden al mismo campo, y asocia los elementos de listas con el control visible.
- Las comprobaciones de unicidad declarativas se ejecutan junto a las reglas de formato y obligatoriedad y devuelven el código estable `alreadyExists`; los servicios de paciente y médico también reúnen sus conflictos autoritativos en una sola respuesta.
- La SPA traduce errores de campo y de formulario según el idioma activo; los mensajes internos desconocidos se sustituyen por textos genéricos localizados.
- Los tests de DTO, mapper y formularios de registro de paciente y médico cubren varios errores en el mismo intento, incluidos formato, regla cruzada, unicidad y obligatoriedad; también se verificaron `mvn clean test`, `npm test -- --run` y `mvn clean package` (que incluye el build de la SPA).

Criterio de cierre: el usuario puede corregir en un solo ciclo todos los errores conocidos de un formulario, con mensajes localizados junto a sus campos.

### P1 - Alta prioridad: mover casos de uso fuera de `webapp`

- [x] Revisar todos los componentes de `webapp/api/handler`: extraer la lógica de negocio a implementaciones de `services` y dejar, como máximo, adaptadores HTTP finos.
- [x] No considerar resuelto el problema solamente por mover código de un `Resource` a un `Handler`: ambos siguen perteneciendo a `webapp`.
- [x] Hacer que cada alta, modificación, cancelación, aprobación o rechazo sea una única operación de servicio con una transacción que abarque todo el caso de uso.
- [x] Evitar que un handler llame secuencialmente a varios servicios transaccionales independientes, porque un fallo intermedio puede dejar cambios parciales.
- [x] No hacer que `services` dependa de DTOs de `webapp` ni de `PawUserDetails`; definir command/value objects en `interfaces` o `model` y pasar una identidad de actor independiente de HTTP/Spring Security.
- [x] Mantener en Spring Security la decisión HTTP de permitir o rechazar, pero hacer que los servicios vuelvan a verificar invariantes de ownership relevantes para el negocio.
- [x] Reemplazar excepciones internas anidadas como `ForbiddenOperationException` y `*NotFoundException` de cada handler por excepciones de dominio/API consistentes y mapeadas centralmente.
- [x] Agregar tests de servicio para cada caso de uso extraído y tests de resource que verifiquen solamente adaptación HTTP.

Revisión transversal del 2026-09-21: `webapp/api/handler` no contiene clases; los endpoints de escritura delegan una sola operación a `services`, cuyos casos de uso están anotados con `@Transactional`. Los commands y `AuthenticatedActor` viven en `interfaces`, sin imports de `webapp` en `services`; Spring Security decide el acceso HTTP, los servicios comprueban las invariantes de ownership y `ApiThrowableMapper` traduce las excepciones compartidas. Se agregó `AppointmentResourceTest` para creación, cancelación, ID inválido y disponibilidad; junto con las suites existentes de servicio, persistence y los demás resources, `mvn clean test` terminó con `BUILD SUCCESS`.

Criterio de cierre: los resources no coordinan múltiples servicios para completar una operación y cada caso de uso de escritura tiene una frontera transaccional única.

#### `AppointmentResource`

- [x] Extraer el cálculo de disponibilidad a una operación de servicio que reciba médico, paciente, fecha inicial y cantidad de días.
- [x] Evitar llamar una vez a `getTimeSlotsAvailableByDate` por cada día desde el resource; resolver el rango completo en el servicio y revisar que no produzca N+1 consultas.
- [x] Sacar `canAccessAvailability` del resource; el ownership debe resolverse en seguridad/servicio.
- [x] Mover el parseo y la validación de la transición `CANCELLED` a un contrato validado y a la regla de negocio correspondiente.
- [x] Definir explícitamente la semántica de cancelación: se conserva el borrado físico existente y el endpoint responde `204 No Content`, porque no hay un flujo funcional de historial de cancelaciones.
- [x] No construir una respuesta a partir de la entidad previa ni forzar `body.setStatus("CANCELLED")`; después del borrado no se devuelve representación.
- [x] Integrar `CreateAppointmentHandler` y `CancelAppointmentHandler` a `AppointmentService` o a servicios de aplicación transaccionales.
- [x] Consolidar en el servicio la comprobación de que el paciente/médico del payload corresponde al actor autenticado.
- [x] Mantener el esquema de base sin cambios: cancelar continúa eliminando el turno físicamente dentro del caso de uso transaccional.
- [x] Cubrir creación, cancelación y disponibilidad por rango en tests de servicio, y las consultas de rango usadas por disponibilidad en tests de `AppointmentJpaDao`, con una sola invocación bajo prueba por test.

#### `FileResource`

- [x] Priorizar este resource en el refactor: actualmente mezcla consulta de entidades padre, selección de carpetas, combinación de archivos, paginación, upload, persistencia y respuesta HTTP.
- [x] Crear operaciones de servicio paginadas como `findByExam` y `findByPrescription`, con autorización del recurso padre.
- [x] Eliminar `extractExamFiles`, `safeFiles` y `paginate` del resource.
- [x] No cargar todas las relaciones lazy para recién después aplicar `subList`; paginar mediante una query de persistence con count separado.
- [x] Mover la creación de folder + archivo a una única operación transaccional de `FileService`.
- [x] Evitar que un fallo después de crear la carpeta deje staging huérfano.
- [x] Mantener en web únicamente multipart, headers de descarga, content negotiation y traducción del resultado a HTTP.
- [x] Centralizar detección/sanitización de nombre y tipo de archivo junto con las validaciones de upload.
- [x] Agregar tests para paginación real, ownership del padre, upload parcial y limpieza ante errores.
- [x] Cubrir cada método agregado en `FileService` y `FileJpaDao` con éxito y error/caso borde, manteniendo una sola invocación bajo prueba por test.

Criterio de cierre: `FileResource` no navega grafos de entidades ni pagina colecciones en memoria y ningún archivo puede consultarse sin autorizar su examen/receta padre.

#### `ExamResource` y `CreateExamHandler`/`UpdateExamHandler`

- [x] Eliminar la dependencia no utilizada de `AppointmentService` en `ExamResource`.
- [x] Mover a `ExamService` la resolución de médico actual, turno, paciente y archivos del pedido.
- [x] Resolver dentro del caso de uso la coherencia entre `appointmentId`, `patientId` y `medicId`.
- [x] Hacer atómica la creación del examen junto con la asociación de archivos.
- [x] Mover a servicio las transiciones de estado, carga de resultados y comentarios.
- [x] Evitar el patrón create/update seguido por `findById` desde el handler; el servicio debería devolver el agregado actualizado si la API lo necesita.
- [x] Sacar validación manual repetida y utilizar Bean Validation más validadores de dominio para reglas cruzadas.
- [x] Mantener en el resource únicamente filtros HTTP, DTO, ETag, `Location` y status.
- [x] Cubrir los nuevos casos de uso de `ExamService` y las operaciones de persistence involucradas con éxito y error/caso borde, manteniendo una sola invocación bajo prueba por test.

#### `PrescriptionResource` y `CreatePrescriptionHandler`

- [x] Eliminar la dependencia no utilizada de `AppointmentService` en `PrescriptionResource`.
- [x] Mover a `PrescriptionService` la resolución de médico, paciente, turno y archivos.
- [x] Validar en el caso de uso que el médico autenticado puede prescribir al paciente indicado y que el turno relacionado es coherente.
- [x] Hacer atómica la creación de folder/archivos/receta según el modelo elegido.
- [x] Evitar create seguido de `findById` en el handler si el servicio puede devolver la entidad completa.
- [x] Mantener en el resource sólo adaptación HTTP, paginación, mapeo y `Location`.
- [x] Aplicar la regla de cobertura de service y `JpaDao` en la misma tanda del refactor, con éxito y error/caso borde para cada método nuevo o modificado.

#### `RequestPrescriptionResource` y sus handlers

- [x] Integrar `CreatePrescriptionRequestHandler` y `UpdatePrescriptionRequestHandler` a casos de uso transaccionales de `RequestPrescriptionService`.
- [x] Mover al servicio la validación de que la receta anterior pertenece al paciente autenticado y que la solicitud se dirige al médico correcto.
- [x] Mover al servicio las reglas de transición `PENDING -> APPROVED/REJECTED` y los campos requeridos para cada transición.
- [x] Resolver archivos de la nueva receta dentro del caso de uso de aprobación.
- [x] Evitar `reject` seguido por `findById` como dos operaciones independientes; devolver el resultado actualizado.
- [x] Unificar el caso especial `status=COMPLETED` con el modelo de filtros/paginación para no duplicar todo el armado de la respuesta de colección.
- [x] Definir `COMPLETED` como filtro virtual de API (`APPROVED` + `REJECTED`) y mantener su traducción dentro de `RequestPrescriptionService`.
- [x] Cubrir los casos de uso y métodos JPA modificados con éxito y error/caso borde, manteniendo una sola invocación bajo prueba por test.

#### `MedicResource` y `PatientResource`

- [x] Crear operaciones `getMedicStats` y `getPatientStats` que devuelvan una proyección de estadísticas desde service/persistence.
- [x] No ensamblar estadísticas llamando a tres o cuatro servicios distintos desde el resource.
- [x] Revisar que las estadísticas se obtengan con queries de conteo eficientes y dentro de una transacción de lectura coherente.
- [x] Asignar aliases únicos a cada proyección escalar de las queries nativas de estadísticas para mantener compatibilidad con Hibernate y PostgreSQL.
- [x] Integrar `CreateMedicHandler`, `CreatePatientHandler`, `UpdateMedicHandler` y `UpdatePatientHandler` a servicios de aplicación.
- [x] Hacer atómica la creación de `User` más `Medic`/`Patient`; nunca dejar un usuario creado sin su perfil de rol si falla el segundo paso.
- [x] Hacer atómica la actualización de datos de `User` y datos específicos del médico/paciente.
- [x] Mover al servicio el merge de campos de PATCH y las invariantes de email, teléfono, matrícula, afiliado y demás datos únicos.
- [x] Representar los conflictos de unicidad como un único `409` con todos los errores estructurados por campo, y traducir en la SPA sus códigos estables en lugar de mostrar mensajes internos del servicio.
- [x] Conservar constraints declarativos de unicidad en los DTOs de alta como validación previa para presentar junto con los errores de formato, sin reemplazar la comprobación autoritativa y transaccional del servicio.
- [x] Verificar en los formularios de alta de médico y paciente que formato, reglas cruzadas y conflictos de unicidad aparezcan juntos en el mismo intento, localizados y asociados a cada campo.
- [x] No construir dentro del handler un DTO web nuevo sólo para volver a validarlo; usar un command validado y reglas de dominio.
- [x] Mantener en los resources únicamente filtros, DTOs, ETag, headers y traducción HTTP.
- [x] Cubrir cada operación nueva de servicio y cada query de estadísticas en `JpaDao` con éxito y error/caso borde, manteniendo una sola invocación bajo prueba por test.
- [x] Probar el mapeo HTTP de conflictos generales y por campo, más la traducción frontend del código de unicidad.

#### `ScheduleResource`

- [x] Extraer el alta de disponibilidad a una operación de servicio para el médico autenticado.
- [x] Mover al servicio ownership, solapamientos, duración mínima y validación del intervalo.
- [x] Evitar buscar al médico actual y comparar IDs manualmente dentro del resource.
- [x] Hacer que la eliminación verifique ownership y existencia dentro de una única operación de servicio.
- [x] Crear en una única operación batch y transaccional todos los días seleccionados por el usuario, evitando altas parciales por múltiples requests.
- [x] Mantener el contrato individual versionado de `POST /schedules` y agregar el alta batch como una operación aditiva para no romper clientes existentes.
- [x] Integrar en este diseño el borrado parcial de intervalos y la división atómica en dos franjas.
- [x] Sustituir el bloque manual de validación por Bean Validation y validadores cruzados reutilizables.
- [x] Mostrar juntos los errores de días, hora inicial y hora final junto a sus campos, y traducir el código estable de superposición en la SPA.
- [x] Cubrir el alta batch, conflictos previos a la escritura, ownership de eliminación, adaptación HTTP y validación simultánea de campos; conservar además la cobertura existente de `ScheduleJpaDao`.
- [x] Justificar la colección semanal sin paginación por su límite natural: siete días, franja `06:00-22:00`, duración mínima de 30 minutos y ausencia de solapamientos acotan el resultado a 224 intervalos.

#### `AuthApiResource`

- [x] Eliminar los campos `UriInfo` y `SecurityContext` inyectados que no se usaban.
- [x] Reemplazar la validación manual con `Validator` por Bean Validation automática sobre el request, conservando el caso alternativo de refresh.
- [x] Mantener el contrato compatible de `POST /token`, pero convertir el DTO compartido en una entrada discriminada: debe contener exclusivamente `refreshToken` o el par `email`/`password`, sin estados ambiguos.
- [x] Delegar autenticación, emisión y rotación de tokens a un caso de uso testeable mediante puertos independientes de Spring Security y JWT; mantener en el resource sólo la adaptación HTTP y los headers de cache.
- [x] Mapear credenciales inválidas y payload inválido mediante el contrato global `application/problem+json`, agregando `WWW-Authenticate: Bearer` y `Cache-Control: no-store` cuando corresponde.
- [x] Cubrir con tests los caminos de éxito y error de login y refresh, la delegación del resource, el payload discriminado y el mapeo HTTP; cada test conserva una única invocación al objeto bajo prueba.
- [ ] Incorporar revocación server-side sólo si el producto la requiere: el esquema actual usa JWT stateless y agregar blacklist, sesiones persistidas o cambios de base sin un flujo funcional que los consuma ampliaría innecesariamente el alcance.

#### `ApiRootResource`

- [x] No requiere refactor por tamaño; conservarlo como descriptor pequeño de la API.
- [x] Agregar un test contractual que compara todos los links publicados con el `@Path` real de cada resource y comprueba que conserven el context path más el mapping `/api/`.

### P2 - Prioridad media: eliminar plumbing HTTP repetido

Estas tareas reducen tamaño y errores de mantenimiento, pero no deben hacerse antes de mover los casos de uso y corregir autorización.

- [x] Extraer la generación de links de paginación (`self`, `first`, `prev`, `next`, `last`) a una utilidad común de web.
- [x] Construir links a partir de `uriInfo.getRequestUriBuilder()` y reemplazar sólo `page`/`pageSize`, evitando reconstruir manualmente cada filtro en cada resource.
- [x] Reutilizar una única política para páginas vacías, página fuera de rango, `X-Total-Count` y tamaño máximo.
- [x] Reemplazar los múltiples `parseUuidOrNull`, `parseStatusOrNull`, parseos de fecha/hora y `try/catch` repetidos por `ParamConverter`, tipos de parámetros o helpers comunes.
- [x] Centralizar la obtención del principal autenticado y evitar repetir `SecurityContextHolder.getContext()` + `requirePrincipal`.
- [x] Usar validación declarativa (`@Valid`, `@NotNull` y constraints propios) en lugar de invocar `Validator` y construir maps manualmente en cada endpoint/handler.
- [x] Eliminar `try/catch` locales que sólo convierten excepciones a 400/403/404 y delegar esa traducción al mapper global `application/problem+json`.
- [x] Extraer el armado común de colecciones DTO + headers para evitar duplicación, sin crear una abstracción genérica difícil de entender.
- [x] Eliminar imports, campos y dependencias inyectadas que no se usan.
- [x] Aplicar nombres consistentes: `Resource` para adaptadores Jersey y `Service`/casos de uso para lógica de aplicación; evitar que `Handler` sea una segunda capa de servicios escondida dentro de web.
- [x] Ejecutar análisis estático y tests después de cada extracción para evitar cambiar contratos, media types o links accidentalmente.

Criterio de cierre: cambiar la política de paginación, parseo o errores requiere modificar un único componente común y no ocho resources distintos.

Verificado el 2026-09-27: `ApiCollectionResponses` concentra cuerpos, `X-Total-Count` y links de paginación; parte de la URI solicitada y reemplaza únicamente `page` y `pageSize`, por lo que conserva automáticamente cualquier filtro actual o futuro. Los valores por defecto y límites siguen centralizados en `PaginationConstants`, incluida su reutilización desde las anotaciones JAX-RS. `ApiParameters` unifica UUID, enums, fechas, horas y listas tipadas, mientras `ApiSecurityContext` es el único adaptador entre Spring Security y `AuthenticatedActor`/`PawUserDetails`. Los endpoints de escritura usan Bean Validation declarativa y los errores de parámetros y dominio continúan delegados a los mappers globales. Se eliminaron de los resources los builders de links, parsers, accesos repetidos al contexto de seguridad e imports asociados. Pruebas específicas verifican filtros preservados, colección vacía y parseo uniforme; la suite del reactor queda en verde con 505 tests, 89 de ellos en `webapp`.

### Resultado arquitectónico esperado

- [x] Un endpoint de lectura simple ocupa esencialmente: parámetros tipados, una llamada al servicio, mapeo DTO y respuesta.
- [x] Un endpoint de escritura ocupa esencialmente: DTO validado, identidad del actor, una llamada transaccional y `201`/`204`/`200`.
- [x] Ningún resource crea o modifica entidades de dominio, combina resultados de múltiples servicios ni decide reglas de ownership.
- [x] Ningún servicio depende de clases de `webapp`.
- [x] DTOs y construcción de URIs/HATEOAS permanecen en web, porque sí son responsabilidades de representación.
- [x] Los resources pueden seguir superando 100 líneas si exponen varios endpoints, pero cada método debe ser corto y tener una sola razón de cambio.
- [x] La suite distingue tests de contrato HTTP, tests de casos de uso y tests de persistence.

Revisión transversal del 2026-09-21: los endpoints de escritura inspeccionados hacen una sola llamada de servicio y dejan DTOs, `Location`, links y headers en web. Existen suites separadas en `webapp/src/test`, `services/src/test` y `persistence/src/test`. `FileResource.getFiles` ahora delega la selección de la colección y el armado de la respuesta a helpers de adaptación HTTP; se conservaron sus contratos de paginación y error 400 mediante `FileResourceTest`. `mvn clean test` y `mvn clean package` terminaron con `BUILD SUCCESS` tras el cambio.

## P0 — Crítico

### 1. Retirar y rotar todos los secretos publicados

- [ ] Rotar inmediatamente la contraseña SMTP actualmente versionada.
- [ ] Rotar las credenciales de la base de datos que aparecen comentadas en el repositorio, si todavía son válidas.
- [ ] Reemplazar la clave JWT versionada y asumir que la actual está comprometida.
- [ ] Sacar secretos y credenciales de `application.properties`.
- [ ] Cargar secretos mediante variables de entorno o configuración externa no versionada.
- [ ] Evitar que `jwt.key` se incluya como recurso fijo dentro del WAR.
- [ ] Revisar el historial Git, porque borrar los valores del último commit no elimina su exposición anterior.
- [ ] Verificar el WAR final para confirmar que no contenga secretos.

Evidencia:

- `paw-2025b-09/webapp/src/main/resources/application.properties`
- `paw-2025b-09/webapp/src/main/resources/jwt.key`
- `paw-2025b-09/webapp/src/main/java/ar/edu/itba/paw/webapp/auth/ApiTokenService.java`

Criterio de cierre: no debe existir ninguna credencial reutilizable en Git ni dentro del WAR. La clave de firma debe provenir del entorno de despliegue.

### 2. Corregir la autorización de datos clínicos

- [x] Limitar `GET /appointments` a turnos que correspondan al usuario autenticado.
- [x] Limitar `GET /exams` a estudios que correspondan al paciente o médico autenticado.
- [x] Limitar `GET /prescriptions` a recetas que correspondan al paciente o médico autorizado.
- [x] Limitar `GET /prescription-requests` a solicitudes relacionadas con el usuario autenticado.
- [x] Autorizar `GET /files` verificando primero el acceso al examen o receta padre.
- [x] Evitar que cualquier médico pueda abrir cualquier examen.
- [x] Evitar que cualquier médico pueda abrir cualquier receta.
- [x] Evitar que cualquier médico pueda descargar cualquier archivo.
- [x] No confiar en `patientId` o `medicId` recibidos por query string sin contrastarlos con el principal autenticado.
- [x] Implementar la autorización tanto en Spring Security como en la capa de servicio; esconder botones en el frontend no es seguridad.
- [x] Agregar pruebas negativas entre dos médicos y dos pacientes diferentes.

Implementado y verificado el 2026-09-22:

- Los resources de turnos, estudios, recetas y solicitudes pasan un `AuthenticatedActor` en todas las lecturas de colecciones e individuales.
- La capa de servicio fuerza `patientId` o `medicId` al `roleId` autenticado cuando falta el filtro y rechaza expresamente un UUID de otro usuario. La lectura individual repite el control sobre el paciente o médico asociado.
- Spring Security limita las colecciones clínicas a `ROLE_PATIENT` y `ROLE_MEDIC`, mientras los recursos individuales conservan los chequeos de ownership de `AccessChecks`.
- Los archivos mantienen autorización por examen o receta padre en `FileServiceImpl` y consultas de ownership en `FileJpaDao`, tanto para metadatos como para contenido y colecciones.
- `ClinicalReadAuthorizationTest` cubre filtros omitidos, filtros manipulados y accesos individuales entre dos pacientes y dos médicos. `FileServiceImplTest` y `FileJpaDaoTest` cubren archivos y padres ajenos.

Evidencia:

- `paw-2025b-09/webapp/src/main/java/ar/edu/itba/paw/webapp/config/WebAuthConfig.java`
- `paw-2025b-09/webapp/src/main/java/ar/edu/itba/paw/webapp/auth/AccessChecks.java`
- Resources de appointments, exams, prescriptions, prescription requests y files.

Criterio de cierre: un usuario autenticado nunca debe poder listar, consultar ni descargar información clínica ajena modificando una URI, un UUID o un filtro.

## P1 — Alta prioridad

### 3. Recuperar el build Maven en verde

- [x] Alinear el test de rechazo de `RequestPrescriptionServiceImplTest` con el contrato actual de `reject`.
- [x] Definir si el contrato correcto ante una solicitud no pendiente es `ConflictException`/HTTP 409.
- [x] Ejecutar `mvn clean test` desde la raíz.
- [x] Ejecutar `mvn clean package` desde la raíz.
- [x] Confirmar que se genera un único WAR utilizable.

Verificado el 2026-09-21: `updateRejectsNonPendingTransitionWithConflict` espera `ConflictException` y `ApiThrowableMapperTest` comprueba el HTTP 409. Ambos comandos Maven terminaron con `BUILD SUCCESS`. El empaquetado generó solo `webapp/target/webapp.war`; contiene `index.html`, `WEB-INF/web.xml`, las clases del API y los JAR de servicios y persistencia, y pasó `unzip -tq`. El build de Next.js requirió ejecutar `mvn clean package` fuera del sandbox, ya que Turbopack necesita abrir un puerto local.

Fallo observado:

```text
RequestPrescriptionServiceImplTest.testRejectFail
expected: IllegalStateException
actual:   ConflictException
```

Criterio de cierre: `mvn clean test` y `mvn clean package` deben terminar con `BUILD SUCCESS` desde un checkout limpio.

### 4. Restaurar el flujo de recuperación de contraseña

- [x] Definir recursos REST para solicitar y confirmar un reset de contraseña.
- [x] Agregar la pantalla SPA para solicitar el email de recuperación.
- [x] Agregar la pantalla SPA que recibe el token y permite establecer una contraseña nueva.
- [x] Volver a mostrar el enlace “¿Olvidaste tu contraseña?” en login.
- [x] Mapear correctamente token inválido, vencido y ya utilizado.
- [x] Evitar revelar si un email está registrado.
- [x] Agregar tests de API, servicio y frontend para todo el flujo.

Evidencia:

- Verificado el 2026-10-13: `PATCH /api/users` distingue solicitud y confirmación mediante `application/vnd.medlink.password-reset-request.v1+json` y `application/vnd.medlink.password-reset-confirmation.v1+json`, como recomienda la PAW-Wiki para actualizaciones parciales con intenciones distintas. La solicitud responde siempre `202`; la confirmación sólo recibe token y contraseñas, nunca `userId`, y devuelve la sesión nueva después de consumir el token.
- El servicio genera un token de 24 horas, envía el enlace a `/reset-password?token=...`, actualiza el hash dentro de una transacción y marca el token como usado. Tokens inválidos, vencidos o consumidos comparten una respuesta `400` que no revela su estado interno.
- La SPA vuelve a enlazar `/forgot-password` desde login, ofrece ambas pantallas, guarda el nuevo access/refresh token y abre `/dashboard`. Sólo retorna a `/login?reset=success` como fallback si el reset terminó pero la emisión automática de sesión falló.
- La cobertura nueva ejercita servicio, validación de DTOs, resource, acceso anónimo, media type del cliente y formularios frontend.

Criterio de cierre: un usuario debe poder completar el flujo desde login hasta iniciar sesión con su nueva contraseña.

### 5. Corregir todos los enlaces enviados por email

- [x] Externalizar `app.base.url` y configurarlo con el context path productivo.
- [x] No usar `http://localhost:8080` en producción.
- [x] Cambiar links de exámenes a las rutas reales de la SPA.
- [x] Cambiar links de carga de resultados a las rutas reales de la SPA.
- [x] Cambiar links de turnos a las rutas reales de la SPA.
- [x] Corregir el path singular `/prescription/...` y adaptarlo a la ruta real.
- [x] Corregir el link de reset de contraseña.
- [x] Probar manualmente cada CTA de cada plantilla de email bajo el context path configurado.

Rutas incompatibles observadas:

```text
Email anterior                       SPA actual
/exams/{id}                         /exams/detail?id={id}
/exams/upload-result/{id}           /exams/upload?id={id}
/appointments/{id}                  /appointments/detail?id={id}
/prescription/{id}                  /prescriptions/detail?id={id}
```

Criterio de cierre: todos los links de emails deben abrir la pantalla correspondiente en el despliegue real, incluyendo el context path.

Verificado el 2026-10-13: `ApplicationUrlBuilder` centraliza la base configurada y elimina barras finales para conservar correctamente cualquier context path. `APP_BASE_URL` permite definir la URL pública completa en producción, mientras `http://localhost:8080` queda sólo como fallback explícito de desarrollo. Los CTA ahora apuntan a las rutas exportables de la SPA con `?id=` y el reset conserva `/reset-password?token=...` con el token codificado. Se revisaron las nueve plantillas activas; las pruebas verifican los destinos exactos de exámenes, carga de resultados, turnos, recetas y reset, además de comprobar que cada CTA se renderice en su plantilla. Para producción debe configurarse, por ejemplo, `APP_BASE_URL=http://pawserver.it.itba.edu.ar/<context-path-real>`; no hace falta editar ni versionar un `application.properties` específico del servidor.

### 6. Agregar tests del API y de seguridad

- [x] Crear tests de resources/endpoints en `webapp`.
- [x] Probar status, body, `Content-Type`, `Location`, `Link` y `X-Total-Count`.
- [x] Probar negociación con vendor media types, 406 y 415.
- [x] Probar validaciones y formato de errores.
- [x] Probar 401 versus 403.
- [x] Probar access token vencido y refresh token.
- [x] Probar ETag, `If-None-Match` y 304.
- [x] Probar que una 404 de `/api/*` siga siendo JSON y no se convierta en HTML de la SPA.
- [x] Probar aislamiento entre usuarios y roles.
- [x] Probar creación y descarga de archivos con autorización.

Criterio de cierre: la suite debe detectar automáticamente los bypasses de autorización descriptos en esta auditoría.

Verificado el 2026-09-26: los tests de contrato ejecutan endpoints reales mediante el dispatcher de Jersey y cubren negociación de media types versionados, respuestas 404/405/406/415 y el formato `application/problem+json`. La cadena real de Spring Security comprueba la diferencia entre 401 y 403, los roles habilitados para subir archivos y la autorización para descargar contenido. También se cubren access tokens vencidos, separación entre access y refresh tokens, `ETag`/`If-None-Match` con respuesta 304 y los headers de colección y creación ya ejercitados por los tests de resources. La matriz negativa detectó que cualquier médico podía consultar estudios y recetas ajenos; `AccessChecks` ahora exige pertenencia al profesional autenticado. La suite completa finaliza correctamente con 500 tests, 84 de ellos en `webapp`.

### 7. Reducir la exposición de datos personales

- [x] Crear representaciones distintas para colección y detalle si corresponde.
- [x] No exponer email, teléfono, documento, afiliación u otros datos privados en listados salvo necesidad funcional y autorización explícita.
- [x] Revisar `MedicDto` y `PatientDto` campo por campo.
- [x] Revisar que los DTOs de estudios, recetas y solicitudes no filtren información innecesaria.

Criterio de cierre: cada respuesta debe contener sólo los datos necesarios para ese caso de uso y para ese usuario.

Verificado el 2026-09-23: las colecciones usan `PatientSummaryDto` y `MedicSummaryDto`, mientras los detalles autorizados conservan `PatientDto` y `MedicDto`. El resumen de pacientes sólo expone UUID, nombre, apellido y enlace propio; se retiraron email, teléfono, documento, fecha de nacimiento, cobertura y afiliación. Un médico sin relación asistencial previa puede abrir esa ficha mínima y crear el primer turno, pero no recibe datos personales, estudios, recetas, turnos anteriores ni estadísticas. Al existir un turno o estudio compartido, el mismo recurso entrega el detalle necesario para la atención. Las representaciones mínima y completa usan ETags distintos para que el navegador actualice la ficha inmediatamente después de crear la relación asistencial. El resumen profesional conserva matrícula, especialidad, consultorio, localidad, país, duración y precio necesarios para buscar y reservar, pero omite email, teléfono, dirección exacta y código postal. La SPA consume estas representaciones reducidas y dejó de mostrar datos privados en sus listados. Los DTOs clínicos se revisaron campo por campo: sus datos relacionan el caso clínico autorizado y se eliminaron los identificadores internos de carpetas de `ExamDto` y `PrescriptionDto`. Pruebas de DTO, resources y frontend verifican la forma reducida, la ausencia de campos sensibles y el flujo para crear el primer turno.

## P2 — Prioridad media

### 8. Uniformar todos los errores del API

- [x] Usar `application/problem+json` para todos los errores de `/api/*`.
- [x] Evitar respuestas manuales vacías como `Response.status(...).build()`.
- [x] Uniformar `type`, `title`, `status`, `detail`, `instance` y errores de campo.
- [x] Hacer que Spring Security produzca el mismo formato para 401 y 403.
- [x] Definir consistentemente 400 versus 422 para validación.
- [x] Evitar filtrar mensajes internos de excepciones.

Criterio de cierre: el frontend debe poder procesar cualquier error API con un único contrato.

Verificado el 2026-09-24: `ApiProblemResponses` centraliza el contrato RFC 7807 y  
`ApiProblemResponseFilter` normaliza también los errores generados por Jersey, incluidos  
404, 405, 406 y 415. Los resources dejaron de construir errores vacíos; Spring Security  
emite el mismo cuerpo para 401 y 403, con `WWW-Authenticate: Bearer` en 401. Se conserva  
400 para sintaxis, identificadores y filtros inválidos, y 422 para Bean Validation con la  
extensión `errors`. Las inconsistencias internas y las excepciones no controladas se  
registran en servidor y responden un detalle opaco. La suite completa del reactor y las  
64 pruebas de `webapp` terminaron en verde; también pasaron las 15 pruebas focalizadas del  
cliente HTTP y sus helpers de validación. Las pruebas nuevas cubren el contrato, Security,  
errores de framework y ausencia de filtrado de detalles internos.

### 9. Implementar migraciones productivas reproducibles — no aplicable

- [x] Dejar de depender de `hibernate.hbm2ddl.auto=update` como mecanismo de migración. No aplicable al alcance evaluado.
- [x] Ordenar y versionar los SQL existentes. No aplicable al alcance evaluado.
- [x] Registrar qué migraciones ya se ejecutaron. No aplicable al alcance evaluado.
- [x] Ejecutar migraciones al desplegar o mediante un paso operativo documentado. No aplicable al alcance evaluado.
- [x] Probar una base vacía. No exigido como parte de este punto para el cuatrimestre 2025B.
- [x] Probar una base con datos de una versión anterior y verificar que no haya pérdidas. No exigido como parte de este punto para el cuatrimestre 2025B.
- [x] Eliminar imports/configuración de inicialización que hayan quedado muertos. Sin acción requerida por este punto.

Cierre por decisión del equipo (2026-11-19): este bloque se considera aprobado porque las migraciones productivas reproducibles no formaban parte de los requisitos del cuatrimestre 2025B. No se incorporó Flyway ni se presume implementado un mecanismo equivalente.

### 10. Integrar formalmente el frontend al reactor Maven

- [ ] Convertir `medlink-web` en un módulo Maven de frontend o implementar una estructura equivalente igual de reproducible.
- [ ] Declararlo en el POM padre.
- [ ] Hacer que `webapp` dependa explícitamente del módulo frontend para asegurar el orden.
- [ ] Usar instalación reproducible basada en `package-lock.json`, idealmente `npm ci`.
- [ ] Ejecutar tests y build frontend desde Maven.
- [ ] Verificar que `mvn clean` elimine outputs frontend anteriores.
- [ ] Inspeccionar el WAR después de un build limpio.

Criterio de cierre: `mvn clean package` debe instalar dependencias, ejecutar tests, construir la SPA y empaquetar exclusivamente los assets del build actual.

### 11. Completar cache y optimización

- [ ] Mantener ETag/304 para representaciones dinámicas donde corresponda.
- [ ] Agregar cache largo e `immutable` para assets con hash.
- [ ] Evitar cache inmutable de `index.html` y `404.html`.
- [ ] Verificar que imágenes o archivos modificables no tengan URI inmutable sin versionado.
- [ ] Agregar cache por URI/identity map en el cliente.
- [ ] Deduplicar requests en vuelo, no sólo UUIDs dentro de un único batch.
- [ ] Ejecutar Lighthouse o una verificación equivalente.

### 12. Mejorar el cliente HTTP y el refresh

- [ ] Aplicar el flujo de refresh también a descargas realizadas mediante `apiFetchBlob`.
- [ ] Cerrar la sesión cuando el refresh falle definitivamente.
- [ ] Revisar almacenamiento de access y refresh tokens frente a XSS.
- [ ] Implementar rotación o revocación real de refresh tokens; emitir uno nuevo no invalida el anterior.
- [ ] Evitar reconstruir paths conocidos cuando el API ya entrega links HATEOAS.

### 13. Limitar uploads

- [x] Establecer tamaño máximo de archivo antes de cargarlo completamente en memoria.
- [x] Validar tipos de archivo permitidos mediante contenido, no sólo extensión/nombre.
- [x] Sanitizar nombres usados en `Content-Disposition`.
- [x] Evitar carpetas y archivos de staging huérfanos.
- [x] Agregar tests de archivos vacíos, grandes, inválidos y no autorizados.

Protecciones de seguridad verificadas el 2026-09-23:

- El resource lee como máximo 5 MB más un byte y rechaza el exceso antes de crear carpetas o archivos.
- `FileUploadPolicy` centraliza la limpieza del nombre y valida PDF, JPEG, PNG, DOC y DOCX por estructura y firmas reales. DOCX exige las entradas propias de Word y limita cantidad de entradas y expansión para evitar ZIP bombs.
- Las descargas calculan `Content-Type` con contenido validado, emiten `X-Content-Type-Options: nosniff` y construyen `Content-Disposition` con fallback seguro y `filename*` UTF-8.
- `WebAuthConfig` limita el upload a pacientes y médicos. Las consultas y descargas siguen autorizándose contra el examen o receta padre, tanto en Spring Security como en servicio y persistence.
- Las pruebas cubren tamaño excesivo, contenido disfrazado, ZIP genérico renombrado a DOCX, sanitización, nombre de descarga y accesos a archivos clínicos por usuarios no autorizados.

Ciclo de vida y atomicidad verificados el 2026-09-24:

- Cada upload se guarda inicialmente en una carpeta de staging independiente.
- Al crear un estudio, cargar sus resultados, crear una receta o aprobar una renovación, el archivo temporal se copia al folder clínico y el archivo y folder de staging se eliminan dentro de la misma transacción. Un error en cualquier paso revierte el conjunto.
- `FileService` rechaza IDs repetidos y comprueba que todos los archivos sigan siendo staging antes de eliminar alguno.
- Una tarea horaria elimina archivos y carpetas temporales con más de 24 horas únicamente cuando ningún estudio ni receta referencia su folder.
- Las pruebas de persistence verifican consumo, expiración y conservación de folders recientes o asociados; las pruebas de servicio verifican validación previa y el umbral de 24 horas.
- La solución reutiliza `created_at` y las relaciones existentes, sin cambios en `schema.sql`.

### 14. Terminar cobertura frontend y limpieza

- [ ] Agregar tests de formularios de alta y edición.
- [ ] Agregar tests de listados, filtros y paginación sincronizados con URL.
- [ ] Agregar tests de rutas protegidas y roles.
- [ ] Agregar tests de estados loading, empty, 401, 403, 404 y error global.
- [ ] Agregar tests del flujo de archivos y refresh.
- [ ] Resolver los seis warnings actuales de ESLint.
- [ ] Revisar textos y pluralización de i18n.

## Aspectos ya bien encaminados

- [x] Arquitectura general API REST + SPA.
- [x] API configurada como stateless.
- [x] Autenticación Bearer con access y refresh token.
- [x] DTOs separados de entidades JPA.
- [x] Recursos mayormente expresados como sustantivos plurales.
- [x] Filtros y paginación por query string.
- [x] Respuestas de creación con 201 y `Location`.
- [x] Paginación mediante `Link` y `X-Total-Count`.
- [x] Vendor media types sin `/v1` en las rutas.
- [x] ETag/304 en varios recursos de detalle y archivos.
- [x] Cliente HTTP frontend centralizado.
- [x] Internacionalización frontend en inglés y español.
- [x] Estado de listados reflejado en la URL.
- [x] WAR existente con SPA, assets hasheados y backend.
- [x] 204 tests de persistencia aprobados durante la auditoría.
- [x] 20 tests frontend aprobados durante la auditoría.
- [x] ESLint sin errores bloqueantes.

## Orden recomendado de trabajo

1. Rotar secretos y corregir la firma JWT.
2. Cerrar todos los bypasses de autorización.
3. Agregar tests de seguridad que reproduzcan esos casos.
4. Recuperar el build Maven en verde.
5. Restaurar password reset y corregir links de emails.
6. Uniformar errores y ampliar tests del API.
7. Formalizar el build frontend.
8. Completar cache, uploads, frontend tests y limpieza.

## Validación final de entrega

- [ ] Repositorio limpio y sin secretos.
- [ ] `mvn clean test` en verde.
- [ ] Tests frontend en verde desde Maven.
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
- [x] Migración desde una base anterior conserva la información. No aplicable al alcance del cuatrimestre 2025B.
- [ ] README documenta ejecución, despliegue y usuarios de prueba por rol.
- [ ] EL FLUJO DE TODA LA APLICACION FUNCIONA BIEN TANTO CON CURL COMO EN EL FRONT (por ejemplo, se muestra nombre del consultorio vacio aunque nunca lo hacemos llenar por eso siempre esta vacio, hay que sacar eso en el detalle del medico. despues tambien en detalle de medico aparece esto "Este profesional todavía no tiene estudios visibles en este resumen." cuando deberia ser un mensaje mas tipo este profesional todavia no te hizo hacer estudios o algo asi. MIRAR TODOS LOS DETALLES DEL FRONT Y AJUSTARLOS SI NO TIENEN SENTIDO LAS COSAS)
- [ ] el servidor del itba es tomcat, fijarse si nuestro deploy va a funcionar 
- [ ] antes de hacer el deploy tener un dump de la bd como respaldo
- [ ] mejorar la interfaz de como agregar un horario siendo medico, sacar mensajes y hacer que sea mas facil elegir los horarios
- [ ] chequear que todos los botones tipo submit quedaron no permiten hacer doble click en el front
- [ ] chequear que en el front las citas dicen SCHEDULED en vez de agendado osea que hay cosas mal, por favor revisar todo el front porque tiene unas inconsistencias barbaras
- [ ] por ejemplo el boton de guardar cambios deberia estas deshabilitado hasta hacer un cambio en el formulario
