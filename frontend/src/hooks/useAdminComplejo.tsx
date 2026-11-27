import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { adminService } from '@/services/adminService';
import type { Complejo } from '@/types';
import { useAsync } from './useAsync';

interface Ctx {
  complejos: Complejo[];
  complejo: Complejo | null;
  select: (id: number) => void;
  loading: boolean;
  error: string | null;
  reload: () => Promise<void>;
}
const AdminCtx = createContext<Ctx | null>(null);

export function AdminComplejoProvider({ children }: { children: ReactNode }) {
  const { data, loading, error, reload } = useAsync(() => adminService.complejos(), []);
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const complejos = useMemo(() => data ?? [], [data]);
  useEffect(() => {
    if (complejos.length && !complejos.some((c) => c.id === selectedId)) setSelectedId(complejos[0].id);
  }, [complejos, selectedId]);
  const complejo = complejos.find((c) => c.id === selectedId) ?? null;
  const value = useMemo(
    () => ({ complejos, complejo, select: setSelectedId, loading, error, reload }),
    [complejos, complejo, loading, error, reload],
  );
  return <AdminCtx.Provider value={value}>{children}</AdminCtx.Provider>;
}

export function useAdminComplejo(): Ctx {
  const c = useContext(AdminCtx);
  if (!c) throw new Error('useAdminComplejo fuera de AdminComplejoProvider');
  return c;
}

