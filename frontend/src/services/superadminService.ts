import type { Complejo, ComplejoCrearBody, Deporte, EstadisticasGenerales, Perfil, Reserva, Rol } from '@/types';
import { api } from './apiClient';

export const superadminService = {
  complejos: () => api.get<Complejo[]>('/api/superadmin/complejos'),
  crearComplejo: (b: ComplejoCrearBody) => api.post<Complejo>('/api/superadmin/complejos', b),
  aprobar: (id: number) => api.post<Complejo>(`/api/superadmin/complejos/${id}/aprobar`),
  suspender: (id: number) => api.post<Complejo>(`/api/superadmin/complejos/${id}/suspender`),
  asignarAdmin: (id: number, administradorId: string) =>
    api.put<Complejo>(`/api/superadmin/complejos/${id}/administrador`, { administradorId }),
  usuarios: (rol?: Rol) => api.get<Perfil[]>('/api/superadmin/usuarios', { rol }),
  cambiarRol: (id: string, rol: 'CLIENTE' | 'ADMIN_COMPLEJO') =>
    api.put<Perfil>(`/api/superadmin/usuarios/${id}/rol`, { rol }),
  reservas: () => api.get<Reserva[]>('/api/superadmin/reservas'),
  estadisticas: () => api.get<EstadisticasGenerales>('/api/superadmin/estadisticas'),
  crearDeporte: (nombre: string) => api.post<Deporte>('/api/superadmin/deportes', { nombre }),
  actualizarDeporte: (id: number, nombre: string, activo: boolean) =>
    api.put<Deporte>(`/api/superadmin/deportes/${id}`, { nombre, activo }),
};

