# ArenaBO

Búsqueda, reserva y administración de espacios deportivos en Bolivia (Santa Cruz de la Sierra primero).

| Capa | Tecnología |
|---|---|
| App móvil | React Native, Expo, TypeScript, Expo Router (`frontend/`) |
| API | Java 17+, Spring Boot, Spring Security, Maven (`backend/`) |
| Datos/Auth | Supabase (PostgreSQL, Auth, RLS, Storage) (`supabase/`) |

## Requisitos
- JDK 17 o superior (Windows, Linux o macOS). Maven se usa mediante `mvnw`.
- Node.js 20+ y npm.
- Proyecto de Supabase.

## Configuración (variables de entorno)
Nunca se suben credenciales. Se documentará `.env.example` en cada directorio al crear el backend y el frontend.

## Documentación
- [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md)
- `docs/PRINCIPIOS_DISENO.md` (se crea al implementar el código)

## Estado
Fase 1 (análisis y arquitectura) en curso. Pendiente: inspección del esquema de Supabase (`supabase/inspect_schema.sql`).
