import type { Session } from '@supabase/supabase-js';
import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { authService } from '@/services/authService';
import { supabase } from '@/services/supabase';
import type { Perfil, Rol } from '@/types';
import { errorMessage } from '@/utils/format';

interface AuthState {
  session: Session | null;
  perfil: Perfil | null;
  loading: boolean;
  error: string | null;
  reloadPerfil: () => Promise<void>;
  setPerfil: (p: Perfil) => void;
  signOut: () => Promise<void>;
}

const AuthContext = createContext<AuthState | null>(null);

export function homeFor(rol: Rol): string {
  if (rol === 'SUPERADMIN') return '(superadmin)';
  if (rol === 'ADMIN_COMPLEJO') return '(admin)';
  return '(cliente)';
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(null);
  const [perfil, setPerfil] = useState<Perfil | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const cargarPerfil = useCallback(async (s: Session) => {
    setError(null);
    try {
      const meta = (s.user.user_metadata ?? {}) as { nombre?: string; apellido?: string; telefono?: string };
      const nombre = meta.nombre ?? s.user.email?.split('@')[0] ?? 'Usuario';
      setPerfil(await authService.asegurarPerfil(nombre, meta.apellido ?? '', meta.telefono ?? ''));
    } catch (e) {
      setPerfil(null);
      setError(errorMessage(e));
    }
  }, []);

  useEffect(() => {
    let activo = true;
    supabase.auth
      .getSession()
      .then(async ({ data }) => {
        if (!activo) return;
        setSession(data.session);
        if (data.session) await cargarPerfil(data.session);
      })
      .catch(() => undefined)
      .finally(() => activo && setLoading(false));
    const { data: sub } = supabase.auth.onAuthStateChange((evento, s) => {
      setSession(s);
      if (!s) {
        setPerfil(null);
        setError(null);
      } else if (evento === 'SIGNED_IN') {
        setLoading(true);
        // diferido para no bloquear el callback de supabase
        setTimeout(() => {
          void cargarPerfil(s).finally(() => setLoading(false));
        }, 0);
      }
    });
    return () => {
      activo = false;
      sub.subscription.unsubscribe();
    };
  }, [cargarPerfil]);

  const reloadPerfil = useCallback(async () => {
    if (!session) return;
    setLoading(true);
    await cargarPerfil(session);
    setLoading(false);
  }, [session, cargarPerfil]);

  const signOut = useCallback(async () => {
    await authService.logout();
    setPerfil(null);
    setSession(null);
  }, []);

  const value = useMemo(
    () => ({ session, perfil, loading, error, reloadPerfil, setPerfil, signOut }),
    [session, perfil, loading, error, reloadPerfil, signOut],
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthState {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth debe usarse dentro de AuthProvider');
  return ctx;
}
