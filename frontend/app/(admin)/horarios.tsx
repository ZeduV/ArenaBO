import { useEffect, useState } from 'react';
import { Body, Button, Card, Chip, ChipRow, Empty, ErrorView, H2, Input, Loading, Row } from '@/components/ui';
import { WithComplejo } from '@/components/WithComplejo';
import { useAdminComplejo } from '@/hooks/useAdminComplejo';
import { useAsync } from '@/hooks/useAsync';
import { adminService } from '@/services/adminService';
import type { Complejo } from '@/types';
import { confirmDialog, notify } from '@/utils/dialog';
import { dateTime, errorMessage, isDate, isTime, today } from '@/utils/format';

function Horario({ c }: { c: Complejo }) {
  const { reload } = useAdminComplejo();
  const [apertura, setApertura] = useState(c.horaApertura.slice(0, 5));
  const [cierre, setCierre] = useState(c.horaCierre.slice(0, 5));
  const [busy, setBusy] = useState(false);
  const guardar = async () => {
    if (!isTime(apertura) || !isTime(cierre)) return notify('Horario inválido', 'Usa HH:mm.');
    setBusy(true);
    try {
      await adminService.actualizarComplejo(c.id, {
        nombre: c.nombre,
        descripcion: c.descripcion ?? '',
        direccion: c.direccion ?? '',
        ciudad: c.ciudad ?? '',
        latitud: c.latitud,
        longitud: c.longitud,
        horaApertura: apertura,
        horaCierre: cierre,
        fotos: c.fotos,
      });
      notify('Horario actualizado');
      await reload();
    } catch (e) {
      notify('No se pudo guardar', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };
  return (
    <Card>
      <H2>Horario de atención</H2>
      <Row>
        <Input label="Apertura" value={apertura} onChangeText={setApertura} placeholder="08:00" />
        <Input label="Cierre" value={cierre} onChangeText={setCierre} placeholder="23:00" />
      </Row>
      <Button title="Guardar horario" onPress={guardar} loading={busy} />
    </Card>
  );
}

function Bloqueos({ c }: { c: Complejo }) {
  const canchas = useAsync(() => adminService.canchas(c.id), [c.id]);
  const [canchaId, setCanchaId] = useState<number | null>(null);
  useEffect(() => {
    if (canchas.data?.length && !canchas.data.some((k) => k.id === canchaId)) setCanchaId(canchas.data[0].id);
  }, [canchas.data, canchaId]);
  const bloqueos = useAsync(() => adminService.bloqueos(canchaId as number), [canchaId], canchaId !== null);
  const [fecha, setFecha] = useState(today());
  const [desde, setDesde] = useState('08:00');
  const [hasta, setHasta] = useState('10:00');
  const [motivo, setMotivo] = useState('Mantenimiento');
  const [busy, setBusy] = useState(false);

  const crear = async () => {
    if (canchaId === null) return;
    if (!isDate(fecha) || !isTime(desde) || !isTime(hasta)) return notify('Datos inválidos', 'Fecha AAAA-MM-DD y horas HH:mm.');
    if (hasta <= desde) return notify('Rango inválido', 'La hora fin debe ser posterior al inicio.');
    setBusy(true);
    try {
      await adminService.crearBloqueo(canchaId, `${fecha}T${desde}:00`, `${fecha}T${hasta}:00`, motivo.trim());
      notify('Bloqueo creado', 'El horario quedó bloqueado.');
      await bloqueos.reload();
    } catch (e) {
      notify('No se pudo bloquear', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };
  const eliminar = async (id: number) => {
    if (!(await confirmDialog('Eliminar bloqueo', '¿Liberar este horario?', 'Eliminar'))) return;
    try {
      await adminService.eliminarBloqueo(id);
      await bloqueos.reload();
    } catch (e) {
      notify('No se pudo eliminar', errorMessage(e));
    }
  };

  if (canchas.loading && !canchas.data) return <Loading />;
  if (canchas.error) return <ErrorView message={canchas.error} onRetry={canchas.reload} />;
  if ((canchas.data ?? []).length === 0) return <Empty title="Sin canchas" hint="Crea canchas para poder bloquear horarios." />;
  return (
    <>
      <H2>Bloqueos por mantenimiento</H2>
      <ChipRow>
        {(canchas.data ?? []).map((k) => (
          <Chip key={k.id} label={k.nombre} selected={k.id === canchaId} onPress={() => setCanchaId(k.id)} />
        ))}
      </ChipRow>
      <Card>
        <Input label="Fecha (AAAA-MM-DD)" value={fecha} onChangeText={setFecha} />
        <Row>
          <Input label="Desde" value={desde} onChangeText={setDesde} />
          <Input label="Hasta" value={hasta} onChangeText={setHasta} />
        </Row>
        <Input label="Motivo" value={motivo} onChangeText={setMotivo} autoCapitalize="sentences" />
        <Button title="Bloquear horario" onPress={crear} loading={busy} />
      </Card>
      {bloqueos.loading && !bloqueos.data ? (
        <Loading />
      ) : bloqueos.error ? (
        <ErrorView message={bloqueos.error} onRetry={bloqueos.reload} />
      ) : (bloqueos.data ?? []).length === 0 ? (
        <Body muted>No hay bloqueos para esta cancha.</Body>
      ) : (
        (bloqueos.data ?? []).map((b) => (
          <Card key={b.id}>
            <Body>{dateTime(b.inicio)} → {dateTime(b.fin)}</Body>
            <Body muted>{b.motivo ?? 'Sin motivo'}</Body>
            <Button small title="Eliminar" variant="danger" onPress={() => eliminar(b.id)} />
          </Card>
        ))
      )}
    </>
  );
}

export default function Horarios() {
  return (
    <WithComplejo title="Horarios">
      {(c) => (
        <>
          <Horario key={`h${c.id}`} c={c} />
          <Bloqueos key={`b${c.id}`} c={c} />
        </>
      )}
    </WithComplejo>
  );
}

