import { Text, View } from 'react-native';
import { Badge, Body, Button, Card, Empty, ErrorView, estadoTone, Loading, Row, Screen } from '@/components/ui';
import { useAction, useAsync } from '@/hooks/useAsync';
import { pagoService } from '@/services/pagoService';
import { reservaService } from '@/services/reservaService';
import { colors } from '@/theme';
import { confirmDialog, notify } from '@/utils/dialog';
import { dateTime, errorMessage, money, timeOf } from '@/utils/format';

export default function MisReservas() {
  const res = useAsync(() => reservaService.mis(), []);
  const pagos = useAsync(() => pagoService.mis(), []);
  const { busy, run } = useAction();
  const pagoDe = (id: number) => (pagos.data ?? []).find((p) => p.reservaId === id);
  const lista = [...(res.data ?? [])].sort((a, b) => b.inicio.localeCompare(a.inicio));

  const cancelar = async (id: number) => {
    if (!(await confirmDialog('Cancelar reserva', '¿Seguro que quieres cancelar esta reserva?', 'Cancelar reserva'))) return;
    await run(async () => {
      try {
        await reservaService.cancelar(id);
        notify('Reserva cancelada', 'Tu reserva fue cancelada.');
        await Promise.all([res.reload(), pagos.reload()]);
      } catch (e) {
        notify('No se pudo cancelar', errorMessage(e));
      }
    });
  };

  return (
    <Screen title="Mis reservas" onRefresh={() => { void res.reload(); void pagos.reload(); }} refreshing={res.loading}>
      {res.loading && !res.data ? (
        <Loading />
      ) : res.error ? (
        <ErrorView message={res.error} onRetry={res.reload} />
      ) : lista.length === 0 ? (
        <Empty title="Aún no tienes reservas" hint="Explora complejos y reserva tu primera cancha." />
      ) : (
        lista.map((r) => {
          const p = pagoDe(r.id);
          const estadoPago = p?.estado ?? r.estadoPago;
          return (
            <Card key={r.id}>
              <Row>
                <View style={{ flex: 1 }}>
                  <Text style={{ color: colors.text, fontWeight: '800', fontSize: 16 }}>{r.complejoNombre}</Text>
                  <Body muted>{r.canchaNombre}</Body>
                </View>
                <Badge label={r.estado} tone={estadoTone(r.estado)} />
              </Row>
              <Body>📅 {dateTime(r.inicio)} → {timeOf(r.fin)}</Body>
              <Row style={{ marginTop: 6 }}>
                <Body style={{ color: colors.primary, fontWeight: '800' }}>{money(r.monto)}</Body>
                {estadoPago ? <Badge label={`Pago: ${estadoPago}`} tone={estadoTone(estadoPago)} /> : null}
              </Row>
              {r.estado === 'PENDIENTE' || r.estado === 'CONFIRMADA' ? (
                <View style={{ marginTop: 10 }}>
                  <Button small title="Cancelar reserva" variant="danger" disabled={busy} onPress={() => cancelar(r.id)} />
                </View>
              ) : null}
            </Card>
          );
        })
      )}
    </Screen>
  );
}

