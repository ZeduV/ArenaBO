import type { Perfil } from '@/types';
import { api } from './apiClient';
import { supabase } from './supabase';

export interface RegistroData {
  nombre: string;
  apellido: string;
  telefono: string;
  email: string;
  password: string;
}

export const authService = {
  /** Devuelve true si hay sesión inmediata (sin confirmación por correo). */
  async registrar(d: RegistroData): Promise<boolean> {
    const { data, error } = await supabase.auth.signUp({
      email: d.email.trim(),
      password: d.password,
      options: { data: { nombre: d.nombre, apellido: d.apellido, telefono: d.telefono } },
    });
    if (error) throw new Error(error.message);
    return data.session !== null;
  },
  async login(email: string, password: string): Promise<void> {
    const { error } = await supabase.auth.signInWithPassword({ email: email.trim(), password });
    if (error) throw new Error(error.message === 'Invalid login credentials' ? 'Correo o contraseña incorrectos' : error.message);
  },
  async recuperar(email: string): Promise<void> {
    const { error } = await supabase.auth.resetPasswordForEmail(email.trim());
    if (error) throw new Error(error.message);
  },
  async logout(): Promise<void> {
    await supabase.auth.signOut();
  },
  /** Crea el perfil CLIENTE si no existe (idempotente) y devuelve el perfil. */
  async asegurarPerfil(nombre: string, apellido: string, telefono: string): Promise<Perfil> {
    await api.post<Perfil>('/api/perfiles/me', { nombre, apellido, telefono });
    return api.get<Perfil>('/api/perfiles/me');
  },
  obtenerPerfil: () => api.get<Perfil>('/api/perfiles/me'),
  actualizarPerfil: (nombre: string, apellido: string, telefono: string) =>
    api.put<Perfil>('/api/perfiles/me', { nombre, apellido, telefono }),
};
