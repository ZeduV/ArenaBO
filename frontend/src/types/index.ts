export type Rol = 'CLIENTE' | 'ADMIN_COMPLEJO' | 'SUPERADMIN';
export type EstadoReserva = 'PENDIENTE' | 'CONFIRMADA' | 'CANCELADA' | 'FINALIZADA';
export type EstadoPago = 'PENDIENTE' | 'PAGADO' | 'RECHAZADO' | 'REEMBOLSADO';
export type EstadoComplejo = 'PENDIENTE' | 'APROBADO' | 'SUSPENDIDO';

export interface Perfil {
  id: string;
  nombre: string;
  apellido: string;
  telefono: string | null;
  email: string;
  rol: Rol;
}
export interface Deporte {
  id: number;
  nombre: string;
  activo: boolean;
}
export interface Complejo {
  id: number;
  nombre: string;
  descripcion: string | null;
  direccion: string | null;
  ciudad: string | null;
  latitud: number | null;
  longitud: number | null;
  horaApertura: string;
  horaCierre: string;
  estado: EstadoComplejo;
  administradorId: string | null;
  fotos: string[];
  precioDesde: number | null;
  deportes: string[];
}
export interface ComplejoBody {
  nombre: string;
  descripcion: string;
  direccion: string;
  ciudad: string;
  latitud: number | null;
  longitud: number | null;
  horaApertura: string;
  horaCierre: string;
  fotos?: string[];
}
export interface ComplejoCrearBody extends ComplejoBody {
  administradorId: string | null;
}
export interface Cancha {
  id: number;
  complejoId: number;
  nombre: string;
  deporteId: number;
  deporte: string;
  precioHora: number;
  descripcion: string | null;
  fotos: string[];
  activa: boolean;
}
export interface CanchaBody {
  nombre: string;
  deporteId: number;
  precioHora: number;
  descripcion: string;
  fotos: string[];
}
export interface Franja {
  horaInicio: string;
  horaFin: string;
  disponible: boolean;
  motivo: string | null;
}
export interface Disponibilidad {
  canchaId: number;
  fecha: string;
  franjas: Franja[];
}
export interface Reserva {
  id: number;
  canchaId: number;
  canchaNombre: string;
  complejoId: number;
  complejoNombre: string;
  clienteId: string | null;
  contactoNombre: string | null;
  contactoTelefono: string | null;
  inicio: string;
  fin: string;
  monto: number;
  estado: EstadoReserva;
  estadoPago: EstadoPago | null;
  creadaEn: string;
}
export interface Pago {
  id: number;
  reservaId: number;
  monto: number;
  estado: EstadoPago;
  metodo: string | null;
  referencia: string | null;
  creadoEn: string;
  actualizadoEn: string;
}
export interface Bloqueo {
  id: number;
  canchaId?: number;
  inicio: string;
  fin: string;
  motivo: string | null;
}
export interface EstadisticasComplejo {
  totalReservas: number;
  ingresos: number;
  porcentajeOcupacion: number;
  reservasPorFecha: { fecha: string; cantidad: number }[];
  canchasMasSolicitadas: { canchaId: number; nombre: string; reservas: number }[];
}
export interface EstadisticasGenerales {
  usuariosRegistrados: number;
  complejosActivos: number;
  totalReservas: number;
  reservasUltimos7Dias: number;
  ingresosRegistrados: number;
}
export interface ApiErrorBody {
  status: number;
  error: string;
  mensaje: string;
  campos: Record<string, string> | null;
  timestamp: string;
}
export interface FiltrosComplejo {
  texto?: string;
  ciudad?: string;
  deporteId?: number;
  precioMin?: number;
  precioMax?: number;
  fecha?: string;
  hora?: string;
}

