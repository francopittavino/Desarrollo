// Mensaje de confirmación que se muestra en la próxima pantalla (por ejemplo, después de un alta).
const CLAVE = "capitalHumano.aviso";

export function dejarAviso(mensaje: string) {
  sessionStorage.setItem(CLAVE, mensaje);
}

export function tomarAviso(): string | null {
  const mensaje = sessionStorage.getItem(CLAVE);
  sessionStorage.removeItem(CLAVE);
  return mensaje;
}
