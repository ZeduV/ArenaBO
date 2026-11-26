# Principios de diseño — ArenaBO

Decisiones aplicadas en el código real del backend (`com.arenabo`).

1. **Paquetes por módulo** (`reserva`, `cancha`, `complejo`, `pago`, …). Cada módulo sigue `controller → service → repository → entity`, con `dto` en la frontera HTTP. Entre módulos solo se depende de servicios o interfaces, no de repositorios ajenos.
2. **Sin ciclos de dependencia:** `reserva → cancha → complejo → usuario`, `cancha → deporte`, `reserva → pago`.
3. **Abierto/cerrado por datos:** los deportes viven en la tabla `deporte`, no en un enum; agregar uno no requiere recompilar.
4. **Integridad en la base de datos:** el solapamiento de reservas se previene con una restricción `EXCLUDE` en PostgreSQL, sin depender del frontend ni del código.
5. **Autorización en el backend:** el rol se lee de la base de datos, nunca de claims del JWT. La verificación de pertenencia (un admin solo toca su complejo) vive en `security`.
6. **Una sola abstracción justificada:** `PasarelaPago`. Integrar una pasarela boliviana es crear una clase que la implemente (`PagoManual` es la actual) sin tocar `PagoService`. En el resto se aplica YAGNI.
7. **Errores uniformes:** excepciones de dominio (`ReglaNegocioException`, `ConflictoException`, `RecursoNoEncontradoException`, `AccesoDenegadoException`) traducidas por `GlobalExceptionHandler`.
8. **Secretos fuera del repositorio:** solo `.env.example`. El frontend usa únicamente la *anon key*; nunca la `service_role`.
