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
- [docs/PRINCIPIOS_DISENO.md](docs/PRINCIPIOS_DISENO.md)

## Estado
Backend (Spring Boot) y frontend (Expo) implementados; typecheck del frontend y 22 tests del backend en verde. Pendiente: validar contra el esquema real de Supabase y probar de extremo a extremo.

## Ejecutar
- Backend: `cd backend && ./mvnw spring-boot:run` (en Windows `mvnw.cmd`); tests: `./mvnw test` (requiere JDK 17 y las variables de `backend/.env.example`).
- Frontend: `cd frontend && npm install && npm start` (variables en `frontend/.env.example`).
