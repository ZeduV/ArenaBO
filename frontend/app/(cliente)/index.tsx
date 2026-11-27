import { useState } from 'react';
import { ComplejoCard } from '@/components/ComplejoCard';
import { Body, Button, Card, Chip, ChipRow, Empty, ErrorView, H2, Input, Loading, Row, Screen } from '@/components/ui';
import { useAsync } from '@/hooks/useAsync';
import { complejoService } from '@/services/complejoService';
import type { FiltrosComplejo } from '@/types';
import { addDays, isDate, isTime, today } from '@/utils/format';
import { notify } from '@/utils/dialog';

export default function Explorar() {
  const [texto, setTexto] = useState('');
  const [ciudad, setCiudad] = useState('');
  const [deporteId, setDeporteId] = useState<number | undefined>();
  const [precioMin, setPrecioMin] = useState('');
  const [precioMax, setPrecioMax] = useState('');
  const [fecha, setFecha] = useState('');
  const [hora, setHora] = useState('');
  const [mostrarFiltros, setMostrarFiltros] = useState(false);
  const [filtros, setFiltros] = useState<FiltrosComplejo>({});

  const deportes = useAsync(() => complejoService.deportes(), []);
  const res = useAsync(() => complejoService.listar(filtros), [filtros]);

  const buscar = () => {
    if (fecha && !isDate(fecha)) return notify('Fecha inválida', 'Usa el formato AAAA-MM-DD.');
    if (hora && !isTime(hora)) return notify('Hora inválida', 'Usa el formato HH:mm.');
    if ((hora && !fecha) || (fecha && !hora && false)) return notify('Falta la fecha', 'Para filtrar por hora indica también la fecha.');
    const min = precioMin ? Number(precioMin) : undefined;
    const max = precioMax ? Number(precioMax) : undefined;
    if ((min !== undefined && isNaN(min)) || (max !== undefined && isNaN(max))) return notify('Precio inválido');
    setFiltros({
      texto: texto.trim() || undefined,
      ciudad: ciudad.trim() || undefined,
      deporteId,
      precioMin: min,
      precioMax: max,
      fecha: fecha || undefined,
      hora: fecha && hora ? hora : undefined,
    });
  };
  const limpiar = () => {
    setTexto('');
    setCiudad('');
    setDeporteId(undefined);
    setPrecioMin('');
    setPrecioMax('');
    setFecha('');
    setHora('');
    setFiltros({});
  };

  return (
    <Screen title="Explorar canchas" subtitle="Encuentra tu próximo partido" onRefresh={res.reload} refreshing={res.loading}>
      <Input placeholder="Buscar complejo…" value={texto} onChangeText={setTexto} onSubmitEditing={buscar} returnKeyType="search" />
      <Row style={{ marginBottom: 12 }}>
        <Button small title={mostrarFiltros ? 'Ocultar filtros' : 'Filtros'} variant="secondary" onPress={() => setMostrarFiltros((v) => !v)} />
        <Button small title="Buscar" onPress={buscar} />
        <Button small title="Limpiar" variant="ghost" onPress={limpiar} />
      </Row>
      {mostrarFiltros ? (
        <Card>
          <H2>Deporte</H2>
          <ChipRow>
            <Chip label="Todos" selected={deporteId === undefined} onPress={() => setDeporteId(undefined)} />
            {(deportes.data ?? []).filter((d) => d.activo).map((d) => (
              <Chip key={d.id} label={d.nombre} selected={deporteId === d.id} onPress={() => setDeporteId(d.id)} />
            ))}
          </ChipRow>
          <Input label="Ciudad" value={ciudad} onChangeText={setCiudad} autoCapitalize="words" />
          <Row>
            <Input label="Precio mín. (Bs)" value={precioMin} onChangeText={setPrecioMin} keyboardType="numeric" />
            <Input label="Precio máx. (Bs)" value={precioMax} onChangeText={setPrecioMax} keyboardType="numeric" />
          </Row>
          <H2>Fecha y hora</H2>
          <ChipRow>
            <Chip label="Hoy" selected={fecha === today()} onPress={() => setFecha(today())} />
            <Chip label="Mañana" selected={fecha === addDays(today(), 1)} onPress={() => setFecha(addDays(today(), 1))} />
          </ChipRow>
          <Input label="Fecha (AAAA-MM-DD)" value={fecha} onChangeText={setFecha} placeholder={today()} />
          <Input label="Hora (HH:mm)" value={hora} onChangeText={setHora} placeholder="18:00" />
        </Card>
      ) : null}

      <H2>Resultados</H2>
      {res.loading && !res.data ? (
        <Loading />
      ) : res.error ? (
        <ErrorView message={res.error} onRetry={res.reload} />
      ) : (res.data ?? []).length === 0 ? (
        <Empty title="Sin resultados" hint="Prueba con otros filtros." />
      ) : (
        <>
          <Body muted>{res.data?.length} complejo(s) encontrado(s)</Body>
          {(res.data ?? []).map((c) => (
            <ComplejoCard key={c.id} c={c} />
          ))}
        </>
      )}
    </Screen>
  );
}

