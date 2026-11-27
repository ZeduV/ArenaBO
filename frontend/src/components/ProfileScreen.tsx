import { useState } from 'react';
import { Body, Button, Card, Input, Screen } from './ui';
import { useAuth } from '@/hooks/useAuth';
import { authService } from '@/services/authService';
import { confirmDialog, notify } from '@/utils/dialog';
import { errorMessage } from '@/utils/format';

export function ProfileScreen() {
  const { perfil, setPerfil, signOut } = useAuth();
  const [nombre, setNombre] = useState(perfil?.nombre ?? '');
  const [apellido, setApellido] = useState(perfil?.apellido ?? '');
  const [telefono, setTelefono] = useState(perfil?.telefono ?? '');
  const [busy, setBusy] = useState(false);

  const guardar = async () => {
    if (!nombre.trim()) return notify('Falta el nombre', 'Ingresa tu nombre.');
    setBusy(true);
    try {
      setPerfil(await authService.actualizarPerfil(nombre.trim(), apellido.trim(), telefono.trim()));
      notify('Perfil actualizado', 'Tus datos se guardaron correctamente.');
    } catch (e) {
      notify('No se pudo guardar', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };
  const salir = async () => {
    if (await confirmDialog('Cerrar sesión', '¿Seguro que quieres salir?', 'Salir')) await signOut();
  };

  return (
    <Screen title="Mi perfil" subtitle={perfil ? `${perfil.email} · ${perfil.rol}` : undefined}>
      <Card>
        <Input label="Nombre" value={nombre} onChangeText={setNombre} autoCapitalize="words" />
        <Input label="Apellido" value={apellido} onChangeText={setApellido} autoCapitalize="words" />
        <Input label="Teléfono" value={telefono} onChangeText={setTelefono} keyboardType="phone-pad" />
        <Button title="Guardar cambios" onPress={guardar} loading={busy} />
      </Card>
      <Body muted>El correo y el rol no se pueden editar desde aquí.</Body>
      <Button title="Cerrar sesión" onPress={salir} variant="danger" />
    </Screen>
  );
}

