# Medlink TP Final - Implementation Plan

## Objetivo

Migrar la aplicación actual de Spring MVC + JSP a una arquitectura de **API REST + SPA**
siguiendo los criterios de la cátedra, sin romper de golpe los flujos existentes.

## Decisión de convivencia

Mientras siga viva la app MVC actual, la implementación REST convivirá bajo el prefijo
temporal `/api`.

Esto evita colisiones con rutas existentes como:

- `/patients`
- `/appointments`
- `/files/{id}`
- `/login`

El documento [`REST-API.md`](../REST-API.md) sigue siendo el contrato objetivo del
dominio. Durante la migración, la implementación real usará `/api/...` hasta que la SPA
reemplace los flujos JSP y podamos decidir el cutover final.

## Estado rápido

| Etapa | Estado | Comentario | Próximo foco |
| --- | --- | --- | --- |
| 0. Infra REST | Hecha | Jersey bajo `/api`, descriptor base y convivencia con MVC funcionando | Ninguno |
| 1. Slice inicial | Hecha | `api root` y `files` metadata/content implementados | Ninguno |
| 2. Seguridad SPA | Hecha | `POST /api/token` y `GET /api/me` funcionando | Ninguno |
| 2B. Authz y errores | Hecha con observaciones | Se endurecieron permisos GET clave y el API ya devuelve errores JSON básicos; falta cerrar toda la matriz de permisos y `problem+json` completo | Usar esta base antes de escribir |
| 3A. Lectura canónica | Hecha | Recursos GET principales ya expuestos | Mantener consistencia al sumar filtros |
| 3B. Filtros | Hecha con observaciones | Quedaron implementados los filtros del spec sobre colecciones canónicas; persisten desvíos puntuales ya documentados | Etapa 4 o ajuste fino del contrato |
| 3C. Revisión de cobertura | Hecha con observaciones | Se cerraron varios gaps y se dejaron desvíos temporales documentados | Mantener estos desvíos visibles hasta el cierre |
| 4. Escritura | Hecha con observaciones | Quedó cubierto el slice principal de escrituras del contrato; faltan validación runtime más profunda y decisiones chicas de auth | Pruebas end-to-end y cierre de gaps |
| 4B. Limpieza interna | Hecha con observaciones | Se podaron métodos legacy sin callers productivos en varias familias; quedó una revisión final sin nuevos candidatos claros, pero puede quedar alguna cosa menor aislada | Solo cleanup chico si aparece algo puntual |
| 5. SPA real | Pendiente | El frontend visible sigue siendo MVC/JSP | Bootstrap real en `medlink-web` |
| 5B. Decommission MVC | Pendiente | No conviene borrar MVC/JSP de una: primero la SPA tiene que reemplazar flujos equivalentes para poder verificar paridad funcional | Retiro gradual por verticales una vez que la SPA cubra cada flujo |
| 6. Packaging final | Pendiente | No se integró todavía el build frontend al WAR | Empaquetado y cutover |

## Pendiente Pero No Bloqueante

- `schedules` sigue requiriendo `medicId`; por ahora se acepta porque la capa de servicios no ofrece una colección global paginada consistente.
- `appointments.status` en el API es derivado por fecha y hoy solo distingue `SCHEDULED`/`COMPLETED`; no existe `CANCELLED` persistido.
- El contrato de [`REST-API.md`](../REST-API.md) y la implementación todavía tienen diferencias menores de shape y naming en algunos recursos, pero no bloquean arrancar `3B`.
- La app MVC vieja sigue compilandose, pero ya no es objetivo mantener paridad funcional completa durante la migración.
- Quedó una pasada técnica de refactor pendiente en `files` y `me`: hoy funcionan, pero todavía no siguen del todo el patrón de `resource fino + filtro/servicio dedicado` que ya aplicamos en `appointments`, `patients`, `medics`, `exams`, `prescriptions` y `prescription-requests`.
- La pasada principal de adelgazamiento ya cubrió los resources de escritura más cargados (`appointments`, `patients`, `medics`, `exams`, `prescriptions`, `prescription-requests`) moviendo la orquestación a handlers. Por ahora `ApiRootResource`, `AuthApiResource` y `ScheduleResource` se consideran suficientemente chicos/claros; `FileResource` queda como excepción menor a revisar más adelante si hace falta.
- La autorización fina por recurso quedó encaminada para varios `GET` de dominio, pero no está cerrada para toda la API ni para todas las mutaciones de Etapa 4.
- El contrato uniforme de errores tipo `application/problem+json` sigue pendiente; por ahora el API responde JSON mínimo consistente para `401/403/500`, sin el formato final completo.
- Evolucionar `ApiErrorDto`/`ApiThrowableMapper` a un shape estándar `application/problem+json` queda como mejora pendiente cuando cerremos del todo la etapa de errores.
- Queda pendiente una pasada transversal de refactor sobre resources REST: varios ya funcionan, pero siguen teniendo más branching y lógica de orquestación HTTP de la deseable para el criterio de cátedra. La prioridad por ahora es cerrar funcionamiento; después conviene adelgazar resources, sobre todo en escrituras y checks de autorización fina, delegando más en services/handlers dedicados.
- `PATCH /api/patients/{id}` y `PATCH /api/medics/{id}` ya actualizan también datos de perfil del `User` (`firstName`, `lastName`, `email`, `mobile`, `locale`) reutilizando `ProfileService`, pero `idNumber` sigue pendiente porque la capa actual de update no lo expone como cambio editable.
- Queda pendiente una pasada de limpieza de contratos de service/DAO: hoy todavía hay métodos heredados del MVC o de intentos intermedios de la migración que no expone el API real. Antes del cierre conviene revisar `update(...)`, overloads viejos y operaciones no ofrecidas, y eliminar o consolidar lo que no use ningún flujo vigente.
- La revisión de `4B` se está haciendo familia por familia y mirando también los `ServiceImpl`, no solo las interfaces. Lo que no se removió en estas tandas no fue “olvido”: en general quedó porque sigue teniendo callers reales desde MVC, `ProfileService`, auth/registro u otros services (por ejemplo `ScheduleDao`, `FileDao`, `update(...)` de `patients`/`medics`, `createOrUpdate...`, etc.). Igual falta una pasada global final antes del cierre.
- `4B` ya arrancó con una poda segura de métodos internos sin callers reales en producción; el primer recorte fue `RequestPrescriptionDao.updateStatus(...)`, que había quedado solo en DAO/tests.
- En `appointments` ya se podó otra superficie legacy sin callers productivos: `AppointmentService.update(...)`, `AppointmentDao.update(...)` y helpers viejos como `canUserCancelAppointment(...)`, `canUserAccessAppointment(...)` e `isAppointmentInPast(...)`.
- En `prescriptions` también se limpió superficie que el API/MVC ya no usa: `PrescriptionService.update(...)`, `PrescriptionService.delete(...)` y sus equivalentes en DAO, que habían quedado solo sostenidos por tests legacy.
- En `patients` se limpió una parte del legado sin tocar los flujos que siguen vivos por `ProfileService`: se removieron `PatientService.create(...)`, `PatientService.delete(...)` y `PatientDao.delete(...)`, mientras que `update(...)` y `createOrUpdatePatient(...)` se mantuvieron porque todavía forman parte del flujo real.
- En `medics` se aplicó la misma poda segura que en `patients`: se removieron `MedicService.create(...)`, `MedicService.delete(...)` y `MedicDao.delete(...)`, mientras que `update(...)`, `updateAppointmentDuration(...)`, `createOrUpdateMedic(...)` y `updateOfficeData(...)` se mantuvieron porque siguen vivos por `ProfileService`, registro y handlers REST.
- En `password reset` se removió `PasswordResetTokenDao.lastRequestUserIdByEmail(...)`, que había quedado completamente huérfano. En `users` también se podó `UserService.delete(...)` y `UserDao.delete(...)`, que no tenían callers productivos fuera del propio impl/test.
- La pasada final de confirmación de `4B` revisó también las familias que no se habían tocado fuerte (`files`, `schedules`, `users`, `password reset`) y no encontró nuevos recortes seguros comparables. `FileDao`/`FileService` y `ScheduleDao`/`ScheduleService` siguen bastante vivos por callers reales en services, API, MVC o tests de persistencia, así que por ahora se consideran suficientemente justificados para quedar como están.
- En auth todavía queda por definir con el equipo el cierre de sesión y el cambio de contraseña autenticado. El recupero quedó implementado como dos representaciones de `PATCH /api/users`: solicitud y confirmación, diferenciadas por vendor media type; el token identifica al usuario sin enviar `userId`. La confirmación consume el token antes de emitir un nuevo par access/refresh y la SPA abre el dashboard ya autenticada; ante un fallo de emisión posterior al reset, vuelve al login sin intentar reutilizar el token.
- Los enlaces de correo se construyen desde una única base `app.base.url`, configurable mediante `APP_BASE_URL`. El fallback `http://localhost:8080` se conserva para desarrollo; en cada despliegue la variable debe incluir esquema, host y context path completos. Los destinos usan las rutas exportables de la SPA (`/exams/detail?id=...`, `/exams/upload?id=...`, `/appointments/detail?id=...`, `/prescriptions/detail?id=...` y `/reset-password?token=...`).

## Reglas de implementación

- Mantener los servicios como autoridad de negocio.
- No filtrar ni validar negocio en los resources más allá del binding/parseo HTTP.
- Usar DTOs para las representaciones del API; no devolver entidades de dominio.
- Mantener las rutas MVC existentes mientras no haya reemplazo equivalente en la SPA.
- Priorizar slices pequeños y reversibles.
- No frenar el MVP por cache avanzada, ETag, refresh tokens o versionado de media types.
- Mantener una URI canónica por recurso fuerte (`/medics/{id}`, `/patients/{id}`, etc.).
- Modelar búsquedas y segmentaciones como filtros sobre la colección canónica mediante query params.
- Evitar rutas anidadas para entidades que ya tienen identidad global; si un filtro relacional no está bien soportado por servicios/DAO, difere su implementación antes que inventar una URI nueva.

## Etapas

### Etapa 0 - Infraestructura REST paralela

- Montar Jersey bajo `/api/*`.
- Separar resources y DTOs del API del resto de controllers MVC.
- Agregar un descriptor base `GET /api/`.
- Preparar mappers/DTOs y manejo de errores para el API.

### Etapa 1 - Slice inicial seguro

- `GET /api/`
- `GET /api/files/{fileId}`
- `GET /api/files/{fileId}/content`

Objetivo:

- validar la infraestructura REST sin romper JSP;
- establecer el patrón DTO + resource + links;
- confirmar coexistencia MVC/API.

### Etapa 2 - Seguridad para SPA

- Rehabilitar y adaptar la infraestructura de Spring Security para el API.
- Implementar `POST /api/token`.
- Implementar `GET /api/me`.
- Resolver estrategia stateless de access token.

Objetivo:

- darle a la SPA un bootstrap real de sesión;
- evitar seguir diseñando vistas o estado cliente alrededor de sesiones JSP.

### Etapa 2B - Autorización fina y contrato de errores

- aplicar permisos por recurso y por rol sobre endpoints REST de dominio;
- evitar que accesos inválidos terminen en `500`;
- devolver `401`/`403` consistentes según corresponda;
- mapear errores del API a `application/problem+json` de forma uniforme.

Objetivo:

- alinear el comportamiento real con [`REST-API.md`](../REST-API.md);
- dejar la SPA consumiendo errores previsibles y no stack traces encubiertos;
- separar mejor fallas de autenticación, autorización, validación y negocio.

Estado actual:

- Implementado:
  - `401` para requests API no autenticados vía `authenticationEntryPoint`.
  - `403` JSON consistente para accesos API denegados por Spring Security.
  - permisos GET más finos en endpoints clave como `patients`, `medics`, detalles de `appointments`, `exams`, `files`, `prescriptions` y `prescription-requests`.
  - mapper global de excepciones de Jersey para evitar respuestas HTML o `500` opacos en el API.
- Pendiente:
  - cerrar permisos finos para todos los endpoints de escritura de Etapa 4;
  - unificar errores en formato `application/problem+json`;
  - revisar si algunas colecciones adicionales deben aplicar ownership más estricto además de rol.

### Etapa 3 - Recursos de lectura

#### Etapa 3A - Colecciones canónicas

- `GET /api/medics`
- `GET /api/medics/{id}`
- `GET /api/patients`
- `GET /api/patients/{id}`
- `GET /api/appointments`
- `GET /api/appointments/{id}`
- `GET /api/exams`
- `GET /api/exams/{id}`
- `GET /api/prescriptions`
- `GET /api/prescriptions/{id}`
- `GET /api/prescription-requests`
- `GET /api/prescription-requests/{id}`
- `GET /api/schedules`
- `GET /api/schedules/{id}`

Objetivo:

- cubrir navegación principal;
- fijar el patrón de colección canónica + detalle canónico;
- establecer paginación por headers y `links` relacionados.

#### Etapa 3B - Filtros sobre colecciones

- agregar query params de búsqueda sobre colecciones canónicas ya expuestas;
- empezar por filtros que la capa de servicios soporte de forma consistente;
- dejar para después los filtros relacionales que hoy no estén alineados con DAO/servicios.

Objetivo:

- respetar la regla de una URI estable por entidad fuerte;
- evitar rutas anidadas redundantes;
- sumar filtros sin trabar el primer slice de lectura.

Estado actual:

- Implementados:
  - `GET /api/patients?medicId=...`
  - `GET /api/medics?patientId=...`
  - `GET /api/appointments?patientId=...`
  - `GET /api/appointments?medicId=...`
  - `GET /api/appointments?from=...&to=...&status=...`
  - `GET /api/exams?patientId=...`
  - `GET /api/exams?medicId=...`
  - `GET /api/exams?appointmentId=...`
  - `GET /api/exams?type=...&status=...`
  - `GET /api/prescriptions?patientId=...`
  - `GET /api/prescriptions?medicId=...`
  - `GET /api/prescriptions?appointmentId=...`
  - `GET /api/prescriptions?isBought=...`
  - `GET /api/prescription-requests?patientId=...`
  - `GET /api/prescription-requests?medicId=...`
  - `GET /api/prescription-requests?oldPrescriptionId=...`
  - `GET /api/prescription-requests?status=...`
  - `GET /api/files?examId=...`
  - `GET /api/files?examId=...&role=ORDER|RESULT`
  - `GET /api/files?prescriptionId=...`
  - `GET /api/schedules?medicId=...`
- Ambos filtros reutilizan servicios existentes de `appointments` para construir colecciones canónicas filtradas, sin introducir rutas anidadas nuevas.
- Las colecciones paginadas preservan headers `Link`/`X-Total-Count`; `schedules` sigue siendo la excepción temporal sin paginación.
- Observaciones:
  - `appointments.status` sigue limitado a `SCHEDULED` y `COMPLETED` porque no persistimos `CANCELLED`.
  - `files` resuelve filtros desde `exam` y `prescription` ya cargados, sin DAO paginado dedicado.

#### Etapa 3C - Revisión de cobertura

- contrastar `REST-API.md` contra los resources reales implementados;
- chequear que cada modelo fuerte tenga, como mínimo, colección y detalle canónicos;
- revisar que los `links` de DTOs apunten a endpoints existentes o marcados explícitamente como pendientes;
- anotar gaps entre contrato, servicios, DAO y recursos REST antes de pasar a escritura.

Checklist mínima de lectura a cubrir antes de cerrar Etapa 3:

- `medics`
- `patients`
- `appointments`
- `exams`
- `prescriptions`
- `prescription requests`
- `schedules`
- `files` metadata/content
- `me`
- descriptor raíz del API

Objetivo:

- evitar que queden modelos “huérfanos” en la migración;
- detectar temprano endpoints faltantes o links rotos;
- llegar a la etapa de escritura con una base de lectura coherente.

Estado actual de la revisión:

- Cobertura canónica implementada:
  - `GET /api/medics`, `GET /api/medics/{id}`
  - `GET /api/patients`, `GET /api/patients/{id}`
  - `GET /api/appointments`, `GET /api/appointments/{id}`
  - `GET /api/exams`, `GET /api/exams/{id}`
  - `GET /api/prescriptions`, `GET /api/prescriptions/{id}`
  - `GET /api/prescription-requests`, `GET /api/prescription-requests/{id}`
  - `GET /api/schedules`, `GET /api/schedules/{id}`
  - `GET /api/files/{id}`, `GET /api/files/{id}/content`
  - `GET /api/me`, `GET /api/`

Gaps detectados antes de pasar a Etapa 3B:

- `patients?medicId` y `medics?patientId` quedan explícitamente para Etapa 3B; no son huecos de cobertura canónica sino filtros relacionales pendientes.
- `appointments` no replica exactamente todo el shape del spec, aunque ya expone `status` derivado y admite `from`/`to`.
- `exams` y `appointments` todavía tienen diferencias de vocabulario/representación respecto de `REST-API.md` que conviene cerrar con calma.
- `schedules` hoy requiere `medicId` y no pagina; se acepta como desvío temporal porque la capa de servicios no ofrece una colección global paginada consistente.
- Los resources derivados `GET /patients/{id}/stats` y `GET /medics/{id}/stats` ya quedaron incluidos dentro de la base de lectura.

### Etapa 4 - Escritura de negocio

- creación y actualización de appointments;
- creación/actualización de exams;
- prescriptions y prescription requests;
- schedules;
- altas y edición básica de `patients` y `medics`.

Estado actual:

- Implementado:
  - `POST /api/prescription-requests`
  - `PATCH /api/prescription-requests/{id}`
  - `POST /api/appointments`
  - `DELETE /api/appointments/{id}`
  - `POST /api/medics`
  - `PATCH /api/medics/{id}`
  - `POST /api/patients`
  - `PATCH /api/patients/{id}`
  - `POST /api/prescriptions`
  - `POST /api/schedules`
  - `DELETE /api/schedules/{id}`
  - `POST /api/exams`
  - `PATCH /api/exams/{id}`
  - `POST /api/files`
- Observaciones:
  - en `prescriptions` quedó implementado el create que sí está en el contrato; no agregamos `PATCH`/`DELETE` porque hoy no figuran en [`REST-API.md`](../REST-API.md).
  - en `schedules` quedó create/delete, que es exactamente lo que hoy pide el contrato.
  - en `exams`, el médico crea la orden y comenta; el paciente actualiza la lista de archivos de resultado. El body puede usar `resultFileIds`, pero internamente hoy seguimos copiando esos archivos al folder del examen, igual que en `prescriptions`.
  - `POST /api/files` quedó como upload de archivo staging sin asociación directa; cuando después se usa un `fileId` en `exams` o `prescriptions`, hoy el backend copia el binario al folder del recurso en lugar de reutilizar exactamente la misma entidad `File`.

### Etapa 4B - Limpieza de contratos internos

- revisar interfaces de `services` y `dao` contra el contrato REST realmente expuesto;
- detectar métodos que quedaron solo por herencia del MVC viejo o por caminos de migración que ya no usamos;
- eliminar overloads redundantes y operaciones que el API no ofrece ni va a ofrecer;
- si un caso de uso sigue siendo válido, dejar un único método con nombre y firma más claros para ese flujo.

Objetivo:

- bajar complejidad accidental en la capa de negocio;
- evitar que resources nuevos sigan colgándose de métodos ambiguos o legacy;
- llegar al cierre con servicios más alineados al API real y no al arrastre histórico del MVC.
- profile/update flows.

Objetivo:

- cerrar los flujos críticos de médico y paciente;
- destrabar el frontend SPA real.

Estado actual:

- Implementado en `prescription-requests`:
  - `POST /api/prescription-requests` para que un paciente cree una solicitud de renovación.
  - `PATCH /api/prescription-requests/{id}` para que un médico apruebe o rechace una solicitud.
  - validaciones básicas de payload según transición (`APPROVED` vs `REJECTED`).
  - mapeo de errores de negocio (`400/404/409`) vía excepciones del service.
- Implementado en `appointments`:
  - `POST /api/appointments` para crear turnos desde paciente o médico, con ownership validado según el rol autenticado.
  - `DELETE /api/appointments/{id}` para cancelar/eliminar turnos usando la semántica actual del backend.
- Implementado en `medics`:
  - `POST /api/medics` para alta de médico reutilizando el flujo real de registro actual.
  - `PATCH /api/medics/{id}` para edición parcial del propio médico sobre perfil profesional/oficina/duración.
- Pendiente inmediato:
  - decidir si más adelante el contrato de cancelación vuelve a `PATCH status=CANCELLED` cuando exista estado persistido.
  - decidir cómo modelar `appointmentPrice` en `medics`, porque el dominio actual no lo expone todavía como operación REST de escritura dedicada.
  - decidir el siguiente slice mutante fuerte después de medics (`exams`, `schedules` o `patients`).

### Etapa 5 - SPA real

- reemplazar el template actual de `medlink-web`;
- definir routing, layout, cliente HTTP y bootstrap con `/api/me`;
- migrar pantallas por slices usando la API nueva.

### Etapa 5B - Decommission MVC

- retirar controllers, JSPs y wiring MVC por verticales, no de una sola vez;
- usar la SPA nueva como criterio de reemplazo real antes de borrar cada flujo viejo;
- verificar paridad funcional mínima antes de apagar cada slice MVC;
- recién después de esa cobertura, podar dependencias internas que hoy siguen vivas solo porque MVC todavía existe.

Objetivo:

- evitar borrar la referencia de comportamiento antes de que la SPA haga lo mismo;
- poder confirmar que cada flujo migrado realmente reemplaza al JSP anterior;
- llegar al cutover final con evidencia de reemplazo y no solo con cleanup agresivo.

### Etapa 6 - Packaging y corte final

- integrar el build frontend con Maven/WAR;
- servir assets estáticos desde el deploy final;
- revisar cache/file revving;
- decidir si se mantiene o elimina el prefijo temporal `/api`.

## Riesgos que queremos evitar

- Romper rutas JSP existentes por colisión de paths.
- Mezclar seguridad MVC vieja con decisiones improvisadas del API.
- Implementar demasiados recursos antes de cerrar el patrón.
- Acoplar la SPA a responses inconsistentes entre endpoints.

## Primer slice elegido

Arrancamos por:

- infraestructura REST bajo `/api`;
- descriptor base del API;
- recurso `files` separado en metadata y contenido.

Esto da una base técnica verificable y no fuerza todavía la decisión más riesgosa, que es
la autenticación stateless completa.
