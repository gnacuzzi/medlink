Frontend SPA de Medlink basado en Next.js.

## Desarrollo

Primero levantá el backend en `http://localhost:8080` y después corré el frontend:

```bash
npm run dev
```

Abrí [http://localhost:3000](http://localhost:3000).

## Build con Maven

Desde la raíz del repositorio, `mvn clean test` instala las dependencias con `npm ci` y ejecuta Vitest, ESLint y TypeScript junto con los tests de Java. Para ejecutar solo los chequeos del frontend, usá `mvn -pl medlink-web test`.

`mvn clean package` también exporta la SPA a `medlink-web/target/frontend/out` y la incluye en `webapp/target/webapp.war`. Para empaquetar seleccionando `webapp`, usá `mvn -pl webapp -am clean package` para incluir sus módulos requeridos. Maven trabaja en `medlink-web/target` y las instalaciones y salidas de desarrollo permanecen fuera de ese directorio.

## Configuración

La SPA usa por defecto:

- `NEXT_PUBLIC_API_BASE_URL=/api`
- `MEDLINK_API_PROXY_TARGET=http://localhost:8080/api`

Si querés cambiarlo, definí:

```bash
NEXT_PUBLIC_API_BASE_URL=/api
MEDLINK_API_PROXY_TARGET=http://localhost:8080/api
NEXT_PUBLIC_LEGACY_APP_URL=http://localhost:8080
```

en tu `.env.local`.

## Estructura base

- `app/`: routing con App Router
- `src/config`: configuración global del frontend
- `src/lib/api`: cliente HTTP para `/api`
- `src/lib/auth`: manejo del token del lado cliente
- `src/components`: componentes reutilizables
- `src/features`: verticales funcionales de la app
- `src/types`: tipos compartidos del frontend

## Auth cliente

La estrategia elegida para arrancar es:

- token Bearer por header `Authorization`
- persistencia en `localStorage`
- copia en memoria para no leer storage en cada request
- reconstrucción de sesión con `GET /api/me`

Esto es simple y funcional para el TP, pero hay que recordar el trade-off:
`localStorage` tiene riesgo frente a XSS, así que más adelante conviene seguir endureciendo la SPA y su manejo de inputs.

También, como Next puede renderizar del lado servidor, el acceso a `window`/`localStorage` quedó encapsulado en utilidades cliente para no depender de eso en server render.

## Próximo paso

- implementar login real contra `POST /api/token`
- bootstrap de sesión con `GET /api/me`
- armar shell autenticado mínimo
