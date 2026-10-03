# Medlink API Migration 

## Que es este documento

Este archivo es un resumen corto para entender:

- que ya se migró;
- que sigue pendiente;
- que decisiones ya se tomaron;
- y que tareas "colgadas" se pueden agarrar sin reconstruir todo el contexto.

## Estado actual

La API REST ya existe y ya no esta en etapa de esqueleto.

Hoy ya funcionan:

- infraestructura REST bajo `/api`
- `POST /api/token`
- `GET /api/me`
- recursos de lectura principales:
  - `patients`
  - `medics`
  - `appointments`
  - `exams`
  - `prescriptions`
  - `prescription-requests`
  - `schedules`
  - `files`
- filtros principales de colecciones
- varios endpoints de escritura del dominio

En otras palabras: el backend REST ya esta bastante armado, aunque todavia queda cleanup y algunas decisiones abiertas.

## Lo mas importante que ya esta hecho

### Auth base

- `POST /api/token` devuelve Bearer token
- `GET /api/me` devuelve el usuario autenticado
- hay filtro Bearer para `/api/**`
- la app sigue conviviendo con el MVC viejo

### Lectura

Ya hay colección y detalle para:

- `GET /api/patients`
- `GET /api/patients/{id}`
- `GET /api/medics`
- `GET /api/medics/{id}`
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
- `GET /api/files/...`

Tambien hay filtros principales documentados en [`REST-API.md`](../REST-API.md).

### Escritura

Ya estan implementados:

- `POST /api/patients`
- `PATCH /api/patients/{id}`
- `POST /api/medics`
- `PATCH /api/medics/{id}`
- `POST /api/appointments`
- `DELETE /api/appointments/{id}`
- `POST /api/prescriptions`
- `POST /api/prescription-requests`
- `PATCH /api/prescription-requests/{id}`
- `POST /api/schedules`
- `DELETE /api/schedules/{id}`
- `POST /api/exams`
- `PATCH /api/exams/{id}`
- `POST /api/files`

## Decisiones ya tomadas

Estas decisiones ya se hablaron y conviene no romperlas sin volver a discutirlas:

### 1. La migracion convive con MVC

La API vive bajo `/api/*` para no chocar con las rutas viejas del MVC/JSP.

### 2. No se agrego `CANCELLED` persistido para appointments

No se quiso cambiar schema para guardar estado de turno.

Entonces:

- `appointments.status` en el API es derivado
- hoy distingue `SCHEDULED` y `COMPLETED`
- cancelar turno se modela como `DELETE /api/appointments/{id}`

### 3. La prioridad fue funcionamiento antes que cleanup

La API se llevo a un estado funcional primero.
Despues queda una pasada de refactor y limpieza.

### 4. File upload hoy es staging

`POST /api/files` crea un archivo temporal/staging.
Despues, cuando ese `fileId` se usa en `exams` o `prescriptions`, el backend copia el binario al folder del recurso en vez de reutilizar exactamente la misma entidad `File`.

## Cosas colgadas o abiertas

### A. Resources demasiado largos

Varios resources ya funcionan, pero siguen teniendo demasiado branching o logica de orquestacion HTTP.

La idea futura es adelgazar resources y delegar mas en:

- services
- handlers
- command objects

Esto es especialmente cierto en escrituras y checks de autorizacion fina.

Avance actual de esta pasada:

- ya se adelgazaron los resources de escritura mas cargados:
  - `AppointmentResource`
  - `PatientResource`
  - `MedicResource`
  - `ExamResource`
  - `PrescriptionResource`
  - `RequestPrescriptionResource`
- para eso se movio orquestacion de casos de uso a handlers dedicados del lado API
- por ahora `ApiRootResource`, `AuthApiResource` y `ScheduleResource` se consideran suficientemente chicos/claros como para no priorizar refactor
- `FileResource` sigue siendo el caso mas raro, pero se deja como refactor menor posterior y no como prioridad inmediata

### B. Limpieza de services y DAOs

Quedaron metodos heredados del MVC o de pasos intermedios de la migracion que probablemente no hagan falta mas.

Hay que revisar:

- overloads viejos
- `update(...)` heredados
- metodos que el API real nunca usa
- contratos que quedaron ambiguos

Esto ya esta anotado como `4B` en [`implementation.md`](implementation.md).

### C. Logout y password

Falta definir con el equipo:

- como modelar `logout` del lado API
- como modelar el cambio autenticado de password

Ya se hablo que:

- no deberia haber verbos raros en la URI
- el reset quedó modelado como `PATCH /users`, distinguiendo solicitud y confirmación mediante vendor media types

El logout y el cambio autenticado todavía no se cerraron; el recupero sin sesión ya está implementado.

### D. `application/problem+json`

Hoy el API ya responde errores JSON mas consistentes, pero no esta cerrado todavia el formato final estandar tipo `application/problem+json`.

No bloquea avanzar, pero es una mejora pendiente.


## Recomendacion practica para probar

Para auth, `curl` fue mas confiable que Postman, porque Postman mezclo cookies viejas de sesion MVC con Bearer tokens del API.

Si algo de auth responde raro en Postman, primero chequearlo con `curl`.

## Documentos importantes

- contrato objetivo: [`REST-API.md`](../REST-API.md)
