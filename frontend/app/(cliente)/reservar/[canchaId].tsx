import { useLocalSearchParams, useRouter } from 'expo-router';
import { useEffect, useState } from 'react';
import { Calendar } from '@/components/Calendar';
import { SlotPicker } from '@/components/SlotPicker';
import { Body, Button, Card, Chip, ChipRow, Empty, ErrorView, H2, Loading, Row, Screen } from '@/components/ui';
import { useAsync } from '@/hooks/useAsync';
import { ApiError } from '@/services/apiClient';
import { complejoService } from '@/services/complejoService';
import { reservaService } from '@/services/reservaService';
import { colors } from '@/theme';
import { notify } from '@/utils/dialog';
import { errorMessage, hhmm, money, today } from '@/utils/format';

export default function Reservar() {
  const { canchaId } = useLocalSearchParams<{ canchaId: string }>();
  const cid = Number(canchaId);
  const router = useRouter();
  const [fecha, setFecha] = useState(today());
  const [inicio, setInicio] = useState<string | null>(null);
  const [horas, setHoras] = useState(1);
  const [busy, setBusy] = useState(false);

  const cancha = useAsync(() => complejoService.cancha(cid), [cid]);
  const disp = useAsync(() => complejoService.disponibilidad(cid, fecha), [cid, fecha]);

  useEffect(() => {
    setInicio(null);
  }, [fecha]);

  const franjas = disp.data?.franjas ?? [];
  const idx = inicio ? franjas.findIndex((f) => hhmm(f.horaInicio) === inicio) : -1;
  const rangoValido = (n: number) => idx >= 0 && Array.from({ length: n }, (_, k) => franjas[idx + k]).every((f) => f?.disponible);
  const valido = rangoValido(horas);
  const fin = idx >= 0 && franjas[idx + horas - 1] ? hhmm(franjas[idx + horas - 1].horaFin) : '';
  const total = (cancha.data?.precioHora ?? 0) * horas;

  const confirmar = async () => {
    if (!inicio || !valido) return;
    setBusy(true);
    try {
      await reservaService.crear(cid, `${fecha}T${inicio}:00`, horas);
      notify('¡Reserva creada!', 'Tu reserva quedó registrada. Puedes ver su estado y pago en "Mis reservas".');
      router.replace('/(cliente)/reservas');
    } catch (e) {
      notify(e instanceof ApiError && e.status === 409 ? 'Horario no disponible' : 'No se pudo reservar', errorMessage(e));
      setInicio(null);
      void disp.reload();
    } finally {
      setBusy(false);
    }
  };

  if (cancha.loading && !cancha.data) return <Screen title="Reservar" back><Loading /></Screen>;
  if (cancha.error || !cancha.data) return <Screen title="Reservar" back><ErrorView message={cancha.error ?? 'Cancha no encontrada'} onRetry={cancha.reload} /></Screen>;

  return (
    <Screen title="Reservar" subtitle={`${cancha.data.nombre} · ${money(cancha.data.precioHora)}/h`} back>
      <H2>1. Elige la fecha</H2>
      <Calendar value={fecha} onChange={setFecha} />
      <H2>2. Elige el horario</H2>
      {disp.loading ? (
        <Loading />
      ) : disp.error ? (
        <ErrorView message={disp.error} onRetry={disp.reload} />
      ) : franjas.length === 0 ? (
        <Empty title="Sin horarios" hint="No hay franjas para esta fecha." />
      ) : (
        <SlotPicker franjas={franjas} selected={inicio} onSelect={setInicio} horas={valido ? horas : 1} />
      )}
      {inicio ? (
        <>
          <H2>3. Duración</H2>
          <ChipRow>
            {[1, 2, 3, 4].map((n) => (
              <Chip key={n} label={`${n} h`} selected={horas === n} onPress={() => (rangoValido(n) ? setHoras(n) : notify('Horario no disponible', 'Las horas siguientes están ocupadas.'))} />
            ))}
          </ChipRow>
          <Card>
            <H2>Resumen</H2>
            <Body>{cancha.data.nombre}</Body>
            <Body muted>{fecha} · {inicio} - {fin} ({horas} h)</Body>
            <Row style={{ marginTop: 8 }}>
              <Body style={{ color: colors.primary, fontSize: 20, fontWeight: '800' }}>{money(total)}</Body>
            </Row>
          </Card>
          <Button title="Confirmar reserva" onPress={confirmar} loading={busy} disabled={!valido} />
        </>
      ) : null}
    </Screen>
  );
}

