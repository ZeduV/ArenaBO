import { useRouter } from 'expo-router';
import { Badge, Body, Button, Card, ErrorView, estadoTone, H2, Loading, Row, Screen, Stat } from '@/components/ui';
import { useAsync } from '@/hooks/useAsync';
import { superadminService } from '@/services/superadminService';
import { money } from '@/utils/format';

export default function SuperInicio() {
  const router = useRouter();
  const st = useAsync(() => superadminService.estadisticas(), []);
  const cx = useAsync(() => superadminService.complejos(), []);
  const reload = () => { void st.reload(); void cx.reload(); };
  const pendientes = (cx.data ?? []).filter((c) => c.estado === 'PENDIENTE');

  return (
    <Screen title="Panel general" subtitle="Superadministración" onRefresh={reload} refreshing={st.loading}>
      {st.loading && !st.data ? (
        <Loading />
      ) : st.error ? (
        <ErrorView message={st.error} onRetry={reload} />
      ) : st.data ? (
        <Row style={{ marginBottom: 12 }}>
          <Stat label="Usuarios" value={st.data.usuariosRegistrados} />
          <Stat label="Complejos activos" value={st.data.complejosActivos} />
          <Stat label="Reservas totales" value={st.data.totalReservas} />
          <Stat label="Últimos 7 días" value={st.data.reservasUltimos7Dias} />
          <Stat label="Ingresos registrados" value={money(st.data.ingresosRegistrados)} />
        </Row>
      ) : null}
      <H2>Complejos pendientes de aprobación</H2>
      {pendientes.length === 0 ? (
        <Body muted>No hay complejos pendientes.</Body>
      ) : (
        pendientes.map((c) => (
          <Card key={c.id}>
            <Row>
              <Body>{c.nombre} · {c.ciudad}</Body>
              <Badge label={c.estado} tone={estadoTone(c.estado)} />
            </Row>
          </Card>
        ))
      )}
      <Button title="Gestionar complejos" onPress={() => router.push('/(superadmin)/complejos')} />
    </Screen>
  );
}

