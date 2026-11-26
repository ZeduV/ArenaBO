-- ArenaBO: inspección de solo lectura del esquema. Ejecutar en Supabase > SQL Editor.
-- Pega cada resultado de vuelta en el chat (o exporta como CSV).

-- 1) Tablas y columnas (todos los esquemas de usuario)
select table_schema, table_name, column_name, data_type, is_nullable, column_default
from information_schema.columns
where table_schema not in ('pg_catalog','information_schema','auth','storage','realtime','vault','extensions','graphql','graphql_public','pgbouncer','supabase_functions','net','pgsodium','pgsodium_masks','supabase_migrations')
order by table_schema, table_name, ordinal_position;

-- 2) Claves primarias, únicas y foráneas
select tc.table_schema, tc.table_name, tc.constraint_type, tc.constraint_name,
       kcu.column_name, ccu.table_schema as ref_schema, ccu.table_name as ref_table, ccu.column_name as ref_column
from information_schema.table_constraints tc
left join information_schema.key_column_usage kcu
  on tc.constraint_name = kcu.constraint_name and tc.table_schema = kcu.table_schema
left join information_schema.constraint_column_usage ccu
  on tc.constraint_name = ccu.constraint_name and tc.constraint_type = 'FOREIGN KEY'
where tc.table_schema not in ('pg_catalog','information_schema','auth','storage','realtime','vault','extensions')
order by tc.table_schema, tc.table_name, tc.constraint_type;

-- 3) Políticas RLS
select schemaname, tablename, policyname, permissive, roles, cmd, qual, with_check
from pg_policies order by schemaname, tablename;

-- 4) Estado de RLS por tabla
select n.nspname as schema, c.relname as tabla, c.relrowsecurity as rls_activo
from pg_class c join pg_namespace n on n.oid = c.relnamespace
where c.relkind = 'r' and n.nspname not in ('pg_catalog','information_schema','auth','storage','realtime','vault','extensions')
order by 1, 2;

-- 5) Cantidad de filas existentes (para evaluar impacto de migraciones)
select schemaname, relname, n_live_tup from pg_stat_user_tables order by 1, 2;
