"use client";

import { useMemo, useSyncExternalStore } from "react";
import { CLAVE_SESION } from "./sesion";
import type { Sesion } from "./tipos";

// sessionStorage no emite eventos en la misma pestaña: alcanza con leerlo en cada render.
const suscribir = () => () => {};
const leer = () => sessionStorage.getItem(CLAVE_SESION);
// En el servidor (prerender) todavía no se conoce la sesión.
const leerEnServidor = () => undefined;

/**
 * Sesión del usuario leída de sessionStorage con useSyncExternalStore.
 * Devuelve undefined mientras no se puede leer (servidor), null si no hay sesión.
 */
export function useSesion(): Sesion | null | undefined {
  const guardada = useSyncExternalStore(suscribir, leer, leerEnServidor);
  return useMemo(() => (guardada === undefined ? undefined : guardada ? (JSON.parse(guardada) as Sesion) : null), [guardada]);
}
