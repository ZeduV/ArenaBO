import { useRouter } from 'expo-router';
import { Badge, Body, Button, Card, ErrorView, H2, Loading, Row, Stat } from '@/components/ui';
import { WithComplejo } from '@/components/WithComplejo';
import { useAsync } from '@/hooks/useAsync';
import { adminService } from '@/services/adminService';
import { pagoService } from '@/services/pagoService';
import type { Complejo } from '@/types';
import { dateTime, money, today } from '@/utils/format';
import { View } from 'react-native';

function Dashboard({ c }: { c: Complejo }) {
  const router = useRouter();
  const reservas = useAsync(() => adminService.reservas(c.id, today()), [c.id]);
  const pagos = useAsync(() => pagoService.delComplejo(c.id), [c.id]);
  if ((reservas.loading && !reservas.data) || (pagos.loading && !pagos.data)) return <Loading />;
  if (reservas.error || pagos.error) return <ErrorView message={(reservas.error ?? pagos.error) as string} onRetry={() => { void reservas.reload(); void pagos.reload(); }} />;
  const hoy = (reservas.data ?? []).filter((r) => r.estado !== 'CANCELADA');
  const pendientes = (reservas.data ?? []).filter((r) => r.estado === 'PENDIENTE');
  const pagosPend = (pagos.data ?? []).filter((p) => p.estado === 'PENDIENTE');
  const ingresos = (pagos.data ?? []).filter((p) => p.estado === 'PAGADO').reduce((a, p) => a + p.monto, 0);
  return (
    <>
      <Row style={{ marginBottom: 12 }}>
        <Badge label={c.estado} tone={c.estado === 'APROBADO' ? 'ok' : c.estado === 'PENDIENTE' ? 'warn' : 'bad'} />
        <Body muted>{c.ciudad}</Body>
      </Row>
      <Row style={{ marginBottom: 12 }}>
        <Stat label="Reservas hoy" value={hoy.length} />
        <Stat label="Pendientes de confirmar" value={pendientes.length} />
        <Stat label="Pagos pendientes" value={pagosPend.length} />
        <Stat label="Ingresos cobrados" value={money(ingresos)} />
      </Row>
      <H2>Próximas de hoy</H2>
      {hoy.length === 0 ? (
        <Body muted>No hay reservas para hoy.</Body>
      ) : (
        hoy.slice(0, 5).map((r) => (
          <Card key={r.id}>
            <Body>{r.canchaNombre} · {dateTime(r.inicio)}</Body>
            <Body muted>{r.contactoNombre ?? 'Cliente'} · {r.estado}</Body>
          </Card>
        ))
      )}
      <View style={{ height: 8 }} />
      <Button title="Gestionar reservas" onPress={() => router.push('/(admin)/reservas')} />
      <Button title="Gestionar pagos" variant="secondary" onPress={() => router.push('/(admin)/pagos')} />
    </>
  );
}

export default function AdminInicio() {
  return <WithComplejo title="Panel">{(c) => <Dashboard c={c} />}</WithComplejo>;
}

