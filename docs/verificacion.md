# Verificación técnica de HuellitasVet

## Resultados de ejecución

| Verificación | Resultado observado |
|---|---|
| `.\mvnw.cmd clean test` | 14 aprobadas, 0 fallidas y 0 omitidas. Siete pruebas unitarias de agenda, cinco de persistencia y dos de integración HTTP. |
| `.\mvnw.cmd "-Djunit-jupiter.version=5.14.4" "-Dtest=CitaServiceImplTest" test` | Las mismas siete pruebas de agenda pasaron con JUnit Jupiter 5.14.4 y Mockito 5.23.0. La suite general usa el motor que administra Spring Boot 4.1. |
| `npm.cmd ci` y `npm.cmd run build` desde `frontend` | Compilación de producción correcta. El contenido publicable está en `frontend/dist/frontend/browser/`. |
| Colección Postman con Newman | 29 solicitudes y 31 aserciones correctas sobre la API y MySQL temporales. Incluye 400, 401, 403, 404 y 409. [Colección y entorno](api.md) |
| `npm.cmd test -- --grep 'recepción,'` y, después del reinicio, `npm.cmd test` con `PW_CHANNEL=msedge` | Primer recorrido aprobado. En la segunda ejecución pasaron las cuatro pruebas, incluida la recuperación de la ficha anterior. |
| Reservas concurrentes en MySQL | Dos POST simultáneos para el mismo profesional, fecha y hora devolvieron 201 y 409. La consulta posterior encontró una única cita programada en ese horario. |
| Build de Angular y JAR entre orígenes | En Edge, el login salió sin Bearer. El dashboard y los seis listados protegidos enviaron Bearer y devolvieron 200. OPTIONS devolvió 200 al origen permitido y 403 a otro origen. Se verificaron recarga directa de ficha y navegación desde el menú a 390 px. |

El recorrido clínico utilizó el esquema inicial y los datos ficticios en una instancia MySQL independiente en el puerto 33379. Recepción creó y editó al propietario y a la mascota, canceló una cita y reprogramó otra. El veterinario registró la atención. Tras reiniciar Spring Boot y el servidor Angular, una nueva sesión consultó por ID la ficha creada antes del reinicio y abrió su cita en estado ATENDIDA. La prueba lee el ID desde `E2E_FICHA_ANTERIOR`. [Recorrido en Edge](../frontend/e2e/clinica.spec.ts) · [Captura del dashboard](evidencias/dashboard.png) · [Captura de la ficha](evidencias/atencion.png)

## Evidencia por módulo

Las pantallas de catálogo comparten [listado](../frontend/src/app/features/listado.ts), [detalle](../frontend/src/app/features/detalle.ts), [formulario](../frontend/src/app/features/formulario.ts) y [tabla](../frontend/src/app/shared/tabla.ts). Los nombres de la tabla identifican las clases Java del [backend](../src/main/java/com/example/huellitasVet/).

| Pantalla Angular | Controlador → servicio → repositorio | Regla y evidencia |
|---|---|---|
| `/login` | AuthController → AuthenticationManager / UserDetailsServiceImpl → UsuarioRepository | BCrypt, firma y expiración JWT, perfil y versión de sesión. Las pruebas HTTP comprueban credenciales inválidas, token vencido, usuario inactivo y revocación. |
| `/inicio` | ClinicaController → ClinicaService → MascotaRepository y CitaRepository | Indicadores y próximas citas consultados por HTTP. La captura muestra los datos de la instancia de prueba. |
| `/propietarios` | PropietarioRestController → PropietarioService → PropietarioRepository | Alta y edición en Edge. HTTP comprueba duplicados y 409 al intentar eliminar un propietario con mascotas. |
| `/mascotas` | MascotaController → MascotaServiceImpl → MascotaRepository y PropietarioRepository | Propietario válido, alta desde la ficha y búsqueda JPQL. Edge comprueba que una preselección inexistente impida guardar. |
| `/veterinarios` | VeterinarioRestController → VeterinarioService → VeterinarioRepository | Administración exclusiva de ADMIN. La prueba HTTP desactiva al veterinario y comprueba que la agenda rechace una nueva reserva. |
| `/citas` | CitaController → CitaServiceImpl → CitaRepository, MascotaRepository y EntityManager | El bloqueo del veterinario serializa las reservas. Mockito cubre horario disponible, duplicado, ausencia de escritura, otra hora, veterinario inactivo y los dos estados cerrados. |
| `/citas/:id/atencion` y `/historial/:id` | CitaController / ClinicaController → CitaServiceImpl / ClinicaService → CitaRepository y AtencionRepository | Una ficha por cita. La atención y el cambio a ATENDIDA se confirman juntos. Se comprobó rollback por fallo SQL y por excepción posterior al flush. |
| `/usuarios` | UsuariosController → UsuarioService → UsuarioRepository | Respuesta con perfil público. HTTP comprueba acceso denegado a recepción, cambio de contraseña, revocación del token y desactivación. |

[Captura del resultado de agenda](evidencias/pruebas-agenda.png) · [Pruebas unitarias con reloj fijo](../src/test/java/com/example/huellitasVet/service/CitaServiceImplTest.java) · [Pruebas HTTP y CORS](../src/test/java/com/example/huellitasVet/HuellitasVetApplicationTests.java) · [Transacciones y consultas](../src/test/java/com/example/huellitasVet/PersistenciaClinicaTest.java) · [Validaciones y recuperación de la interfaz](../frontend/e2e/integracion.spec.ts)

## Dos consultas JPQL verificadas

1. **Agenda filtrada — `CitaRepository.buscar`.** Usa `left join fetch c.mascota m` y `left join fetch c.veterinario v`. Combina los parámetros opcionales de mascota, profesional, fecha y estado con búsqueda por texto. Ordena por fecha descendente, hora e ID. La prueba `citasFiltraRelacionFechaEstadoTextoYOrdena` verifica resultados, exclusión de canceladas al filtrar por PROGRAMADA, orden y carga de las dos relaciones. [Consulta completa](../src/main/java/com/example/huellitasVet/repository/CitaRepository.java)
2. **Pacientes por propietario — `MascotaRepository.buscar`.** Usa `left join fetch m.propietario p`, filtra por ID del propietario, especie y coincidencia parcial de nombre sin distinguir mayúsculas. Ordena por nombre e ID. La prueba `mascotasFiltraPropietarioEspecieNombreYOrdena` comprueba coincidencias, exclusiones, orden y carga del propietario. [Consulta completa](../src/main/java/com/example/huellitasVet/repository/MascotaRepository.java)

## Ciclo TDD de la baja de propietario

Se ejecutó `.\mvnw.cmd -q -Dtest=HuellitasVetApplicationTests test` antes y después de corregir el servicio.

1. **Rojo.** El DELETE devolvía 409, pero la aserción que esperaba «El propietario tiene mascotas asociadas.» obtuvo el mensaje genérico de integridad.
2. **Verde.** PropietarioService comprobó la relación antes de eliminar. La misma prueba pasó con el mensaje específico.
3. **Refactor.** La comprobación usa el tamaño de la colección diferida y los errores de dominio quedaron centralizados. La suite completa siguió pasando. Las pruebas de horarios verifican por separado el comportamiento preexistente.

## Alcance de la evidencia

Los errores 0 y 500 de la interfaz se indujeron con Playwright. La prueba verifica que el usuario vea un mensaje y pueda recuperar el listado. Los 401 y 403 también se comprobaron contra Spring Security. Las pruebas transaccionales forzaron excepciones sobre H2. La persistencia tras el reinicio y la concurrencia de reservas se comprobaron sobre MySQL.

Para la sustentación, los criterios técnicos 2 a 8 de la rúbrica tienen referencias en esta página, el [contrato REST](api.md) y los [diagramas y diccionario](arquitectura.md). El criterio 9 cuenta con artefactos comprobados localmente y una [guía de despliegue](../README.md#despliegue-de-angular-api-y-mysql). Quedan pendientes la URL pública, la integración de requerimientos y evidencias en el informe final, y la acreditación del trabajo grupal.
