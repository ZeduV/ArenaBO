import { useState } from 'react';
import { Text, View } from 'react-native';
import { Badge, Body, Button, Card, Chip, ChipRow, Empty, ErrorView, estadoTone, Input, Loading, Row } from '@/components/ui';
import { WithComplejo } from '@/components/WithComplejo';
import { useAsync } from '@/hooks/useAsync';
import { pagoService } from '@/services/pagoService';
import { colors } from '@/theme';
import type { Complejo, Pago } from '@/types';
import { confirmDialog, notify } from '@/utils/dialog';
import { dateTime, errorMessage, money } from '@/utils/format';

const METODOS = ['EFECTIVO', 'QR', 'TRANSFERENCIA'];

function Lista({ c }: { c: Complejo }) {
  const res = useAsync(() => pagoService.delComplejo(c.id), [c.id]);
  const [abierto, setAbierto] = useState<number | null>(null);
  const [metodo, setMetodo] = useState('EFECTIVO');
  const [referencia, setReferencia] = useState('');
  const [busy, setBusy] = useState(false);

  const ejecutar = async (fn: () => Promise<Pago>, ok: string) => {
    setBusy(true);
    try {
      await fn();
      notify('Pago actualizado', ok);
      setAbierto(null);
      setReferencia('');
      await res.reload();
    } catch (e) {
      notify('No se pudo actualizar', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };
  const rechazar = async (p: Pago) => {
    if (await confirmDialog('Rechazar pago', `¿Rechazar el pago de ${money(p.monto)}?`, 'Rechazar')) await ejecutar(() => pagoService.rechazar(p.id), 'Pago rechazado.');
  };
  const reembolsar = async (p: Pago) => {
    if (await confirmDialog('Reembolsar pago', `¿Reembolsar ${money(p.monto)}?`, 'Reembolsar')) await ejecutar(() => pagoService.reembolsar(p.id), 'Pago reembolsado.');
  };

  if (res.loading && !res.data) return <Loading />;
  if (res.error) return <ErrorView message={res.error} onRetry={res.reload} />;
  if ((res.data ?? []).length === 0) return <Empty title="Sin pagos" hint="Aún no hay pagos registrados." />;
  return (
    <>
      {(res.data ?? []).map((p) => (
        <Card key={p.id}>
          <Row>
            <View style={{ flex: 1 }}>
              <Text style={{ color: colors.text, fontWeight: '800' }}>Reserva #{p.reservaId}</Text>
              <Body muted>{dateTime(p.creadoEn.slice(0, 19))}</Body>
            </View>
            <Badge label={p.estado} tone={estadoTone(p.estado)} />
          </Row>
          <Body style={{ color: colors.primary, fontWeight: '800' }}>{money(p.monto)}</Body>
          {p.metodo ? <Body muted>{p.metodo}{p.referencia ? ` · ref ${p.referencia}` : ''}</Body> : null}
          {abierto === p.id ? (
            <View style={{ marginTop: 8 }}>
              <ChipRow>
                {METODOS.map((m) => <Chip key={m} label={m} selected={metodo === m} onPress={() => setMetodo(m)} />)}
              </ChipRow>
              <Input label="Referencia (opcional)" value={referencia} onChangeText={setReferencia} />
              <Button small title="Confirmar cobro" loading={busy} onPress={() => ejecutar(() => pagoService.confirmar(p.id, metodo, referencia.trim()), 'Pago confirmado.')} />
              <Button small title="Cancelar" variant="ghost" onPress={() => setAbierto(null)} />
            </View>
          ) : (
            <Row style={{ marginTop: 8 }}>
              {p.estado === 'PENDIENTE' ? (
                <>
                  <Button small title="Confirmar" onPress={() => setAbierto(p.id)} />
                  <Button small title="Rechazar" variant="danger" disabled={busy} onPress={() => rechazar(p)} />
                </>
              ) : null}
              {p.estado === 'PAGADO' ? <Button small title="Reembolsar" variant="secondary" disabled={busy} onPress={() => reembolsar(p)} /> : null}
            </Row>
          )}
        </Card>
      ))}
    </>
  );
}

export default function AdminPagos() {
  return <WithComplejo title="Pagos">{(c) => <Lista key={c.id} c={c} />}</WithComplejo>;
}

