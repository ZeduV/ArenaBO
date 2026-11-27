import { useState } from 'react';
import { Button, Card, Input, Body } from '@/components/ui';
import { WithComplejo } from '@/components/WithComplejo';
import { useAdminComplejo } from '@/hooks/useAdminComplejo';
import { adminService } from '@/services/adminService';
import type { Complejo } from '@/types';
import { notify } from '@/utils/dialog';
import { errorMessage, isTime } from '@/utils/format';

function Form({ c }: { c: Complejo }) {
  const { reload } = useAdminComplejo();
  const [nombre, setNombre] = useState(c.nombre);
  const [descripcion, setDescripcion] = useState(c.descripcion ?? '');
  const [direccion, setDireccion] = useState(c.direccion ?? '');
  const [ciudad, setCiudad] = useState(c.ciudad ?? '');
  const [lat, setLat] = useState(c.latitud != null ? String(c.latitud) : '');
  const [lng, setLng] = useState(c.longitud != null ? String(c.longitud) : '');
  const [apertura, setApertura] = useState(c.horaApertura.slice(0, 5));
  const [cierre, setCierre] = useState(c.horaCierre.slice(0, 5));
  const [fotos, setFotos] = useState(c.fotos.join('\n'));
  const [busy, setBusy] = useState(false);

  const guardar = async () => {
    if (!nombre.trim()) return notify('Falta el nombre');
    if (!isTime(apertura) || !isTime(cierre)) return notify('Horario inválido', 'Usa HH:mm.');
    const la = lat ? Number(lat) : null;
    const lo = lng ? Number(lng) : null;
    if ((la !== null && isNaN(la)) || (lo !== null && isNaN(lo))) return notify('Coordenadas inválidas');
    setBusy(true);
    try {
      await adminService.actualizarComplejo(c.id, {
        nombre: nombre.trim(),
        descripcion: descripcion.trim(),
        direccion: direccion.trim(),
        ciudad: ciudad.trim(),
        latitud: la,
        longitud: lo,
        horaApertura: apertura,
        horaCierre: cierre,
        fotos: fotos.split('\n').map((f) => f.trim()).filter(Boolean),
      });
      notify('Complejo actualizado', 'Los cambios se guardaron.');
      await reload();
    } catch (e) {
      notify('No se pudo guardar', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };

  return (
    <Card>
      <Input label="Nombre" value={nombre} onChangeText={setNombre} autoCapitalize="words" />
      <Input label="Descripción" value={descripcion} onChangeText={setDescripcion} multiline autoCapitalize="sentences" />
      <Input label="Dirección" value={direccion} onChangeText={setDireccion} />
      <Input label="Ciudad" value={ciudad} onChangeText={setCiudad} autoCapitalize="words" />
      <Input label="Latitud" value={lat} onChangeText={setLat} keyboardType="numbers-and-punctuation" />
      <Input label="Longitud" value={lng} onChangeText={setLng} keyboardType="numbers-and-punctuation" />
      <Input label="Apertura (HH:mm)" value={apertura} onChangeText={setApertura} />
      <Input label="Cierre (HH:mm)" value={cierre} onChangeText={setCierre} />
      <Input label="Fotos (una URL por línea)" value={fotos} onChangeText={setFotos} multiline />
      <Body muted>Estado: {c.estado}</Body>
      <Button title="Guardar cambios" onPress={guardar} loading={busy} />
    </Card>
  );
}

export default function MiComplejo() {
  return <WithComplejo title="Mi complejo">{(c) => <Form key={c.id} c={c} />}</WithComplejo>;
}

