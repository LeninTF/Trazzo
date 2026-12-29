/** Rechazo final de una promesa que nadie espera: queda registrado en lugar de perderse. */
export function logRejection(err: unknown): void {
  console.error('Operación asíncrona fallida', err);
}
