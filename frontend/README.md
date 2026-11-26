# ArenaBO – Frontend (Expo + React Native + TypeScript)

App móvil para reservar canchas. Navegación con Expo Router y tabs distintas por rol
(`CLIENTE`, `ADMIN_COMPLEJO`, `SUPERADMIN`). El rol sale de `GET /api/perfiles/me`.
Supabase se usa **solo para Auth** (clave publicable; nunca `service_role`). Todos los datos vienen del backend
(contrato en `../docs/API.md`). El control de acceso visual no sustituye al del backend.

## Requisitos
- Node.js 20+ y npm
- Backend de ArenaBO corriendo (por defecto `http://localhost:8080`)
- App **Expo Go** en el móvil, o un emulador Android/iOS

## Pasos (Windows / macOS / Linux)
```bash
cd frontend
npm install
```
Windows (PowerShell): `Copy-Item .env.example .env` · macOS/Linux: `cp .env.example .env`

Edita `.env`:
| Variable | Descripción |
|---|---|
| `EXPO_PUBLIC_SUPABASE_URL` | URL del proyecto Supabase |
| `EXPO_PUBLIC_SUPABASE_PUBLISHABLE_KEY` | clave publicable de Supabase |
| `EXPO_PUBLIC_API_URL` | URL del backend. Emulador Android: `http://10.0.2.2:8080`; móvil físico: IP LAN de tu PC |

Iniciar: `npx expo start` y escanear el QR con Expo Go (o pulsar `a` / `i` para emulador; `i` solo macOS).
Reinicia con `npx expo start -c` si cambias el `.env`.

Verificar tipos: `npx tsc --noEmit`.

## Estructura
- `app/` rutas: `(auth)`, `(cliente)`, `(admin)`, `(superadmin)`
- `src/components` UI propia (sin librerías de UI), calendario y franjas
- `src/services` apiClient, authService, complejoService, reservaService, pagoService, adminService, superadminService
- `src/hooks`, `src/types`, `src/utils`, `src/theme`

## Notas
- Para obtener rol administrador o superadmin: un SUPERADMIN cambia roles; el primer SUPERADMIN se asigna por SQL en el servidor.
- Si el registro requiere confirmación por correo en Supabase, confirma el email y luego inicia sesión; el perfil se crea en el primer login.
