# Medlink SPA Plan

## Estado rápido

| Tema | Estado | Decisión actual | Próximo paso |
| --- | --- | --- | --- |
| Stack | Definido | Next.js 16 + App Router + TypeScript | Mantenerlo simple al inicio |
| API backend | Lista para arrancar | Consumir `/api/token` y `/api/me` primero | Bootstrap auth |
| Routing | Definido | Usar App Router nativo de Next, sin `react-router` | Crear rutas públicas y autenticadas |
| Auth cliente | Definido para MVP | Bearer token por header, persistido en `localStorage` + memoria | Implementar login y rehidratación |
| Cliente HTTP | Base creada | Un único cliente para hablar con `/api` | Empezar a usarlo en login |
| Base URL | Definida | `NEXT_PUBLIC_API_BASE_URL` con fallback local | Agregar `.env.local` si hace falta |
| MVC viejo | Se mantiene | No borrar hasta tener reemplazo SPA verificable | Retiro gradual por verticales |

## Objetivo

Levantar una SPA real en [`medlink-web`](../medlink-web) que consuma la API ya migrada bajo `/api`,
sin borrar MVC/JSP antes de tener reemplazo funcional visible.

La prioridad no es hacer "toda la app" de una, sino construir una base estable:

- auth cliente;
- routing;
- layout;
- cliente HTTP;
- primer slice vertical real.

## Estado de partida

Hoy [`medlink-web`](../medlink-web) es un Next.js 16 con App Router prácticamente vacío:

- `app/layout.tsx`
- `app/page.tsx`
- `app/globals.css`

Y del lado backend ya existe una API bastante completa:

- `POST /api/token`
- `GET /api/me`
- lectura canónica
- filtros
- varios writes del dominio

## Principios

- No borrar MVC antes de que la SPA reemplace flujos equivalentes.
- Migrar por verticales chicos.
- Mantener la API como fuente de verdad.
- No abrir demasiados casos complejos al principio: primero auth, sesión y estructura.
- Preferir un primer slice simple y demostrable antes que un dashboard enorme.

## Orden propuesto

### Fase 1 - Base técnica

- limpiar el template default de Next;
- definir estructura base de carpetas;
- definir cliente HTTP para `/api`;
- definir configuración de `baseUrl`;
- elegir estrategia de auth cliente.

Entregable:

- app Next corriendo con layout propio, sin contenido de demo.

### Fase 2 - Auth mínima

- pantalla de login;
- llamada a `POST /api/token`;
- persistencia del access token del lado cliente;
- bootstrap con `GET /api/me`;
- logout cliente básico;
- guardas de rutas públicas/privadas.

Entregable:

- usuario puede loguearse, refrescar y seguir viendo su sesión SPA.

### Fase 3 - Shell de aplicación

- layout autenticado;
- navegación base según rol;
- estado global/session context;
- loading/error boundaries razonables;
- página inicial autenticada con datos reales de `/api/me`.

Entregable:

- shell usable para médico/paciente aunque todavía no tenga todas las pantallas.

### Fase 4 - Primer vertical real

Recomendación:

1. `login + /me + perfil propio`
2. después `prescription-requests` o `appointments`

Motivo:

- valida auth, ownership y lectura/escritura sin meterse todavía con toda la app;
- usa endpoints que ya están bien probados del lado backend;
- deja un flujo demostrable de punta a punta.

Entregable:

- primer flujo funcional completo reemplazado en SPA.

### Fase 5 - Expansión por verticales

Orden sugerido:

1. perfil propio
2. `prescription-requests`
3. `appointments`
4. `exams`
5. `prescriptions`
6. `medics/patients` browsing según rol
7. `files` y uploads más pesados

### Fase 5B - Decommission MVC

- cuando un vertical SPA ya cubre un flujo viejo, marcarlo como reemplazado;
- recién ahí dejar de tocar JSP/controller equivalente;
- retirar MVC por slices, no de una sola vez.

## Decisiones recomendadas para arrancar

### Stack

Mantener el stack actual:

- Next.js App Router
- TypeScript
- CSS simple al principio

No meter más dependencias de estado o fetching hasta necesitarlo de verdad.

### Routing

Usar el router nativo de Next con App Router.

Eso significa:

- no agregar `react-router`;
- modelar rutas con carpetas dentro de `app/`;
- usar route groups como `(authenticated)` para compartir layout sin ensuciar la URL.

Estructura inicial recomendada:

```text
app/
  page.tsx
  login/
    page.tsx
  (authenticated)/
    layout.tsx
    page.tsx
```

Idea:

- `app/page.tsx`: puerta de entrada o redirect inicial;
- `app/login/page.tsx`: ruta pública;
- `app/(authenticated)/layout.tsx`: shell privado;
- `app/(authenticated)/page.tsx`: home autenticada mínima.

### Auth cliente

Para arrancar, usar algo simple y explícito:

- guardar `accessToken` en memoria + `localStorage` para rehidratación;
- enviar `Authorization: Bearer ...` en cada request API;
- usar `/api/me` para reconstruir sesión SPA.

Esto no tiene por qué ser la versión final perfecta, pero sí una base clara para avanzar.

### Estructura sugerida

Sin casarnos todavía, una base razonable sería:

```text
medlink-web/
  app/
    login/
    (authenticated)/
  src/
    lib/api/
    lib/auth/
    components/
    features/
    types/
```

Y en `app/`, la estructura de routing inicial debería quedar separada entre público y autenticado:

```text
app/
  login/
  (authenticated)/
```

## Primer slice a implementar

El primer slice recomendado es:

1. limpiar `app/page.tsx`
2. crear login real
3. crear cliente API
4. implementar `/api/token`
5. implementar `/api/me`
6. mostrar una home autenticada mínima con nombre, rol y links base

Con eso ya se valida:

- que la SPA existe de verdad;
- que consume la API nueva;
- que no depende de JSP;
- y que tenemos columna vertebral para seguir.

## Riesgos a evitar

- querer migrar demasiadas pantallas al mismo tiempo;
- meter uploads o dashboards complejos antes de cerrar auth;
- borrar MVC antes de comprobar reemplazo;
- acoplar componentes a shapes temporales o inconsistentes del backend;
- introducir demasiada infraestructura frontend antes del primer flujo real.

## Checklist de arranque

- `medlink-web` levanta localmente
- login funciona contra `POST /api/token`
- sesión se reconstruye con `GET /api/me`
- rutas privadas redirigen si no hay token
- layout autenticado existe
- primer flujo vertical elegido queda definido antes de expandir más

## Próximo paso

Arrancar por la Fase 1 y 2 juntas:

- bootstrap frontend;
- login;
- `/me`;
- shell autenticado mínimo.
