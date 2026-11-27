import { useState } from 'react';
import { Text, View } from 'react-native';
import { Badge, Body, Button, Card, Chip, ChipRow, Empty, ErrorView, Input, Loading, Row, Screen } from './ui';
import { useAsync } from '@/hooks/useAsync';
import { superadminService } from '@/services/superadminService';
import { colors } from '@/theme';
import type { Perfil, Rol } from '@/types';
import { confirmDialog, notify } from '@/utils/dialog';
import { errorMessage } from '@/utils/format';

export function UsersManager({ title, fixedRol }: { title: string; fixedRol?: Rol }) {
  const [rol, setRol] = useState<Rol | undefined>(fixedRol);
  const [q, setQ] = useState('');
  const res = useAsync(() => superadminService.usuarios(rol), [rol]);
  const [busyId, setBusyId] = useState<string | null>(null);

  const cambiar = async (u: Perfil, nuevo: 'CLIENTE' | 'ADMIN_COMPLEJO') => {
    const txt = nuevo === 'ADMIN_COMPLEJO' ? 'administrador de complejo' : 'cliente';
    if (!(await confirmDialog('Cambiar rol', `¿Convertir a ${u.nombre} en ${txt}?`))) return;
    setBusyId(u.id);
    try {
      await superadminService.cambiarRol(u.id, nuevo);
      notify('Rol actualizado', `${u.nombre} ahora es ${txt}.`);
      await res.reload();
    } catch (e) {
      notify('No se pudo cambiar el rol', errorMessage(e));
    } finally {
      setBusyId(null);
    }
  };

  const filtrados = (res.data ?? []).filter((u) => {
    const t = q.trim().toLowerCase();
    return !t || u.nombre.toLowerCase().includes(t) || u.email.toLowerCase().includes(t);
  });

  return (
    <Screen title={title} back={fixedRol !== undefined} onRefresh={res.reload} refreshing={res.loading}>
      <Input placeholder="Buscar por nombre o correo…" value={q} onChangeText={setQ} />
      {fixedRol === undefined ? (
        <ChipRow>
          <Chip label="Todos" selected={rol === undefined} onPress={() => setRol(undefined)} />
          <Chip label="Clientes" selected={rol === 'CLIENTE'} onPress={() => setRol('CLIENTE')} />
          <Chip label="Admins" selected={rol === 'ADMIN_COMPLEJO'} onPress={() => setRol('ADMIN_COMPLEJO')} />
          <Chip label="Superadmins" selected={rol === 'SUPERADMIN'} onPress={() => setRol('SUPERADMIN')} />
        </ChipRow>
      ) : null}
      {res.loading && !res.data ? (
        <Loading />
      ) : res.error ? (
        <ErrorView message={res.error} onRetry={res.reload} />
      ) : filtrados.length === 0 ? (
        <Empty title="Sin usuarios" />
      ) : (
        filtrados.map((u) => (
          <Card key={u.id}>
            <Row>
              <View style={{ flex: 1 }}>
                <Text style={{ color: colors.text, fontWeight: '800' }}>{u.nombre}</Text>
                <Body muted>{u.email}{u.telefono ? ` · ${u.telefono}` : ''}</Body>
              </View>
              <Badge label={u.rol} tone={u.rol === 'SUPERADMIN' ? 'info' : u.rol === 'ADMIN_COMPLEJO' ? 'ok' : 'neutral'} />
            </Row>
            {u.rol === 'CLIENTE' ? (
              <View style={{ marginTop: 8 }}>
                <Button small title="Hacer administrador" disabled={busyId === u.id} onPress={() => cambiar(u, 'ADMIN_COMPLEJO')} />
              </View>
            ) : null}
            {u.rol === 'ADMIN_COMPLEJO' ? (
              <View style={{ marginTop: 8 }}>
                <Button small title="Cambiar a cliente" variant="secondary" disabled={busyId === u.id} onPress={() => cambiar(u, 'CLIENTE')} />
              </View>
            ) : null}
          </Card>
        ))
      )}
    </Screen>
  );
}

