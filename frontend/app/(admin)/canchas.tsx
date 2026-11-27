import { useState } from 'react';
import { Text, View } from 'react-native';
import { Badge, Body, Button, Card, Chip, ChipRow, Empty, ErrorView, H2, Input, Loading, Row } from '@/components/ui';
import { WithComplejo } from '@/components/WithComplejo';
import { useAsync } from '@/hooks/useAsync';
import { adminService } from '@/services/adminService';
import { complejoService } from '@/services/complejoService';
import { colors } from '@/theme';
import type { Cancha, Complejo } from '@/types';
import { confirmDialog, notify } from '@/utils/dialog';
import { errorMessage, money } from '@/utils/format';

function Lista({ c }: { c: Complejo }) {
  const canchas = useAsync(() => adminService.canchas(c.id), [c.id]);
  const deportes = useAsync(() => complejoService.deportes(), []);
  const [editando, setEditando] = useState<Cancha | 'nueva' | null>(null);
  const [nombre, setNombre] = useState('');
  const [deporteId, setDeporteId] = useState<number | null>(null);
  const [precio, setPrecio] = useState('');
  const [descripcion, setDescripcion] = useState('');
  const [fotos, setFotos] = useState('');
  const [busy, setBusy] = useState(false);

  const abrir = (k: Cancha | 'nueva') => {
    setEditando(k);
    if (k === 'nueva') {
      setNombre('');
      setDeporteId(null);
      setPrecio('');
      setDescripcion('');
      setFotos('');
    } else {
      setNombre(k.nombre);
      setDeporteId(k.deporteId);
      setPrecio(String(k.precioHora));
      setDescripcion(k.descripcion ?? '');
      setFotos(k.fotos.join('\n'));
    }
  };

  const guardar = async () => {
    const p = Number(precio);
    if (!nombre.trim() || deporteId === null) return notify('Datos incompletos', 'Indica nombre y deporte.');
    if (isNaN(p) || p <= 0) return notify('Precio inválido', 'Ingresa un precio por hora mayor a 0.');
    const body = { nombre: nombre.trim(), deporteId, precioHora: p, descripcion: descripcion.trim(), fotos: fotos.split('\n').map((f) => f.trim()).filter(Boolean) };
    setBusy(true);
    try {
      if (editando === 'nueva') await adminService.crearCancha(c.id, body);
      else if (editando) await adminService.actualizarCancha(editando.id, body);
      notify('Cancha guardada', 'Los cambios se guardaron.');
      setEditando(null);
      await canchas.reload();
    } catch (e) {
      notify('No se pudo guardar', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };

  const desactivar = async (k: Cancha) => {
    if (!(await confirmDialog('Desactivar cancha', `¿Desactivar "${k.nombre}"? Dejará de aparecer para los clientes.`, 'Desactivar'))) return;
    try {
      await adminService.desactivarCancha(k.id);
      notify('Cancha desactivada');
      await canchas.reload();
    } catch (e) {
      notify('No se pudo desactivar', errorMessage(e));
    }
  };

  return (
    <>
      {editando ? (
        <Card>
          <H2>{editando === 'nueva' ? 'Nueva cancha' : 'Editar cancha'}</H2>
          <Input label="Nombre" value={nombre} onChangeText={setNombre} autoCapitalize="words" />
          <Body muted>Deporte</Body>
          <ChipRow>
            {(deportes.data ?? []).filter((d) => d.activo).map((d) => (
              <Chip key={d.id} label={d.nombre} selected={deporteId === d.id} onPress={() => setDeporteId(d.id)} />
            ))}
          </ChipRow>
          <Input label="Precio por hora (Bs)" value={precio} onChangeText={setPrecio} keyboardType="numeric" />
          <Input label="Descripción" value={descripcion} onChangeText={setDescripcion} multiline />
          <Input label="Fotos (una URL por línea)" value={fotos} onChangeText={setFotos} multiline />
          <Button title="Guardar" onPress={guardar} loading={busy} />
          <Button title="Cancelar" variant="ghost" onPress={() => setEditando(null)} />
        </Card>
      ) : (
        <Button title="+ Nueva cancha" onPress={() => abrir('nueva')} />
      )}
      {canchas.loading && !canchas.data ? (
        <Loading />
      ) : canchas.error ? (
        <ErrorView message={canchas.error} onRetry={canchas.reload} />
      ) : (canchas.data ?? []).length === 0 ? (
        <Empty title="Aún no hay canchas" hint="Crea la primera cancha de tu complejo." />
      ) : (
        (canchas.data ?? []).map((k) => (
          <Card key={k.id}>
            <Row>
              <View style={{ flex: 1 }}>
                <Text style={{ color: colors.text, fontWeight: '800', fontSize: 16 }}>{k.nombre}</Text>
                <Body muted>{k.deporte}</Body>
              </View>
              <Badge label={k.activa ? 'Activa' : 'Inactiva'} tone={k.activa ? 'ok' : 'bad'} />
            </Row>
            <Body style={{ color: colors.primary, fontWeight: '800' }}>{money(k.precioHora)} / hora</Body>
            <Row style={{ marginTop: 8 }}>
              <Button small title="Editar" variant="secondary" onPress={() => abrir(k)} />
              {k.activa ? <Button small title="Desactivar" variant="danger" onPress={() => desactivar(k)} /> : null}
            </Row>
          </Card>
        ))
      )}
    </>
  );
}

export default function Canchas() {
  return <WithComplejo title="Canchas">{(c) => <Lista key={c.id} c={c} />}</WithComplejo>;
}

