import { useEffect, useState } from 'react';
import { Text, View } from 'react-native';
import { Badge, Body, Button, Card, Chip, ChipRow, Empty, ErrorView, estadoTone, H2, Input, Loading, Row } from '@/components/ui';
import { WithComplejo } from '@/components/WithComplejo';
import { useAsync } from '@/hooks/useAsync';
import { adminService } from '@/services/adminService';
import { colors } from '@/theme';
import type { Complejo, Reserva } from '@/types';
import { confirmDialog, notify } from '@/utils/dialog';
import { addDays, dateTime, errorMessage, isDate, isTime, money, timeOf, today } from '@/utils/format';

function ManualForm({ c, fecha, onDone }: { c: Complejo; fecha: string; onDone: () => void }) {
  const canchas = useAsync(() => adminService.canchas(c.id), [c.id]);
  const [canchaId, setCanchaId] = useState<number | null>(null);
  const [f, setF] = useState(fecha);
  const [hora, setHora] = useState('18:00');
  const [horas, setHoras] = useState(1);
  const [nombre, setNombre] = useState('');
  const [tel, setTel] = useState('');
  const [busy, setBusy] = useState(false);
  useEffect(() => setF(fecha), [fecha]);

  const crear = async () => {
    if (canchaId === null) return notify('Elige una cancha');
    if (!isDate(f) || !isTime(hora)) return notify('Fecha u hora inválida');
    if (!nombre.trim()) return notify('Falta el nombre del cliente');
    setBusy(true);
    try {
      await adminService.reservaManual({ canchaId, inicio: `${f}T${hora}:00`, horas, contactoNombre: nombre.trim(), contactoTelefono: tel.trim() });
      notify('Reserva creada', 'La reserva manual fue registrada.');
      onDone();
    } catch (e) {
      notify('No se pudo crear', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };
  return (
    <Card>
      <H2>Reserva manual</H2>
      {canchas.loading ? <Loading /> : null}
      <ChipRow>
        {(canchas.data ?? []).filter((k) => k.activa).map((k) => (
          <Chip key={k.id} label={k.nombre} selected={k.id === canchaId} onPress={() => setCanchaId(k.id)} />
        ))}
      </ChipRow>
      <Input label="Fecha (AAAA-MM-DD)" value={f} onChangeText={setF} />
      <Input label="Hora inicio (HH:mm)" value={hora} onChangeText={setHora} />
      <ChipRow>
        {[1, 2, 3, 4].map((n) => <Chip key={n} label={`${n} h`} selected={horas === n} onPress={() => setHoras(n)} />)}
      </ChipRow>
      <Input label="Nombre del cliente" value={nombre} onChangeText={setNombre} autoCapitalize="words" />
      <Input label="Teléfono" value={tel} onChangeText={setTel} keyboardType="phone-pad" />
      <Button title="Crear reserva" onPress={crear} loading={busy} />
    </Card>
  );
}

function Lista({ c }: { c: Complejo }) {
  const [fecha, setFecha] = useState(today());
  const [nueva, setNueva] = useState(false);
  const res = useAsync(() => adminService.reservas(c.id, fecha), [c.id, fecha]);
  const [busyId, setBusyId] = useState<number | null>(null);

  const accion = async (r: Reserva, tipo: 'confirmar' | 'cancelar' | 'finalizar') => {
    if (tipo === 'cancelar' && !(await confirmDialog('Cancelar reserva', `¿Cancelar la reserva de ${r.contactoNombre ?? 'cliente'}?`, 'Cancelar reserva'))) return;
    setBusyId(r.id);
    try {
      if (tipo === 'confirmar') await adminService.confirmarReserva(r.id);
      else if (tipo === 'cancelar') await adminService.cancelarReserva(r.id);
      else await adminService.finalizarReserva(r.id);
      notify('Reserva actualizada', `Reserva ${tipo === 'confirmar' ? 'confirmada' : tipo === 'cancelar' ? 'cancelada' : 'finalizada'}.`);
      await res.reload();
    } catch (e) {
      notify('No se pudo actualizar', errorMessage(e));
    } finally {
      setBusyId(null);
    }
  };

  return (
    <>
      <Row style={{ marginBottom: 8 }}>
        <Button small title="‹" variant="secondary" onPress={() => setFecha(addDays(fecha, -1))} />
        <Text style={{ color: colors.text, fontWeight: '700', flex: 1, textAlign: 'center' }}>{fecha}</Text>
        <Button small title="›" variant="secondary" onPress={() => setFecha(addDays(fecha, 1))} />
        <Button small title="Hoy" variant="ghost" onPress={() => setFecha(today())} />
      </Row>
      <Button title={nueva ? 'Cerrar reserva manual' : '+ Reserva manual'} variant={nueva ? 'ghost' : 'primary'} onPress={() => setNueva((v) => !v)} />
      {nueva ? <ManualForm c={c} fecha={fecha} onDone={() => { setNueva(false); void res.reload(); }} /> : null}
      {res.loading && !res.data ? (
        <Loading />
      ) : res.error ? (
        <ErrorView message={res.error} onRetry={res.reload} />
      ) : (res.data ?? []).length === 0 ? (
        <Empty title="Sin reservas" hint="No hay reservas para esta fecha." />
      ) : (
        (res.data ?? []).map((r) => (
          <Card key={r.id}>
            <Row>
              <View style={{ flex: 1 }}>
                <Text style={{ color: colors.text, fontWeight: '800' }}>{r.canchaNombre}</Text>
                <Body muted>{dateTime(r.inicio)} → {timeOf(r.fin)}</Body>
              </View>
              <Badge label={r.estado} tone={estadoTone(r.estado)} />
            </Row>
            <Body>👤 {r.contactoNombre ?? 'Cliente app'} {r.contactoTelefono ? `· ${r.contactoTelefono}` : ''}</Body>
            <Row style={{ marginTop: 4 }}>
              <Body style={{ color: colors.primary, fontWeight: '800' }}>{money(r.monto)}</Body>
              {r.estadoPago ? <Badge label={`Pago: ${r.estadoPago}`} tone={estadoTone(r.estadoPago)} /> : null}
            </Row>
            <Row style={{ marginTop: 8 }}>
              {r.estado === 'PENDIENTE' ? <Button small title="Confirmar" disabled={busyId === r.id} onPress={() => accion(r, 'confirmar')} /> : null}
              {r.estado === 'CONFIRMADA' ? <Button small title="Finalizar" variant="secondary" disabled={busyId === r.id} onPress={() => accion(r, 'finalizar')} /> : null}
              {r.estado === 'PENDIENTE' || r.estado === 'CONFIRMADA' ? <Button small title="Cancelar" variant="danger" disabled={busyId === r.id} onPress={() => accion(r, 'cancelar')} /> : null}
            </Row>
          </Card>
        ))
      )}
    </>
  );
}

export default function AdminReservas() {
  return <WithComplejo title="Reservas">{(c) => <Lista key={c.id} c={c} />}</WithComplejo>;
}

