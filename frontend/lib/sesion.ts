import type { Sesion } from "./tipos";

// La sesión (token Bearer que entrega el CU001) se guarda en una cookie de sesión del navegador:
// se borra al cerrar el navegador y, a diferencia de sessionStorage, también la pueden leer
// proxy.ts (para proteger las rutas) y los Server Components (para pedir datos a la API).
export const COOKIE_SESION = "capitalHumano_sesion";

/** Convierte el valor de la cookie en la sesión (null si no hay o está dañada). */
export function leerSesion(valor: string | undefined | null): Sesion | null {
  if (!valor) return null;
  try {
    return JSON.parse(decodeURIComponent(valor)) as Sesion;
  } catch {
    return null;
  }
}

/** Valor crudo de la cookie de sesión en el navegador. */
export function valorCookieSesion(): string | null {
  if (typeof document === "undefined") return null;
  const par = document.cookie.split("; ").find((c) => c.startsWith(`${COOKIE_SESION}=`));
  return par ? par.substring(COOKIE_SESION.length + 1) : null;
}

export function obtenerSesion(): Sesion | null {
  return leerSesion(valorCookieSesion());
}

export function guardarSesion(sesion: Sesion) {
  document.cookie = `${COOKIE_SESION}=${encodeURIComponent(JSON.stringify(sesion))}; path=/; SameSite=Lax`;
}

export function borrarSesion() {
  document.cookie = `${COOKIE_SESION}=; path=/; max-age=0; SameSite=Lax`;
}
