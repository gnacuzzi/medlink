## OpenAPI Specs: [https://swagger.io/specification/](https://swagger.io/specification/)

## Medlink – Propuesta de API REST

API REST JSON para turnos médicos, exámenes y recetas, pensada para convivir con la app actual pero con diseño REST estricto.

- **Base URL**: `/`
- **Formato**: `application/json; charset=utf-8`
- **Auth**: `POST /tokens` emite o renueva el par de tokens. Las llamadas autenticadas usan `Authorization: Bearer {accessToken}`.

---

## Convenciones generales

- **Versionado**: si fuera necesario versionar representaciones, se realizaría mediante negociación de contenido usando `Accept` y `Content-Type`, con media types específicos del dominio (por ejemplo, `application/vnd.medlink.patient.v1+json`), en lugar de versionar la API completa mediante un header global o en la URL.
- **Formato de fechas**: `date-time` en ISO‑8601, por ejemplo: `2025-03-07T14:30:00Z`.
- **Identificadores**: `uuid` en todas las entidades fuertes.
- **Errores**: todas las respuestas de error usan `application/problem+json` y siguen un formato uniforme basado en RFC 7807:

```json
{
  "type": "https://medlink.example.com/problems/invalid-parameter",
  "title": "Invalid parameter",
  "status": 400,
  "detail": "page must be >= 1",
  "instance": "/patients?page=0",
  "errors": {
    "page": ["must be greater than or equal to 1"]
  }
}
```

- `type`: URI estable que identifica la clase de error.
- `title`: descripción corta y estable.
- `status`: mismo código HTTP de la respuesta.
- `detail`: explicación específica para esta ocurrencia.
- `instance`: URI del request que falló.
- `errors`: objeto opcional para errores por campo o parámetro.

Status codes comunes:

| Código | Uso |
| --- | --- |
| `400 Bad Request` | Sintaxis inválida, query params inválidos, body mal formado o transición de estado inválida. |
| `401 Unauthorized` | No hay credenciales válidas. Debe incluir `WWW-Authenticate` cuando corresponda. |
| `403 Forbidden` | El usuario está autenticado pero no tiene permiso sobre el recurso. |
| `404 Not Found` | La URI no identifica un recurso existente o el recurso no es visible para ese usuario. |
| `405 Method Not Allowed` | El recurso existe, pero el verbo HTTP no está soportado para esa URI. |
| `406 Not Acceptable` | El servidor no puede producir una representación compatible con `Accept`. |
| `409 Conflict` | Conflicto con el estado actual del recurso, por ejemplo turno ya ocupado o matrícula duplicada. |
| `412 Precondition Failed` | Falló una precondición HTTP como `If-Match` o `If-Unmodified-Since`. |
| `413 Content Too Large` | Archivo o request supera el tamaño permitido. |
| `415 Unsupported Media Type` | `Content-Type` no soportado. |
| `422 Unprocessable Content` | El body es sintácticamente correcto pero viola validaciones de negocio por campo. |
| `428 Precondition Required` | Falta `If-Match` en una actualización que requiere el ETag del detalle. |
| `500 Internal Server Error` | Error inesperado. No debe exponer detalles internos. |

Ejemplo de validación:

```json
{
  "type": "https://medlink.example.com/problems/validation-error",
  "title": "Validation error",
  "status": 422,
  "detail": "The request body contains invalid fields.",
  "instance": "/appointments",
  "errors": {
    "appointmentAt": ["must be in the future"],
    "medicId": ["must reference an existing medic"]
  }
}
```

- **Cache HTTP**
  - Los recursos estáticos versionados por cache busting usan cache no condicional de largo plazo:

```http
Cache-Control: public, max-age=31536000, immutable
```

- En el WAR esta política se aplica a archivos existentes bajo `/_next/static/chunks/` y `/_next/static/media/` cuyo nombre contiene una huella hexadecimal de al menos 16 dígitos. El HTML de la SPA, el logo y los recursos públicos con URL estable se sirven con `Cache-Control: no-cache` para que el navegador revalide antes de reutilizarlos.

- Las respuestas JSON de recursos de dominio usan cache condicional cuando sea posible:

```http
Cache-Control: private, max-age=0, must-revalidate
ETag: "{etag}"
```

- El cliente puede revalidar con:

```http
If-None-Match: "{etag}"
```

- Si el recurso no cambió, el servidor responde:

```http
304 Not Modified
ETag: "{etag}"
Cache-Control: private, max-age=0, must-revalidate
```

- Las respuestas con información muy sensible o tokens usan:

```http
Cache-Control: no-store
```

- Los binarios privados servidos desde `/files/{fileId}/content` revalidan con un `ETag` calculado a partir de los bytes y devuelven `Cache-Control: private, max-age=0, must-revalidate`.
- `Vary` solo debe incluir headers que cambian la representación (`Accept`, `Accept-Language` si se localiza contenido, `Authorization` cuando la respuesta depende del usuario). No debe incluir headers de CORS como `Access-Control-Request-Method` o `Access-Control-Request-Headers` salvo en respuestas preflight.

**Actualizaciones condicionales.** Los `PATCH` de médicos, pacientes, turnos, estudios y solicitudes de recetas requieren `If-Match` con el ETag fuerte de un `GET` de detalle. Para pacientes se usa el ETag del detalle completo. El servidor responde `428` si falta el header, `400` ante el comodín `*` y `412` si el ETag no coincide. Ante un `412`, el cliente debe recargar el detalle y revisar los cambios antes de guardar de nuevo. Los `PATCH` que devuelven una representación incluyen su ETag actualizado.

El ETag del detalle completo de paciente incluye la edad calculada. El del detalle de turno incluye los nombres de los participantes y el estado derivado de la fecha del turno. Los ETags de estudios, recetas y solicitudes de receta también cambian cuando se elimina un vínculo de su representación. Cuando el recurso admite `PATCH`, la comparación usa el mismo ETag dentro de la transacción, con el registro bloqueado.

- **Paginación**
  - Parámetros estándar: `page` (1‑based), `pageSize`.
  - Cuerpo: devuelve solo el array de recursos; la paginación viaja en headers.
  - Headers:
    - `Link`: enlaces RFC 5988: `rel="self"`, `rel="next"`, `rel="prev"`, `rel="first"`, `rel="last"`.
    - `X-Total-Count`: cantidad total de elementos.

Ejemplo de `Link`:

```http
Link: </patients?page=1&pageSize=10>; rel="self",
      </patients?page=2&pageSize=10>; rel="next",
      </patients?page=9&pageSize=10>; rel="last"
X-Total-Count: 87
```

- **HATEOAS / autodescubrimiento**
  - Todo recurso fuerte incluye `links` con al menos `self` y relaciones relevantes (ej: `appointments`, `exams`).
  - Las relaciones navegables se publican como links con una semántica clara (`patient`, `medic`, `files`, etc.).
- **Representaciones**
  - Las entidades relacionadas no se embeben dentro de otras entidades. Se exponen mediante `links` a sus URIs canónicas.
  - Las colecciones devuelven arrays de entidades del dominio, no wrappers artificiales ni listas compuestas solo por links.
  - Los campos privados o propios de autenticación, como email, password, permisos internos o tokens, no forman parte de las representaciones públicas de recursos del dominio.

---

## Autenticación y emisión de tokens

La autenticación se resuelve a nivel de seguridad HTTP/Spring Security. No se modelan recursos con verbos como `/login` ni `/reset-password`. La recuperación se expresa como una actualización parcial de la colección `/users`, diferenciada por media types de intención.

Para el MVP de la SPA se documentan endpoints técnicos mínimos de seguridad. Esta decisión es operativa y puede ajustarse más adelante sin cambiar los recursos del dominio (`/patients`, `/appointments`, `/files`, etc.).

### 1. Emisión inicial de token - `POST /tokens`

El cliente codifica `email:contraseña` en Base64 a partir de UTF-8 y lo envía por HTTPS en `Authorization: Basic`. El request lleva el header `Content-Type` que identifica el contrato de emisión inicial y tiene cuerpo vacío.

```http
POST /tokens HTTP/1.1
Content-Type: application/json
Accept: application/json
Authorization: Basic {credencialesEnBase64}
```

#### Response 200

```http
Cache-Control: no-store
Content-Type: application/json
X-Access-Token: {jwtAccessToken}
X-Refresh-Token: {jwtRefreshToken}
```

```json
{
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

Si las credenciales son inválidas:

- `401 Unauthorized`
- `WWW-Authenticate: Basic realm="Medlink", charset="UTF-8"`
- `Cache-Control: no-store`

### 2. Requests autenticados con Bearer

Una vez obtenido el `accessToken`, las llamadas autenticadas envían:

```http
Authorization: Bearer {jwtAccessToken}
Accept: application/json
```

Las respuestas que emiten tokens deben incluir:

```http
Cache-Control: no-store
```

### 3. Usuario autenticado actual

La SPA lee el rol y el identificador del perfil de los claims del access token y consulta el recurso canónico de médico o paciente con Bearer. Después de un alta exitosa, usa el contrato de emisión inicial con las credenciales recién ingresadas y abre el dashboard. Si falla el inicio automático, muestra el login manual con el alta ya confirmada.

### 4. Renovación y recuperación de credenciales

La renovación de tokens y la recuperación de contraseña siguen siendo parte del mecanismo de seguridad, no del dominio.

#### Renovar tokens – `POST /tokens`

```http
POST /tokens HTTP/1.1
Content-Type: application/vnd.medlink.refresh-token-request.v1+json
Accept: application/json

{"refreshToken":"{jwtRefreshToken}"}
```

Devuelve `200 OK` con el par renovado en `X-Access-Token` y `X-Refresh-Token`, la misma metadata JSON de la emisión inicial y `Cache-Control: no-store`. Un token rechazado devuelve `401 Unauthorized`. Las respuestas ordinarias de recursos no devuelven tokens.

En el WAR, la SPA y el API comparten origen. En desarrollo, los rewrites de Next redirigen las peticiones de la SPA al backend desde su mismo origen.

#### Solicitar recuperación – `PATCH /users`

```http
PATCH /users HTTP/1.1
Content-Type: application/vnd.medlink.password-reset-request.v1+json

{"email":"patient@example.com"}
```

Siempre responde `202 Accepted`, exista o no la cuenta, para no revelar emails registrados.

#### Confirmar recuperación – `PATCH /users`

```http
PATCH /users HTTP/1.1
Content-Type: application/vnd.medlink.password-reset-confirmation.v1+json

{"token":"opaque-token","password":"new-password","repeatPassword":"new-password"}
```

Después de consumir el token y persistir la contraseña nueva, responde `200 OK` con los tokens en headers, la metadata JSON y `Cache-Control: no-store`, igual que `POST /tokens`.

Si la contraseña se actualizó pero excepcionalmente falla la emisión de la sesión, responde `204 No Content`: el reset permanece confirmado y el usuario puede iniciar sesión normalmente con la contraseña nueva. Un token inválido, vencido o ya utilizado responde `400 Bad Request`; validaciones de campos responden `422 Unprocessable Content`.

## Descriptor de la aplicación – `GET /`

### Request

```http
GET / HTTP/1.1
Accept: application/json
Authorization: Bearer {token}   ; opcional, pero recomendado
```

### Response 200

```json
{
  "name": "Medlink API",
  "version": "1.0.0",
  "description": "API REST para pacientes, médicos, turnos, exámenes y recetas.",
  "links": {
    "self": "/",
    "patients": "/patients",
    "medics": "/medics",
    "appointments": "/appointments",
    "exams": "/exams",
    "prescriptions": "/prescriptions",
    "prescription_requests": "/prescription-requests",
    "schedules": "/schedules",
    "tokens": "/tokens",
    "files": "/files"
  }
}
```

---

## Recurso Patient

Entidad fuerte, identificada por `patientId` (`uuid`).

### Representación

```json
{
  "id": "b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
  "firstName": "Juan",
  "lastName": "Pérez",
  "mobile": "+54-11-1234-5678",
  "idNumber": "30123456",
  "dateOfBirth": "1990-01-15",
  "coverageName": "OSDE",
  "coveragePlan": "310",
  "affiliateNumber": "ABC123456",
  "createdAt": "2025-03-07T10:15:00Z",
  "updatedAt": "2025-03-08T09:00:00Z",
  "links": {
    "self": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "appointments": "/appointments?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "medics": "/medics?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "exams": "/exams?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "prescriptions": "/prescriptions?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "prescription_requests": "/prescription-requests?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc"
  }
}
```

### Listar pacientes – `GET /patients`

Query params opcionales (coinciden con filtros actuales del dominio):

- `name`: coincidencia parcial, sin distinguir mayúsculas, contra "nombre apellido"
- `affiliateNumber`
- `idNumber`
- `coverageName`
- `medicId`
- `page`, `pageSize`

#### Request

```http
GET /patients?page=1&pageSize=10&affiliateNumber=ABC123 HTTP/1.1
Accept: application/json
Authorization: Bearer {token}
```

#### Response 200

Cuerpo: array de pacientes.

```json
[
  {
    "id": "b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "firstName": "Juan",
    "lastName": "Pérez",
    "links": {
      "self": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc"
    }
  }
]
```

La colección usa una representación reducida. Los datos de contacto, documento, nacimiento, cobertura y afiliación sólo aparecen en el detalle cuando el usuario está autorizado.

Headers de paginación:

```http
Link: </patients?page=1&pageSize=10>; rel="self",
      </patients?page=2&pageSize=10>; rel="next"
X-Total-Count: 42
```

### Obtener paciente – `GET /patients/{patientId}`

```http
GET /patients/{patientId} HTTP/1.1
Accept: application/json
Authorization: Bearer {token}
```

- 200 con representación completa: paciente autenticado o médico con un turno/estudio compartido.
- 200 con representación reducida: médico sin relación asistencial previa. Incluye identificador, nombre, apellido y enlace propio para permitir crear el primer turno.
- 304: paciente no modificado si el request incluye una precondición de cache válida
- 403: otro paciente o rol sin permisos
- 404: no encontrado

### Crear paciente – `POST /patients`

Solo accesible a clientes autorizados (por ejemplo, front público con Basic o admin).

```http
POST /patients HTTP/1.1
Content-Type: application/json
Accept: application/json
Authorization: Basic base64(username:password)
```

```json
{
  "firstName": "Juan",
  "lastName": "Pérez",
  "email": "juan.perez@example.com",
  "mobile": "+54-11-1234-5678",
  "idNumber": "30123456",
  "dateOfBirth": "1990-01-15",
  "coverageName": "OSDE",
  "coveragePlan": "310",
  "affiliateNumber": "ABC123456",
  "password": "Secreta123!"
}
```

#### Response 201 Created

- Header `Location` con la URN del nuevo paciente.
- Cuerpo: representación completa.

```http
Location: /patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc
```

- 400 Bad Request: body mal formado.
- 403 Forbidden: el usuario autenticado no puede crear pacientes.
- 409 Conflict: documento, afiliado u otro atributo único ya existe.
- 422 Unprocessable Content: errores de validación por campo.

### Actualizar paciente – `PATCH /patients/{patientId}`

Actualización parcial (ej: datos de contacto).

```http
PATCH /patients/{patientId} HTTP/1.1
Content-Type: application/json
Accept: application/json
Authorization: Bearer {token}
If-Match: "{etag}"
```

```json
{
  "mobile": "+54-11-9999-9999",
  "coveragePlan": "410"
}
```

- 200: paciente actualizado
- 400: body mal formado
- 403: sin permisos para modificar el paciente
- 404: no encontrado
- 412: el ETag de `If-Match` quedó desactualizado
- 422: errores de validación por campo

---

### Stats de paciente – `GET /patients/{patientId}/stats`

Estadísticas agregadas para el dashboard del paciente autenticado.
Es un recurso derivado de solo lectura asociado al paciente; no se persiste como entidad independiente y no reemplaza las colecciones canónicas filtrables.

```http
GET /patients/{patientId}/stats HTTP/1.1
Accept: application/json
Authorization: Bearer {token}
```

```json
{
  "uniqueMedicsCount": 7,
  "upcomingAppointmentsCount": 3,
  "pendingExamsCount": 2,
  "activePrescriptionsCount": 4,
  "links": {
    "self": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc/stats",
    "patient": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "medics": "/medics?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "appointments": "/appointments?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "exams": "/exams?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "prescriptions": "/prescriptions?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "prescription_requests": "/prescription-requests?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc"
  }
}
```

---

## Recurso Medic

Entidad fuerte, identificada por `medicId`.

### Representación

```json
{
  "id": "a2b3c4d5-1111-2222-3333-444455556666",
  "firstName": "Ana",
  "lastName": "García",
  "mobile": "+54-11-8765-4321",
  "licenseNumber": "MP12345",
  "specialty": "Cardiología",
  "name": "Consultorio Centro",
  "address": "Av. Siempre Viva 123",
  "city": "Buenos Aires",
  "postalCode": "1000",
  "country": "Argentina",
  "appointmentDurationMinutes": 30,
  "appointmentPrice": 15000.0,
  "acceptedCoverageNames": ["OSDE", "Swiss Medical"],
  "createdAt": "2025-03-07T09:00:00Z",
  "updatedAt": "2025-03-07T09:00:00Z",
  "links": {
    "self": "/medics/a2b3c4d5-1111-2222-3333-444455556666",
    "appointments": "/appointments?medicId=a2b3c4d5-1111-2222-3333-444455556666",
    "patients": "/patients?medicId=a2b3c4d5-1111-2222-3333-444455556666",
    "exams": "/exams?medicId=a2b3c4d5-1111-2222-3333-444455556666",
    "prescriptions": "/prescriptions?medicId=a2b3c4d5-1111-2222-3333-444455556666",
    "schedules": "/schedules?medicId=a2b3c4d5-1111-2222-3333-444455556666"
  }
}
```

### Stats de médico – `GET /medics/{medicId}/stats`

Estadísticas agregadas para el dashboard del médico autenticado.
Es un recurso derivado de solo lectura asociado al médico; no se persiste como entidad independiente y no reemplaza las colecciones canónicas filtrables.

```http
GET /medics/{medicId}/stats HTTP/1.1
Accept: application/json
Authorization: Bearer {token}
```

```json
{
  "uniquePatientsCount": 42,
  "upcomingAppointmentsCount": 5,
  "pendingExamsCount": 3,
  "pendingPrescriptionRequestsCount": 2,
  "links": {
    "self": "/medics/a2b3c4d5-1111-2222-3333-444455556666/stats",
    "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666",
    "patients": "/patients?medicId=a2b3c4d5-1111-2222-3333-444455556666",
    "appointments": "/appointments?medicId=a2b3c4d5-1111-2222-3333-444455556666",
    "exams": "/exams?medicId=a2b3c4d5-1111-2222-3333-444455556666",
    "prescriptions": "/prescriptions?medicId=a2b3c4d5-1111-2222-3333-444455556666",
    "prescription_requests": "/prescription-requests?medicId=a2b3c4d5-1111-2222-3333-444455556666",
    "schedules": "/schedules?medicId=a2b3c4d5-1111-2222-3333-444455556666"
  }
}
```

---

### Listar medics – `GET /medics`

Filtros típicos:

- `patientId`
- `specialty`
- `licenseNumber`
- `page`, `pageSize`

La colección usa una representación profesional reducida: identificador, nombre, matrícula, especialidad, nombre de consultorio, localidad, país, duración, precio y enlaces para detalle y agenda. No incluye email, teléfono, dirección exacta ni código postal.

### Obtener medic – `GET /medics/{medicId}`

Devuelve el medic y, en `links`, caminos a sus recursos asociados.

El detalle incluye el importe de consulta en pesos argentinos (`appointmentPrice`) y los nombres de obras sociales aceptadas (`acceptedCoverageNames`). Un precio de `0` indica que el importe no fue informado. Una lista vacía indica que no se informaron obras sociales. El precio es informativo y la lista no valida cobertura del paciente al reservar.

- 200: médico
- 304: médico no modificado si el request incluye una precondición de cache válida
- 403: sin permisos para ver el médico
- 404: no encontrado

### Actualizar medic – `PATCH /medics/{medicId}`

Actualización parcial del perfil por el propio médico. Los campos `appointmentPrice` y `acceptedCoverageNames` son opcionales. Si se omiten, conservan su valor anterior. Enviar `0` quita el precio publicado y enviar `[]` limpia la lista. El precio es un número decimal no negativo de hasta 8 dígitos enteros y 2 decimales. Se aceptan hasta 20 nombres de hasta 100 caracteres cada uno. Se recortan los espacios y se eliminan duplicados sin distinguir mayúsculas.

```http
PATCH /medics/{medicId} HTTP/1.1
Content-Type: application/json
Accept: application/json
Authorization: Bearer {token}
If-Match: "{etag}"
```

```json
{
  "name": "Test Name",
  "address": "Av. Rivadavia 4602",
  "appointmentPrice": 18500.50,
  "acceptedCoverageNames": ["OSDE", "Swiss Medical"]
}
```

- 200: médico actualizado
- 400: body mal formado
- 403: sin permisos para modificar el médico
- 404: no encontrado
- 409: matrícula u otro atributo único en conflicto
- 422: errores de validación por campo

---

### Crear medic – `POST /medics`

Alta de una cuenta de médico.

El alta también admite `appointmentPrice` y `acceptedCoverageNames` como campos opcionales, con los mismos límites del `PATCH`. Si se omiten, el perfil se crea sin precio ni obras sociales informadas.

```http
POST /medics HTTP/1.1
Content-Type: application/json
```

```json
{
  "firstName": "Ana",
  "lastName": "García",
  "email": "ana.garcia@example.com",
  "mobile": "+54-11-8765-4321",
  "idNumber": "30999888",
  "dateOfBirth": "1985-01-01",
  "licenseNumber": "MP12345",
  "specialty": "Cardiología",
  "address": "Av. Siempre Viva 123",
  "city": "Buenos Aires",
  "postalCode": "1000",
  "country": "Argentina",
  "appointmentDurationMinutes": 30,
  "appointmentPrice": 15000.0,
  "acceptedCoverageNames": ["OSDE", "Swiss Medical"],
  "password": "Secreta123!",
  "repeatPassword": "Secreta123!"
}
```

- 201 Created con `Location` y cuerpo del médico.
- 400 Bad Request: body mal formado.
- 409 Conflict: matrícula, documento u otro atributo único ya existe.
- 422 Unprocessable Content: errores de validación por campo.

---

## Recurso Appointment

Entidad fuerte que relaciona un `medic` y un `patient`.

### Representación

```json
{
  "id": "4a8f1c10-3b44-4b36-a5e4-5e5a8c540001",
  "appointmentAt": "2025-03-10T14:30:00Z",
  "durationMinutes": 30,
  "reason": "Control anual",
  "status": "SCHEDULED",
  "links": {
    "self": "/appointments/4a8f1c10-3b44-4b36-a5e4-5e5a8c540001",
    "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666",
    "patient": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "exams": "/exams?appointmentId=4a8f1c10-3b44-4b36-a5e4-5e5a8c540001",
    "prescriptions": "/prescriptions?appointmentId=4a8f1c10-3b44-4b36-a5e4-5e5a8c540001"
  }
}
```

### Listar appointments – `GET /appointments`

Filtros:

- `patientId`
- `medicId`
- `from` / `to` (rango de fecha/hora)
- `status` (`SCHEDULED`, `COMPLETED`, `CANCELLED`)
- `page`, `pageSize`

### Obtener appointment – `GET /appointments/{appointmentId}`

El detalle y las respuestas de listado incluyen el `id` del turno y `links.medic` y `links.patient` para navegar a sus participantes.

- 200 OK: appointment.
- 304 Not Modified: appointment no modificado si el request incluye una precondición de cache válida.
- 403 Forbidden: sin permisos para verlo.
- 404 Not Found: no encontrado.

### Crear appointment – `POST /appointments`

```http
POST /appointments HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
```

```json
{
  "medicId": "a2b3c4d5-1111-2222-3333-444455556666",
  "patientId": "b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
  "appointmentAt": "2025-03-10T14:30:00Z",
  "reason": "Control anual"
}
```

- 201 Created con `Location` y cuerpo del appointment.
- 400 Bad Request: body mal formado.
- 403 Forbidden: sin permisos para crear el turno.
- 409 Conflict: horario no disponible o turno duplicado.
- 422 Unprocessable Content: errores de validación por campo.

### Cancelar appointment – `PATCH /appointments/{appointmentId}`

La API recibe la transición `CANCELLED`. Una cancelación exitosa elimina el turno.

```http
PATCH /appointments/{appointmentId} HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
If-Match: "{etag}"
```

```json
{
  "status": "CANCELLED"
}
```

- 204 No Content.
- 400 Bad Request: body mal formado o transición de estado inválida.
- 403 Forbidden: sin permisos para cancelar el turno.
- 404 Not Found: no encontrado.
- 412 Precondition Failed: el ETag de `If-Match` quedó desactualizado.

### Acceso por filtros sobre la colección canónica

Los turnos se acceden a través de la colección canónica `/appointments` y pueden filtrarse por sus relaciones:

- `GET /appointments?patientId={patientId}` – Turnos de un paciente.
- `GET /appointments?medicId={medicId}` – Turnos de un médico.

---

## Recurso Exam

Exámenes pedidos por un medic para un patient. Es entidad fuerte (`examId`), y tiene archivos asociados (órdenes y resultados).

### Representación

```json
{
  "id": "e1111111-2222-3333-4444-555555555555",
  "type": "LAB",
  "description": "Hemograma completo",
  "status": "PENDING_RESULTS",
  "resultComment": "Resultados dentro de parámetros normales.",
  "links": {
    "self": "/exams/e1111111-2222-3333-4444-555555555555",
    "patient": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666",
    "appointment": "/appointments/4a8f1c10-3b44-4b36-a5e4-5e5a8c540001",
    "orderFiles": "/files?examId=e1111111-2222-3333-4444-555555555555&role=ORDER",
    "resultFiles": "/files?examId=e1111111-2222-3333-4444-555555555555&role=RESULT"
  }
}
```

### Listar exams – `GET /exams`

Filtros:

- `patientId`
- `medicId`
- `appointmentId`
- `status`
- `page`, `pageSize`

### Obtener exam – `GET /exams/{examId}`

Las relaciones del estudio se publican en `links.appointment`, `links.patient` y `links.medic`, cuando corresponden.

- 200 OK: examen.
- 304 Not Modified: examen no modificado si el request incluye una precondición de cache válida.
- 403 Forbidden: sin permisos para verlo.
- 404 Not Found: no encontrado.

### Crear exam (orden) – `POST /exams`

```http
POST /exams HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
```

```json
{
  "medicId": "a2b3c4d5-1111-2222-3333-444455556666",
  "appointmentId": "4a8f1c10-3b44-4b36-a5e4-5e5a8c540001",
  "type": "LAB",
  "description": "Hemograma completo",
  "orderFileIds": ["f-order-1"]
}
```

`orderFileIds` referencia archivos previamente creados en `/files`.

Con `appointmentId`, el servidor obtiene el paciente del turno. Para un estudio sin turno se envía `patientId`.

- 201 Created con `Location` y cuerpo del examen.
- 400 Bad Request: body mal formado.
- 403 Forbidden: sin permisos para crear la orden.
- 409 Conflict: el examen entra en conflicto con el estado del turno o paciente.
- 422 Unprocessable Content: errores de validación por campo.

### Actualizar resultados o comentario – `PATCH /exams/{examId}`

Actualización parcial del examen para asociar archivos de resultado, cambiar estado o agregar el comentario médico. Se usa `PATCH` porque no se crea un recurso nuevo llamado `results` ni `comment`; se modifican atributos del examen.

```http
PATCH /exams/{examId} HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
If-Match: "{etag}"
```

```json
{
  "status": "RESULTS_AVAILABLE",
  "resultFileIds": ["f-result-1", "f-result-2"],
  "resultComment": "Resultados dentro de parámetros normales."
}
```

- 200 OK: examen actualizado.
- 400 Bad Request: body mal formado o transición de estado inválida.
- 403 Forbidden: sin permisos para modificar el examen.
- 404 Not Found: examen inexistente o no accesible.
- 409 Conflict: archivo ya asociado, estado incompatible o conflicto con el estado actual.
- 412 Precondition Failed: el ETag de `If-Match` quedó desactualizado.
- 422 Unprocessable Content: errores de validación por campo.

### Desasociar archivo de resultado – `PATCH /exams/{examId}`

Para quitar un archivo asociado a un examen se envía la nueva lista de archivos de resultado. El archivo sigue teniendo su URI canónica bajo `/files/{fileId}`; lo que cambia es la relación del examen con ese archivo. Su contenido binario permanece disponible en `/files/{fileId}/content`.

```http
PATCH /exams/{examId} HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
If-Match: "{etag}"
```

```json
{
  "resultFileIds": ["f-result-2"]
}
```

---

## Recurso Prescription

Recetas médicas emitidas por un medic para un patient.

### Representación

```json
{
  "id": "p1111111-2222-3333-4444-555555555555",
  "description": "Ibuprofeno 600mg cada 8h por 5 días",
  "frequency": "Every 8 hours",
  "links": {
    "self": "/prescriptions/p1111111-2222-3333-4444-555555555555",
    "patient": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666",
    "appointment": "/appointments/4a8f1c10-3b44-4b36-a5e4-5e5a8c540001",
    "files": "/files?prescriptionId=p1111111-2222-3333-4444-555555555555",
    "requests": "/prescription-requests?oldPrescriptionId=p1111111-2222-3333-4444-555555555555"
  }
}
```

### Listar prescriptions – `GET /prescriptions`

Filtros:

- `patientId`
- `medicId`
- `appointmentId`
- `page`, `pageSize`

### Obtener prescription – `GET /prescriptions/{prescriptionId}`

- 200 OK: receta.
- 304 Not Modified: receta no modificada si el request incluye una precondición de cache válida.
- 403 Forbidden: sin permisos para verla.
- 404 Not Found: no encontrada.

### Crear prescription – `POST /prescriptions`

El servidor obtiene el paciente del turno cuando se envía `appointmentId`. Para una receta sin turno se envía `patientId`. Las respuestas publican las relaciones en `links.appointment`, `links.patient` y `links.medic`.

```http
POST /prescriptions HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
```

```json
{
  "medicId": "a2b3c4d5-1111-2222-3333-444455556666",
  "appointmentId": "4a8f1c10-3b44-4b36-a5e4-5e5a8c540001",
  "description": "Ibuprofeno 600mg cada 8h por 5 días",
  "frequency": "Every 8 hours",
  "fileIds": ["f-presc-1"]
}
```

- 201 Created con `Location` y cuerpo de la receta.
- 400 Bad Request: body mal formado.
- 403 Forbidden: sin permisos para crear la receta.
- 409 Conflict: conflicto con el estado del turno, paciente o pedido asociado.
- 422 Unprocessable Content: errores de validación por campo.

---

## Recurso Prescription Request (RequestPrescription)

Entidad fuerte que representa un pedido de renovación o modificación de una receta existente. Tiene URI canónica propia y se relaciona mediante links con la receta original, el paciente y el médico.

Para crearla se requiere una receta original (`oldPrescriptionId`). El paciente se deriva del usuario autenticado y/o de la receta original; no se navega por rutas jerárquicas paralelas.

### Representación

```json
{
  "id": "r1111111-2222-3333-4444-555555555555",
  "status": "PENDING",
  "patientReason": "Necesito renovación por 30 días más",
  "doctorNotes": null,
  "links": {
    "self": "/prescription-requests/r1111111-2222-3333-4444-555555555555",
    "patient": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666",
    "oldPrescription": "/prescriptions/p1111111-2222-3333-4444-555555555555"
  }
}
```

### Listar prescription requests – `GET /prescription-requests`

Filtros:

- `patientId`
- `medicId`
- `oldPrescriptionId`
- `status` (`PENDING`, `APPROVED`, `REJECTED`)
- `page`, `pageSize`

### Obtener prescription request – `GET /prescription-requests/{requestId}`

- 200 OK: pedido de receta.
- 304 Not Modified: pedido no modificado si el request incluye una precondición de cache válida.
- 403 Forbidden: sin permisos para verlo.
- 404 Not Found: no encontrado.

### Crear request (paciente) – `POST /prescription-requests`

```http
POST /prescription-requests HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}   ; paciente autenticado
```

```json
{
  "oldPrescriptionId": "p1111111-2222-3333-4444-555555555555",
  "patientReason": "Necesito renovación por 30 días más"
}
```

- 201 Created con `Location` y cuerpo del pedido.
- 400 Bad Request: body mal formado.
- 403 Forbidden: sin permisos para crear el pedido.
- 409 Conflict: ya existe un pedido pendiente para la misma receta.
- 422 Unprocessable Content: errores de validación por campo.

### Resolver request (médico) – `PATCH /prescription-requests/{requestId}`

La aprobación o rechazo se modela como cambio de estado del recurso `PrescriptionRequest`, no como subrecursos de acción (`approval` / `rejection`). Si se aprueba, el servidor crea la nueva `Prescription` y expone la relación mediante `links.newPrescription`.

```http
PATCH /prescription-requests/{requestId} HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}   ; médico autenticado
If-Match: "{etag}"
```

Ejemplo de aprobación:

```json
{
  "status": "APPROVED",
  "description": "Ibuprofeno 600mg cada 8h por 10 días",
  "frequency": "Every 8 hours",
  "doctorNotes": "Renovación por 10 días",
  "fileIds": ["f-presc-new-1"]
}
```

- 200 OK: request actualizado.
- 400 Bad Request: body mal formado o transición inválida.
- 403 Forbidden: sin permisos para resolver el pedido.
- 404 Not Found: request inexistente o no accesible.
- 409 Conflict: el pedido ya fue resuelto o el estado actual no permite la operación.
- 412 Precondition Failed: el ETag de `If-Match` quedó desactualizado.
- 422 Unprocessable Content: errores de validación por campo.

#### Ejemplo de representación cuando el request está `APPROVED`

```json
{
  "id": "r1111111-2222-3333-4444-555555555555",
  "status": "APPROVED",
  "patientReason": "Necesito renovación por 30 días más",
  "doctorNotes": "Renovación aprobada por 10 días",
  "links": {
    "self": "/prescription-requests/r1111111-2222-3333-4444-555555555555",
    "patient": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666",
    "oldPrescription": "/prescriptions/p1111111-2222-3333-4444-555555555555",
    "newPrescription": "/prescriptions/p2222222-3333-4444-5555-666666666666"
  }
}
```

En caso de que el request haya sido aprobado, la relación con la nueva receta se expone mediante `links.newPrescription`. Si todavía no existe una nueva receta asociada, ese link no se incluye.

Ejemplo de rechazo:

```http
PATCH /prescription-requests/{requestId} HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
If-Match: "{etag}"
```

```json
{
  "status": "REJECTED",
  "doctorNotes": "No corresponde renovación sin consulta presencial."
}
```

---
## Recurso Schedule

Franja horaria recurrente de atención de un médico.

Se modela como una entidad fuerte con URI canónica propia de primer nivel. La colección de schedules se accede mediante `/schedules` y puede filtrarse por `medicId`.


Cada `schedule` posee un identificador propio (`scheduleId`, UUID) que permite
referenciarlo de forma directa para operaciones sobre la entidad, como su eliminación.

---

## Representación

```json
{
  "id": "c1111111-2222-3333-4444-555555555555",
  "weekday": "MONDAY",
  "startTime": "09:00:00",
  "endTime": "12:00:00",
  "createdAt": "2025-03-07T09:00:00Z",
  "updatedAt": "2025-03-07T09:00:00Z",
  "links": {
    "self": "/schedules/c1111111-2222-3333-4444-555555555555",
    "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666"
  }
}
```

### Listar schedules – `GET /schedules`
Devuelve las franjas horarias configuradas, con posibilidad de filtrarlas por médico.

#### Request
```http
GET /schedules?medicId={medicId} HTTP/1.1
Accept: application/json
Authorization: Bearer {token}
```
Query params opcionales:

- `medicId`
- `page`, `pageSize`

#### Response 200
Cuerpo: array de schedules.

```json
[
  {
    "id": "c1111111-2222-3333-4444-555555555555",
    "weekday": "MONDAY",
    "startTime": "09:00:00",
    "endTime": "12:00:00",
    "links": {
      "self": "/schedules/c1111111-2222-3333-4444-555555555555",
      "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666"
    }
  },
  {
    "id": "c2222222-3333-4444-5555-666666666666",
    "weekday": "WEDNESDAY",
    "startTime": "09:00:00",
    "endTime": "12:00:00",
    "links": {
      "self": "/schedules/c2222222-3333-4444-5555-666666666666",
      "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666"
    }
  }
]
```
- 200 OK: lista de schedules (opcionalmente filtrada por médico)
- 400 Bad Request: filtro inválido.

### Crear schedule – `POST /schedules`
Crea una franja horaria recurrente para un médico.

```http
POST /schedules HTTP/1.1
Content-Type: application/json
Accept: application/json
Authorization: Bearer {token}
```

```json
{
  "medicId": "a2b3c4d5-1111-2222-3333-444455556666",
  "weekday": "MONDAY",
  "startTime": "09:00:00",
  "endTime": "12:00:00"
}
```

#### Response 201 Created

- Header `Location` con la URI del schedule creado.

```json
{
  "id": "c1111111-2222-3333-4444-555555555555",
  "weekday": "MONDAY",
  "startTime": "09:00:00",
  "endTime": "12:00:00",
  "links": {
    "self": "/schedules/c1111111-2222-3333-4444-555555555555",
    "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666"
  }
}
```

- 400 Bad Request: body mal formado.
- 403 Forbidden: sin permisos para crear schedules de ese médico.
- 409 Conflict: franja superpuesta con otra existente.
- 422 Unprocessable Content: errores de validación por campo.

### Eliminar schedule – `DELETE /schedules/{scheduleId}`
Elimina una franja horaria específica.

#### Request
```http
DELETE /schedules/{scheduleId} HTTP/1.1
Authorization: Bearer {token}
```
- 204 No Content: eliminado correctamente
- 403 Forbidden: sin permisos para eliminarlo.
- 404 Not Found: no existe.
- 409 Conflict: la franja no puede eliminarse porque tiene turnos asociados.

También puede eliminarse un único turno disponible enviando su hora de inicio:

```http
DELETE /schedules/{scheduleId}?slotStartTime=12:00 HTTP/1.1
Authorization: Bearer {token}
```

- El servidor obtiene la duración del turno configurada por el médico y calcula el final; el cliente no puede elegir una duración arbitraria.
- La hora inicial debe coincidir con uno de los turnos generados desde el comienzo de la franja.
- Si el turno está al comienzo o al final, la franja original se recorta.
- Si está en el medio, la franja original se divide atómicamente en dos.
- No se materializa cada turno en la base: se conservan únicamente los bloques de disponibilidad resultantes.
- El intervalo solicitado debe estar completamente contenido en el schedule original.
- `400 Bad Request`: intervalo incompleto, inválido, fuera de la franja original o con remanentes demasiado cortos.

---

## Recurso File

Archivos binarios asociados a exámenes y recetas. Entidad fuerte con URN propia.

### Representación JSON

```json
{
  "id": "f-order-1",
  "filename": "orden.pdf",
  "contentType": "application/pdf",
  "sizeBytes": 183245,
  "role": "ORDER",
  "links": {
    "self": "/files/f-order-1",
    "exam": "/exams/e1111111-2222-3333-4444-555555555555",
    "content": "/files/f-order-1/content"
  }
}
```

### Listar files – `GET /files`

Devuelve archivos como entidades fuertes, filtrables por sus relaciones.

Filtros:

- `examId`
- `prescriptionId`
- `role` (`ORDER`, `RESULT`, `PRESCRIPTION`)
- `page`, `pageSize`

```http
GET /files?examId={examId}&role=RESULT HTTP/1.1
Accept: application/json
Authorization: Bearer {token}
```

La respuesta es un array de `File` con `links.self`; la paginación usa los headers estándar.

### Crear file – `POST /files`

Sube un archivo y crea la entidad `File`. La asociación con exámenes o recetas se realiza luego desde el recurso que declara esa relación (`PATCH /exams/{examId}` o `POST /prescriptions`).
Sólo pacientes y médicos autenticados pueden subir archivos. Una vez asociado, el acceso al archivo se autoriza mediante su examen o receta padre.

Se aceptan archivos PDF, JPEG, PNG, DOC y DOCX de hasta 5 MB. El servidor verifica el contenido real además de la extensión; para DOCX valida la estructura Open XML y limita su expansión. El nombre se reduce a un nombre base seguro antes de persistirlo.

```http
POST /files HTTP/1.1
Content-Type: multipart/form-data
Accept: application/json
Authorization: Bearer {token}
```

- 201 Created con `Location: /files/{fileId}`.
- 400 Bad Request: multipart inválido.
- 403 Forbidden: sin permisos para subir archivos.
- 413 Content Too Large: archivo supera el tamaño permitido.
- 415 Unsupported Media Type: tipo de archivo no permitido.
- 422 Unprocessable Content: metadata inválida.

### Obtener metadata del archivo – `GET /files/{fileId}`

```http
GET /files/{fileId} HTTP/1.1
Accept: application/json
Authorization: Bearer {token}
```

Devuelve la representación JSON del archivo, incluyendo links a sus relaciones y al contenido binario.

Status:

- 200 OK: metadata del archivo.
- 403 Forbidden: sin permisos para verlo.
- 404 Not Found: no encontrado.

### Descargar/mostrar archivo – `GET /files/{fileId}/content`

```http
GET /files/{fileId}/content HTTP/1.1
Accept: */*
Authorization: Bearer {token}
```

Query param opcional:

- `download=true` para forzar descarga.

Responde contenido binario con:

- `Content-Type` validado contra el contenido almacenado.
- `Content-Disposition: inline` o `attachment`, con nombre seguro y `filename*` UTF-8.
- `X-Content-Type-Options: nosniff`.
- `ETag`, `Last-Modified`, `Cache-Control` y `Vary` según las reglas de cache HTTP.

Status:

- 200 OK: contenido binario.
- 304 Not Modified: archivo no modificado.
- 403 Forbidden: sin permisos para verlo.
- 404 Not Found: no encontrado.

---

## Acceso a colecciones relacionadas mediante filtros

Las entidades fuertes mantienen una URI canónica propia de primer nivel. Para consultar subconjuntos relacionados, se utilizan filtros sobre esas colecciones canónicas en lugar de rutas jerárquicas paralelas.

- **Appointments**
  - `GET /appointments?patientId={patientId}`
  - `GET /appointments?medicId={medicId}`
- **Medics**
  - `GET /medics?patientId={patientId}`
- **Patients**
  - `GET /patients?medicId={medicId}`
- **Exams**
  - `GET /exams?patientId={patientId}`
  - `GET /exams?medicId={medicId}`
  - `GET /exams?appointmentId={appointmentId}`
- **Prescriptions**
  - `GET /prescriptions?patientId={patientId}`
  - `GET /prescriptions?medicId={medicId}`
  - `GET /prescriptions?appointmentId={appointmentId}`
- **Prescription Requests**
  - `GET /prescription-requests?patientId={patientId}`
  - `GET /prescription-requests?medicId={medicId}`
- **Files**
  - `GET /files?examId={examId}`
  - `GET /files?prescriptionId={prescriptionId}`
  - `GET /files/{fileId}`
  - `GET /files/{fileId}/content`
- **Schedules**
  - `GET /schedules?medicId={medicId}`

Estas consultas devuelven arrays del recurso correspondiente con sus `links.self` y respetan la misma estrategia de paginación por `Link` + `X-Total-Count`.

---

## Resumen de endpoints (vista rápida)

### Lectura (GET)

- `/` – descriptor de la API.
- `/me`
- `/patients`, `/patients/{patientId}`
- `/patients?medicId={medicId}`
- `/patients/{patientId}/stats`
- `/medics`, `/medics/{medicId}`
- `/medics?patientId={patientId}`
- `/medics/{medicId}/stats`
- `/appointments`, `/appointments/{appointmentId}`
- `/appointments?patientId={patientId}`
- `/appointments?medicId={medicId}`
- `/exams`, `/exams/{examId}`
- `/exams?patientId={patientId}`
- `/exams?medicId={medicId}`
- `/exams?appointmentId={appointmentId}`
- `/prescriptions`, `/prescriptions/{prescriptionId}`
- `/prescriptions?patientId={patientId}`
- `/prescriptions?medicId={medicId}`
- `/prescriptions?appointmentId={appointmentId}`
- `/prescription-requests`, `/prescription-requests/{requestId}`
- `/prescription-requests?patientId={patientId}`
- `/prescription-requests?medicId={medicId}`
- `/files`, `/files/{fileId}`, `/files/{fileId}/content`
- `/files?examId={examId}`
- `/files?prescriptionId={prescriptionId}`
- `/schedules`, `/schedules/{scheduleId}`
- `/schedules?medicId={medicId}`

### Escritura / actualización

- `POST /tokens`
- `POST /patients`
- `PATCH /patients/{patientId}`
- `POST /medics`
- `PATCH /medics/{medicId}`
- `POST /appointments`
- `PATCH /appointments/{appointmentId}`
- `POST /exams`
- `PATCH /exams/{examId}`
- `POST /files`
- `POST /prescriptions`
- `POST /prescription-requests`
- `PATCH /prescription-requests/{requestId}`
- `POST /schedules`
- `DELETE /schedules/{scheduleId}`
- `PATCH /users` con media type de solicitud o confirmación de recuperación

Todas las operaciones respetan:

- **URNs con solo sustantivos**.
- **Autodescubrimiento** vía `links` en recursos y descriptor en `/`.
- **Verbos HTTP estándar**, códigos de respuesta adecuados (`200`, `201`, `204`, `400`, `401`, `404`, etc.).
- **Autenticación stateless** con emisión y renovación en `/tokens` y recuperación en `PATCH /users`.
