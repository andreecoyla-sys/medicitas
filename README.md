# MediCitas — Gestión clínica y de citas

Aplicación académica monolítica con Java 17, Spring Boot 3.4.5, Spring MVC/REST, Thymeleaf y Spring JDBC. El código sigue arquitectura hexagonal: dominio y puertos, casos de uso y adaptadores web/JDBC. No utiliza JPA, Hibernate ni Lombok.

## Requisitos

- JDK 17 y Maven 3.8 o posterior.
- MySQL 8.0.16 o posterior.

## Preparar MySQL

Ejecuta `database/medicitas.sql` con un usuario con permiso para crear la base y las tablas. El script crea datos ficticios de ejemplo y se puede ejecutar nuevamente sin duplicar los registros de muestra.

Configura las variables de entorno antes de iniciar la aplicación:

```powershell
$env:MEDICITAS_DB_URL = 'jdbc:mysql://localhost:3306/medicitas?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima'
$env:MEDICITAS_DB_USER = 'tu_usuario'
$env:MEDICITAS_DB_PASSWORD = 'tu_contraseña'
```

Los valores por omisión sirven para desarrollo local con `root` y contraseña vacía; no uses esa configuración en un entorno compartido.

## Ejecutar

Desde la raíz del proyecto:

```powershell
mvn spring-boot:run
```

Abre [http://localhost:8080](http://localhost:8080). La interfaz incluye panel, pacientes, médicos, especialidades, reserva y gestión de citas.

## API REST

- `GET/POST /api/pacientes`; `GET /api/pacientes/{id}`; `GET /api/pacientes?busqueda=...`
- `GET/POST /api/especialidades`; `GET /api/especialidades/{id}`
- `GET/POST /api/medicos`; `GET /api/medicos/{id}`
- `GET/POST /api/citas`; `GET /api/citas?estado=PENDIENTE`
- `GET /api/citas/paciente/{id}`, `/api/citas/medico/{id}`
- `GET /api/citas/disponibilidad?medicoId=1&fecha=2027-01-15`
- `PATCH /api/citas/{id}/cancelar` y `PATCH /api/citas/{id}/atender`

Las reservas duran 30 minutos. El índice único de MySQL protege frente a concurrencia; una columna generada deja nulo el horario de citas canceladas y permite reservar esa franja nuevamente.

## Verificación

```powershell
mvn verify
```

Las reglas de fechas, horario, disponibilidad, DNI y transiciones de estado se validan en los casos de uso. Para las solicitudes REST, las validaciones de entrada devuelven errores JSON en español.

## Migración

Los dos proyectos iniciales se conservaron en `archive/legacy-microservices` como respaldo durante la consolidación a una aplicación y una base de datos.
