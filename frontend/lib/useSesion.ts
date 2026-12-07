"use client";

import { useMemo, useSyncExternalStore } from "react";
import { leerSesion, valorCookieSesion } from "./sesion";
import type { Sesion } from "./tipos";

// document.cookie no emite eventos: alcanza con leerlo en cada render.
const suscribir = () => () => {};
// En el servidor (prerender) todavía no se conoce la sesión.
const leerEnServidor = () => undefined;

/**
 * Sesión del usuario leída de la cookie con useSyncExternalStore (para Client Components).
 * Devuelve undefined mientras no se puede leer (servidor), null si no hay sesión.
 */
export function useSesion(): Sesion | null | undefined {
  const valor = useSyncExternalStore(suscribir, valorCookieSesion, leerEnServidor);
  return useMemo(() => (valor === undefined ? undefined : leerSesion(valor)), [valor]);
}
