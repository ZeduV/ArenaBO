const pad = (n: number) => String(n).padStart(2, '0');

export function isoDate(d: Date): string {
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}
export function today(): string {
  return isoDate(new Date());
}
export function parseDate(s: string): Date {
  const [y, m, d] = s.split('-').map(Number);
  return new Date(y, (m ?? 1) - 1, d ?? 1);
}
export function addDays(s: string, n: number): string {
  const d = parseDate(s);
  d.setDate(d.getDate() + n);
  return isoDate(d);
}
export const isDate = (s: string) => /^\d{4}-\d{2}-\d{2}$/.test(s) && !isNaN(parseDate(s).getTime());
export const isTime = (s: string) => /^([01]\d|2[0-3]):[0-5]\d$/.test(s);

export function money(n: number | null | undefined): string {
  return `Bs ${(n ?? 0).toFixed(2)}`;
}
/** "2026-11-26T14:00:00" -> "26/11/2026 14:00" */
export function dateTime(s: string): string {
  const [d, t] = s.split('T');
  if (!d || !t) return s;
  const [y, m, day] = d.split('-');
  return `${day}/${m}/${y} ${t.slice(0, 5)}`;
}
export function hhmm(s: string): string {
  return s.slice(0, 5);
}
export function dateOf(s: string): string {
  return s.split('T')[0] ?? s;
}
export function timeOf(s: string): string {
  return (s.split('T')[1] ?? '').slice(0, 5);
}
export const MESES = ['Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio', 'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'];
export const DIAS = ['L', 'M', 'X', 'J', 'V', 'S', 'D'];

export function errorMessage(e: unknown): string {
  if (e instanceof Error) return e.message;
  return 'Ocurrió un error inesperado';
}
