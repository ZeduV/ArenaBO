import { Tabs } from 'expo-router';
import { icon, tabOptions } from '../(cliente)/_layout';

export default function SuperLayout() {
  return (
    <Tabs screenOptions={tabOptions}>
      <Tabs.Screen name="index" options={{ title: 'Inicio', tabBarIcon: icon('📊') }} />
      <Tabs.Screen name="complejos" options={{ title: 'Complejos', tabBarIcon: icon('🏢') }} />
      <Tabs.Screen name="usuarios" options={{ title: 'Usuarios', tabBarIcon: icon('👥') }} />
      <Tabs.Screen name="mas" options={{ title: 'Más', tabBarIcon: icon('☰') }} />
      <Tabs.Screen name="administradores" options={{ href: null }} />
      <Tabs.Screen name="estadisticas" options={{ href: null }} />
      <Tabs.Screen name="perfil" options={{ href: null }} />
    </Tabs>
  );
}

