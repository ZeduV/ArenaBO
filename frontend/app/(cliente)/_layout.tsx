import { Tabs } from 'expo-router';
import { Text } from 'react-native';
import { colors } from '@/theme';

export const tabOptions = {
  headerShown: false,
  tabBarActiveTintColor: colors.primary,
  tabBarInactiveTintColor: colors.muted,
  tabBarStyle: { backgroundColor: colors.card, borderTopColor: colors.border },
  tabBarLabelStyle: { fontSize: 11 },
};
export const icon = (e: string) => () => <Text style={{ fontSize: 20 }}>{e}</Text>;

export default function ClienteLayout() {
  return (
    <Tabs screenOptions={tabOptions}>
      <Tabs.Screen name="index" options={{ title: 'Explorar', tabBarIcon: icon('🔍') }} />
      <Tabs.Screen name="reservas" options={{ title: 'Mis reservas', tabBarIcon: icon('📅') }} />
      <Tabs.Screen name="perfil" options={{ title: 'Perfil', tabBarIcon: icon('👤') }} />
      <Tabs.Screen name="complejo/[id]" options={{ href: null }} />
      <Tabs.Screen name="cancha/[id]" options={{ href: null }} />
      <Tabs.Screen name="reservar/[canchaId]" options={{ href: null }} />
    </Tabs>
  );
}

