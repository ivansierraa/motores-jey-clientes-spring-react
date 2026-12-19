# Motores JEY · Módulo de Clientes (Spring Boot + React)

Evidencia **GA7-220501096-AA3-EV01**: codificación de módulos del software stand-alone, web y móvil.
Proyecto Motores JEY, sistema de gestión para un taller de motos, de **YIE Software Group S.A.S.**

Autor: Aprendices Iván David Sierra Agudelo - Yissenia Urueña Moreno· Ficha 3336046 · SENA, Análisis y Desarrollo de Software

## Qué hace

Gestión de clientes del taller (RF-03):

- Registrar, listar, buscar (por nombre, apellido o documento), editar y eliminar clientes.
- Reglas de negocio: el documento y el correo no se pueden repetir, y no se puede eliminar un cliente que tiene motos registradas.
- Validación de datos en el frontend (React) y en el backend (Bean Validation), con mensajes claros.

## Tecnologías

| Parte | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 4.2 (Web MVC, Data JPA, Validation), Maven Wrapper |
| Base de datos | MySQL 8 (`script_final_motores_jey.sql`) |
| Frontend | React 19, Vite, React Router, Axios |
| Pruebas | JUnit 5 (`@SpringBootTest`), Postman |
| Versionamiento | Git y GitHub (rama `develop`, Pull Request a `main`, Conventional Commits) |

## Arquitectura

```
React (localhost:5173)  --HTTP/JSON-->  ClienteController  -->  ClienteService  -->  ClienteRepository  -->  MySQL
                                        (REST, validación)      (reglas, @Transactional)   (Spring Data JPA)
```

| Capa | Paquete / carpeta | Clases |
|---|---|---|
| Entidades JPA | `entidad` | `Persona`, `Cliente`, `EstadoCliente` |
| Acceso a datos | `repositorio` | `ClienteRepository` |
| Reglas de negocio | `servicio` | `ClienteService`, `ClienteServiceImpl` |
| API REST | `controlador` | `ClienteController` |
| Datos de entrada/salida | `dto` | `ClienteSolicitud`, `ClienteRespuesta` |
| Errores | `excepcion` | `ManejadorGlobalExcepciones`, `ErrorRespuesta` y excepciones propias |
| Configuración | `configuracion` | `CorsConfig` |
| Frontend | `frontend/src/features/clientes` | `ClientesPage`, `ClienteFormPage`, `clientesService` |

## API REST

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/clientes` (opcional `?texto=`) | 200 con la lista |
| GET | `/api/clientes/{id}` | 200, o 404 si no existe |
| POST | `/api/clientes` | 201 con el cliente creado, 400 si hay datos inválidos, 409 si el documento o el correo ya existen |
| PUT | `/api/clientes/{id}` | 200, 400, 404 o 409 |
| DELETE | `/api/clientes/{id}` | 204, 404, o 409 si tiene motos |

## Cómo ejecutarlo

**Requisitos:** JDK 21 o superior, MySQL 8, Node.js LTS.

1. Crea la base de datos ejecutando `bd/script_final_motores_jey.sql` en MySQL Workbench.
2. Copia `backend/src/main/resources/db.properties.ejemplo` como `db.properties` (en la misma carpeta) y escribe tu usuario y contraseña de MySQL. Ese archivo no se sube a Git.
3. Backend (Git Bash):
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```
   Queda en `http://localhost:8080/api/clientes`.
4. Frontend (otra terminal):
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Abre `http://localhost:5173`.

**Pruebas automáticas:** `cd backend` y `./mvnw test` (7 pruebas JUnit).

## Trazabilidad con artefactos anteriores

| Artefacto | Qué se tomó | Dónde está |
|---|---|---|
| Requisitos (RF-03 Gestión de clientes) | Funciones y reglas del módulo | Servicio y controlador |
| Modelo relacional y script SQL | Tablas `personas`, `clientes`, `motos` | Entidades JPA (`@Inheritance(JOINED)`) |
| Diagrama de clases | Clases `Persona` y `Cliente` | Paquete `entidad` |
| AA2-EV01 (Java + JDBC) | DAO, transacciones, reglas de negocio | Repositorio y servicio |
| EV02 (servlets y JSP) | Flujo listar / formulario / editar | Controlador REST y páginas React |
| EV03 (HTML/CSS) y prototipo en Figma | Colores `#0F3C59` y `#F36B05`, componentes | `frontend/src/estilos` |

## De JDBC y servlets a frameworks

| Antes (EV01 / EV02) | Ahora (Spring Boot) |
|---|---|
| `ConexionBD` abre la conexión a mano | Spring la arma desde `application.properties` |
| DAO con SQL escrito | `ClienteRepository` con consultas derivadas |
| `commit` / `rollback` a mano | `@Transactional` |
| Servlet con `doGet` / `doPost` | `@RestController` con `@GetMapping`, `@PostMapping`… |
| Validación con `if` | `@NotBlank`, `@Pattern`, `@Email` + `@Valid` |

| Antes (EV03 / JSP) | Ahora (React) |
|---|---|
| Un `.html` o `.jsp` por pantalla | Una sola página con rutas (React Router) |
| `innerHTML` para repintar | Estado (`useState`): React repinta solo |
| Datos inventados o armados en el servidor | Datos reales en JSON desde la API (Axios) |

## Estándares de codificación

- Java: clases en `PascalCase`, métodos y variables en `camelCase`, paquetes en minúsculas, comentarios Javadoc en clases y métodos públicos.
- React: componentes en `PascalCase`, una carpeta por funcionalidad (`features/clientes`), revisado con `npm run lint`.
- Commits con Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `chore:`).
- Credenciales fuera del repositorio (`db.properties` en `.gitignore`).

## Estructura

```
motores-jey-clientes-spring-react/
├── README.md
├── bd/script_final_motores_jey.sql
├── backend/     (Spring Boot)
└── frontend/    (React + Vite)
```