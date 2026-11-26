# ARQUITECTURA — ArenaBO

> Documento vivo. Se actualiza al cerrar cada fase.

## Visión general

```
App móvil (Expo/React Native) --HTTPS+JWT--> Backend Spring Boot --JDBC--> Supabase PostgreSQL
        |                                          ^
        +-- Supabase Auth (login/registro) --------+ (backend valida el JWT emitido por Supabase)
```
- El frontend solo usa la *clave publicable* (publishable key) para Supabase Auth. Nunca la `service_role`.
- Toda regla de negocio y autorización vive en el backend.

## Módulos del backend (paquete `com.arenabo`)

| Módulo | Responsabilidad | Depende de |
|---|---|---|
| `usuario` | Perfil y rol del usuario | — |
| `deporte` | Catálogo de disciplinas (extensible por datos) | — |
| `complejo` | Complejos, horarios, estado, administrador asignado | usuario |
| `cancha` | Canchas, precio/hora, bloqueos | complejo, deporte |
| `reserva` | Disponibilidad, creación y cancelación | cancha, pago (vía interfaz) |
| `pago` | Registro y estados de pago; contrato `PasarelaPago` | — (referencia reserva por id) |
| `estadistica` | Consultas agregadas de solo lectura | repositorios (lectura) |
| `security` | Validación JWT, roles, verificación de pertenencia | usuario |
| `config` / `exception` | Configuración y manejo uniforme de errores | — |

Cada módulo: `controller → service → repository → entity`, con `dto` en la frontera HTTP.

### Regla de dependencias (sin ciclos)
`controller → service → repository`. Entre módulos solo se depende de servicios/interfaces públicas, nunca de repositorios ajenos. Grafo dirigido: `reserva → cancha → complejo → usuario`, `cancha → deporte`, `reserva → pago`.

## Decisiones clave y justificación
Ver `PRINCIPIOS_DISENO.md` (se completa con código real conforme se implementa).

1. **Paquetes por módulo** → bajo acoplamiento, fácil de ubicar código.
2. **Tabla `deporte` en vez de enum** → nuevos deportes sin recompilar (abierto/cerrado).
3. **`EXCLUDE` en PostgreSQL** para reservas → la integridad no depende del código ni del frontend.
4. **Rol desde la base de datos** → un usuario no puede auto-asignarse roles por claims.
5. **`PasarelaPago` (interfaz)** con implementación manual → única abstracción justificada (YAGNI en el resto).
