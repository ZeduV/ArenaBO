import { useRouter } from 'expo-router';
import { useState } from 'react';
import { Button, Input, Screen } from '@/components/ui';
import { authService } from '@/services/authService';
import { notify } from '@/utils/dialog';
import { errorMessage } from '@/utils/format';

export default function Login() {
  const router = useRouter();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [busy, setBusy] = useState(false);

  const entrar = async () => {
    if (!email.trim() || !password) return notify('Datos incompletos', 'Ingresa correo y contraseña.');
    setBusy(true);
    try {
      await authService.login(email, password);
    } catch (e) {
      notify('No se pudo iniciar sesión', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };

  return (
    <Screen title="Iniciar sesión" back>
      <Input label="Correo" value={email} onChangeText={setEmail} keyboardType="email-address" autoComplete="email" />
      <Input label="Contraseña" value={password} onChangeText={setPassword} secureTextEntry />
      <Button title="Entrar" onPress={entrar} loading={busy} />
      <Button title="¿Olvidaste tu contraseña?" variant="ghost" onPress={() => router.push('/(auth)/recuperar')} />
      <Button title="Crear cuenta" variant="ghost" onPress={() => router.replace('/(auth)/registro')} />
    </Screen>
  );
}

