import { MoreMenu } from '@/components/MoreMenu';

export default function Mas() {
  return (
    <MoreMenu
      title="Más opciones"
      items={[
        { emoji: '🏢', title: 'Mi complejo', hint: 'Editar datos, ubicación y fotos', href: '/(admin)/complejo' },
        { emoji: '🕒', title: 'Horarios y bloqueos', hint: 'Apertura/cierre y mantenimiento', href: '/(admin)/horarios' },
        { emoji: '📈', title: 'Estadísticas', hint: 'Reservas, ingresos y ocupación', href: '/(admin)/estadisticas' },
        { emoji: '👤', title: 'Mi perfil', hint: 'Datos personales y cerrar sesión', href: '/(admin)/perfil' },
      ]}
    />
  );
}

