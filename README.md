# Gestor de incidencias

[![CI](https://github.com/Pitiyankee/java-servlets-gestor-incidencias/actions/workflows/ci.yml/badge.svg)](https://github.com/Pitiyankee/java-servlets-gestor-incidencias/actions/workflows/ci.yml)

Aplicación web para registrar y seguir incidencias de soporte, desarrollada con **Java 17**, **Servlets (Jakarta EE)** y **Maven**. Se empaqueta como WAR y se despliega en **Tomcat 11**. Los datos viven en memoria.

## Qué hace

| Pantalla | Ruta | Qué ofrece |
|---|---|---|
| Listado | `/incidencias` | Incidencias registradas, contadores por estado (total, abiertas, en proceso y resueltas) y filtros por texto (título o solicitante) y por estado |
| Nueva incidencia | `/incidencias/nueva` | Formulario con validación en el servidor: título, solicitante, correo, categoría, prioridad, descripción y hasta tres etiquetas |
| Detalle | `/incidencias/ver?id=` | Todos los datos de la incidencia y cambio de estado (abierta, en proceso o resuelta) |

Las acciones de alta y de cambio de estado se reciben por `POST` en `/incidencias/crear` y `/incidencias/estado`.

## Cómo ejecutarlo

Requisitos: JDK 17 o superior, Maven y Tomcat 11.

```bash
git clone https://github.com/Pitiyankee/java-servlets-gestor-incidencias.git
cd java-servlets-gestor-incidencias
mvn clean package
```

Copia `target/gestor-incidencias.war` en la carpeta `webapps` de Tomcat, arranca el servidor y abre `http://localhost:8080/gestor-incidencias/incidencias`.

## Pruebas

Las pruebas unitarias (JUnit 5) no necesitan Tomcat y se ejecutan con:

```bash
mvn test
```

Cubren la validación del formulario (límites de longitud, formato del correo, categorías y etiquetas permitidas), el repositorio en memoria (identificadores, filtros por estado y por texto, orden del listado, copia inmutable de las etiquetas y creación desde varios hilos) y la conversión segura de las enumeraciones. GitHub Actions las ejecuta en cada cambio.

## Aspectos técnicos

- **Arquitectura en capas:** `modelo` (incidencia, estado y prioridad), `repositorio` y `web` (servlets).
- **Repositorio en memoria seguro entre hilos:** `ConcurrentHashMap` y `AtomicLong` para los identificadores. Se crea al arrancar la aplicación con un `ServletContextListener` (`@WebListener`) y se comparte a través del contexto.
- **Servlet base abstracto** (`ServletBase`) que da acceso al repositorio al resto de servlets.
- **Validación en el servidor** con un `record` (`FormularioDatos`) que reúne y valida los campos del formulario: longitudes, correo con expresión regular, categorías y etiquetas permitidas. Si hay errores se vuelve a mostrar el formulario con los valores introducidos y los mensajes, con respuesta `400`.
- **Patrón Post/Redirect/Get:** tras crear una incidencia o cambiar su estado se redirige a la página de detalle.
- **Respuestas HTTP adecuadas:** `400` para parámetros no válidos y `404` para incidencias que no existen.
- **Escape de HTML** en los datos que se muestran (clase de apoyo `Html`).
- **Enumeraciones** (`Estado`, `Prioridad`) con conversión segura desde el texto de la petición.

## Estructura

```
src/main/java/es/centro/dwes/incidencias/
├── modelo/          Incidencia, Estado, Prioridad
├── repositorio/     IncidenciaRepositorio, AplicacionListener
└── web/             Servlets (listado, formulario, alta, detalle y cambio de estado),
                     ServletBase, FormularioDatos y Html
src/main/webapp/     index.html y css/estilos.css
src/test/java/       Pruebas unitarias (JUnit 5)
```

## Limitaciones

Los datos se almacenan en memoria y se pierden al reiniciar la aplicación.

## Autor

Pedro Bandes · [@Pitiyankee](https://github.com/Pitiyankee) · [LinkedIn](https://www.linkedin.com/in/pedrobandesduran)
