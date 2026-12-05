import type { Sesion } from "./tipos";

// La sesión (token Bearer que entrega el CU001) se guarda en sessionStorage:
// se pierde al cerrar la pestaña, igual que una sesión web tradicional.
export const CLAVE_SESION = "capitalHumano.sesion";

export function obtenerSesion(): Sesion | null {
  if (typeof window === "undefined") return null;
  const guardada = sessionStorage.getItem(CLAVE_SESION);
  return guardada ? (JSON.parse(guardada) as Sesion) : null;
}

export function guardarSesion(sesion: Sesion) {
  sessionStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
}

export function borrarSesion() {
  sessionStorage.removeItem(CLAVE_SESION);
}
