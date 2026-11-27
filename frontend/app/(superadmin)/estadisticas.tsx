import { Text, View } from 'react-native';
import { Badge, Body, Card, ErrorView, estadoTone, H2, Loading, Row, Screen, Stat } from '@/components/ui';
import { useAsync } from '@/hooks/useAsync';
import { superadminService } from '@/services/superadminService';
import { colors } from '@/theme';
import { dateTime, money } from '@/utils/format';

export default function SuperEstadisticas() {
  const st = useAsync(() => superadminService.estadisticas(), []);
  const rs = useAsync(() => superadminService.reservas(), []);
  const reload = () => { void st.reload(); void rs.reload(); };
  const recientes = [...(rs.data ?? [])].sort((a, b) => b.creadaEn.localeCompare(a.creadaEn)).slice(0, 20);
  return (
    <Screen title="Estadísticas" back onRefresh={reload} refreshing={st.loading}>
      {st.loading && !st.data ? (
        <Loading />
      ) : st.error ? (
        <ErrorView message={st.error} onRetry={reload} />
      ) : st.data ? (
        <Row style={{ marginBottom: 12 }}>
          <Stat label="Usuarios registrados" value={st.data.usuariosRegistrados} />
          <Stat label="Complejos activos" value={st.data.complejosActivos} />
          <Stat label="Reservas totales" value={st.data.totalReservas} />
          <Stat label="Reservas últimos 7 días" value={st.data.reservasUltimos7Dias} />
          <Stat label="Ingresos registrados" value={money(st.data.ingresosRegistrados)} />
        </Row>
      ) : null}
      <H2>Reservas recientes</H2>
      {rs.error ? <ErrorView message={rs.error} onRetry={rs.reload} /> : null}
      {recientes.map((r) => (
        <Card key={r.id}>
          <Row>
            <View style={{ flex: 1 }}>
              <Text style={{ color: colors.text, fontWeight: '700' }}>{r.complejoNombre} · {r.canchaNombre}</Text>
              <Body muted>{dateTime(r.inicio)} · {money(r.monto)}</Body>
            </View>
            <Badge label={r.estado} tone={estadoTone(r.estado)} />
          </Row>
        </Card>
      ))}
    </Screen>
  );
}

