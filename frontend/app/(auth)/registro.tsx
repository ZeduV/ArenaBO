import { useRouter } from 'expo-router';
import { useState } from 'react';
import { Button, Input, Screen } from '@/components/ui';
import { authService } from '@/services/authService';
import { notify } from '@/utils/dialog';
import { errorMessage } from '@/utils/format';

export default function Registro() {
  const router = useRouter();
  const [nombre, setNombre] = useState('');
  const [apellido, setApellido] = useState('');
  const [telefono, setTelefono] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [password2, setPassword2] = useState('');
  const [busy, setBusy] = useState(false);

  const registrar = async () => {
    if (!nombre.trim() || !apellido.trim() || !email.trim()) {
      return notify('Datos incompletos', 'Nombre, apellido y correo son obligatorios.');
    }
    if (password.length < 6) return notify('Contraseña débil', 'Usa al menos 6 caracteres.');
    if (password !== password2) return notify('Las contraseñas no coinciden');
    setBusy(true);
    try {
      const inmediata = await authService.registrar({ nombre: nombre.trim(), apellido: apellido.trim(), telefono: telefono.trim(), email, password });
      if (!inmediata) {
        notify('Cuenta creada', 'Revisa tu correo para confirmar la cuenta y luego inicia sesión.');
        router.replace('/(auth)/login');
      }
    } catch (e) {
      notify('No se pudo registrar', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };

  return (
    <Screen title="Crear cuenta" back>
      <Input label="Nombre" value={nombre} onChangeText={setNombre} autoCapitalize="words" />
      <Input label="Apellido" value={apellido} onChangeText={setApellido} autoCapitalize="words" />
      <Input label="Teléfono" value={telefono} onChangeText={setTelefono} keyboardType="phone-pad" />
      <Input label="Correo" value={email} onChangeText={setEmail} keyboardType="email-address" />
      <Input label="Contraseña" value={password} onChangeText={setPassword} secureTextEntry />
      <Input label="Repetir contraseña" value={password2} onChangeText={setPassword2} secureTextEntry />
      <Button title="Registrarme" onPress={registrar} loading={busy} />
    </Screen>
  );
}

