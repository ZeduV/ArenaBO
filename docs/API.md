# API REST de ArenaBO (contrato)

Base: `http://localhost:8080` (variable `EXPO_PUBLIC_API_URL` en el frontend).
Autenticación: cabecera `Authorization: Bearer <access_token de Supabase Auth>`.
Fechas: `yyyy-MM-dd`; hora `HH:mm`; fecha-hora local de Bolivia `yyyy-MM-ddTHH:mm:ss` (sin zona). Montos en BOB (número).
Roles: `CLIENTE`, `ADMIN_COMPLEJO`, `SUPERADMIN`. Estados reserva: `PENDIENTE|CONFIRMADA|CANCELADA|FINALIZADA`. Estados pago: `PENDIENTE|PAGADO|RECHAZADO|REEMBOLSADO`. Estados complejo: `PENDIENTE|APROBADO|SUSPENDIDO`.

## Errores (todas las respuestas no 2xx)
`{ "status": 409, "error": "CONFLICTO", "mensaje": "...", "campos": { "campo": "mensaje" } | null, "timestamp": "..." }`
Códigos: 400 validación, 401 sin token, 403 sin permiso, 404, 409 conflicto (horario ocupado), 422 regla de negocio.

## Objetos
- Perfil: `{id, nombre, telefono, email, rol}`
- Deporte: `{id, nombre, activo}`
- Complejo: `{id, nombre, descripcion, direccion, ciudad, latitud, longitud, horaApertura, horaCierre, estado, administradorId, fotos:[url], precioDesde, deportes:[nombre]}`
- Cancha: `{id, complejoId, nombre, deporteId, deporte, precioHora, descripcion, fotos:[url], activa}`
- Disponibilidad: `{canchaId, fecha, franjas:[{horaInicio, horaFin, disponible, motivo}]}` (franjas de 1 hora)
- Reserva: `{id, canchaId, canchaNombre, complejoId, complejoNombre, clienteId, contactoNombre, contactoTelefono, inicio, fin, monto, estado, estadoPago, creadaEn}`
- Pago: `{id, reservaId, monto, estado, metodo, referencia, creadoEn, actualizadoEn}`
- EstadisticasComplejo: `{totalReservas, ingresos, porcentajeOcupacion, reservasPorFecha:[{fecha,cantidad}], canchasMasSolicitadas:[{canchaId,nombre,reservas}]}` (query `desde`,`hasta`)
- EstadisticasGenerales: `{usuariosRegistrados, complejosActivos, totalReservas, reservasUltimos7Dias, ingresosRegistrados}`

## Endpoints
### Públicos (GET sin token)
- `GET /api/deportes`
- `GET /api/complejos?ciudad&deporteId&precioMin&precioMax&texto&fecha&hora` → `Complejo[]` (solo APROBADOS; `fecha`+`hora` filtra por disponibilidad)
- `GET /api/complejos/{id}` → Complejo
- `GET /api/complejos/{id}/canchas` → `Cancha[]` (activas)
- `GET /api/canchas/{id}` → Cancha
- `GET /api/canchas/{id}/disponibilidad?fecha=yyyy-MM-dd` → Disponibilidad

### Perfil (token)
- `POST /api/perfiles/me` body `{nombre, telefono}` → crea perfil CLIENTE si no existe (llamar tras registrarse/primer login). Idempotente.
- `GET /api/perfiles/me`, `PUT /api/perfiles/me` body `{nombre, telefono}`

### Cliente
- `POST /api/reservas` body `{canchaId, inicio, horas}` (horas 1–4) → Reserva (201)
- `GET /api/reservas/mis` → `Reserva[]`
- `POST /api/reservas/{id}/cancelar` → Reserva
- `GET /api/pagos/mis` → `Pago[]`

### Administrador de complejo (también SUPERADMIN)
- `GET /api/admin/complejos` → complejos asignados
- `PUT /api/admin/complejos/{id}` body `{nombre, descripcion, direccion, ciudad, latitud, longitud, horaApertura, horaCierre, fotos}`
- `GET /api/admin/complejos/{id}/canchas` (incluye inactivas)
- `POST /api/admin/complejos/{id}/canchas` body `{nombre, deporteId, precioHora, descripcion, fotos}`
- `PUT /api/admin/canchas/{id}` mismo body; `DELETE /api/admin/canchas/{id}` desactiva (204)
- `POST /api/admin/canchas/{id}/bloqueos` body `{inicio, fin, motivo}` (201); `GET /api/admin/canchas/{id}/bloqueos`; `DELETE /api/admin/bloqueos/{id}`
- `GET /api/admin/complejos/{id}/reservas?fecha` → `Reserva[]`
- `POST /api/admin/reservas` body `{canchaId, inicio, horas, contactoNombre, contactoTelefono}` → Reserva (reserva manual, 201)
- `POST /api/admin/reservas/{id}/confirmar|cancelar|finalizar` → Reserva
- `GET /api/admin/complejos/{id}/pagos` → `Pago[]`
- `POST /api/admin/pagos/{id}/confirmar` body `{metodo, referencia}`; `POST /api/admin/pagos/{id}/rechazar`; `POST /api/admin/pagos/{id}/reembolsar` → Pago
- `GET /api/admin/complejos/{id}/estadisticas?desde&hasta`

### Superadministrador
- `GET /api/superadmin/complejos` (todos); `POST /api/superadmin/complejos` body `{nombre, descripcion, direccion, ciudad, latitud, longitud, horaApertura, horaCierre, administradorId}`
- `POST /api/superadmin/complejos/{id}/aprobar|suspender`
- `PUT /api/superadmin/complejos/{id}/administrador` body `{administradorId}`
- `GET /api/superadmin/usuarios?rol`; `PUT /api/superadmin/usuarios/{id}/rol` body `{rol}` (solo `CLIENTE`|`ADMIN_COMPLEJO`; `SUPERADMIN` se asigna solo por SQL en servidor)
- `GET /api/superadmin/reservas`
- `GET /api/superadmin/estadisticas`
- `POST /api/superadmin/deportes` body `{nombre}`; `PUT /api/superadmin/deportes/{id}` body `{nombre, activo}`
