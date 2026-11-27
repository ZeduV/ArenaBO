import { MoreMenu } from '@/components/MoreMenu';

export default function Mas() {
  return (
    <MoreMenu
      title="Más opciones"
      items={[
        { emoji: '🛡️', title: 'Administradores', hint: 'Administradores de complejo y cambio de rol', href: '/(superadmin)/administradores' },
        { emoji: '📈', title: 'Estadísticas', hint: 'Indicadores generales y reservas recientes', href: '/(superadmin)/estadisticas' },
        { emoji: '👤', title: 'Mi perfil', hint: 'Datos personales y cerrar sesión', href: '/(superadmin)/perfil' },
      ]}
    />
  );
}

