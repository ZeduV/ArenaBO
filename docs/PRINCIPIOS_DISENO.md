# Guía de Defensa Académica: POO y 8 Principios de Diseño en ArenaBO

Este documento detalla **dónde y cómo** se aplican los **4 pilares de la Programación Orientada a Objetos (POO)** y los **8 Principios de Diseño de Software** en el código Java del backend (`backend/src/main/java/com/arenabo`).

---

## Parte I — Los 4 Pilares de POO en la Lógica de Negocio

### 1. Encapsulamiento (Protección de Estado e Invariantes)
- **Definición:** Ocultar el estado interno (`private`) y prohibir `setters` públicos libres para que un objeto nunca pueda quedar en un estado inválido.
- **Clases donde se implementa:**
  - `com.arenabo.reserva.Reserva`
  - `com.arenabo.pago.Pago`
  - `com.arenabo.usuario.Perfil`
  - `com.arenabo.complejo.Complejo`
  - `com.arenabo.cancha.Cancha`
- **Fragmento de código (`Reserva.java`):**
  ```java
  // Constructores protegidos/privados: solo se crea por métodos de fábrica que validan invariantes
  public static Reserva solicitar(Long canchaId, Long complejoId, UUID clienteId, LocalDateTime inicio,
                                  LocalDateTime fin, BigDecimal monto, LocalDateTime ahora) {
      if (clienteId == null) {
          throw new ReglaNegocioException("La reserva requiere un cliente");
      }
      return base(canchaId, complejoId, inicio, fin, monto, ahora, EstadoReserva.PENDIENTE);
  }

  // Transición de estado controlada (sin setEstado público)
  public void finalizar(LocalDateTime ahora) {
      if (estado != EstadoReserva.CONFIRMADA) {
          throw new ReglaNegocioException("Solo una reserva confirmada puede finalizarse");
      }
      if (ahora.isBefore(fin)) {
          throw new ReglaNegocioException("La reserva aún no ha terminado");
      }
      estado = EstadoReserva.FINALIZADA;
  }
  ```
- **Otro ejemplo (`Complejo.java` y `Cancha.java`):** `getFotos()` devuelve `Collections.unmodifiableList(fotos)` para impedir que código externo modifique la lista interna sin pasar por `actualizar(...)`.
- **Outro ejemplo (`Perfil.java`):** `Perfil.nuevoCliente(...)` fuerza `this.rol = Rol.CLIENTE` y `cambiarRol(Rol nuevoRol)` prohíbe asignarse `Rol.SUPERADMIN` desde la API.
- **Problema que evita:** Modelos anémicos donde cualquier controlador hace `reserva.setEstado(FINALIZADA)` sobre una reserva cancelada o `pago.setEstado(PAGADO)` sin comprobante.
- **Pruebas que lo verifican:** `ReservaTest.java` (`noSePuedeCancelarDosVeces`, `noSeFinalizaAntesDeTerminar`, `rechazaIntervaloInvalido`, `rechazaMontoNoPositivo`).

---

### 2. Abstracción (Contratos e Interfaces)
- **Definición:** Exponer *qué* hace un componente mediante un contrato (interfaz o clase abstracta) ocultando *cómo* lo hace.
- **Clases donde se implementa:**
  - `com.arenabo.pago.PasarelaPago` (interfaz de negocio para verificar cobros)
  - `com.arenabo.exception.ApiException` (clase abstracta de errores de negocio)
  - `org.springframework.core.convert.converter.Converter<Jwt, AbstractAuthenticationToken>` implementado por `PerfilJwtAuthenticationConverter`
  - `jakarta.persistence.AttributeConverter` implementado por `RolConverter`, `EstadoReservaConverter`, `EstadoPagoConverter`
- **Fragmento de código (`PasarelaPago.java`):**
  ```java
  public interface PasarelaPago {
      ConfirmacionPago verificar(String referencia, BigDecimal monto);

      record ConfirmacionPago(boolean aprobada, String detalle) {}
  }
  ```
- **Por qué cumple el principio:** `PagoService` depende únicamente de `PasarelaPago`, sin saber si la verificación es manual, por QR Simple o por pasarela bancaria.

---

### 3. Herencia (Jerarquía con Semántica "es-un")
- **Definición:** Especializar una clase base común reutilizando estructura y contrato cuando existe una relación real *es-un*.
- **Clases donde se implementa:**
  - Clase base abstracta: `com.arenabo.exception.ApiException extends RuntimeException`
  - Subclases concretas:
    - `RecursoNoEncontradoException` (`404 NOT_FOUND`)
    - `AccesoDenegadoException` (`403 FORBIDDEN`)
    - `ConflictoException` (`409 CONFLICT`)
    - `ReglaNegocioException` (`422 UNPROCESSABLE_ENTITY`)
- **Fragmento de código (`ApiException.java` y subclases):**
  ```java
  public abstract class ApiException extends RuntimeException {
      private final HttpStatus status;

      protected ApiException(HttpStatus status, String mensaje) {
          super(mensaje);
          this.status = status;
      }

      public HttpStatus getStatus() {
          return status;
      }
  }

  public class ConflictoException extends ApiException {
      public ConflictoException(String mensaje) {
          super(HttpStatus.CONFLICT, mensaje);
      }
  }
  ```
- **Por qué cumple el principio:** Solo se usa herencia donde hay una taxonomía verdadera (`ConflictoException` *es una* `ApiException`). En los servicios se prefiere composición sobre herencia.

---

### 4. Polimorfismo (Sustitución en Tiempo de Ejecución)
- **Definición:** Tratar distintas implementaciones o subclases a través de una misma referencia base, ejecutando el comportamiento específico de cada tipo sin `if/else` ni `instanceof`.
- **Clases donde se implementa:**
  1. **Polimorfismo por herencia en `GlobalExceptionHandler.java`:**
     ```java
     @ExceptionHandler(ApiException.class)
     public ResponseEntity<ErrorRespuesta> manejarApi(ApiException ex) {
         return construir(ex.getStatus(), ex.getMessage(), null);
     }
     ```
     Un único método recibe cualquier subclase de `ApiException` (`ConflictoException`, `ReglaNegocioException`, `AccesoDenegadoException`, `RecursoNoEncontradoException`) y obtiene polimórficamente su `ex.getStatus()`.
  2. **Polimorfismo por interfaz en `PagoService.java`:**
     ```java
     ConfirmacionPago confirmacion = pasarela.verificar(referencia, pago.getMonto());
     ```
     `pasarela` es de tipo `PasarelaPago`. Hoy se inyecta `PagoManual`, y mañana puede inyectarse `PasarelaQrBolivia` sin cambiar una sola línea de `PagoService`.

---

## Parte II — Los 8 Principios de Diseño de Software

### 1. Cohesion / Single Responsibility Principle (SRP)
- **Definición:** Cada clase debe tener una sola responsabilidad y un único motivo para cambiar.
- **Clases donde se implementa:**
  - En el módulo `reserva`, en vez de una "clase Dios", las responsabilidades están separadas en:
    - `ValidadorVentanaReserva`: valida reglas de horario, duración (1–4 h) y fechas pasadas.
    - `PoliticaCancelacion`: valida la anticipación mínima para cancelar (2 h).
    - `DisponibilidadService`: calcula si una cancha está libre cruzando reservas y bloqueos.
    - `ReservaService`: orquesta la transacción de comando (crear, confirmar, cancelar, finalizar).
    - `ReservaConsultaService`: consultas de solo lectura (CQRS ligero).
    - `ReservaDtoMapper`: arma los DTO enriquecidos para la capa HTTP.
    - `ReservaController`: solo traduce HTTP ↔ servicio.
- **Problema que evita:** Tener un `ReservaService` de 1000 líneas que cambie si cambia el formato JSON, si cambia la política de cancelación o si cambian las estadísticas.
- **Pruebas:** `ValidadorVentanaReservaTest`, `PoliticaCancelacionTest`, `ReservaServiceTest`.

### 2. Encapsulation / Abstraction
- **Definición:** Proteger las invariantes dentro de las entidades y abstraer variaciones reales detrás de interfaces.
- **Clases donde se implementa:** `Reserva`, `Pago`, `Perfil`, `Complejo`, `Cancha`, `PasarelaPago`, `ApiException`.
- **Explicación:** Ninguna entidad tiene setters públicos. Toda mutación pasa por métodos de negocio con nombre expresivo (`confirmar()`, `cancelar()`, `finalizar(ahora)`, `marcarPagado(...)`, `aprobar()`, `suspender()`, `cambiarRol(...)`).
- **Problema que evita:** Corrupción de estado (por ejemplo, pagos con monto 0 o negativo, o reservas con `fin <= inicio`).
- **Pruebas:** `ReservaTest`.

### 3. Coupling / Modularity (Bajo Acoplamiento y Alta Modularidad)
- **Definición:** Dividir el sistema en módulos independientes sin dependencias circulares.
- **Clases donde se implementa:** Paquetes `usuario`, `deporte`, `complejo`, `cancha`, `reserva`, `pago`, `busqueda`, `estadistica`, `security`.
- **Fragmento de código (`Cancha.java` y `Pago.java`):**
  ```java
  // Cancha referencia a Complejo por ID, no por objeto Complejo
  @Column(name = "complejoid", nullable = false, updatable = false)
  private Long complejoId;
  ```
- **Explicación:**
  - `pago` no importa nada de `reserva` (solo guarda `reservaId`).
  - `busqueda` y `estadistica` viven en paquetes propios de lectura para que `complejo`, `cancha` y `reserva` no dependan mutuamente entre sí.
  - Grafo acíclico: `estadistica / busqueda → reserva → cancha → complejo → usuario` y `reserva → pago`.
- **Problema que evita:** Dependencias circulares entre paquetes y cascadas de carga de JPA (`N+1` o grafos infinitos).

### 4. Reusability / Extensibility (Open/Closed Principle)
- **Definición:** Abierto a extensión, cerrado a modificación.
- **Clases donde se implementa:**
  1. **Nuevos deportes sin tocar código (`Deporte.java`, `DeporteService.java`):** las disciplinas deportivas no son un `enum` fijo; son filas en la tabla `deporte`. Agregar "Squash" o "Frontón" desde el panel de Superadmin habilita inmediatamente canchas, filtros y reservas de ese deporte sin recompilar.
  2. **Nuevas pasarelas de pago (`PasarelaPago.java`, `PagoManual.java`):** agregar una pasarela QR en Bolivia solo requiere crear una clase `@Component` que implemente `PasarelaPago` y activar la propiedad `arenabo.pagos.pasarela`.
  3. **Nuevos errores de negocio (`ApiException.java`):** crear una nueva subclase de `ApiException` funciona automáticamente en `GlobalExceptionHandler` sin modificarlo.

### 5. Portability (Portabilidad)
- **Definición:** El software debe ejecutarse en distintos entornos (Windows, Linux, macOS, Android, iOS) sin rutas fijas ni configuraciones atadas al sistema operativo.
- **Dónde se implementa:**
  - `mvnw` y `mvnw.cmd` (Maven Wrapper) y `pom.xml` con Java 17 estándar.
  - `application.yml` externaliza todas las credenciales y URLs en variables (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `SUPABASE_JWKS_URI`, `PORT`).
  - `AppConfig.java` inyecta `Clock` con zona configurable (`arenabo.zona-horaria: America/La_Paz`).
  - Frontend en React Native + Expo compatible con Android, iOS y Web.

### 6. Defensibility (Programación Defensiva)
- **Definición:** Nunca confiar en las entradas externas ni en las validaciones del frontend; validar en cada frontera del backend y en la base de datos.
- **Clases donde se implementa:**
  - **Frontera HTTP (DTOs con Jakarta Validation):** `CrearReservaRequest` (`@NotNull`, `@Min(1)`, `@Max(12)`), `CanchaRequest` (`@DecimalMin("0.01")`), `PerfilRequest` (`@NotBlank`, `@Pattern`).
  - **Frontera de Seguridad:** `SecurityConfig` (`anyRequest().denyAll()`), `PerfilJwtAuthenticationConverter` (lee el rol real desde la BD, nunca de claims editables por el usuario en el JWT), `PermisoComplejo` (verifica que el `ADMIN_COMPLEJO` sea dueño del complejo antes de cualquier operación).
  - **Dominio y Concurrencia:** `ValidadorVentanaReserva` rechaza fechas pasadas; `ReservaService.guardarSinSolapes` verifica disponibilidad y captura `DataIntegrityViolationException` de PostgreSQL devolviendo `409 CONFLICT`; `GlobalExceptionHandler` oculta stacktraces internos.
- **Pruebas:** `ValidadorVentanaReservaTest`, `ReservaServiceTest`.

### 7. Maintainability / Testability (Mantenibilidad y Testeabilidad)
- **Definición:** Diseñar clases fáciles de leer y de probar en aislamiento mediante inyección de dependencias por constructor y reloj determinista (`Clock`).
- **Clases donde se implementa:**
  - Todos los servicios reciben sus colaboradores y un `java.time.Clock` por constructor (`ReservaService`, `ValidadorVentanaReserva`, `DisponibilidadService`, `PagoService`, `PerfilService`, `EstadisticaService`).
  - Los controladores reciben `UsuarioActual` resuelto por `UsuarioActualResolver`, por lo que los servicios no dependen de `SecurityContextHolder` estático.
- **Fragmento de código (`ValidadorVentanaReservaTest.java`):**
  ```java
  private static final Clock RELOJ = Clock.fixed(
          LocalDateTime.of(2030, 1, 10, 12, 0).atZone(ZONA).toInstant(), ZONA);
  private final ValidadorVentanaReserva validador = new ValidadorVentanaReserva(RELOJ, 4);
  ```
- **Pruebas implementadas (`backend/src/test/java/com/arenabo/reserva/`):**
  - `ReservaTest`: invariantes y máquina de estados de la entidad.
  - `ValidadorVentanaReservaTest`: fechas pasadas, horario del complejo, duración y horas exactas.
  - `PoliticaCancelacionTest`: cancelación con y sin anticipación suficiente.
  - `ReservaServiceTest`: creación válida, rechazo de fecha pasada, prevención de horario ocupado, conflicto concurrente de BD, reserva manual, cancelación y restricción de permisos entre administradores de distintos complejos.

### 8. Simplicity (KISS y YAGNI)
- **Definición:** Mantener el diseño tan simple como sea posible (KISS) y no agregar abstracciones que no se necesiten (YAGNI).
- **Dónde se implementa:**
  - **Sin interfaces `I*Service` inútiles:** servicios como `ReservaService` o `CanchaService` tienen una única implementación, por lo que no se crearon interfaces espejo `IReservaService` sin valor. La única interfaz de servicio es `PasarelaPago`, porque sí tiene variación prevista.
  - **Records de Java 17 para DTOs y objetos de valor:** `UsuarioActual`, `DatosComplejo`, `DatosCancha`, `FiltroBusqueda`, `ErrorRespuesta` y todos los `*Dto` / `*Request` usan `record` inmutables en lugar de clases verbosas con getters/setters.
  - **Composición sobre herencia:** los servicios colaboran por composición (inyección por constructor) en lugar de heredar de un `BaseService` genérico.
