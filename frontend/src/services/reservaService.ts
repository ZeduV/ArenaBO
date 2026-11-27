import type { Reserva } from '@/types';
import { api } from './apiClient';

export const reservaService = {
  crear: (canchaId: number, inicio: string, horas: number) =>
    api.post<Reserva>('/api/reservas', { canchaId, inicio, horas }),
  mis: () => api.get<Reserva[]>('/api/reservas/mis'),
  cancelar: (id: number) => api.post<Reserva>(`/api/reservas/${id}/cancelar`),
};

