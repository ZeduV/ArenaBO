import { useState } from 'react';
import { Text, View } from 'react-native';
import { Body, Button, Card, ErrorView, H2, Input, Loading, Row, Stat } from '@/components/ui';
import { WithComplejo } from '@/components/WithComplejo';
import { useAsync } from '@/hooks/useAsync';
import { adminService } from '@/services/adminService';
import { colors } from '@/theme';
import type { Complejo } from '@/types';
import { notify } from '@/utils/dialog';
import { addDays, isDate, money, today } from '@/utils/format';

function Stats({ c }: { c: Complejo }) {
  const [desde, setDesde] = useState(addDays(today(), -30));
  const [hasta, setHasta] = useState(today());
  const [rango, setRango] = useState({ desde: addDays(today(), -30), hasta: today() });
  const res = useAsync(() => adminService.estadisticas(c.id, rango.desde, rango.hasta), [c.id, rango]);

  const aplicar = () => {
    if (!isDate(desde) || !isDate(hasta)) return notify('Fechas inválidas', 'Usa AAAA-MM-DD.');
    if (desde > hasta) return notify('Rango inválido', 'La fecha inicial debe ser anterior a la final.');
    setRango({ desde, hasta });
  };
  const maxCant = Math.max(1, ...(res.data?.reservasPorFecha ?? []).map((x) => x.cantidad));
  const maxCancha = Math.max(1, ...(res.data?.canchasMasSolicitadas ?? []).map((x) => x.reservas));

  return (
    <>
      <Card>
        <Row>
          <Input label="Desde" value={desde} onChangeText={setDesde} />
          <Input label="Hasta" value={hasta} onChangeText={setHasta} />
        </Row>
        <Button small title="Aplicar" onPress={aplicar} />
      </Card>
      {res.loading && !res.data ? (
        <Loading />
      ) : res.error ? (
        <ErrorView message={res.error} onRetry={res.reload} />
      ) : res.data ? (
        <>
          <Row style={{ marginBottom: 12 }}>
            <Stat label="Reservas" value={res.data.totalReservas} />
            <Stat label="Ingresos" value={money(res.data.ingresos)} />
            <Stat label="Ocupación" value={`${res.data.porcentajeOcupacion.toFixed(1)}%`} />
          </Row>
          <H2>Reservas por fecha</H2>
          <Card>
            {res.data.reservasPorFecha.length === 0 ? <Body muted>Sin datos en el rango.</Body> : null}
            {res.data.reservasPorFecha.map((x) => (
              <Bar key={x.fecha} label={x.fecha.slice(5)} value={x.cantidad} max={maxCant} />
            ))}
          </Card>
          <H2>Canchas más solicitadas</H2>
          <Card>
            {res.data.canchasMasSolicitadas.length === 0 ? <Body muted>Sin datos en el rango.</Body> : null}
            {res.data.canchasMasSolicitadas.map((x) => (
              <Bar key={x.canchaId} label={x.nombre} value={x.reservas} max={maxCancha} wide />
            ))}
          </Card>
        </>
      ) : null}
    </>
  );
}

function Bar({ label, value, max, wide }: { label: string; value: number; max: number; wide?: boolean }) {
  return (
    <View style={{ flexDirection: 'row', alignItems: 'center', marginBottom: 6 }}>
      <Text style={{ color: colors.muted, width: wide ? 100 : 50, fontSize: 12 }} numberOfLines={1}>{label}</Text>
      <View style={{ flex: 1, height: 14, backgroundColor: colors.cardAlt, borderRadius: 7 }}>
        <View style={{ width: `${(value / max) * 100}%`, height: 14, backgroundColor: colors.primary, borderRadius: 7 }} />
      </View>
      <Text style={{ color: colors.text, width: 32, textAlign: 'right', fontSize: 12 }}>{value}</Text>
    </View>
  );
}

export default function Estadisticas() {
  return <WithComplejo title="Estadísticas">{(c) => <Stats key={c.id} c={c} />}</WithComplejo>;
}

