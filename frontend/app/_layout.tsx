import { Slot, useRouter, useSegments } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import { useEffect } from 'react';
import { StyleSheet, View } from 'react-native';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import { ErrorView, Button, Loading } from '@/components/ui';
import { AuthProvider, homeFor, useAuth } from '@/hooks/useAuth';
import { supabaseConfigured } from '@/services/supabase';
import { colors } from '@/theme';

function Guard() {
  const { session, perfil, loading, error, reloadPerfil, signOut } = useAuth();
  const segments = useSegments();
  const router = useRouter();
  const group = segments[0] as string | undefined;

  useEffect(() => {
    if (loading) return;
    if (!session) {
      if (group !== '(auth)') router.replace('/(auth)/welcome');
      return;
    }
    if (!perfil) return;
    const target = homeFor(perfil.rol);
    if (group !== target) router.replace(`/${target}`);
  }, [loading, session, perfil, group, router]);

  const bloqueado = loading || (session !== null && perfil === null);
  return (
    <View style={{ flex: 1, backgroundColor: colors.bg }}>
      <Slot />
      {bloqueado ? (
        <View style={[StyleSheet.absoluteFill, { backgroundColor: colors.bg, justifyContent: 'center' }]}>
          {loading ? (
            <Loading />
          ) : (
            <ErrorView message={error ?? 'No se pudo cargar tu perfil.'} onRetry={reloadPerfil} />
          )}
          {!loading ? <View style={{ padding: 24 }}><Button title="Cerrar sesión" variant="ghost" onPress={signOut} /></View> : null}
        </View>
      ) : null}
      {!supabaseConfigured ? null : null}
    </View>
  );
}

export default function RootLayout() {
  return (
    <SafeAreaProvider>
      <StatusBar style="light" />
      <AuthProvider>
        <Guard />
      </AuthProvider>
    </SafeAreaProvider>
  );
}

