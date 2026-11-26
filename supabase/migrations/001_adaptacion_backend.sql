-- ArenaBO: migración ADITIVA para que el backend funcione sobre el esquema original.
-- No elimina ni renombra tablas/columnas. Solo agrega lo que falta y relaja 3 restricciones NOT NULL
-- (reservas.usuarioid, pagos.metodo) que impedían reservas manuales y pagos pendientes.
-- Idempotente: se puede ejecutar más de una vez. Las tablas están vacías al momento de escribirla.

begin;

-- 1) Catálogo de deportes (tabla nueva, extensible por datos)
create table if not exists public.deporte (
  id     integer generated always as identity primary key,
  nombre text    not null unique,
  activo boolean not null default true
);
insert into public.deporte (nombre) values
  ('Fútbol'), ('Fútbol sala'), ('Básquetbol'), ('Vóleibol'), ('Pádel'), ('Tenis'), ('Racquetball')
on conflict (nombre) do nothing;

-- 2) complejo: datos de búsqueda, horario y estado de aprobación
alter table public.complejo
  add column if not exists descripcion    text,
  add column if not exists ciudad         text             not null default 'Santa Cruz de la Sierra',
  add column if not exists latitud        double precision,
  add column if not exists longitud       double precision,
  add column if not exists hora_apertura  time             not null default '08:00',
  add column if not exists hora_cierre    time             not null default '23:00',
  add column if not exists estado         text             not null default 'PENDIENTE';
do $$ begin
  alter table public.complejo add constraint complejo_estado_valido
    check (estado in ('PENDIENTE','APROBADO','SUSPENDIDO'));
exception when duplicate_object then null; end $$;
do $$ begin
  alter table public.complejo add constraint complejo_horario_valido check (hora_apertura < hora_cierre);
exception when duplicate_object then null; end $$;

create table if not exists public.complejo_foto (
  complejo_id integer not null references public.complejo(id) on delete cascade,
  url         text    not null
);

-- 3) cancha: deporte, descripción, estado activo y fotos
alter table public.cancha
  add column if not exists deporte_id  integer references public.deporte(id),
  add column if not exists descripcion text,
  add column if not exists activa      boolean not null default true;

create table if not exists public.cancha_foto (
  cancha_id integer not null references public.cancha(canchaid) on delete cascade,
  url       text    not null
);

-- 4) bloqueos de cancha (mantenimiento, etc.)
create table if not exists public.bloqueo_cancha (
  id        integer generated always as identity primary key,
  cancha_id integer     not null references public.cancha(canchaid) on delete cascade,
  inicio    timestamptz not null,
  fin       timestamptz not null,
  motivo    text,
  constraint bloqueo_horario_valido check (fin > inicio)
);

-- 5) reservas: complejo, contacto para reservas manuales y fecha de creación
alter table public.reservas
  add column if not exists complejo_id       integer     references public.complejo(id),
  add column if not exists contacto_nombre   text,
  add column if not exists contacto_telefono text,
  add column if not exists creada_en         timestamptz not null default now();
-- Reserva manual del administrador (cliente presencial sin cuenta): usuarioid puede ser nulo
alter table public.reservas alter column usuarioid drop not null;
do $$ begin
  alter table public.reservas add constraint reservas_cliente_o_contacto
    check (usuarioid is not null or contacto_nombre is not null);
exception when duplicate_object then null; end $$;

-- 6) pagos: estado, referencia, complejo, cliente y fecha de actualización
alter table public.pagos
  add column if not exists estado         text        not null default 'pendiente',
  add column if not exists referencia     text,
  add column if not exists complejo_id    integer     references public.complejo(id),
  add column if not exists cliente_id     uuid        references public.usuario(id),
  add column if not exists actualizado_en timestamptz not null default now();
-- Un pago pendiente aún no tiene método definido
alter table public.pagos alter column metodo drop not null;
do $$ begin
  alter table public.pagos add constraint pagos_estado_valido
    check (estado in ('pendiente','pagado','rechazado','reembolsado'));
exception when duplicate_object then null; end $$;

-- 7) usuario: teléfono y fecha de alta
alter table public.usuario
  add column if not exists telefono  text,
  add column if not exists creado_en timestamptz not null default now();

-- 8) RLS en las tablas nuevas (el backend usa el rol postgres, que no se ve afectado)
alter table public.deporte        enable row level security;
alter table public.complejo_foto  enable row level security;
alter table public.cancha_foto    enable row level security;
alter table public.bloqueo_cancha enable row level security;
do $$ begin
  create policy deporte_lectura       on public.deporte       for select using (true);
exception when duplicate_object then null; end $$;
do $$ begin
  create policy complejo_foto_lectura on public.complejo_foto for select using (true);
exception when duplicate_object then null; end $$;
do $$ begin
  create policy cancha_foto_lectura   on public.cancha_foto   for select using (true);
exception when duplicate_object then null; end $$;

commit;
