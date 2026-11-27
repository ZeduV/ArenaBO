import { useState } from 'react';
import { Text, View } from 'react-native';
import { Badge, Body, Button, Card, Chip, ChipRow, Empty, ErrorView, estadoTone, H2, Input, Loading, Row, Screen } from '@/components/ui';
import { useAsync } from '@/hooks/useAsync';
import { superadminService } from '@/services/superadminService';
import { colors } from '@/theme';
import type { Complejo, Perfil } from '@/types';
import { confirmDialog, notify } from '@/utils/dialog';
import { errorMessage, isTime } from '@/utils/format';

function AdminPicker({ admins, value, onChange }: { admins: Perfil[]; value: string | null; onChange: (id: string) => void }) {
  if (admins.length === 0) return <Body muted>No hay usuarios con rol administrador. Crea uno en Más → Administradores.</Body>;
  return (
    <ChipRow>
      {admins.map((a) => (
        <Chip key={a.id} label={a.nombre || a.email} selected={a.id === value} onPress={() => onChange(a.id)} />
      ))}
    </ChipRow>
  );
}

function CrearForm({ admins, onDone }: { admins: Perfil[]; onDone: () => void }) {
  const [nombre, setNombre] = useState('');
  const [descripcion, setDescripcion] = useState('');
  const [direccion, setDireccion] = useState('');
  const [ciudad, setCiudad] = useState('');
  const [lat, setLat] = useState('');
  const [lng, setLng] = useState('');
  const [apertura, setApertura] = useState('08:00');
  const [cierre, setCierre] = useState('23:00');
  const [adminId, setAdminId] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const crear = async () => {
    if (!nombre.trim() || !ciudad.trim()) return notify('Datos incompletos', 'Nombre y ciudad son obligatorios.');
    if (!isTime(apertura) || !isTime(cierre)) return notify('Horario inválido', 'Usa HH:mm.');
    const la = lat ? Number(lat) : null;
    const lo = lng ? Number(lng) : null;
    if ((la !== null && isNaN(la)) || (lo !== null && isNaN(lo))) return notify('Coordenadas inválidas');
    setBusy(true);
    try {
      await superadminService.crearComplejo({
        nombre: nombre.trim(),
        descripcion: descripcion.trim(),
        direccion: direccion.trim(),
        ciudad: ciudad.trim(),
        latitud: la,
        longitud: lo,
        horaApertura: apertura,
        horaCierre: cierre,
        administradorId: adminId,
      });
      notify('Complejo creado', 'El complejo fue registrado.');
      onDone();
    } catch (e) {
      notify('No se pudo crear', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };

  return (
    <Card>
      <H2>Nuevo complejo</H2>
      <Input label="Nombre" value={nombre} onChangeText={setNombre} autoCapitalize="words" />
      <Input label="Descripción" value={descripcion} onChangeText={setDescripcion} multiline />
      <Input label="Dirección" value={direccion} onChangeText={setDireccion} />
      <Input label="Ciudad" value={ciudad} onChangeText={setCiudad} autoCapitalize="words" />
      <Row>
        <Input label="Latitud" value={lat} onChangeText={setLat} keyboardType="numbers-and-punctuation" />
        <Input label="Longitud" value={lng} onChangeText={setLng} keyboardType="numbers-and-punctuation" />
      </Row>
      <Row>
        <Input label="Apertura" value={apertura} onChangeText={setApertura} />
        <Input label="Cierre" value={cierre} onChangeText={setCierre} />
      </Row>
      <Body muted>Administrador</Body>
      <AdminPicker admins={admins} value={adminId} onChange={setAdminId} />
      <Button title="Crear complejo" onPress={crear} loading={busy} />
      <Button title="Cancelar" variant="ghost" onPress={onDone} />
    </Card>
  );
}

export default function SuperComplejos() {
  const cx = useAsync(() => superadminService.complejos(), []);
  const admins = useAsync(() => superadminService.usuarios('ADMIN_COMPLEJO'), []);
  const [crear, setCrear] = useState(false);
  const [asignando, setAsignando] = useState<Complejo | null>(null);
  const [nuevoAdmin, setNuevoAdmin] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<number | null>(null);

  const cambiarEstado = async (c: Complejo, tipo: 'aprobar' | 'suspender') => {
    if (tipo === 'suspender' && !(await confirmDialog('Suspender complejo', `¿Suspender "${c.nombre}"? Dejará de ser visible.`, 'Suspender'))) return;
    setBusyId(c.id);
    try {
      if (tipo === 'aprobar') await superadminService.aprobar(c.id);
      else await superadminService.suspender(c.id);
      notify('Complejo actualizado', tipo === 'aprobar' ? 'Complejo aprobado.' : 'Complejo suspendido.');
      await cx.reload();
    } catch (e) {
      notify('No se pudo actualizar', errorMessage(e));
    } finally {
      setBusyId(null);
    }
  };

  const asignar = async () => {
    if (!asignando || !nuevoAdmin) return notify('Elige un administrador');
    setBusyId(asignando.id);
    try {
      await superadminService.asignarAdmin(asignando.id, nuevoAdmin);
      notify('Administrador asignado');
      setAsignando(null);
      setNuevoAdmin(null);
      await cx.reload();
    } catch (e) {
      notify('No se pudo asignar', errorMessage(e));
    } finally {
      setBusyId(null);
    }
  };

  const nombreAdmin = (id: string | null) => (admins.data ?? []).find((a) => a.id === id);

  return (
    <Screen title="Complejos" onRefresh={() => { void cx.reload(); void admins.reload(); }} refreshing={cx.loading}>
      {crear ? (
        <CrearForm admins={admins.data ?? []} onDone={() => { setCrear(false); void cx.reload(); }} />
      ) : (
        <Button title="+ Nuevo complejo" onPress={() => setCrear(true)} />
      )}
      {cx.loading && !cx.data ? (
        <Loading />
      ) : cx.error ? (
        <ErrorView message={cx.error} onRetry={cx.reload} />
      ) : (cx.data ?? []).length === 0 ? (
        <Empty title="Sin complejos" />
      ) : (
        (cx.data ?? []).map((c) => {
          const a = nombreAdmin(c.administradorId);
          return (
            <Card key={c.id}>
              <Row>
                <View style={{ flex: 1 }}>
                  <Text style={{ color: colors.text, fontWeight: '800', fontSize: 16 }}>{c.nombre}</Text>
                  <Body muted>{c.ciudad} · {c.direccion}</Body>
                </View>
                <Badge label={c.estado} tone={estadoTone(c.estado)} />
              </Row>
              <Body muted>Admin: {a ? `${a.nombre} (${a.email})` : c.administradorId ? c.administradorId : 'sin asignar'}</Body>
              <Row style={{ marginTop: 8 }}>
                {c.estado !== 'APROBADO' ? <Button small title="Aprobar" disabled={busyId === c.id} onPress={() => cambiarEstado(c, 'aprobar')} /> : null}
                {c.estado !== 'SUSPENDIDO' ? <Button small title="Suspender" variant="danger" disabled={busyId === c.id} onPress={() => cambiarEstado(c, 'suspender')} /> : null}
                <Button small title="Asignar admin" variant="secondary" onPress={() => { setAsignando(c); setNuevoAdmin(c.administradorId); }} />
              </Row>
              {asignando?.id === c.id ? (
                <View style={{ marginTop: 10 }}>
                  <AdminPicker admins={admins.data ?? []} value={nuevoAdmin} onChange={setNuevoAdmin} />
                  <Button small title="Guardar asignación" onPress={asignar} loading={busyId === c.id} />
                  <Button small title="Cancelar" variant="ghost" onPress={() => setAsignando(null)} />
                </View>
              ) : null}
            </Card>
          );
        })
      )}
    </Screen>
  );
}

