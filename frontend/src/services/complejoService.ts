import type { Cancha, Complejo, Deporte, Disponibilidad, FiltrosComplejo } from '@/types';
import { api } from './apiClient';

export const complejoService = {
  deportes: () => api.get<Deporte[]>('/api/deportes', undefined, false),
  listar: (f: FiltrosComplejo) =>
    api.get<Complejo[]>('/api/complejos', { ...f }, false),
  obtener: (id: number) => api.get<Complejo>(`/api/complejos/${id}`, undefined, false),
  canchas: (id: number) => api.get<Cancha[]>(`/api/complejos/${id}/canchas`, undefined, false),
  cancha: (id: number) => api.get<Cancha>(`/api/canchas/${id}`, undefined, false),
  disponibilidad: (canchaId: number, fecha: string) =>
    api.get<Disponibilidad>(`/api/canchas/${canchaId}/disponibilidad`, { fecha }, false),
};

