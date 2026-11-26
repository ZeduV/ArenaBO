import type { ReactNode } from 'react';
import { useAdminComplejo } from '@/hooks/useAdminComplejo';
import type { Complejo } from '@/types';
import { Chip, ChipRow, Empty, ErrorView, Loading, Screen } from './ui';

/** Envuelve pantallas de admin: resuelve el complejo seleccionado (varios → selector). */
export function WithComplejo({ title, subtitle, children }: { title: string; subtitle?: string; children: (c: Complejo) => ReactNode }) {
  const { complejos, complejo, select, loading, error, reload } = useAdminComplejo();
  if (loading && !complejo) return <Screen title={title}><Loading /></Screen>;
  if (error) return <Screen title={title}><ErrorView message={error} onRetry={reload} /></Screen>;
  if (!complejo) {
    return (
      <Screen title={title}>
        <Empty title="Sin complejo asignado" hint="Pide a un superadministrador que te asigne un complejo." />
      </Screen>
    );
  }
  return (
    <Screen title={title} subtitle={subtitle ?? complejo.nombre} onRefresh={reload} refreshing={loading}>
      {complejos.length > 1 ? (
        <ChipRow>
          {complejos.map((c) => (
            <Chip key={c.id} label={c.nombre} selected={c.id === complejo.id} onPress={() => select(c.id)} />
          ))}
        </ChipRow>
      ) : null}
      {children(complejo)}
    </Screen>
  );
}
