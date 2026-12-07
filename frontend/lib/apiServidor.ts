import "server-only";

import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { API_URL, ApiError } from "./api";
import { COOKIE_SESION, leerSesion } from "./sesion";
import type { Sesion } from "./tipos";

/** Sesión del usuario en un Server Component (leída de la cookie del request). */
export async function obtenerSesionServidor(): Promise<Sesion | null> {
  const almacen = await cookies();
  return leerSesion(almacen.get(COOKIE_SESION)?.value);
}

/**
 * GET a la API desde un Server Component (la page obtiene los datos y se los pasa por props
 * a los Client Components). Si la sesión venció, vuelve al login.
 */
export async function apiServidor<T>(ruta: string): Promise<T> {
  const sesion = await obtenerSesionServidor();
  const respuesta = await fetch(API_URL + ruta, {
    headers: sesion ? { Authorization: `Bearer ${sesion.token}` } : {},
    cache: "no-store",
  }).catch(() => {
    throw new ApiError("No se pudo conectar con el servidor. Verifique que la API esté en ejecución.", 0);
  });
  if (respuesta.status === 401) redirect("/login?vencida=1");
  if (!respuesta.ok) {
    const datos = await respuesta.json().catch(() => ({}));
    throw new ApiError(datos.message ?? `Error ${respuesta.status}`, respuesta.status, datos.errores ?? []);
  }
  return (await respuesta.json()) as T;
}

type Resultado<T> = { datos: T; error: null } | { datos: null; error: string };

/**
 * Igual que apiServidor, pero devuelve el mensaje de error de la API en lugar de lanzarlo,
 * para que la page lo muestre. El redirect al login (sesión vencida) se deja pasar.
 */
export async function apiServidorSeguro<T>(ruta: string): Promise<Resultado<T>> {
  try {
    return { datos: await apiServidor<T>(ruta), error: null };
  } catch (e) {
    if (!(e instanceof ApiError)) throw e;
    return { datos: null, error: e.message };
  }
}
