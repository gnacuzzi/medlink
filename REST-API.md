## OpenAPI Specs: [https://swagger.io/specification/](https://swagger.io/specification/)

## Medlink – Propuesta de API REST

API REST JSON para turnos médicos, exámenes y recetas, pensada para convivir con la app actual pero con diseño REST estricto.

- **Base URL**: `/`
- **Formato**: `application/json; charset=utf-8`
- **Auth**: `Authorization: Basic ...` para autenticación inicial o `Authorization: Bearer {accessToken}` para llamadas autenticadas. La renovación del access token se realiza mediante un endpoint específico.

---

## Convenciones generales

- **Versionado**: si fuera necesario versionar representaciones, se realizaría mediante negociación de contenido usando `Accept` y `Content-Type`, con media types específicos del dominio (por ejemplo, `application/vnd.medlink.patient.v1+json`), en lugar de versionar la API completa mediante un header global o en la URL.
- **Formato de fechas**: `date-time` en ISO‑8601, por ejemplo: `2025-03-07T14:30:00Z`.
- **Identificadores**: `uuid` en todas las entidades fuertes.
- **Errores**: formato uniforme:

```json
{
  "type": "https://api.example.com/errors/invalid-parameter",
  "title": "Invalid parameter",
  "status": 400,
  "detail": "page must be >= 1",
  "instance": "/patients?page=0",
  "errors": {
    "page": ["must be greater than or equal to 1"]
  }
}
```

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
  - Si un objeto se **embebe** sin `links.self`, se asume que no tiene URN propia accesible.

---

## Autenticación y emisión de tokens

### 1. Autenticación con Basic

Cualquier endpoint acepta autenticación básica:

```http
Authorization: Basic base64(email:password)
Accept: application/json
```

Si las credenciales son válidas:

- La respuesta incluye los recursos solicitados normalmente.
- El cliente podrá obtener o renovar tokens mediante endpoints específicos de autenticación.

Si son inválidas:

- `401 Unauthorized`
- `WWW-Authenticate: Basic realm="Medlink API"`

### 2. Autenticación con Bearer

Una vez obtenido el `accessToken`:

```http
Authorization: Bearer {jwtAccessToken}
Accept: application/json
```

Si el access token expiró, el cliente deberá solicitar uno nuevo mediante un endpoint específico de renovación utilizando el refresh token. El refresh token no debe enviarse en cada request autenticada, sino únicamente cuando sea necesario renovar el access token.

### 3. Renovación de token – `POST /auth/refresh`

Endpoint específico para intercambiar un refresh token válido por un nuevo access token.

```http
POST /auth/refresh HTTP/1.1
Content-Type: application/json
Accept: application/json
```

```json
{
  "refreshToken": "{jwtRefreshToken}"
}
```

#### 200 OK

```json
{
  "accessToken": "{newJwtAccessToken}",
  "refreshToken": "{newJwtRefreshToken}",
  "tokenType": "Bearer"
}
```

- 401 Unauthorized: refresh token inválido o expirado.

---

### 4. Recuperación de contraseña

Flujo de autenticación para recuperación de contraseña. No se modela como entidad de dominio.

#### Solicitar recuperación – `POST /auth/password-reset-requests`

```http
POST /auth/password-reset-requests HTTP/1.1
Content-Type: application/json
Accept: application/json
```

```json
{
  "email": "user@example.com"
}
```

- 202 Accepted: siempre responde éxito genérico para evitar enumeración de emails.
- 400 Bad Request: body inválido.

#### Confirmar nueva contraseña – `POST /auth/password-reset`

```http
POST /auth/password-reset HTTP/1.1
Content-Type: application/json
Accept: application/json
```

```json
{
  "token": "{resetToken}",
  "newPassword": "NuevaClave123!",
  "newPasswordConfirmation": "NuevaClave123!"
}
```

- 204 No Content: contraseña actualizada correctamente.
- 400 Bad Request: token inválido/expirado o errores de validación.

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
  "email": "juan.perez@example.com",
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
    "email": "juan.perez@example.com",
    "coverageName": "OSDE",
    "coveragePlan": "310",
    "affiliateNumber": "ABC123456",
    "links": {
      "self": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
      "appointments": "/appointments?patientId=b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc"
    }
  }
]
```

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

- 200: paciente
- 404: no encontrado

### Crear paciente – `POST /patients`

Solo accesible a clientes autorizados (por ejemplo, front público con Basic o admin).

```http
POST /patients HTTP/1.1
Content-Type: application/json
Accept: application/json
Authorization: Basic base64(email:password)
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

### Actualizar paciente – `PATCH /patients/{patientId}`

Actualización parcial (ej: datos de contacto).

```http
PATCH /patients/{patientId} HTTP/1.1
Content-Type: application/json
Accept: application/json
Authorization: Bearer {token}
```

```json
{
  "mobile": "+54-11-9999-9999",
  "coveragePlan": "410"
}
```

- 200: paciente actualizado
- 400: errores de validación
- 404: no encontrado

---

### Stats de paciente – `GET /patients/{patientId}/stats`

Estadísticas agregadas para el dashboard del paciente autenticado.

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
  "email": "ana.garcia@example.com",
  "mobile": "+54-11-8765-4321",
  "licenseNumber": "MP12345",
  "specialty": "Cardiología",
  "office": {
    "name": "Consultorio Centro",
    "address": "Av. Siempre Viva 123",
    "city": "Buenos Aires",
    "postalCode": "1000",
    "country": "AR"
  },
  "appointmentDurationMinutes": 30,
  "appointmentPrice": 15000.0,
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
    "schedules": "/schedules?medicId=a2b3c4d5-1111-2222-3333-444455556666"  }
}
```

---

### Listar medics – `GET /medics`

Filtros típicos:

- `patientId`
- `specialty`
- `licenseNumber`
- `page`, `pageSize`

### Obtener medic – `GET /medics/{medicId}`

Devuelve el medic y, en `links`, caminos a sus recursos asociados.

### Actualizar medic – `PATCH /medics/{medicId}`

Actualización parcial (ej: dirección o appointmentDuration).

```http
PATCH /medics/{medicId} HTTP/1.1
Content-Type: application/json
Accept: application/json
Authorization: Bearer {token}
```

```json
{
  "name": "Test Name",
  "address": "Av. Rivadavia 4602"
}
```

- 200: médico actualizado
- 400: errores de validación
- 404: no encontrado

---

### Crear medic – `POST /medics`

Creación de cuenta de médico (probablemente restringida a admin).

```http
POST /medics HTTP/1.1
Content-Type: application/json
Authorization: Basic base64(admin:password)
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
  "appointmentDurationMinutes": 30,
  "appointmentPrice": 15000.0,
  "password": "Secreta123!"
}
```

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

### Cancelar appointment – `DELETE /appointments/{appointmentId}`

- 204 No Content si se cancela correctamente.
- 404 si no existe o no es accesible para el usuario autenticado.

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
  "orderFiles": [
    {
      "id": "f-order-1",
      "filename": "orden.pdf",
      "links": {
        "self": "/files/f-order-1"
      }
    }
  ],
  "resultFiles": [
    {
      "id": "f-result-1",
      "filename": "resultado.pdf",
      "links": {
        "self": "/files/f-result-1"
      }
    }
  ],
  "resultComment": "Resultados dentro de parámetros normales.",
  "links": {
    "self": "/exams/e1111111-2222-3333-4444-555555555555",
    "patient": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666",
    "appointment": "/appointments/4a8f1c10-3b44-4b36-a5e4-5e5a8c540001"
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

### Crear exam (orden) – `POST /exams`

```http
POST /exams HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
```

```json
{
  "patientId": "b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
  "medicId": "a2b3c4d5-1111-2222-3333-444455556666",
  "appointmentId": "4a8f1c10-3b44-4b36-a5e4-5e5a8c540001",
  "type": "LAB",
  "description": "Hemograma completo",
  "orderFileIds": ["f-order-1"] // IDs de archivos previamente subidos, si aplica
}
```

### Subir resultados – `POST /exams/{examId}/results`

Endpoint dedicado para asociar archivos de resultados a un examen ya existente (weak entity: los archivos cuelgan de `files`, pero la relación es débil respecto de `exam`).

```http
POST /exams/{examId}/results HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
```

```json
{
  "resultFileIds": ["f-result-1", "f-result-2"]
}
```

### Eliminar archivo de resultado – `DELETE /exams/{examId}/files/{fileId}`

Permite quitar un archivo asociado a los resultados de un examen (por ejemplo, si se subió equivocado).

```http
DELETE /exams/{examId}/files/{fileId} HTTP/1.1
Authorization: Bearer {token}
```

- 204 No Content: archivo eliminado correctamente.
- 404 Not Found: examen o archivo no existen o no están asociados.

### Comentar resultados – `POST /exams/{examId}/comment`

```http
POST /exams/{examId}/comment HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
```

```json
{
  "comment": "Resultados dentro de parámetros normales."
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
  "files": [
    {
      "id": "f-presc-1",
      "filename": "receta.pdf",
      "links": {
        "self": "/files/f-presc-1"
      }
    }
  ],
  "links": {
    "self": "/prescriptions/p1111111-2222-3333-4444-555555555555",
    "patient": "/patients/b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
    "medic": "/medics/a2b3c4d5-1111-2222-3333-444455556666",
    "appointment": "/appointments/4a8f1c10-3b44-4b36-a5e4-5e5a8c540001",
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

### Crear prescription – `POST /prescriptions`

```http
POST /prescriptions HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
```

```json
{
  "patientId": "b6e0f5f4-1c8c-4e1c-b1dd-3e8f0a9c5abc",
  "medicId": "a2b3c4d5-1111-2222-3333-444455556666",
  "appointmentId": "4a8f1c10-3b44-4b36-a5e4-5e5a8c540001",
  "description": "Ibuprofeno 600mg cada 8h por 5 días",
  "frequency": "Every 8 hours",
  "fileIds": ["f-presc-1"]
}
```

---

## Recurso Prescription Request (RequestPrescription)

Entidad débil que representa un pedido de renovación o modificación de una receta existente. Depende de:

- `oldPrescriptionId` (obligatorio)
- `patientId` (obligatorio)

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

### Aprobar request (médico) – `POST /prescription-requests/{requestId}/approval`

```http
POST /prescription-requests/{requestId}/approval HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}   ; médico autenticado
```

```json
{
  "description": "Ibuprofeno 600mg cada 8h por 10 días",
  "frequency": "Every 8 hours",
  "doctorNotes": "Renovación por 10 días",
  "fileIds": ["f-presc-new-1"]
}
```


La aprobación crea una nueva `Prescription` y asocia su `id` a `newPrescription`.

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

### Rechazar request – `POST /prescription-requests/{requestId}/rejection`

```http
POST /prescription-requests/{requestId}/rejection HTTP/1.1
Content-Type: application/json
Authorization: Bearer {token}
```

```json
{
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

### Crear schedules – `POST /schedules`
Crea una o más franjas horarias recurrentes para un médico.

```http
POST /schedules HTTP/1.1
Content-Type: application/json
Accept: application/json
Authorization: Bearer {token}
```

```json
{
  "medicId": "a2b3c4d5-1111-2222-3333-444455556666",
  "weekdays": ["MONDAY", "WEDNESDAY", "FRIDAY"],
  "startTime": "09:00:00",
  "endTime": "12:00:00"
}
```

#### Response 201 Created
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

### Eliminar schedule – `DELETE /schedules/{scheduleId}`
Elimina una franja horaria específica.

#### Request
```http
DELETE /schedules/{scheduleId} HTTP/1.1
Authorization: Bearer {token}
```
- 204 No Content: eliminado correctamente 
- 404 Not Found: no existe

---

## Recurso File

Archivos binarios asociados a exámenes y recetas. Entidad fuerte con URN propia.

### Representación JSON

En las colecciones embebidas en otros recursos se usa una vista mínima:

```json
{
  "id": "f-order-1",
  "filename": "orden.pdf",
  "contentType": "application/pdf",
  "links": {
    "self": "/files/f-order-1"
  }
}
```

### Descargar/mostrar archivo – `GET /files/{fileId}`

```http
GET /files/{fileId} HTTP/1.1
Accept: */*
Authorization: Bearer {token}
```

Query param opcional:

- `download=true` para forzar descarga.

Responde contenido binario con:

- `Content-Type` deducido.
- `Content-Disposition: inline` o `attachment`.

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
- **Schedules**
  - `GET /schedules?medicId={medicId}`

Estas consultas devuelven arrays del recurso correspondiente con sus `links.self` y respetan la misma estrategia de paginación por `Link` + `X-Total-Count`.

---

## Resumen de endpoints (vista rápida)

### Lectura (GET)

- `/` – descriptor de la API.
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
- `/files/{fileId}`
- `/schedules`, `/schedules/{scheduleId}`
- `/schedules?medicId={medicId}`

### Escritura / actualización

- `POST /patients`
- `PATCH /patients/{patientId}`
- `POST /medics`
- `PATCH /medics/{medicId}`
- `POST /appointments`
- `DELETE /appointments/{appointmentId}`
- `POST /exams`
- `POST /exams/{examId}/results`
- `POST /exams/{examId}/comment`
- `POST /prescriptions`
- `POST /prescription-requests`
- `POST /prescription-requests/{requestId}/approval`
- `POST /prescription-requests/{requestId}/rejection`
- `POST /schedules`
- `DELETE /schedules/{scheduleId}`

Todas las operaciones respetan:

- **URNs con solo sustantivos**.
- **Autodescubrimiento** vía `links` en recursos y descriptor en `/`.
- **Verbos HTTP estándar**, códigos de respuesta adecuados (`200`, `201`, `204`, `400`, `401`, `404`, etc.).
- **Autenticación Basic→JWT** disponible en cualquier endpoint.
