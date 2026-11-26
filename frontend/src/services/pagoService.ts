import type { Pago } from '@/types';
import { api } from './apiClient';

export const pagoService = {
  mis: () => api.get<Pago[]>('/api/pagos/mis'),
  // Acciones de administración de pagos
  delComplejo: (complejoId: number) => api.get<Pago[]>(`/api/admin/complejos/${complejoId}/pagos`),
  confirmar: (id: number, metodo: string, referencia: string) =>
    api.post<Pago>(`/api/admin/pagos/${id}/confirmar`, { metodo, referencia }),
  rechazar: (id: number) => api.post<Pago>(`/api/admin/pagos/${id}/rechazar`),
  reembolsar: (id: number) => api.post<Pago>(`/api/admin/pagos/${id}/reembolsar`),
};
