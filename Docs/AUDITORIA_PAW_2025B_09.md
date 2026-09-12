# Auditoría y lista de cambios — PAW 2025B Grupo 09

Fecha de auditoría: 12 de septiembre de 2026.

Repositorio auditado: `paw-2025b-09`, rama `dev`, commit `3718bc6`.


## Estado general

El proyecto está avanzado y contiene una base correcta de API REST + SPA, pero todavía no está listo para entregar. Antes de trabajar sobre mejoras menores deben resolverse los problemas críticos de secretos y autorización, el build roto y las regresiones funcionales introducidas al retirar MVC/JSP.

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
- [ ] Mantener los CTA existentes, que fueron evaluados positivamente, y verificar que sus destinos sean válidos en la SPA actual.

## Antes de resolver estos de abajo solucionaria primero los pasos de abajo que dicen critico y demas porque siento que estan atados

#### Dejar al usuario autenticado después de recuperar la contraseña

- [ ] Una vez restaurado el flujo de password reset, definir un mecanismo seguro para iniciar sesión automáticamente al confirmar la contraseña nueva.
- [ ] Emitir tokens nuevos solamente después de consumir y validar el token de reset.
- [ ] Invalidar el token de reset utilizado y evitar que pueda reutilizarse.
- [ ] Redirigir al dashboard correspondiente al rol del usuario.
- [ ] Agregar pruebas para reset exitoso, token vencido, token reutilizado y fallo al emitir la sesión.

#### Conservar la recomendación de duración de turnos

- [ ] Verificar que el alta o edición de la agenda siga recomendando o preseleccionando una duración razonable de turno.
- [ ] Evitar que los cambios de SPA, calendario o agenda eliminen este comportamiento que fue evaluado positivamente.

#### Permitir borrar intervalos parciales del calendario

- [ ] Permitir que el médico elimine un subintervalo de disponibilidad sin borrar el intervalo completo.
- [ ] Definir el comportamiento cuando se elimina una franja al comienzo, al final o en el medio de un intervalo.
- [ ] Cuando se quite una franja intermedia, dividir correctamente la disponibilidad original en dos intervalos.
- [ ] Validar solapamientos y duración mínima después de la modificación.
- [ ] Agregar tests de servicio, persistencia y frontend para los tres casos.

#### Corregir XSS en cobertura y plan - marcado como error grave en TP2

- [ ] Reproducir el caso ingresando HTML y scripts en `coverageName` y `coveragePlan`.
- [ ] Revisar todos los lugares donde esos campos se renderizan en React y en plantillas de email.
- [ ] No usar `dangerouslySetInnerHTML` ni concatenación de HTML con valores ingresados por usuarios.
- [ ] Escapar siempre contenido dinámico según el contexto de salida.
- [ ] Agregar validaciones de longitud y formato sin confundir validación con prevención de XSS.
- [ ] Revisar otros campos libres, especialmente nombre de consultorio, dirección, motivo, descripción, notas y nombres de archivo.
- [ ] Incorporar tests de regresión con payloads XSS almacenados.

Criterio de cierre: los payloads se muestran como texto inerte en SPA y emails y nunca se ejecutan ni alteran el HTML.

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

- [ ] Deshabilitar el botón de pedir estudio mientras la operación está en curso.
- [ ] Evitar múltiples submits desde teclado, doble click o reintentos del navegador.
- [ ] Implementar una garantía de idempotencia o una validación de negocio en backend; la protección de UI sola no alcanza.
- [ ] Definir qué constituye un estudio duplicado para el mismo paciente, médico, turno y tipo.
- [ ] Responder con un status deliberado, por ejemplo 409, cuando corresponda.
- [ ] Agregar un test que dispare dos requests concurrentes y verifique que se cree un único estudio.

#### Preservar el flujo médico-paciente completo

- [ ] Ejecutar un smoke test completo desde la solicitud del turno hasta la emisión de la receta.
- [ ] Incluir agenda, reserva, atención, pedido y carga de estudio, comentario y prescripción.
- [ ] Probar el recorrido con ambos roles y verificar emails, permisos y navegación.
- [ ] Mantener esta funcionalidad, destacada positivamente en TP2, al corregir seguridad y REST.

### Código y tests - [ OJO:  en realidad ya los resolvimos, VERIFICAR ]

#### Unificar helpers de validación de estado de base de datos

- [ ] Localizar los usos de `queryForMap` y `countRowsInTableWhere` en los tests.
- [ ] Elegir un único enfoque consistente para verificar el estado persistido.
- [ ] Reemplazar usos duplicados o equivalentes sin reducir la claridad de las aserciones.
- [ ] Mantener los helpers dentro de utilidades de test, sin filtrarlos a código productivo.

#### Mantener y extender la cobertura de tests

- [ ] Preservar la cobertura que fue considerada muy completa en TP2.
- [ ] Actualizar tests cuando cambie deliberadamente un contrato, evitando dejarlos rojos como ocurre actualmente con `testRejectFail`.
- [ ] Extender la cobertura hacia API, seguridad y frontend, que son los riesgos nuevos del TP final.
- [ ] Medir cobertura para detectar pérdidas durante la migración MVC/JSP -> REST/SPA.

#### Volver a comprobar las correcciones de la primera entrega

- [ ] Identificar la lista completa de observaciones del TP1.
- [ ] Convertir cada observación previa en un test o comprobación reproducible cuando sea posible.
- [ ] Confirmar que la migración a REST/SPA no reintrodujo problemas ya corregidos.
- [ ] Conservar el cumplimiento que la devolución del TP2 calificó como satisfactorio.

#### Corregir todos los `findAll` sin paginación - marcado como error grave en TP2

- [ ] Inventariar todos los métodos `findAll` de DAO, service y resources.
- [ ] Evitar materializar colecciones completas antes de paginar en memoria.
- [ ] Aplicar `LIMIT`/`OFFSET` o su equivalente JPA en la consulta a base de datos.
- [ ] Ejecutar una consulta de conteo coherente para calcular `X-Total-Count` y links.
- [ ] Aplicar límites seguros a `page` y `pageSize`.
- [ ] Verificar que filtros y ordenamiento se apliquen antes de la paginación.
- [ ] Revisar especialmente cualquier paginación manual de archivos o relaciones lazy.
- [ ] Agregar tests con suficientes registros para detectar falsos positivos que no aparecen con datasets pequeños.

Criterio de cierre: ninguna colección potencialmente creciente se obtiene completa de la base para recién después recortarla en Java.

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

- [ ] Limitar `GET /appointments` a turnos que correspondan al usuario autenticado.
- [ ] Limitar `GET /exams` a estudios que correspondan al paciente o médico autenticado.
- [ ] Limitar `GET /prescriptions` a recetas que correspondan al paciente o médico autorizado.
- [ ] Limitar `GET /prescription-requests` a solicitudes relacionadas con el usuario autenticado.
- [ ] Autorizar `GET /files` verificando primero el acceso al examen o receta padre.
- [ ] Evitar que cualquier médico pueda abrir cualquier examen.
- [ ] Evitar que cualquier médico pueda abrir cualquier receta.
- [ ] Evitar que cualquier médico pueda descargar cualquier archivo.
- [ ] No confiar en `patientId` o `medicId` recibidos por query string sin contrastarlos con el principal autenticado.
- [ ] Implementar la autorización tanto en Spring Security como en la capa de servicio; esconder botones en el frontend no es seguridad.
- [ ] Agregar pruebas negativas entre dos médicos y dos pacientes diferentes.

Evidencia:

- `paw-2025b-09/webapp/src/main/java/ar/edu/itba/paw/webapp/config/WebAuthConfig.java`
- `paw-2025b-09/webapp/src/main/java/ar/edu/itba/paw/webapp/auth/AccessChecks.java`
- Resources de appointments, exams, prescriptions, prescription requests y files.

Criterio de cierre: un usuario autenticado nunca debe poder listar, consultar ni descargar información clínica ajena modificando una URI, un UUID o un filtro.

## P1 — Alta prioridad

### 3. Recuperar el build Maven en verde

- [ ] Alinear `RequestPrescriptionServiceImplTest.testRejectFail` con el contrato actual de `reject`.
- [ ] Definir si el contrato correcto ante una solicitud no pendiente es `ConflictException`/HTTP 409.
- [ ] Ejecutar `mvn clean test` desde la raíz.
- [ ] Ejecutar `mvn clean package` desde la raíz.
- [ ] Confirmar que se genera un único WAR utilizable.

Fallo observado:

```text
RequestPrescriptionServiceImplTest.testRejectFail
expected: IllegalStateException
actual:   ConflictException
```

Criterio de cierre: `mvn clean test` y `mvn clean package` deben terminar con `BUILD SUCCESS` desde un checkout limpio.

### 4. Restaurar el flujo de recuperación de contraseña

- [ ] Definir recursos REST para solicitar y confirmar un reset de contraseña.
- [ ] Agregar la pantalla SPA para solicitar el email de recuperación.
- [ ] Agregar la pantalla SPA que recibe el token y permite establecer una contraseña nueva.
- [ ] Volver a mostrar el enlace “¿Olvidaste tu contraseña?” en login.
- [ ] Mapear correctamente token inválido, vencido y ya utilizado.
- [ ] Evitar revelar si un email está registrado.
- [ ] Agregar tests de API, servicio y frontend para todo el flujo.

Evidencia:

- El servicio `PasswordResetServiceImpl` sigue presente.
- No existe un resource API de password reset.
- No existen rutas SPA `forgot-password` ni `reset-password`.

Criterio de cierre: un usuario debe poder completar el flujo desde login hasta iniciar sesión con su nueva contraseña.

### 5. Corregir todos los enlaces enviados por email

- [ ] Externalizar `app.base.url` y configurarlo con el context path productivo.
- [ ] No usar `http://localhost:8080` en producción.
- [ ] Cambiar links de exámenes a las rutas reales de la SPA.
- [ ] Cambiar links de carga de resultados a las rutas reales de la SPA.
- [ ] Cambiar links de turnos a las rutas reales de la SPA.
- [ ] Corregir el path singular `/prescription/...` y adaptarlo a la ruta real.
- [ ] Corregir el link de reset de contraseña.
- [ ] Probar manualmente cada CTA de cada plantilla de email bajo `/paw-2025b-09`.

Rutas incompatibles observadas:

```text
Email actual                         SPA actual
/exams/{id}                         /exams/detail?id={id}
/exams/upload-result/{id}           /exams/upload?id={id}
/appointments/{id}                  /appointments/detail?id={id}
/prescription/{id}                  /prescriptions/detail?id={id}
```

Criterio de cierre: todos los links de emails deben abrir la pantalla correspondiente en el despliegue real, incluyendo el context path.

### 6. Agregar tests del API y de seguridad

- [ ] Crear tests de resources/endpoints en `webapp`.
- [ ] Probar status, body, `Content-Type`, `Location`, `Link` y `X-Total-Count`.
- [ ] Probar negociación con vendor media types, 406 y 415.
- [ ] Probar validaciones y formato de errores.
- [ ] Probar 401 versus 403.
- [ ] Probar access token vencido y refresh token.
- [ ] Probar ETag, `If-None-Match` y 304.
- [ ] Probar que una 404 de `/api/*` siga siendo JSON y no se convierta en HTML de la SPA.
- [ ] Probar aislamiento entre usuarios y roles.
- [ ] Probar creación y descarga de archivos con autorización.

Criterio de cierre: la suite debe detectar automáticamente los bypasses de autorización descriptos en esta auditoría.

### 7. Reducir la exposición de datos personales

- [ ] Crear representaciones distintas para colección y detalle si corresponde.
- [ ] No exponer email, teléfono, documento, afiliación u otros datos privados en listados salvo necesidad funcional y autorización explícita.
- [ ] Revisar `MedicDto` y `PatientDto` campo por campo.
- [ ] Revisar que los DTOs de estudios, recetas y solicitudes no filtren información innecesaria.

Criterio de cierre: cada respuesta debe contener sólo los datos necesarios para ese caso de uso y para ese usuario.

## P2 — Prioridad media

### 8. Uniformar todos los errores del API

- [ ] Usar `application/problem+json` para todos los errores de `/api/*`.
- [ ] Evitar respuestas manuales vacías como `Response.status(...).build()`.
- [ ] Uniformar `type`, `title`, `status`, `detail`, `instance` y errores de campo.
- [ ] Hacer que Spring Security produzca el mismo formato para 401 y 403.
- [ ] Definir consistentemente 400 versus 422 para validación.
- [ ] Evitar filtrar mensajes internos de excepciones.

Criterio de cierre: el frontend debe poder procesar cualquier error API con un único contrato.

### 9. Implementar migraciones productivas reproducibles

- [ ] Dejar de depender de `hibernate.hbm2ddl.auto=update` como mecanismo de migración.
- [ ] Ordenar y versionar los SQL existentes.
- [ ] Registrar qué migraciones ya se ejecutaron.
- [ ] Ejecutar migraciones al desplegar o mediante un paso operativo documentado.
- [ ] Probar una base vacía.
- [ ] Probar una base con datos de una versión anterior y verificar que no haya pérdidas.
- [ ] Eliminar imports/configuración de inicialización que hayan quedado muertos.

Criterio de cierre: el mismo procedimiento debe crear una base nueva y actualizar una base existente de forma segura y repetible.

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

- [ ] Establecer tamaño máximo de archivo antes de cargarlo completamente en memoria.
- [ ] Validar tipos de archivo permitidos mediante contenido, no sólo extensión/nombre.
- [ ] Sanitizar nombres usados en `Content-Disposition`.
- [ ] Evitar carpetas y archivos de staging huérfanos.
- [ ] Agregar tests de archivos vacíos, grandes, inválidos y no autorizados.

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
7. Formalizar migraciones y build frontend.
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
- [ ] Migración desde una base anterior conserva la información.
- [ ] README documenta ejecución, despliegue y usuarios de prueba por rol.
- [ ] EL FLUJO DE TODA LA APLICACION FUNCIONA BIEN TANTO CON CURL COMO EN EL FRONT (por ejemplo, se muestra nombre del consultorio vacio aunque nunca lo hacemos llenar por eso siempre esta vacio, hay que sacar eso en el detalle del medico. despues tambien en detalle de medico aparece esto "Este profesional todavía no tiene estudios visibles en este resumen." cuando deberia ser un mensaje mas tipo este profesional todavia no te hizo hacer estudios o algo asi. MIRAR TODOS LOS DETALLES DEL FRONT Y AJUSTARLOS SI NO TIENEN SENTIDO LAS COSAS)
- [ ] el servidor del itba es tomcat, dijarse si nuestro deploy va a funcionar 
- [ ] antes de hacer el deploy tener un dump de la bd porque si cambiamos el schema quizas haya que hacer migracion
