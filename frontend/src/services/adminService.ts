import type { Bloqueo, Cancha, CanchaBody, Complejo, ComplejoBody, EstadisticasComplejo, Reserva } from '@/types';
import { api } from './apiClient';

export const adminService = {
  complejos: () => api.get<Complejo[]>('/api/admin/complejos'),
  actualizarComplejo: (id: number, b: ComplejoBody) => api.put<Complejo>(`/api/admin/complejos/${id}`, b),
  canchas: (complejoId: number) => api.get<Cancha[]>(`/api/admin/complejos/${complejoId}/canchas`),
  crearCancha: (complejoId: number, b: CanchaBody) => api.post<Cancha>(`/api/admin/complejos/${complejoId}/canchas`, b),
  actualizarCancha: (id: number, b: CanchaBody) => api.put<Cancha>(`/api/admin/canchas/${id}`, b),
  desactivarCancha: (id: number) => api.del(`/api/admin/canchas/${id}`),
  bloqueos: (canchaId: number) => api.get<Bloqueo[]>(`/api/admin/canchas/${canchaId}/bloqueos`),
  crearBloqueo: (canchaId: number, inicio: string, fin: string, motivo: string) =>
    api.post<Bloqueo>(`/api/admin/canchas/${canchaId}/bloqueos`, { inicio, fin, motivo }),
  eliminarBloqueo: (id: number) => api.del(`/api/admin/bloqueos/${id}`),
  reservas: (complejoId: number, fecha?: string) =>
    api.get<Reserva[]>(`/api/admin/complejos/${complejoId}/reservas`, { fecha }),
  reservaManual: (b: { canchaId: number; inicio: string; horas: number; contactoNombre: string; contactoTelefono: string }) =>
    api.post<Reserva>('/api/admin/reservas', b),
  confirmarReserva: (id: number) => api.post<Reserva>(`/api/admin/reservas/${id}/confirmar`),
  cancelarReserva: (id: number) => api.post<Reserva>(`/api/admin/reservas/${id}/cancelar`),
  finalizarReserva: (id: number) => api.post<Reserva>(`/api/admin/reservas/${id}/finalizar`),
  estadisticas: (complejoId: number, desde?: string, hasta?: string) =>
    api.get<EstadisticasComplejo>(`/api/admin/complejos/${complejoId}/estadisticas`, { desde, hasta }),
};

