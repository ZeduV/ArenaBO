import { useRouter } from 'expo-router';
import { useState } from 'react';
import { Body, Button, Input, Screen } from '@/components/ui';
import { authService } from '@/services/authService';
import { notify } from '@/utils/dialog';
import { errorMessage } from '@/utils/format';

export default function Recuperar() {
  const router = useRouter();
  const [email, setEmail] = useState('');
  const [busy, setBusy] = useState(false);

  const enviar = async () => {
    if (!email.trim()) return notify('Ingresa tu correo');
    setBusy(true);
    try {
      await authService.recuperar(email);
      notify('Correo enviado', 'Si el correo existe, recibirás instrucciones para restablecer tu contraseña.');
      router.back();
    } catch (e) {
      notify('No se pudo enviar', errorMessage(e));
    } finally {
      setBusy(false);
    }
  };

  return (
    <Screen title="Recuperar contraseña" back>
      <Body muted>Te enviaremos un enlace para restablecerla.</Body>
      <Input label="Correo" value={email} onChangeText={setEmail} keyboardType="email-address" />
      <Button title="Enviar enlace" onPress={enviar} loading={busy} />
    </Screen>
  );
}

