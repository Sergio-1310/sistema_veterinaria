# Contrato de la API

Todas las rutas parten de `/api`. A = ADMIN, R = RECEPCIONISTA y V = VETERINARIO. «Todos» incluye los tres roles activos. Los filtros de listado son parámetros opcionales de la URL. Las escrituras con cuerpo usan JSON. [Autorización](../src/main/java/com/example/huellitasVet/config/SecurityConfig.java) · [DTO de entrada](../src/main/java/com/example/huellitasVet/dto/Solicitudes.java)

| Método | Ruta | Finalidad | Roles | Entrada | Éxito HTTP |
|---|---|---|---|---|---|
| POST | `/auth/login` | Obtener token y perfil | Público | email, password | 200 |
| GET | `/auth/me` | Recuperar perfil | Todos | — | 200 |
| GET | `/dashboard` | Consultar indicadores y próximas citas | Todos | — | 200 |
| GET | `/propietarios` | Listar | Todos | buscar | 200 |
| GET | `/propietarios/{id}` | Consultar detalle | Todos | id | 200 |
| POST | `/propietarios` | Crear | A, R | Persona | 201 |
| PUT | `/propietarios/{id}` | Editar | A, R | id + Persona | 200 |
| DELETE | `/propietarios/{id}` | Eliminar propietario sin mascotas | A, R | id | 204 |
| GET | `/mascotas` | Listar | Todos | q, especie, propietarioId | 200 |
| GET | `/mascotas/{id}` | Consultar detalle | Todos | id | 200 |
| POST | `/mascotas` | Crear | A, R | Paciente | 201 |
| PUT | `/mascotas/{id}` | Editar | A, R | id + Paciente | 200 |
| DELETE | `/mascotas/{id}` | Eliminar mascota sin citas | A, R | id | 204 |
| GET | `/veterinarios` | Listar | Todos | q, activo | 200 |
| GET | `/veterinarios/{id}` | Consultar detalle | Todos | id | 200 |
| POST | `/veterinarios` | Crear | A | Médico | 201 |
| PUT | `/veterinarios/{id}` | Editar | A | id + Médico | 200 |
| PATCH | `/veterinarios/{id}/activo` | Activar o desactivar | A | id + activo (booleano) | 200 |
| GET | `/citas` | Listar | Todos | q, mascotaId, veterinarioId, fecha, estado | 200 |
| GET | `/citas/{id}` | Consultar detalle | Todos | id | 200 |
| POST | `/citas` | Crear | A, R | Turno | 201 |
| PUT | `/citas/{id}` | Editar | A, R | id + Turno | 200 |
| DELETE | `/citas/{id}` | Cancelar cita programada | A, R | id | 204 |
| GET | `/usuarios` | Listar | A | — | 200 |
| GET | `/usuarios/{id}` | Consultar detalle | A | id | 200 |
| POST | `/usuarios` | Crear | A | Cuenta | 201 |
| PUT | `/usuarios/{id}` | Editar | A | id + Cuenta | 200 |
| PATCH | `/usuarios/{id}/activo` | Activar o desactivar | A | id + activo (booleano) | 200 |
| PUT | `/usuarios/{id}/password` | Cambiar contraseña | A | id + password | 204 |
| POST | `/citas/{id}/atencion` | Registrar atención y cerrar cita | A, V asignado | id + Consulta | 201 |
| GET | `/historial` | Consultar fichas | A, V | q, mascotaId | 200 |
| GET | `/historial/{id}` | Obtener ficha clínica | A, V | id de atención | 200 |

## Campos de los cuerpos

- **Persona** requiere `nombres, apellidos, telefono, correo`.
- **Paciente** requiere `nombre, especie, propietarioId`. Admite `raza, fechaNacimiento, sexo`.
- **Médico** requiere `nombres, apellidos, correo`. Admite `telefono, especialidad`.
- **Turno** requiere `mascotaId, veterinarioId, fecha, hora, motivo`. La fecha usa YYYY-MM-DD y la hora HH:mm, con precisión de minutos. Los ID son numéricos. Los estados son PROGRAMADA, ATENDIDA y CANCELADA.
- **Consulta** requiere `diagnostico, tratamiento` y admite `observaciones`. Un veterinario solo atiende citas vinculadas a su correo.
- **Cuenta** requiere `nombre, email, rol`. El alta también requiere `password`. Para cambiar la clave de una cuenta existente se utiliza el endpoint específico. Las respuestas de usuario contienen `id, nombre, email, rol, activo`.

## Errores y demostración

La API devuelve `mensaje` y, si falla la validación por campo, `campos`. Los códigos son 400 para entradas inválidas, 401 para autenticación ausente o inválida, 403 para permisos insuficientes, 404 para recursos inexistentes, 409 para conflictos de negocio o integridad, 415 para contenido incompatible y 500 para fallos internos. Angular también distingue el estado 0 cuando el navegador carece de una respuesta HTTP disponible.

En Postman importa la [colección](postman/HuellitasVet.postman_collection.json) y el [entorno de ejemplo](postman/local.ejemplo.postman_environment.json). Selecciona ese entorno. Introduce en sus **valores locales** la URL de una API de pruebas en `baseUrl` (incluye `/api`), y el correo y la contraseña de su administrador en `adminEmail` y `adminPassword`. Ejecuta la colección completa en orden con **Run collection**. La colección crea datos ficticios, guarda los ID de las respuestas y verifica éxitos y errores 400, 401, 403, 404 y 409. Los tokens y las credenciales de la ejecución deben permanecer en el entorno local.
