# MedLink

MedLink es una aplicación web para la gestión de turnos, estudios y recetas entre pacientes y profesionales de la salud. Se desarrolla en equipo como proyecto académico de Ingeniería Informática del ITBA.

**Estado: en desarrollo.** El repositorio reúne la interfaz web, la API REST y la capa de persistencia.

## Funcionalidades implementadas

- Gestión de perfiles de pacientes y profesionales, con búsqueda en un directorio médico.
- Configuración de disponibilidad y gestión de turnos.
- Carga y consulta de estudios, solicitudes de recetas y acceso a la información según el rol y su relación con el paciente.

## Tecnologías

El frontend usa Next.js, React y TypeScript. El backend usa Java 21, Spring, Jersey y PostgreSQL. Maven integra la compilación y las pruebas del frontend y del backend en un mismo build.

## Desarrollo

```bash
git clone https://github.com/gnacuzzi/medlink.git
cd medlink
```

Con JDK 21 y Maven, ejecutá desde la raíz:

```bash
mvn clean test
mvn clean package
```

El primer comando ejecuta los chequeos de Java y del frontend. El segundo empaqueta la aplicación web en `webapp/target/webapp.war`.

Para configurar el frontend en modo desarrollo contra un backend local, consultá la [guía del frontend](medlink-web/README.md). Los recursos y contratos HTTP se describen en la [documentación de la API REST](REST-API.md).
