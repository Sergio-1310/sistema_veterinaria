# Diseño de HuellitasVet

## Arquitectura de ejecución

```mermaid
flowchart LR
  subgraph Navegador
    UI["Pantallas Angular · Reactive Forms"] --> API["Api / Sesion · HttpClient"]
    API --> JWT["Interceptor autenticacion"]
  end
  subgraph Spring_Boot
    SEC["Spring Security · JWT y rol actual"] --> CTRL["Controladores REST y validación"]
    CTRL --> SERV["Servicios y transacciones"]
    SERV --> REPO["Spring Data JPA · Hibernate"]
  end
  JWT -->|"HTTP JSON /api"| SEC
  REPO --> MYSQL[("MySQL · InnoDB")]
  SERV -. "DTO de respuesta" .-> CTRL
```

El navegador guarda el JWT en la sesión de la pestaña. El filtro contrasta firma, expiración, usuario activo y versión de sesión con MySQL. El desarrollo utiliza el proxy de Angular. El origen permitido por CORS es configurable. [Configuración de seguridad](../src/main/java/com/example/huellitasVet/config/SecurityConfig.java) · [Cliente e interceptor](../frontend/src/app/core/session.ts)

## Clases del proceso clínico

```mermaid
classDiagram
  class CitaController {
    +crear(Turno) ResumenCita
    +cancelar(Long)
    +atender(Long, Consulta, Authentication) FichaClinica
  }
  class CitaService {
    <<interface>>
    +guardar(Long, Turno) ResumenCita
    +atender(Long, Consulta, String, boolean) FichaClinica
  }
  class CitaServiceImpl {
    -Clock reloj
    -programada(Long) Cita
    +cancelar(Long)
  }
  class CitaRepository {
    <<interface>>
    +paraEditar(Long) Optional
    +buscar(Long, Long, LocalDate, String, String) List
  }
  class Propietario {
    -Long id
    -String correo
  }
  class Mascota {
    -String nombre
    -LocalDate fechaNacimiento
    +getPropietarioNombre() String
  }
  class Veterinario {
    -String correo
    -Boolean activo
    +getNombreCompletoConTitulo() String
  }
  class Cita {
    -LocalDate fechaProgramada
    -LocalTime horaProgramada
    -String estado
  }
  class Atencion {
    -LocalDate fecha
    -String diagnostico
    -String tratamiento
  }
  class Usuario {
    -String email
    -String rol
    -long versionSesion
  }
  CitaController --> CitaService
  CitaService <|.. CitaServiceImpl
  CitaServiceImpl --> CitaRepository
  CitaRepository ..> Cita
  Propietario "0..1" -- "*" Mascota
  Mascota "0..1" -- "*" Cita
  Veterinario "0..1" -- "*" Cita
  Cita "1" -- "0..1" Atencion
  CitaServiceImpl ..> Atencion
```

Los paquetes `controller` y `restController` reciben HTTP. `service` aplica las reglas del dominio, `repository` define la persistencia y `dto` fija los contratos. El perfil público del usuario contiene ID, nombre, correo, rol y estado. [Entidades](../src/main/java/com/example/huellitasVet/model/) · [DTO](../src/main/java/com/example/huellitasVet/dto/)

## Seis tablas y relaciones físicas

```mermaid
erDiagram
  propietarios |o--o{ mascota : posee
  mascota |o--o{ cita : paciente
  veterinarios |o--o{ cita : responsable
  cita ||--o| atenciones : origina
  propietarios {
    bigint id PK
  }
  mascota {
    bigint id PK
    bigint propietario_id FK
  }
  veterinarios {
    bigint id PK
  }
  cita {
    bigint id PK
    bigint paciente_id FK
    bigint veterinario_id FK
  }
  atenciones {
    bigint id PK
    bigint cita_id FK,UK
  }
  usuarios {
    bigint id PK
    varchar email UK
    bigint version_sesion
  }
```

Las FK de propietario, paciente y veterinario admiten valores nulos para los registros antiguos. Las altas por API requieren las relaciones. El vínculo entre cuenta veterinaria y profesional se comprueba por correo al atender una cita. `usuarios` es una tabla independiente.

## Navegación entre entidades JPA

```mermaid
flowchart LR
  P[Propietario] -->|"OneToMany · mascotas · mappedBy propietario"| M[Mascota]
  M -->|"ManyToOne · propietario"| P
  C[Cita] -->|"ManyToOne · mascota"| M
  C -->|"ManyToOne · veterinario"| V[Veterinario]
  A[Atencion] -->|"OneToOne · cita"| C
  U["Usuario · @Version versionSesion"]
```

Las asociaciones son de carga diferida. Las consultas de agenda e historial cargan las relaciones que necesitan para construir los DTO dentro de la transacción. La colección de mascotas permite comprobar si un propietario se puede eliminar. Las FK siguen protegiendo operaciones concurrentes.

## Casos de uso y actores

```mermaid
flowchart LR
  R[Recepcionista] --> COM
  V[Veterinario] --> COM
  A[Administrador] --> COM
  subgraph HuellitasVet
    COM(["Iniciar sesión, ver dashboard y consultar catálogos y agenda"])
    PAC(["Mantener propietarios y mascotas"])
    TUR(["Programar, editar y cancelar citas"])
    HIS(["Consultar historial clínico"])
    ATE(["Registrar atención"])
    EQU(["Mantener veterinarios"])
    USU(["Administrar usuarios, roles y claves"])
  end
  R --> PAC
  R --> TUR
  A --> PAC
  A --> TUR
  A --> HIS
  A --> ATE
  V --> HIS
  V -->|"Solo sus citas"| ATE
  A --> EQU
  A --> USU
```

## Secuencia de una atención

```mermaid
sequenceDiagram
  actor Profesional
  participant UI as Angular
  participant SEC as Spring Security
  participant C as CitaController
  participant S as CitaServiceImpl
  participant DB as Repositorios y MySQL
  Profesional->>UI: Finalizar atención
  UI->>SEC: POST /api/citas/{id}/atencion con Bearer
  SEC->>C: Usuario activo con rol clínico
  C->>S: atender(id, consulta, correo, administrador)
  S->>DB: Bloquear cita para edición
  alt Cita cerrada o profesional sin autorización
    S-->>UI: 409 por estado o 403 por asignación
  else Cita programada y autorizada
    S->>S: Asociar ficha y marcar ATENDIDA
    S->>DB: Guardar ficha y sincronizar cambios
    alt Escritura correcta
      DB-->>S: Commit al salir del servicio
      C-->>UI: 201 con FichaClinica
    else Error durante la escritura
      DB-->>S: Rollback de la transacción
      S-->>UI: Respuesta de error
    end
  end
```

## Diccionario físico

Todos los ID son `BIGINT PRIMARY KEY AUTO_INCREMENT`. La columna **Obligatorias** agrupa los demás campos `NOT NULL`. Los campos que admiten `NULL` conservan la compatibilidad con el Avance 2. [DDL completo](../db/instalacion/01_esquema.sql)

| Tabla | Obligatorias | Admiten NULL | Restricciones e índices secundarios |
|---|---|---|---|
| propietarios | nombres, apellidos, correo VARCHAR(100)<br>telefono VARCHAR(20) | — | UNIQUE correo |
| mascota | — | nombre, especie, raza, nombre_propietario, sexo VARCHAR(255)<br>edad INT<br>fecha_nacimiento DATE<br>propietario_id BIGINT | FK propietario_id → propietarios.id, indexada |
| veterinarios | nombres y apellidos VARCHAR(100)<br>correo VARCHAR(120)<br>activo BIT(1) | especialidad VARCHAR(100)<br>telefono VARCHAR(20) | UNIQUE correo |
| cita | — | estado, fecha, hora, motivo VARCHAR(255)<br>mascota_id, paciente_id, veterinario_id BIGINT<br>fecha_programada DATE<br>hora_programada TIME | FK paciente_id → mascota.id y veterinario_id → veterinarios.id<br>índice de paciente, de agenda (veterinario_id, fecha_programada, hora_programada, estado) y de próximos turnos (estado, fecha_programada, hora_programada) |
| atenciones | cita_id BIGINT<br>fecha DATE<br>diagnostico y tratamiento VARCHAR(2000) | observaciones VARCHAR(2000) | FK y UNIQUE cita_id → cita.id |
| usuarios | nombre y email VARCHAR(100)<br>password VARCHAR(255)<br>rol VARCHAR(20)<br>version_sesion BIGINT DEFAULT 0 | activo BIT(1) | UNIQUE email<br>password contiene BCrypt |

`cita.mascota_id`, `fecha` y `hora` son las columnas heredadas. La agenda nueva usa `paciente_id`, `fecha_programada` y `hora_programada`. En mascota, `nombre_propietario` y `edad` conservan la información anterior.
