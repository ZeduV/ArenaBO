import { Tabs } from 'expo-router';
import { AdminComplejoProvider } from '@/hooks/useAdminComplejo';
import { icon, tabOptions } from '../(cliente)/_layout';

export default function AdminLayout() {
  return (
    <AdminComplejoProvider>
      <Tabs screenOptions={tabOptions}>
        <Tabs.Screen name="index" options={{ title: 'Inicio', tabBarIcon: icon('📊') }} />
        <Tabs.Screen name="reservas" options={{ title: 'Reservas', tabBarIcon: icon('📅') }} />
        <Tabs.Screen name="pagos" options={{ title: 'Pagos', tabBarIcon: icon('💳') }} />
        <Tabs.Screen name="canchas" options={{ title: 'Canchas', tabBarIcon: icon('⚽') }} />
        <Tabs.Screen name="mas" options={{ title: 'Más', tabBarIcon: icon('☰') }} />
        <Tabs.Screen name="complejo" options={{ href: null }} />
        <Tabs.Screen name="horarios" options={{ href: null }} />
        <Tabs.Screen name="estadisticas" options={{ href: null }} />
        <Tabs.Screen name="perfil" options={{ href: null }} />
      </Tabs>
    </AdminComplejoProvider>
  );
}

