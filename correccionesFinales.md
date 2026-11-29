# Nuevas funcionalidades y correcciones — HuellitasVet

## Cambios implementados — Proyecto Final

### 1. Arquitectura y organización del backend

Se mejoró la separación de responsabilidades entre controladores REST, servicios, repositorios, entidades y DTO. Se incorporaron servicios especializados para la lógica clínica, la administración de usuarios y el tratamiento de errores de negocio.

Se ajustaron las respuestas de la API para mantener contratos de datos consistentes con Angular y evitar la exposición directa de información interna de las entidades.

### 2. Gestión de propietarios y mascotas

Se mejoraron las validaciones y el manejo de relaciones entre propietarios y mascotas.

Se corrigió el tratamiento de errores al intentar eliminar propietarios que tienen mascotas vinculadas, devolviendo un conflicto de negocio controlado en lugar de un mensaje genérico.

Se mantuvieron las operaciones de registro, consulta, búsqueda y edición.

### 3. Gestión de citas veterinarias

Se reforzó la validación de disponibilidad de los veterinarios para impedir reservas simultáneas en un mismo horario.

Se verificaron las reglas de programación, edición y cancelación, considerando el estado de las citas y la disponibilidad del profesional.

### 4. Atenciones e historial clínico

Se verificó el registro transaccional de atenciones veterinarias, manteniendo la relación entre cita y ficha clínica.

Al finalizar una atención, se conserva el registro de diagnóstico, tratamiento y observaciones, y la cita pasa al estado `ATENDIDA`.

Se comprobó la persistencia del historial clínico después de reiniciar el servidor.

### 5. Seguridad y administración de usuarios

Se revisaron los procesos de autenticación JWT, la administración de cuentas y los permisos por roles.

Se mantuvo el control de acceso para `ADMIN`, `RECEPCIONISTA` y `VETERINARIO`, incluyendo la protección de operaciones administrativas y clínicas.

### 6. Integración Angular y Spring Boot

Se ajustaron los modelos TypeScript y los contratos de respuesta del backend para mantener la compatibilidad entre ambas capas.

Se revisó la comunicación mediante HttpClient, el manejo de sesiones, los formularios y los mensajes de error.

Se conservaron los componentes reutilizables, las rutas protegidas y la interfaz desarrollada con Angular 22 y SCSS.

### 7. Validaciones y manejo de errores

Se mejoró el tratamiento de errores de negocio y las respuestas HTTP de la API.

Se centralizó la gestión de excepciones y se mantuvieron validaciones tanto en Angular como en Spring Boot para evitar operaciones inválidas y presentar mensajes comprensibles.

### 8. Consultas JPQL y persistencia

Se revisaron las consultas de los repositorios JPA y se incorporaron evidencias técnicas de consultas JPQL utilizadas en los procesos de gestión veterinaria.

Se mantuvieron las relaciones entre propietarios, mascotas, veterinarios, citas y atenciones, utilizando MySQL como sistema de persistencia.

### 9. Pruebas unitarias con JUnit y Mockito

Se incorporaron pruebas enfocadas en las reglas de negocio de la agenda veterinaria, especialmente en la disponibilidad de horarios y las restricciones de las citas.

También se verificaron las relaciones entre registros y el tratamiento de errores. Se documentó una corrección mediante el ciclo TDD de prueba fallida, implementación y prueba satisfactoria.

### 10. Pruebas de integración y Postman

Se ampliaron las pruebas HTTP y se preparó una colección Postman para comprobar los endpoints de la API.

**Resultados verificados:**

- 14 pruebas Java satisfactorias.
- 7 pruebas de agenda con JUnit y Mockito.
- 29 solicitudes Postman ejecutadas.
- 31 comprobaciones Postman correctas.
- Verificación de recuperación de una ficha clínica en Microsoft Edge después del reinicio del backend.

### 11. Documentación y evidencias técnicas

Se incorporó documentación de soporte para la sustentación técnica, incluyendo referencias a los módulos, las pruebas y la arquitectura de la aplicación.

Se prepararon recursos para documentar los endpoints REST, las consultas JPQL, las relaciones de la base de datos y el funcionamiento de las principales operaciones.

### 12. Configuración y preparación del despliegue

Se revisó la configuración de integración entre Angular, Spring Boot y MySQL, incluyendo las variables de entorno y los mecanismos de autenticación.

Se actualizaron archivos de configuración y documentación para facilitar la ejecución local y preparar el sistema para su despliegue.

## Base de datos

Se mantuvo MySQL y el esquema de seis tablas: `propietarios`, `mascota`, `veterinarios`, `cita`, `usuarios` y `atenciones`.

Las verificaciones funcionales se realizaron utilizando una instancia MySQL aislada, preservando la información de la instalación principal.

## Observaciones

Las mejoras del Proyecto Final se concentraron en la arquitectura, las validaciones, las pruebas automatizadas, la integración frontend–backend y la documentación técnica.

Se conservaron los módulos funcionales del Avance 3, manteniendo la gestión de propietarios, mascotas, veterinarios, citas, atenciones, historial clínico y usuarios.

El sistema mantiene Angular 22, Spring Boot, Java 21, Spring Security, JWT, JPA/Hibernate y MySQL como tecnologías principales.
