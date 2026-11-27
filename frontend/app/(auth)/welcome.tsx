import { useRouter } from 'expo-router';
import { Text, View } from 'react-native';
import { Body, Button, Screen } from '@/components/ui';
import { supabaseConfigured } from '@/services/supabase';
import { colors } from '@/theme';

export default function Welcome() {
  const router = useRouter();
  return (
    <Screen scroll={false}>
      <View style={{ flex: 1, justifyContent: 'center' }}>
        <Text style={{ fontSize: 64, textAlign: 'center' }}>🏟️</Text>
        <Text style={{ color: colors.primary, fontSize: 44, fontWeight: '900', textAlign: 'center' }}>ArenaBO</Text>
        <Text style={{ color: colors.text, fontSize: 18, textAlign: 'center', marginTop: 8, marginBottom: 8 }}>Reserva tu cancha en segundos</Text>
        <Body muted style={{ textAlign: 'center', marginBottom: 40 } as never}>
          Encuentra complejos deportivos, elige tu horario y juega.
        </Body>
        {!supabaseConfigured ? (
          <Body style={{ color: colors.warning, textAlign: 'center', marginBottom: 16 } as never}>
            Falta configurar EXPO_PUBLIC_SUPABASE_URL y EXPO_PUBLIC_SUPABASE_PUBLISHABLE_KEY en .env
          </Body>
        ) : null}
        <Button title="Iniciar sesión" onPress={() => router.push('/(auth)/login')} />
        <Button title="Crear cuenta" variant="ghost" onPress={() => router.push('/(auth)/registro')} />
      </View>
    </Screen>
  );
}

